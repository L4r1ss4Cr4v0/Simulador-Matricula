package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.TurmaView;
import br.pucminas.matriculas.service.TurmaService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/turmas")
@PreAuthorize("hasRole('SECRETARIA')")
public class TurmaController {

    private final TurmaService service;

    public TurmaController(TurmaService service) {
        this.service = service;
    }

    @GetMapping
    public List<TurmaView> listar(@RequestParam String semestre) {
        return service.listar(semestre);
    }
}
