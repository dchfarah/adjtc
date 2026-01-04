package br.com.fiap.adjtc.application.usecase.exceptions;

public class UserTypeNameAlreadyExistsException extends RuntimeException {
    public UserTypeNameAlreadyExistsException(String message) {
        super(message);
    }
}