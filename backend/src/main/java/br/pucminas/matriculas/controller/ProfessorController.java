package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.TurmaAlunosView;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.service.ProfessorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final ProfessorService service;

    public ProfessorController(ProfessorService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('SECRETARIA')")
    @GetMapping
    public List<Professor> listar() {
        return service.listar();
    }

    @PreAuthorize("hasRole('SECRETARIA')")
    @GetMapping("/{id}")
    public Professor buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PreAuthorize("hasRole('SECRETARIA')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Professor criar(@Valid @RequestBody ProfessorRequest req) {
        return service.criar(req);
    }

    @PreAuthorize("hasRole('SECRETARIA')")
    @PutMapping("/{id}")
    public Professor atualizar(@PathVariable String id, @Valid @RequestBody ProfessorRequest req) {
        return service.atualizar(id, req);
    }

    @PreAuthorize("hasRole('SECRETARIA')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable String id) {
        service.remover(id);
    }

    @GetMapping("/eu/turmas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<TurmaAlunosView> minhasTurmas(@AuthenticationPrincipal Jwt jwt) {
        return service.turmasComAlunos(jwt.getSubject());
    }
}
