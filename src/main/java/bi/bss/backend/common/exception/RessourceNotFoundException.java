package bi.bss.backend.common.exception;

public class RessourceNotFoundException extends RuntimeException {

    public RessourceNotFoundException(String message) {
        super(message);
    }

    public RessourceNotFoundException(String ressource, Object identifiant) {
        super(ressource + " introuvable pour l'identifiant " + identifiant);
    }
}
