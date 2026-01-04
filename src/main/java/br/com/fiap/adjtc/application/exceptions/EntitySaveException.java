package br.com.fiap.adjtc.application.exceptions;

public class EntitySaveException extends RuntimeException {
    public EntitySaveException(String message) {
        super(message);
    }
}
