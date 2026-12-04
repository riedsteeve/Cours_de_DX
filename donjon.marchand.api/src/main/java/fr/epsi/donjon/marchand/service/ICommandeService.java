package fr.epsi.donjon.marchand.service;


import fr.epsi.donjon.marchand.model.Commande;

import java.util.List;

public interface ICommandeService {
    Commande creerCommande(Commande commande);

    List<Commande> getAllCommandes();

    Commande getCommande(Long id);

    void deleteCommande(Long id);
}
