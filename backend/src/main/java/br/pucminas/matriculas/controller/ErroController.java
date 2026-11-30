package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.Erro;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class ErroController {

    private static final Logger log = LoggerFactory.getLogger(ErroController.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Erro> tratar(Exception ex) {
        return switch (ex) {
            case ResponseStatusException e -> responder(e.getStatusCode().value(), e.getReason());
            case MethodArgumentNotValidException e -> responder(400, e.getBindingResult().getAllErrors().stream()
                    .map(erro -> erro instanceof FieldError f ? f.getDefaultMessage() : erro.getDefaultMessage())
                    .findFirst().orElse("Confira os dados informados."));
            case HttpMessageNotReadableException e -> responder(400, "Confira os dados informados.");
            case MissingServletRequestParameterException e -> responder(400, "Faltou informar " + e.getParameterName() + ".");
            case AccessDeniedException e -> responder(403, "Você não tem permissão para fazer isso.");
            case DuplicateKeyException e -> responder(409, "Já existe um registro com esses dados.");
            case NoResourceFoundException e -> responder(404, "Endereço não encontrado.");
            case HttpRequestMethodNotSupportedException e -> responder(405, "Operação não permitida neste endereço.");
            default -> {
                log.error("Erro inesperado", ex);
                yield responder(500, "Ocorreu um erro no servidor. Tente novamente em instantes.");
            }
        };
    }

    private static ResponseEntity<Erro> responder(int status, String mensagem) {
        String texto = mensagem == null || mensagem.isBlank() ? HttpStatus.valueOf(status).getReasonPhrase() : mensagem;
        return ResponseEntity.status(status).body(new Erro(status, texto));
    }
}
