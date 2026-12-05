package fr.epsi.donjon.marchand.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name= "commandes")
public class Commande {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    private StatutCommande statut;

    @Valid
    @NotEmpty
    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL)
    private List<LigneCommande> lignes = new ArrayList<>();


    public Commande( ) {
    }
    public Long getId() {
        return id;
    }
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    public StatutCommande getStatut() {
        return statut;
    }
    public List<LigneCommande>getLignes(){
        return lignes;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public void setDateCreation(LocalDateTime dateCreation) {
            this.dateCreation = dateCreation;
    }
    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }
    public void setLignes(List<LigneCommande> lignes){
        this.lignes = lignes;
    }

}
