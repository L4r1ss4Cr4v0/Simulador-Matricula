package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CurriculoRequest;
import br.pucminas.matriculas.dto.CurriculoView;
import br.pucminas.matriculas.dto.TurmaRequest;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class CurriculoService {

    private final MongoTemplate mongo;
    private final TurmaService turmas;
    private final DisciplinaService disciplinas;
    private final PeriodoMatriculaService periodos;
    private final Clock relogio;

    public CurriculoService(MongoTemplate mongo, TurmaService turmas, DisciplinaService disciplinas,
                            PeriodoMatriculaService periodos, Clock relogio) {
        this.mongo = mongo;
        this.turmas = turmas;
        this.disciplinas = disciplinas;
        this.periodos = periodos;
        this.relogio = relogio;
    }

    public List<CurriculoView> listar(String semestre) {
        Query q = semestre == null || semestre.isBlank() ? new Query() : query(where("semestre").is(semestre));
        List<Curriculo> lista = mongo.find(q, Curriculo.class);
        Map<String, Curso> cursos = mongo.findAll(Curso.class).stream()
                .collect(Collectors.toMap(Curso::getId, Function.identity()));
        Map<String, Turma> todas = turmas.porIds(lista.stream().flatMap(c -> c.getTurmaIds().stream()).toList())
                .stream().collect(Collectors.toMap(Turma::getId, Function.identity()));
        return lista.stream()
                .map(c -> visao(c, cursos.get(c.getCursoId()),
                        c.getTurmaIds().stream().map(todas::get).filter(t -> t != null).toList()))
                .sorted(Comparator.comparing(CurriculoView::semestre).reversed()
                        .thenComparing(CurriculoView::cursoNome))
                .toList();
    }

    public CurriculoView buscar(String id) {
        Curriculo c = mongo.findById(id, Curriculo.class);
        if (c == null) throw AuthService.naoEncontrado("Currículo não encontrado.");
        return visao(c, mongo.findById(c.getCursoId(), Curso.class), turmas.porIds(c.getTurmaIds()));
    }

    public Optional<Curriculo> doCurso(String cursoId, String semestre) {
        return Optional.ofNullable(mongo.findOne(query(where("cursoId").is(cursoId).and("semestre").is(semestre)), Curriculo.class));
    }

    public CurriculoView gerar(CurriculoRequest req) {
        Curso curso = mongo.findById(req.cursoId(), Curso.class);
        if (curso == null) throw AuthService.erro("Escolha um curso válido.");
        exigirEditavel(req.semestre());
        if (doCurso(curso.getId(), req.semestre()).isPresent())
            throw AuthService.conflito("O curso " + curso.getNome() + " já tem currículo em " + req.semestre() + ". Edite o existente.");
        Set<String> usadas = new HashSet<>();
        for (TurmaRequest t : req.turmas()) {
            validar(curso, t);
            if (!usadas.add(t.disciplinaId()))
                throw AuthService.erro("Cada disciplina entra uma única vez no currículo.");
        }
        Curriculo c = new Curriculo();
        c.setSemestre(req.semestre());
        c.setCursoId(curso.getId());
        c.setGeradoEm(relogio.instant());
        req.turmas().forEach(t -> c.adicionarTurma(turmas.criar(req.semestre(), t.disciplinaId(), t.professorId()).getId()));
        return visao(mongo.insert(c), curso, turmas.porIds(c.getTurmaIds()));
    }

    public CurriculoView adicionarTurma(String id, TurmaRequest req) {
        Curriculo c = curriculo(id);
        exigirEditavel(c.getSemestre());
        Curso curso = mongo.findById(c.getCursoId(), Curso.class);
        validar(curso, req);
        if (turmas.porIds(c.getTurmaIds()).stream().anyMatch(t -> t.getDisciplinaId().equals(req.disciplinaId())))
            throw AuthService.conflito("Essa disciplina já está no currículo.");
        c.adicionarTurma(turmas.criar(c.getSemestre(), req.disciplinaId(), req.professorId()).getId());
        mongo.save(c);
        return buscar(id);
    }

    public CurriculoView removerTurma(String id, String turmaId) {
        Curriculo c = curriculo(id);
        exigirEditavel(c.getSemestre());
        if (!c.getTurmaIds().contains(turmaId)) throw AuthService.naoEncontrado("Essa turma não está no currículo.");
        Turma t = turmas.buscar(turmaId);
        if (t.getInscritos() > 0)
            throw AuthService.conflito("A turma tem alunos matriculados e não pode ser retirada.");
        turmas.remover(t);
        c.removerTurma(turmaId);
        mongo.save(c);
        return buscar(id);
    }

    private Curriculo curriculo(String id) {
        Curriculo c = mongo.findById(id, Curriculo.class);
        if (c == null) throw AuthService.naoEncontrado("Currículo não encontrado.");
        return c;
    }

    private boolean editavel(String semestre) {
        return periodos.doSemestre(semestre).map(p -> !p.isEncerrado()).orElse(true);
    }

    private void exigirEditavel(String semestre) {
        if (!editavel(semestre))
            throw AuthService.conflito("O período de matrícula de " + semestre + " já foi encerrado. O currículo não pode mais mudar.");
    }

    private void validar(Curso curso, TurmaRequest t) {
        Disciplina d = disciplinas.buscar(t.disciplinaId());
        if (!curso.contemDisciplina(d.getId()))
            throw AuthService.erro("A disciplina " + d.getCodigo() + " não faz parte do curso " + curso.getNome() + ".");
        if (!mongo.exists(query(where("id").is(t.professorId()).and("perfil").is(Perfil.PROFESSOR)), Professor.class))
            throw AuthService.erro("Escolha um professor válido para " + d.getCodigo() + ".");
    }

    private CurriculoView visao(Curriculo c, Curso curso, List<Turma> lista) {
        return new CurriculoView(c.getId(), c.getSemestre(), c.getCursoId(), curso == null ? "—" : curso.getNome(),
                turmas.visoes(lista), c.getGeradoEm(), editavel(c.getSemestre()));
    }
}
