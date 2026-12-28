package tn.padelconnect.tournament;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import static tn.padelconnect.tournament.ApiModels.*;
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ErrorResponse> business(BusinessException e){return ResponseEntity.status(e.status).body(new ErrorResponse(e.getMessage()));}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException e){
        var field=e.getBindingResult().getFieldErrors().stream().findFirst();
        String message=field.map(f->f.getField()+" : "+f.getDefaultMessage()).orElse("Données invalides.");
        return ResponseEntity.badRequest().body(new ErrorResponse(message));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> badJson(){return ResponseEntity.badRequest().body(new ErrorResponse("Format de données invalide."));}
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> conflict(){return ResponseEntity.status(409).body(new ErrorResponse("Données déjà enregistrées ou incompatibles."));}
}
