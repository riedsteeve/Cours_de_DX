package fr.epsi.donjon.marchand.service;

import fr.epsi.donjon.marchand.model.Objet;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IObjetService {
    @Transactional
    Objet creer(Objet objet);

    @Transactional(readOnly = true)
    List<Objet> catalogue();

    @Transactional(readOnly = true)
    Objet trouverParId(Long id);

    //Le update de objet
    @Transactional
    Objet modifier(Long id, Objet modifs);

    @Transactional
    void supprimer(Long id);
}
