package br.com.fiap.adjtc.services.exceptions;

public class EntitySaveException extends RuntimeException {
    public EntitySaveException(String message) {
        super(message);
    }
}
