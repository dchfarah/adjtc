package br.com.fiap.adjtc.application.usecase.exceptions;

public class LoginAlreadyInUseException extends RuntimeException {
    public LoginAlreadyInUseException(String message) {
        super(message);
    }
}
