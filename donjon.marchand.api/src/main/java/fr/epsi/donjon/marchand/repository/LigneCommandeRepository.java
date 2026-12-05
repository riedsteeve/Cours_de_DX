package fr.epsi.donjon.marchand.repository;

import fr.epsi.donjon.marchand.model.LigneCommande;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface LigneCommandeRepository extends JPaRepository<LigneCommande,Long>{

}
