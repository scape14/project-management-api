package com.portfolio.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ManipuladorGlobalException {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail tratarNaoEncontrado(NotFoundException ex) {
        return problema(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NegocioException.class)
    public ProblemDetail tratarNegocio(NegocioException ex) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        for (FieldError erroCampo : ex.getBindingResult().getFieldErrors()) {
            erros.put(erroCampo.getField(), erroCampo.getDefaultMessage());
        }
        ProblemDetail detalhe = problema(HttpStatus.BAD_REQUEST, "Erro de validacao");
        detalhe.setProperty("campos", erros);
        return detalhe;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail tratarGenerico(Exception ex) {
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno do servidor");
    }

    private ProblemDetail problema(HttpStatus status, String mensagem) {
        ProblemDetail detalhe = ProblemDetail.forStatusAndDetail(status, mensagem);
        detalhe.setProperty("dataHora", Instant.now().toString());
        return detalhe;
    }
}
