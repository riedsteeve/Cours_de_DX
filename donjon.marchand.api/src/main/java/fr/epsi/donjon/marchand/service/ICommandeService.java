package fr.epsi.donjon.marchand.service;


import fr.epsi.donjon.marchand.model.Commande;
import fr.epsi.donjon.marchand.model.StatutCommande;

import java.util.List;

public interface ICommandeService {

    Commande creer(Commande commande);

    List<Commande> trouverToutes();

    List<Commande> trouverParStatut(StatutCommande statut);

    Commande trouverParId(Long id);

    List<Commande> trouverParAventurier(String nomAventurier);

    Commande changerStatut(
            Long id,
            StatutCommande nouveauStatut);

    Commande annuler(Long id);

}
