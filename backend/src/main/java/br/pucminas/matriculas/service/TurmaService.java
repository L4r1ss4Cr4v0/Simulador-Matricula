package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.TurmaView;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class TurmaService {

    private final MongoTemplate mongo;
    private final DisciplinaService disciplinas;

    public TurmaService(MongoTemplate mongo, DisciplinaService disciplinas) {
        this.mongo = mongo;
        this.disciplinas = disciplinas;
    }

    public List<TurmaView> listar(String semestre) {
        return visoes(mongo.find(query(where("semestre").is(semestre)), Turma.class));
    }

    public List<TurmaView> visoes(List<Turma> turmas) {
        Map<String, Disciplina> porDisciplina = disciplinas.porIds(turmas.stream().map(Turma::getDisciplinaId).toList());
        Map<String, Professor> porProfessor = professores(turmas.stream().map(Turma::getProfessorId).toList());
        Map<String, String> cursoDaTurma = cursos(turmas.stream().map(Turma::getId).toList());
        return turmas.stream()
                .map(t -> {
                    Professor p = porProfessor.get(t.getProfessorId());
                    return new TurmaView(t.getId(), t.getSemestre(), cursoDaTurma.getOrDefault(t.getId(), "—"),
                            porDisciplina.get(t.getDisciplinaId()),
                            t.getProfessorId(), p == null ? "—" : p.getNome(), t.getInscritos(), t.getVagas(), t.getStatus());
                })
                .sorted(Comparator.comparing(v -> v.disciplina() == null ? "" : v.disciplina().getCodigo()))
                .toList();
    }

    public Turma buscar(String id) {
        Turma t = mongo.findById(id, Turma.class);
        if (t == null) throw AuthService.naoEncontrado("Turma não encontrada.");
        return t;
    }

    public List<Turma> porIds(Collection<String> ids) {
        return mongo.find(query(where("id").in(ids)), Turma.class);
    }

    public Turma criar(String semestre, String disciplinaId, String professorId) {
        Turma t = new Turma();
        t.setSemestre(semestre);
        t.setDisciplinaId(disciplinaId);
        t.setProfessorId(professorId);
        return mongo.insert(t);
    }

    public void remover(Turma turma) {
        mongo.remove(turma);
    }

    public Turma reservarVaga(String turmaId) {
        Turma t = mongo.findAndModify(
                query(where("id").is(turmaId).and("status").is(StatusTurma.ABERTA).and("inscritos").lt(Turma.MAXIMO_ALUNOS)),
                new Update().inc("inscritos", 1),
                FindAndModifyOptions.options().returnNew(true),
                Turma.class);
        if (t != null && t.getInscritos() >= Turma.MAXIMO_ALUNOS) {
            mongo.updateFirst(query(where("id").is(turmaId).and("status").is(StatusTurma.ABERTA)),
                    Update.update("status", StatusTurma.LOTADA), Turma.class);
            t.setStatus(StatusTurma.LOTADA);
        }
        return t;
    }

    public void liberarVaga(String turmaId) {
        Turma t = mongo.findAndModify(
                query(where("id").is(turmaId).and("inscritos").gt(0)),
                new Update().inc("inscritos", -1),
                FindAndModifyOptions.options().returnNew(true),
                Turma.class);
        if (t != null && t.getStatus() == StatusTurma.LOTADA && t.getInscritos() < Turma.MAXIMO_ALUNOS)
            mongo.updateFirst(query(where("id").is(turmaId).and("status").is(StatusTurma.LOTADA)),
                    Update.update("status", StatusTurma.ABERTA), Turma.class);
    }

    public List<Turma> consolidar(String semestre) {
        List<Turma> turmas = mongo.find(query(where("semestre").is(semestre)
                .and("status").in(StatusTurma.ABERTA, StatusTurma.LOTADA)), Turma.class);
        turmas.forEach(t -> {
            t.consolidar();
            mongo.updateFirst(query(where("id").is(t.getId())), Update.update("status", t.getStatus()), Turma.class);
        });
        return turmas;
    }

    private Map<String, String> cursos(Collection<String> turmaIds) {
        if (turmaIds.isEmpty()) return Map.of();
        List<Curriculo> curriculos = mongo.find(query(where("turmaIds").in(turmaIds)), Curriculo.class);
        Map<String, String> nomes = mongo.find(query(where("id").in(curriculos.stream().map(Curriculo::getCursoId).toList())),
                Curso.class).stream().collect(Collectors.toMap(Curso::getId, Curso::getNome));
        Map<String, String> resultado = new HashMap<>();
        curriculos.forEach(c -> c.getTurmaIds().forEach(id -> resultado.put(id, nomes.getOrDefault(c.getCursoId(), "—"))));
        return resultado;
    }

    private Map<String, Professor> professores(Collection<String> ids) {
        if (ids.isEmpty()) return Map.of();
        return mongo.find(query(where("id").in(ids)), Professor.class).stream()
                .collect(Collectors.toMap(Professor::getId, Function.identity(), (a, b) -> a));
    }
}
