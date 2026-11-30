package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CobrancaView;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.service.CobrancaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cobrancas")
public class CobrancaController {

    private final CobrancaService service;

    public CobrancaController(CobrancaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<CobrancaView> listar(@RequestParam(required = false) String semestre) {
        return service.listar(semestre);
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    public List<Cobranca> minhas(@AuthenticationPrincipal Jwt jwt) {
        return service.doAluno(jwt.getSubject());
    }
}
