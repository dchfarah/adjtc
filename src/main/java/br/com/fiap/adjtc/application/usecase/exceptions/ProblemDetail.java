package br.com.fiap.adjtc.application.usecase.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ProblemDetail {
    private String type;
    private String title;
    private HttpStatus status;
    private String detail;
    private String instance;
}
