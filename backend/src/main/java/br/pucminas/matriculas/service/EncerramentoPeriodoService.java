package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.Turma;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Service
public class EncerramentoPeriodoService {

    private static final Logger log = LoggerFactory.getLogger(EncerramentoPeriodoService.class);

    private final MongoTemplate mongo;
    private final PeriodoMatriculaService periodos;
    private final TurmaService turmas;
    private final MatriculaService matriculas;
    private final CobrancaService cobrancas;
    private final Clock relogio;

    public EncerramentoPeriodoService(MongoTemplate mongo, PeriodoMatriculaService periodos, TurmaService turmas,
                                      MatriculaService matriculas, CobrancaService cobrancas, Clock relogio) {
        this.mongo = mongo;
        this.periodos = periodos;
        this.turmas = turmas;
        this.matriculas = matriculas;
        this.cobrancas = cobrancas;
        this.relogio = relogio;
    }

    public PeriodoMatricula encerrar(String periodoId) {
        PeriodoMatricula p = periodos.buscar(periodoId);
        if (p.isEncerrado()) throw AuthService.conflito("Esse período de matrícula já foi encerrado.");
        return executar(p);
    }

    @Scheduled(initialDelay = 15_000, fixedDelay = 60_000)
    public void encerrarVencidos() {
        LocalDateTime agora = LocalDateTime.now(relogio);
        mongo.find(query(where("encerrado").is(false).and("fim").lt(agora)), PeriodoMatricula.class)
                .forEach(this::executar);
    }

    private synchronized PeriodoMatricula executar(PeriodoMatricula periodo) {
        PeriodoMatricula atual = periodos.buscar(periodo.getId());
        if (atual.isEncerrado()) return atual;
        atual.encerrar(LocalDateTime.now(relogio));
        periodos.salvar(atual);

        List<Turma> consolidadas = turmas.consolidar(atual.getSemestre());
        Set<String> afetados = new HashSet<>();
        consolidadas.stream()
                .filter(t -> t.getStatus() == StatusTurma.CANCELADA)
                .forEach(t -> afetados.addAll(matriculas.cancelarPorTurma(t.getId())));
        afetados.forEach(alunoId -> cobrancas.notificar(alunoId, atual.getSemestre()));

        long ativas = consolidadas.stream().filter(t -> t.getStatus() == StatusTurma.ATIVA).count();
        log.info("Período {} encerrado: {} turma(s) ativa(s), {} cancelada(s), {} aluno(s) com cobrança atualizada.",
                atual.getSemestre(), ativas, consolidadas.size() - ativas, afetados.size());
        return atual;
    }
}
