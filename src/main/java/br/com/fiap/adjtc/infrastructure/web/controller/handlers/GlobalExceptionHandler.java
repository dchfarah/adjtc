package br.com.fiap.adjtc.infrastructure.web.controller.handlers;

import br.com.fiap.adjtc.application.usecase.exceptions.*;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleResourceNotFoundException(
            ResourceNotFoundException resourceNotFoundException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/resource-not-found")
                .title("Resource not found")
                .status(HttpStatus.NOT_FOUND)
                .detail(resourceNotFoundException.getMessage())
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    @ExceptionHandler(EmailAlreadyInUseException.class)
    public ResponseEntity<ProblemDetail> handleREmailAlreadyInUseException(
            EmailAlreadyInUseException emailAlreadyInUseException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/email-already-in-use")
                .title("Email Already in Use")
                .status(HttpStatus.CONFLICT)
                .detail(emailAlreadyInUseException.getMessage())
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleInvalidCredentialException(
            InvalidCredentialsException invalidCredentialsException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/invalid-credentials")
                .title("Invalid Credentials")
                .status(HttpStatus.UNAUTHORIZED)
                .detail(invalidCredentialsException.getMessage())
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetail);
    }

    @ExceptionHandler(EntitySaveException.class)
    public ResponseEntity<ProblemDetail> handleEntitySaveException(
            EntitySaveException entitySaveException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/entity-save-exception")
                .title("Saving Entity Error")
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .detail(entitySaveException.getMessage())
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationExceptions(
            MethodArgumentNotValidException methodArgumentNotValidException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/validation-failed")
                .title("Validation Failed")
                .status(HttpStatus.BAD_REQUEST)
                .detail(methodArgumentNotValidException.getBindingResult().getAllErrors()
                        .stream().map(DefaultMessageSourceResolvable::getDefaultMessage)
                        .reduce((e1, e2) -> e1 + "; " + e2).orElse("Invalid Input"))
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @ExceptionHandler(UserTypeNameAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleUserTypeAlreadyExistsException(
            UserTypeNameAlreadyExistsException userTypeNameAlreadyExistsException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/user-type-already-exists")
                .title("User Type Already Registered")
                .status(HttpStatus.CONFLICT)
                .detail(userTypeNameAlreadyExistsException.getMessage())
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }

    @ExceptionHandler(OwnerRequiredException.class)
    public ResponseEntity<ProblemDetail> handleOwnerRequiredException(
            OwnerRequiredException ownerRequiredException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/user-type-not-allowed")
                .title("User type must be OWNER")
                .status(HttpStatus.BAD_REQUEST)
                .detail(ownerRequiredException.getMessage())
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @ExceptionHandler(LoginAlreadyInUseException.class)
    public ResponseEntity<ProblemDetail> handleLoginAlreadyInUseException(
            LoginAlreadyInUseException loginAlreadyInUseException,
            WebRequest webRequest
    ) {
        var baseURL = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        ProblemDetail problemDetail = ProblemDetail.builder()
                .type(baseURL + "/probs/login-already-in-use")
                .title("Email Already in Use")
                .status(HttpStatus.CONFLICT)
                .detail(loginAlreadyInUseException.getMessage())
                .instance(webRequest.getDescription(false))
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }
}
