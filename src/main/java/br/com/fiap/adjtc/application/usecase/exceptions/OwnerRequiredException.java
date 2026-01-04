package br.com.fiap.adjtc.application.usecase.exceptions;

public class OwnerRequiredException extends RuntimeException {
    public OwnerRequiredException(String message) {
        super(message);
    }
}
