package fr.epsi.donjon.marchand.service;


import fr.epsi.donjon.marchand.model.Commande;

import java.util.List;

public interface ICommandeService {

    Commande creer(Commande commande);

    List<Commande> trouverToutes();

    List<Commande> trouverParStatut(String statut);

    Commande trouverParId(Long id);

    Commande changerStatut(
            Long id,
            String nouveauStatut);

    Commande annuler(Long id);

}
