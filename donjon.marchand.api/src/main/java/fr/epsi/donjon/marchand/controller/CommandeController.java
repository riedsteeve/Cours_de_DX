package fr.epsi.donjon.marchand.controller;

import fr.epsi.donjon.marchand.model.Commande;
import fr.epsi.donjon.marchand.service.ICommandeService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {
    private final ICommandeService commandeService;

    public CommandeController(ICommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Commande creer(@Valid @RequestBody Commande commande) {
        return commandeService.creerCommande(commande);
    }

    @GetMapping
    public List<Commande> trouverToutes() {
        return commandeService.getAllCommandes();
    }

    @GetMapping("/{id}")
    public Commande trouverParId(
            @PathVariable Long id) {

        return commandeService.getCommande(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(
            @PathVariable Long id) {

        commandeService.deleteCommande(id);
    }

}
