package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaView;
import br.pucminas.matriculas.dto.OfertaView;
import br.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasRole('ALUNO')")
public class MatriculaController {

    private final MatriculaService service;

    public MatriculaController(MatriculaService service) {
        this.service = service;
    }

    @GetMapping("/oferta")
    public OfertaView oferta(@AuthenticationPrincipal Jwt jwt) {
        return service.oferta(jwt.getSubject());
    }

    @GetMapping("/minhas")
    public List<MatriculaView> minhas(@AuthenticationPrincipal Jwt jwt) {
        return service.minhas(jwt.getSubject());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaView matricular(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MatriculaRequest req) {
        return service.matricular(jwt.getSubject(), req);
    }

    @PostMapping("/{id}/cancelar")
    public MatriculaView cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return service.cancelar(jwt.getSubject(), id);
    }
}
