package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.service.EncerramentoPeriodoService;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/periodos")
public class PeriodoMatriculaController {

    private final PeriodoMatriculaService service;
    private final EncerramentoPeriodoService encerramento;

    public PeriodoMatriculaController(PeriodoMatriculaService service, EncerramentoPeriodoService encerramento) {
        this.service = service;
        this.encerramento = encerramento;
    }

    @GetMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<PeriodoMatricula> listar() {
        return service.listar();
    }

    @GetMapping("/atual")
    public ResponseEntity<PeriodoMatricula> atual() {
        return service.aberto().map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SECRETARIA')")
    public PeriodoMatricula criar(@Valid @RequestBody PeriodoRequest req) {
        return service.criar(req);
    }

    @PostMapping("/{id}/encerrar")
    @PreAuthorize("hasRole('SECRETARIA')")
    public PeriodoMatricula encerrar(@PathVariable String id) {
        return encerramento.encerrar(id);
    }
}
