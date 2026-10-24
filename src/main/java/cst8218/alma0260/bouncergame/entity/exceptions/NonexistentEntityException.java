
/**
 * BouncerJpaController exceptions
 */package cst8218.alma0260.bouncergame.entity.exceptions;

public class NonexistentEntityException extends Exception {
    public NonexistentEntityException(String message, Throwable cause) {
        super(message, cause);
    }
    public NonexistentEntityException(String message) {
        super(message);
    }
}
