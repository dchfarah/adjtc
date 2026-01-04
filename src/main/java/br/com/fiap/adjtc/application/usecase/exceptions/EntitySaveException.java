package br.com.fiap.adjtc.application.usecase.exceptions;

public class EntitySaveException extends RuntimeException {
    public EntitySaveException(String message) {
        super(message);
    }
}
