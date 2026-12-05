package fr.epsi.donjon.marchand.repository;

import fr.epsi.donjon.marchand.model.Commande;
import fr.epsi.donjon.marchand.model.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommandeRepository extends JpaRepository<Commande,Long> {
    List<Commande> findByStatut(
            StatutCommande statut);

    List<Commande> findByNomAventurier(
            String nomAventurier);

}
