package cr.ac.clinica.api;

import cr.ac.clinica.service.CitaNoEncontradaException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice(assignableTypes = CitaRestController.class)
public class ErroresRestController {
    @ExceptionHandler(CitaNoEncontradaException.class)
    public ResponseEntity<Map<String,String>> noEncontrada(CitaNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> incorrecto(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<Map<String,String>> datosInvalidos(Exception ex) {
        return ResponseEntity.badRequest().body(Map.of("error", "Revisá los campos enviados en JSON."));
    }
}
