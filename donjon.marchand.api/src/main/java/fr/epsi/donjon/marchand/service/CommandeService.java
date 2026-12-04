package fr.epsi.donjon.marchand.service;

import fr.epsi.donjon.marchand.model.Commande;
import fr.epsi.donjon.marchand.model.LigneCommande;
import fr.epsi.donjon.marchand.model.Objet;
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

    public CommandeService(
            CommandeRepository commandeRepository,
            ObjetRepository objetRepository) {

        this.commandeRepository = commandeRepository;
        this.objetRepository = objetRepository;
    }

    @Transactional
    @Override
    public Commande creerCommande(Commande commande) {

        commande.setId(null);
        commande.setDateCreation(LocalDateTime.now());

        for (LigneCommande ligne : commande.getLignes()) {

            Long objetId = ligne.getObjet().getId();

            Objet objet = objetRepository.findById(objetId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Objet " + objetId + " introuvable"
                    ));

            if (objet.getStock() < ligne.getQuantite()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Stock insuffisant pour " + objet.getNom()
                );
            }

            objet.setStock(
                    objet.getStock() - ligne.getQuantite()
            );

            ligne.setObjet(objet);
            ligne.setCommande(commande);
            ligne.setPrixUnitaire(objet.getPrix());
        }

        return commandeRepository.save(commande);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Commande> getAllCommandes() {
        return commandeRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Commande getCommande(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Commande " + id + " introuvable"));
    }

    @Transactional
    @Override
    public void deleteCommande(Long id) {

        Commande commande = getCommande(id);

        commandeRepository.delete(commande);
    }


}
