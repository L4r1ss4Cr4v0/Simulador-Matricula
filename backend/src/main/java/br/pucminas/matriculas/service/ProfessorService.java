package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoResumo;
import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.TurmaAlunosView;
import br.pucminas.matriculas.dto.TurmaView;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.domain.Sort.by;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class ProfessorService {

    private final MongoTemplate mongo;
    private final AuthService auth;
    private final TurmaService turmas;

    public ProfessorService(MongoTemplate mongo, AuthService auth, TurmaService turmas) {
        this.mongo = mongo;
        this.auth = auth;
        this.turmas = turmas;
    }

    public List<Professor> listar() {
        return mongo.find(query(where("perfil").is(Perfil.PROFESSOR)).with(by("nome")), Professor.class);
    }

    public Professor buscar(String id) {
        Professor p = mongo.findOne(query(where("id").is(id).and("perfil").is(Perfil.PROFESSOR)), Professor.class);
        if (p == null) throw AuthService.naoEncontrado("Professor não encontrado.");
        return p;
    }

    public Professor criar(ProfessorRequest req) {
        Professor p = new Professor();
        preencher(p, req);
        return mongo.insert(p);
    }

    public Professor atualizar(String id, ProfessorRequest req) {
        Professor p = buscar(id);
        preencher(p, req);
        return mongo.save(p);
    }

    public void remover(String id) {
        Professor p = buscar(id);
        if (mongo.exists(query(where("professorId").is(id)), Turma.class))
            throw AuthService.conflito(p.getNome() + " leciona turmas e não pode ser excluído.");
        mongo.remove(p);
    }

    public List<TurmaAlunosView> turmasComAlunos(String professorId) {
        buscar(professorId);
        List<TurmaView> minhas = turmas.visoes(mongo.find(query(where("professorId").is(professorId)), Turma.class));
        List<Matricula> matriculas = mongo.find(query(where("turmaId").in(minhas.stream().map(TurmaView::id).toList())
                .and("status").is(StatusMatricula.ATIVA)), Matricula.class);
        Map<String, Aluno> alunos = mongo.find(query(where("id").in(matriculas.stream().map(Matricula::getAlunoId).toList())),
                Aluno.class).stream().collect(Collectors.toMap(Aluno::getId, Function.identity()));
        Map<String, List<Matricula>> porTurma = matriculas.stream().collect(Collectors.groupingBy(Matricula::getTurmaId));
        return minhas.stream()
                .sorted(Comparator.comparing(TurmaView::semestre).reversed())
                .map(t -> new TurmaAlunosView(t, porTurma.getOrDefault(t.id(), List.of()).stream()
                        .map(m -> {
                            Aluno a = alunos.get(m.getAlunoId());
                            return a == null ? null : new AlunoResumo(a.getId(), a.getNome(), a.getMatricula(), a.getEmail(), m.getTipo());
                        })
                        .filter(a -> a != null)
                        .sorted(Comparator.comparing(AlunoResumo::nome))
                        .toList()))
                .toList();
    }

    private void preencher(Professor p, ProfessorRequest req) {
        auth.definirCredenciais(p, req.login(), req.senha());
        p.setNome(req.nome().trim());
        p.setEmail(req.email() == null || req.email().isBlank() ? null : req.email().trim().toLowerCase());
        p.setTitulacao(req.titulacao() == null || req.titulacao().isBlank() ? null : req.titulacao().trim());
    }
}
