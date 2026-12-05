package bi.bss.backend.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceNotFoundException.class)
    public ResponseEntity<ErreurResponse> gererIntrouvable(RessourceNotFoundException ex, HttpServletRequest requete) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage(), requete, null);
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<ErreurResponse> gererConflit(ConflitException ex, HttpServletRequest requete) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), requete, null);
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ResponseEntity<ErreurResponse> gererAccesRefuse(AccesRefuseException ex, HttpServletRequest requete) {
        return construire(HttpStatus.FORBIDDEN, ex.getMessage(), requete, null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurResponse> gererAccessDenied(AccessDeniedException ex, HttpServletRequest requete) {
        return construire(HttpStatus.FORBIDDEN, "Acces refuse", requete, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErreurResponse> gererAuthentification(AuthenticationException ex, HttpServletRequest requete) {
        return construire(HttpStatus.UNAUTHORIZED, "Authentification requise", requete, null);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurResponse> gererRegleMetier(RegleMetierException ex, HttpServletRequest requete) {
        return construire(HttpStatus.BAD_REQUEST, ex.getMessage(), requete, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponse> gererValidation(MethodArgumentNotValidException ex, HttpServletRequest requete) {
        Map<String, String> details = new HashMap<>();
        for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
            details.put(erreur.getField(), erreur.getDefaultMessage());
        }
        return construire(HttpStatus.BAD_REQUEST, "Donnees invalides", requete, details);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErreurResponse> gererContraintes(ConstraintViolationException ex, HttpServletRequest requete) {
        Map<String, String> details = new HashMap<>();
        ex.getConstraintViolations().forEach(v ->
                details.put(v.getPropertyPath().toString(), v.getMessage()));
        return construire(HttpStatus.BAD_REQUEST, "Donnees invalides", requete, details);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurResponse> gererArgumentInvalide(IllegalArgumentException ex, HttpServletRequest requete) {
        return construire(HttpStatus.BAD_REQUEST, ex.getMessage(), requete, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurResponse> gererGenerique(Exception ex, HttpServletRequest requete) {
        return construire(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur", requete, null);
    }

    private ResponseEntity<ErreurResponse> construire(HttpStatus statut, String message,
                                                      HttpServletRequest requete, Map<String, String> details) {
        ErreurResponse corps = new ErreurResponse(
                Instant.now(),
                statut.value(),
                statut.getReasonPhrase(),
                message,
                requete.getRequestURI(),
                details
        );
        return ResponseEntity.status(statut).body(corps);
    }
}
