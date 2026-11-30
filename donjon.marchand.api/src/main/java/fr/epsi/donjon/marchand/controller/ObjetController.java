package fr.epsi.donjon.marchand.controller;

import fr.epsi.donjon.marchand.model.Objet;
import fr.epsi.donjon.marchand.service.IObjetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/objets")
public class ObjetController {

    private final IObjetService objetService;

    public ObjetController(IObjetService objetService) {
        this.objetService = objetService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Objet createObjet(@Valid @RequestBody Objet objet) {
        return objetService.creer(objet);
    }

    @GetMapping
    public List<Objet> getCatalogue() {
        return objetService.catalogue();
    }

    @GetMapping("/{id}")
    public Objet getObjet(@PathVariable Long id) {
        return objetService.trouverParId(id);
    }

    @PutMapping("/{id}")
    public Objet updateObjet(@PathVariable Long id, @Valid @RequestBody Objet objet) {
        return objetService.modifier(id, objet);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteObjet(@PathVariable Long id) {
        objetService.supprimer(id);
    }
}
