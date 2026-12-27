package tn.esprit.padelconnect.terrain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(TerrainIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> introuvable(TerrainIntrouvableException e) {
        return Map.of("erreur", e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> regleMetier(RegleMetierException e) {
        return Map.of("erreur", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> validation(MethodArgumentNotValidException e) {
        Map<String, String> erreurs = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> erreurs.put(f.getField(), f.getDefaultMessage()));
        return erreurs;
    }
}
