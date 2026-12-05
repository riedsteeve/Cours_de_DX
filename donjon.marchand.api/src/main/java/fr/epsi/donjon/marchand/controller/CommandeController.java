package fr.epsi.donjon.marchand.controller;

import fr.epsi.donjon.marchand.model.Commande;
import fr.epsi.donjon.marchand.model.StatutCommande;
import fr.epsi.donjon.marchand.service.ICommandeService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final ICommandeService commandeService;

    public CommandeController(ICommandeService commandeService) {
        this.commandeService = commandeService;
    }

    /**
     * US-C1 : Passer une commande
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Commande creer(@RequestBody Commande commande, Authentication authentication) {
        // Le nom vient de l'utilisateur connecté, jamais du JSON envoyé
        commande.setNomAventurier(authentication.getName());
        return commandeService.creer(commande);
    }

    /**
     * US-C2 : Voir toutes les commandes
     */
    @GetMapping
    public List<Commande> trouverToutes(
            @RequestParam(required = false)
            StatutCommande statut) {

        if (statut != null) {
            return commandeService.trouverParStatut(statut);
        }

        return commandeService.trouverToutes();
    }

    /**
     * Mes commandes : celles de l'aventurier connecté uniquement
     */
    @GetMapping("/mes-commandes")
    public List<Commande> mesCommandes(Authentication authentication) {
        return commandeService.trouverParAventurier(authentication.getName());
    }

    /**
     * US-C3 : Détail d'une commande
     */
    @GetMapping("/{id}")
    public Commande trouverParId(
            @PathVariable Long id) {

        return commandeService.trouverParId(id);
    }

    /**
     * US-C4 : Faire avancer le statut
     */
    @PutMapping("/{id}/statut")
    public Commande changerStatut(
            @PathVariable Long id,
            @RequestParam StatutCommande nouveauStatut) {

        return commandeService.changerStatut(
                id,
                nouveauStatut);
    }

    /**
     * US-C5 : Annuler une commande
     */
    @PutMapping("/{id}/annulation")
    public Commande annuler(
            @PathVariable Long id) {

        return commandeService.annuler(id);
    }
}