package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.TurmaView;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TurmaService {

    private final MongoTemplate mongo;
    private final DisciplinaService disciplinas;

    public TurmaService(MongoTemplate mongo, DisciplinaService disciplinas) {
        this.mongo = mongo;
        this.disciplinas = disciplinas;
    }

    public List<TurmaView> listar(String semestre) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public List<TurmaView> visoes(List<Turma> turmas) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public Turma reservarVaga(String turmaId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void liberarVaga(String turmaId) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public List<Turma> consolidar(String semestre) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
