package fr.epsi.donjon.marchand.service;

import fr.epsi.donjon.marchand.model.Commande;
import fr.epsi.donjon.marchand.model.LigneCommande;
import fr.epsi.donjon.marchand.model.Objet;
import fr.epsi.donjon.marchand.model.StatutCommande;
import fr.epsi.donjon.marchand.repository.CommandeRepository;
import fr.epsi.donjon.marchand.repository.ObjetRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommandeService implements ICommandeService {

    private final CommandeRepository commandeRepository;
    private final ObjetRepository objetRepository;

    public CommandeService(CommandeRepository commandeRepository,
                           ObjetRepository objetRepository) {

        this.commandeRepository = commandeRepository;
        this.objetRepository = objetRepository;
    }

    @Override
    @Transactional
    public Commande creer(Commande commande) {

        if (commande.getLignes() == null
                || commande.getLignes().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La commande doit contenir au moins un objet");
        }

        commande.setId(null);
        commande.setDateCreation(LocalDateTime.now());
        commande.setStatut(StatutCommande.EN_ATTENTE);

        double total = 0.0;

        for (LigneCommande ligne : commande.getLignes()) {

            if (ligne.getObjet() == null
                    || ligne.getObjet().getId() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Objet manquant");
            }

            Objet objet = objetRepository
                    .findById(ligne.getObjet().getId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Objet introuvable"));

            if (objet.getStock() < ligne.getQuantite()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuffisant pour "
                                + objet.getNom());
            }

            objet.setStock(
                    objet.getStock()
                            - ligne.getQuantite());

            ligne.setCommande(commande);
            ligne.setObjet(objet);
            ligne.setPrixUnitaire(objet.getPrix());

            total += objet.getPrix()
                    * ligne.getQuantite();
        }

        commande.setTotal(total);

        return commandeRepository.save(commande);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Commande> trouverToutes() {
        return commandeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Commande> trouverParStatut(
            StatutCommande statut) {

        return commandeRepository.findByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Commande> trouverParAventurier(
            String nomAventurier) {

        return commandeRepository.findByNomAventurier(nomAventurier);
    }

    @Override
    @Transactional(readOnly = true)
    public Commande trouverParId(Long id) {

        return commandeRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Commande introuvable"));
    }

    @Override
    @Transactional
    public Commande changerStatut(
            Long id,
            StatutCommande nouveauStatut) {

        Commande commande = trouverParId(id);

        StatutCommande actuel =
                commande.getStatut();

        boolean transitionValide =

                (actuel == StatutCommande.EN_ATTENTE
                        && nouveauStatut == StatutCommande.VALIDEE)

                        ||

                        (actuel == StatutCommande.VALIDEE
                                && nouveauStatut == StatutCommande.LIVREE)

                        ||

                        (actuel == StatutCommande.EN_ATTENTE
                                && nouveauStatut == StatutCommande.ANNULEE);

        if (!transitionValide) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Transition interdite");
        }

        commande.setStatut(nouveauStatut);

        return commandeRepository.save(commande);
    }

    @Override
    @Transactional
    public Commande annuler(Long id) {

        Commande commande = trouverParId(id);

        if (commande.getStatut()
                == StatutCommande.LIVREE) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible d'annuler une commande livrée");
        }

        if (commande.getStatut()
                == StatutCommande.ANNULEE) {

            return commande;
        }

        for (LigneCommande ligne :
                commande.getLignes()) {

            Objet objet = ligne.getObjet();

            objet.setStock(
                    objet.getStock()
                            + ligne.getQuantite());
        }

        commande.setStatut(
                StatutCommande.ANNULEE);

        return commandeRepository.save(commande);
    }
}