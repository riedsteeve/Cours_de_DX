package fr.epsi.donjon.marchand.repository;

import fr.epsi.donjon.marchand.model.Commande;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommandeRepository extends JpaRepository<Commande,Long> {

}
