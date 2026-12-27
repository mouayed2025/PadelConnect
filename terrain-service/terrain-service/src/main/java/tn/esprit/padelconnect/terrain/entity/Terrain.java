package tn.esprit.padelconnect.terrain.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "terrains", uniqueConstraints = @UniqueConstraint(columnNames = {"club", "nom"}))
public class Terrain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeTerrain type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutTerrain statut = StatutTerrain.DISPONIBLE;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixHeure;

    @Column(nullable = false)
    private LocalTime heureOuverture;

    @Column(nullable = false)
    private LocalTime heureFermeture;

    @Column(nullable = false, length = 100)
    private String club;

    @Column(nullable = false, length = 100)
    private String ville;

    private String surface;

    private int nbJoueurs = 4;

    private boolean eclaire;

    private boolean parking;

    @Column(length = 500)
    private String description;

    private String imageUrl;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public TypeTerrain getType() {
        return type;
    }

    public void setType(TypeTerrain type) {
        this.type = type;
    }

    public StatutTerrain getStatut() {
        return statut;
    }

    public void setStatut(StatutTerrain statut) {
        this.statut = statut;
    }

    public BigDecimal getPrixHeure() {
        return prixHeure;
    }

    public void setPrixHeure(BigDecimal prixHeure) {
        this.prixHeure = prixHeure;
    }

    public LocalTime getHeureOuverture() {
        return heureOuverture;
    }

    public void setHeureOuverture(LocalTime heureOuverture) {
        this.heureOuverture = heureOuverture;
    }

    public LocalTime getHeureFermeture() {
        return heureFermeture;
    }

    public void setHeureFermeture(LocalTime heureFermeture) {
        this.heureFermeture = heureFermeture;
    }

    public String getClub() {
        return club;
    }

    public void setClub(String club) {
        this.club = club;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getSurface() {
        return surface;
    }

    public void setSurface(String surface) {
        this.surface = surface;
    }

    public int getNbJoueurs() {
        return nbJoueurs;
    }

    public void setNbJoueurs(int nbJoueurs) {
        this.nbJoueurs = nbJoueurs;
    }

    public boolean isEclaire() {
        return eclaire;
    }

    public void setEclaire(boolean eclaire) {
        this.eclaire = eclaire;
    }

    public boolean isParking() {
        return parking;
    }

    public void setParking(boolean parking) {
        this.parking = parking;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
