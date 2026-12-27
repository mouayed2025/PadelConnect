package tn.esprit.padelconnect.terrain.service;

import org.springframework.stereotype.Service;
import tn.esprit.padelconnect.terrain.dto.TerrainDto;
import tn.esprit.padelconnect.terrain.entity.StatutTerrain;
import tn.esprit.padelconnect.terrain.entity.Terrain;
import tn.esprit.padelconnect.terrain.entity.TypeTerrain;
import tn.esprit.padelconnect.terrain.exception.RegleMetierException;
import tn.esprit.padelconnect.terrain.exception.TerrainIntrouvableException;
import tn.esprit.padelconnect.terrain.repository.TerrainRepository;

import java.util.List;

@Service
public class TerrainService {

    private final TerrainRepository repository;

    public TerrainService(TerrainRepository repository) {
        this.repository = repository;
    }

    public List<TerrainDto> lister(TypeTerrain type, StatutTerrain statut) {
        return repository.rechercher(type, statut).stream().map(TerrainDto::toDto).toList();
    }

    public TerrainDto trouver(Long id) {
        return TerrainDto.toDto(chercher(id));
    }

    public TerrainDto ajouter(TerrainDto dto) {
        verifier(dto, null);
        return TerrainDto.toDto(repository.save(dto.toEntity()));
    }

    public TerrainDto modifier(Long id, TerrainDto dto) {
        Terrain existant = chercher(id);
        verifier(dto, id);
        Terrain terrain = dto.toEntity();
        terrain.setId(id);
        if (dto.statut() == null) {
            terrain.setStatut(existant.getStatut());
        }
        return TerrainDto.toDto(repository.save(terrain));
    }

    public TerrainDto changerStatut(Long id, StatutTerrain statut) {
        Terrain terrain = chercher(id);
        terrain.setStatut(statut);
        return TerrainDto.toDto(repository.save(terrain));
    }

    public void supprimer(Long id) {
        repository.delete(chercher(id));
    }

    private Terrain chercher(Long id) {
        return repository.findById(id).orElseThrow(() -> new TerrainIntrouvableException(id));
    }

    private void verifier(TerrainDto dto, Long id) {
        if (!dto.heureFermeture().isAfter(dto.heureOuverture())) {
            throw new RegleMetierException("L'heure de fermeture doit être après l'heure d'ouverture");
        }
        repository.findByClubAndNom(dto.club(), dto.nom()).ifPresent(t -> {
            if (!t.getId().equals(id)) {
                throw new RegleMetierException("Un terrain de ce club porte déjà ce nom");
            }
        });
    }
}
