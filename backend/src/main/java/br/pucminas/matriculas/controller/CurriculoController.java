package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.CurriculoView;
import br.pucminas.matriculas.dto.TurmaRequest;
import br.pucminas.matriculas.service.CurriculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/curriculos")
@PreAuthorize("hasRole('SECRETARIA')")
public class CurriculoController {

    private final CurriculoService service;

    public CurriculoController(CurriculoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CurriculoView> listar(@RequestParam(required = false) String semestre) {
        return service.listar(semestre);
    }

    @GetMapping("/{id}")
    public CurriculoView buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CurriculoView gerar(@Valid @RequestBody CurriculoRequest req) {
        return service.gerar(req);
    }

    @PostMapping("/{id}/turmas")
    public CurriculoView adicionarTurma(@PathVariable String id, @Valid @RequestBody TurmaRequest req) {
        return service.adicionarTurma(id, req);
    }

    @DeleteMapping("/{id}/turmas/{turmaId}")
    public CurriculoView removerTurma(@PathVariable String id, @PathVariable String turmaId) {
        return service.removerTurma(id, turmaId);
    }
}
