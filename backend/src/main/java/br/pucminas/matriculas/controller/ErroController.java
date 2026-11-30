package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.Erro;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErroController {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Erro> tratar(Exception ex) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
