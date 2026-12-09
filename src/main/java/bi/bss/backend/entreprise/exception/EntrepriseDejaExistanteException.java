package bi.bss.backend.entreprise.exception;

public class EntrepriseDejaExistanteException extends RuntimeException {
    public EntrepriseDejaExistanteException(String message) {
        super(message);
    }
}
