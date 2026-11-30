package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.CurriculoView;
import br.pucminas.matriculas.dto.TurmaRequest;
import br.pucminas.matriculas.model.Curriculo;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CurriculoService {

    private final MongoTemplate mongo;
    private final TurmaService turmas;
    private final DisciplinaService disciplinas;
    private final PeriodoMatriculaService periodos;

    public CurriculoService(MongoTemplate mongo, TurmaService turmas, DisciplinaService disciplinas,
                            PeriodoMatriculaService periodos) {
        this.mongo = mongo;
        this.turmas = turmas;
        this.disciplinas = disciplinas;
        this.periodos = periodos;
    }

    public List<CurriculoView> listar(String semestre) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public CurriculoView buscar(String id) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Optional<Curriculo> doCurso(String cursoId, String semestre) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public CurriculoView gerar(CurriculoRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public CurriculoView adicionarTurma(String id, TurmaRequest req) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public CurriculoView removerTurma(String id, String turmaId) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
