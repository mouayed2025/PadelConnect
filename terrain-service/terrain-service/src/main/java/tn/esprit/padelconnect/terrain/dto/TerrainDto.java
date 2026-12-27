package tn.esprit.padelconnect.terrain.dto;

import jakarta.validation.constraints.*;
import tn.esprit.padelconnect.terrain.entity.StatutTerrain;
import tn.esprit.padelconnect.terrain.entity.Terrain;
import tn.esprit.padelconnect.terrain.entity.TypeTerrain;

import java.math.BigDecimal;
import java.time.LocalTime;

public record TerrainDto(
        Long id,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String nom,
        @NotNull(message = "Le type est obligatoire") TypeTerrain type,
        StatutTerrain statut,
        @NotNull(message = "Le prix est obligatoire") @Positive(message = "Le prix doit être positif") BigDecimal prixHeure,
        @NotNull(message = "L'heure d'ouverture est obligatoire") LocalTime heureOuverture,
        @NotNull(message = "L'heure de fermeture est obligatoire") LocalTime heureFermeture,
        @NotBlank(message = "Le club est obligatoire") @Size(max = 100) String club,
        @NotBlank(message = "La ville est obligatoire") @Size(max = 100) String ville,
        @Size(max = 255) String surface,
        @Min(value = 2, message = "Il faut au moins 2 joueurs") @Max(value = 4, message = "4 joueurs au maximum") int nbJoueurs,
        boolean eclaire,
        boolean parking,
        @Size(max = 500) String description,
        @Size(max = 255) String imageUrl) {

    public static TerrainDto toDto(Terrain t) {
        return new TerrainDto(t.getId(), t.getNom(), t.getType(), t.getStatut(),
                t.getPrixHeure(), t.getHeureOuverture(), t.getHeureFermeture(),
                t.getClub(), t.getVille(), t.getSurface(), t.getNbJoueurs(), t.isEclaire(), t.isParking(),
                t.getDescription(), t.getImageUrl());
    }

    // L'id n'est pas copié : il est géré par la base de données
    public Terrain toEntity() {
        Terrain t = new Terrain();
        t.setNom(nom);
        t.setType(type);
        if (statut != null) {
            t.setStatut(statut);
        }
        t.setPrixHeure(prixHeure);
        t.setHeureOuverture(heureOuverture);
        t.setHeureFermeture(heureFermeture);
        t.setClub(club);
        t.setVille(ville);
        t.setSurface(surface);
        t.setNbJoueurs(nbJoueurs);
        t.setEclaire(eclaire);
        t.setParking(parking);
        t.setDescription(description);
        t.setImageUrl(imageUrl);
        return t;
    }
}
