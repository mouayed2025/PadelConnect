package tn.esprit.padelconnect.terrain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.padelconnect.terrain.entity.StatutTerrain;
import tn.esprit.padelconnect.terrain.entity.Terrain;
import tn.esprit.padelconnect.terrain.entity.TypeTerrain;

import java.util.List;
import java.util.Optional;

public interface TerrainRepository extends JpaRepository<Terrain, Long> {

    Optional<Terrain> findByClubAndNom(String club, String nom);

    @Query("select t from Terrain t where (:type is null or t.type = :type) "
            + "and (:statut is null or t.statut = :statut) order by t.club, t.nom")
    List<Terrain> rechercher(@Param("type") TypeTerrain type, @Param("statut") StatutTerrain statut);
}
