package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaView;
import br.pucminas.matriculas.dto.OfertaView;
import br.pucminas.matriculas.dto.TurmaView;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class MatriculaService {

    private final MongoTemplate mongo;
    private final PeriodoMatriculaService periodos;
    private final CurriculoService curriculos;
    private final TurmaService turmas;
    private final CobrancaService cobrancas;
    private final Clock relogio;

    public MatriculaService(MongoTemplate mongo, PeriodoMatriculaService periodos, CurriculoService curriculos,
                            TurmaService turmas, CobrancaService cobrancas, Clock relogio) {
        this.mongo = mongo;
        this.periodos = periodos;
        this.curriculos = curriculos;
        this.turmas = turmas;
        this.cobrancas = cobrancas;
        this.relogio = relogio;
    }

    public OfertaView oferta(String alunoId) {
        Aluno aluno = aluno(alunoId);
        Curso curso = mongo.findById(aluno.getCursoId(), Curso.class);
        String cursoNome = curso == null ? "—" : curso.getNome();
        PeriodoMatricula periodo = periodos.aberto().orElse(null);
        if (periodo == null)
            return new OfertaView(null, cursoNome, List.of(), List.of(), 0, 0,
                    TipoMatricula.OBRIGATORIA.getLimite(), TipoMatricula.OPTATIVA.getLimite());

        List<TurmaView> oferta = curriculos.doCurso(aluno.getCursoId(), periodo.getSemestre())
                .map(c -> turmas.visoes(turmas.porIds(c.getTurmaIds())))
                .orElse(List.of());
        List<Matricula> ativas = ativas(alunoId, periodo.getSemestre());
        return new OfertaView(periodo, cursoNome, oferta, visoes(ativas),
                contar(ativas, TipoMatricula.OBRIGATORIA), contar(ativas, TipoMatricula.OPTATIVA),
                TipoMatricula.OBRIGATORIA.getLimite(), TipoMatricula.OPTATIVA.getLimite());
    }

    public List<MatriculaView> minhas(String alunoId) {
        aluno(alunoId);
        List<Matricula> todas = mongo.find(query(where("alunoId").is(alunoId)), Matricula.class);
        return visoes(todas).stream()
                .sorted(Comparator.comparing(MatriculaView::semestre).reversed()
                        .thenComparing(MatriculaView::criadaEm, Comparator.reverseOrder()))
                .toList();
    }

    public MatriculaView matricular(String alunoId, MatriculaRequest req) {
        Aluno aluno = aluno(alunoId);
        PeriodoMatricula periodo = periodos.aberto()
                .orElseThrow(() -> AuthService.conflito("O período de matrícula está fechado."));
        String semestre = periodo.getSemestre();
        Turma turma = turmas.buscar(req.turmaId());
        Curriculo curriculo = curriculos.doCurso(aluno.getCursoId(), semestre).orElse(null);
        if (!turma.getSemestre().equals(semestre) || curriculo == null || !curriculo.getTurmaIds().contains(turma.getId()))
            throw AuthService.erro("Essa disciplina não é oferecida para o seu curso neste semestre.");
        Disciplina disciplina = mongo.findById(turma.getDisciplinaId(), Disciplina.class);
        String nome = disciplina == null ? "essa disciplina" : disciplina.getNome();

        List<Matricula> ativas = ativas(alunoId, semestre);
        if (ativas.stream().anyMatch(m -> m.getDisciplinaId().equals(turma.getDisciplinaId())))
            throw AuthService.conflito("Você já está matriculado em " + nome + ".");
        verificarLimite(ativas, req.tipo());

        if (turmas.reservarVaga(turma.getId()) == null)
            throw AuthService.conflito("As inscrições de " + nome + " estão encerradas: a turma está lotada.");

        Matricula m = new Matricula();
        m.setAlunoId(alunoId);
        m.setTurmaId(turma.getId());
        m.setDisciplinaId(turma.getDisciplinaId());
        m.setSemestre(semestre);
        m.setTipo(req.tipo());
        m.setCriadaEm(relogio.instant());
        try {
            m = mongo.insert(m);
            List<Matricula> depois = ativas(alunoId, semestre);
            long mesmaDisciplina = depois.stream().filter(x -> x.getDisciplinaId().equals(turma.getDisciplinaId())).count();
            if (mesmaDisciplina > 1 || contar(depois, req.tipo()) > req.tipo().getLimite()) {
                mongo.remove(m);
                throw AuthService.conflito("Outra matrícula sua foi registrada ao mesmo tempo. Confira suas matrículas e tente de novo.");
            }
        } catch (RuntimeException e) {
            turmas.liberarVaga(turma.getId());
            if (m.getId() != null) cobrancas.notificar(alunoId, semestre);
            throw e;
        }
        cobrancas.notificar(alunoId, semestre);
        return visoes(List.of(m)).getFirst();
    }

    public MatriculaView cancelar(String alunoId, String matriculaId) {
        Matricula atual = mongo.findOne(query(where("id").is(matriculaId).and("alunoId").is(alunoId)), Matricula.class);
        if (atual == null) throw AuthService.naoEncontrado("Matrícula não encontrada.");
        if (!atual.estaAtiva()) throw AuthService.conflito("Essa matrícula já foi cancelada.");
        boolean noPeriodo = periodos.aberto().map(p -> p.getSemestre().equals(atual.getSemestre())).orElse(false);
        if (!noPeriodo)
            throw AuthService.conflito("Cancelamentos só são aceitos durante o período de matrícula do semestre.");

        Instant agora = relogio.instant();
        Matricula cancelada = mongo.findAndModify(
                query(where("id").is(matriculaId).and("status").is(StatusMatricula.ATIVA)),
                Update.update("status", StatusMatricula.CANCELADA).set("canceladaEm", agora),
                FindAndModifyOptions.options().returnNew(true),
                Matricula.class);
        if (cancelada == null) throw AuthService.conflito("Essa matrícula já foi cancelada.");
        turmas.liberarVaga(cancelada.getTurmaId());
        cobrancas.notificar(alunoId, cancelada.getSemestre());
        return visoes(List.of(cancelada)).getFirst();
    }

    public Set<String> cancelarPorTurma(String turmaId) {
        Instant agora = relogio.instant();
        List<Matricula> ativas = mongo.find(query(where("turmaId").is(turmaId).and("status").is(StatusMatricula.ATIVA)), Matricula.class);
        ativas.forEach(m -> {
            m.cancelarPorTurma(agora);
            mongo.save(m);
        });
        return ativas.stream().map(Matricula::getAlunoId).collect(Collectors.toSet());
    }

    private Aluno aluno(String id) {
        Aluno a = mongo.findOne(query(where("id").is(id).and("perfil").is(Perfil.ALUNO)), Aluno.class);
        if (a == null) throw AuthService.naoEncontrado("Aluno não encontrado.");
        return a;
    }

    private List<Matricula> ativas(String alunoId, String semestre) {
        return mongo.find(query(where("alunoId").is(alunoId).and("semestre").is(semestre)
                .and("status").is(StatusMatricula.ATIVA)), Matricula.class);
    }

    private static int contar(List<Matricula> matriculas, TipoMatricula tipo) {
        return (int) matriculas.stream().filter(m -> m.getTipo() == tipo).count();
    }

    private static void verificarLimite(List<Matricula> ativas, TipoMatricula tipo) {
        if (contar(ativas, tipo) >= tipo.getLimite())
            throw AuthService.conflito(tipo == TipoMatricula.OBRIGATORIA
                    ? "Você já tem 4 disciplinas obrigatórias (1ª opção). Cancele uma ou escolha como optativa."
                    : "Você já tem 2 disciplinas optativas. Cancele uma para escolher outra.");
    }

    private List<MatriculaView> visoes(List<Matricula> matriculas) {
        Map<String, TurmaView> porTurma = turmas.visoes(turmas.porIds(matriculas.stream().map(Matricula::getTurmaId).toList()))
                .stream().collect(Collectors.toMap(TurmaView::id, Function.identity()));
        return matriculas.stream()
                .map(m -> new MatriculaView(m.getId(), m.getSemestre(), m.getTipo(), m.getStatus(), m.getCriadaEm(),
                        m.getCanceladaEm(), porTurma.get(m.getTurmaId())))
                .toList();
    }
}
