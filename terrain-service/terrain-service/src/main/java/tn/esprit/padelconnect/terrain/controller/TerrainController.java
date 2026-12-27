package tn.esprit.padelconnect.terrain.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.padelconnect.terrain.dto.TerrainDto;
import tn.esprit.padelconnect.terrain.entity.StatutTerrain;
import tn.esprit.padelconnect.terrain.entity.TypeTerrain;
import tn.esprit.padelconnect.terrain.service.TerrainService;

import java.util.List;

@RestController
@RequestMapping("/terrains")
public class TerrainController {

    private final TerrainService service;

    public TerrainController(TerrainService service) {
        this.service = service;
    }

    @GetMapping
    public List<TerrainDto> lister(@RequestParam(name = "type", required = false) TypeTerrain type,
                                   @RequestParam(name = "statut", required = false) StatutTerrain statut) {
        return service.lister(type, statut);
    }

    @GetMapping("/{id}")
    public TerrainDto trouver(@PathVariable("id") Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TerrainDto ajouter(@Valid @RequestBody TerrainDto dto) {
        return service.ajouter(dto);
    }

    @PutMapping("/{id}")
    public TerrainDto modifier(@PathVariable("id") Long id, @Valid @RequestBody TerrainDto dto) {
        return service.modifier(id, dto);
    }

    @PatchMapping("/{id}/statut")
    public TerrainDto changerStatut(@PathVariable("id") Long id, @RequestParam("valeur") StatutTerrain valeur) {
        return service.changerStatut(id, valeur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
    }
}
