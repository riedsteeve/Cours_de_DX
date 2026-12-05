package fr.epsi.donjon.marchand.repository;

import fr.epsi.donjon.marchand.model.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {

    boolean existsByObjetId(Long objetId);
}
