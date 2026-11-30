package fr.epsi.donjon.marchand.service;

import fr.epsi.donjon.marchand.model.Objet;
import fr.epsi.donjon.marchand.repository.ObjetRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ObjetService implements IObjetService {

    private final ObjetRepository objetRepository;

    public ObjetService(ObjetRepository objetRepository) {
        this.objetRepository = objetRepository;
    }

    @Transactional
    @Override
    public Objet creer(Objet objet) {
        objet.setId(null);
        return objetRepository.save(objet);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Objet> catalogue() {
        return objetRepository.findAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Objet trouverParId(Long id) {
        return objetRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Objet " + id + " introuvable"));
    }

    //Le update de objet
    @Transactional
    @Override
    public Objet modifier(Long id, Objet modifs) {
        Objet objet = trouverParId(id);
        objet.setNom(modifs.getNom());
        objet.setDescription(modifs.getDescription());
        objet.setPrix(modifs.getPrix());
        objet.setStock(modifs.getStock());
        return objetRepository.save(objet);
    }

    @Transactional
    @Override
    public void supprimer(Long id) {
        Objet objet = trouverParId(id);
        objetRepository.delete(objet);
    }
}
