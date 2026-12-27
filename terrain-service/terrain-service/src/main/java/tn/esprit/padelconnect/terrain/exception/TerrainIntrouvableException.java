package tn.esprit.padelconnect.terrain.exception;

public class TerrainIntrouvableException extends RuntimeException {

    public TerrainIntrouvableException(Long id) {
        super("Terrain introuvable : " + id);
    }
}
