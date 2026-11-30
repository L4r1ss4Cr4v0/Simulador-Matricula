package br.pucminas.matriculas.regressao;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.ItemCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.Turma;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

final class Invariantes {

    private Invariantes() {
    }

    static void verificar(MongoTemplate mongo) {
        List<Matricula> matriculas = mongo.findAll(Matricula.class);
        List<Matricula> ativas = matriculas.stream().filter(m -> m.getStatus() == StatusMatricula.ATIVA).toList();
        Map<String, Disciplina> disciplinas = mongo.findAll(Disciplina.class).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));

        for (Turma t : mongo.findAll(Turma.class)) {
            long ativasNaTurma = ativas.stream().filter(m -> m.getTurmaId().equals(t.getId())).count();
            assertThat(t.getInscritos()).as("inscritos da turma %s", t.getId()).isBetween(0, Turma.MAXIMO_ALUNOS);
            if (t.getStatus() == StatusTurma.CANCELADA) {
                assertThat(ativasNaTurma).as("turma cancelada sem matrícula ativa").isZero();
            } else {
                assertThat(t.getInscritos()).as("inscritos = matrículas ativas na turma %s", t.getId()).isEqualTo(ativasNaTurma);
            }
            if (t.getStatus() == StatusTurma.LOTADA) assertThat(t.getInscritos()).isEqualTo(Turma.MAXIMO_ALUNOS);
            if (t.getStatus() == StatusTurma.ABERTA) assertThat(t.getInscritos()).isLessThan(Turma.MAXIMO_ALUNOS);
            if (t.getStatus() == StatusTurma.ATIVA) assertThat(t.getInscritos()).isGreaterThanOrEqualTo(Turma.MINIMO_ALUNOS);
        }

        Map<String, List<Matricula>> porAlunoSemestre = ativas.stream()
                .collect(Collectors.groupingBy(m -> m.getAlunoId() + "|" + m.getSemestre()));
        porAlunoSemestre.forEach((chave, lista) -> {
            assertThat(lista.stream().filter(m -> m.getTipo() == TipoMatricula.OBRIGATORIA).count())
                    .as("obrigatórias de %s", chave).isLessThanOrEqualTo(4);
            assertThat(lista.stream().filter(m -> m.getTipo() == TipoMatricula.OPTATIVA).count())
                    .as("optativas de %s", chave).isLessThanOrEqualTo(2);
            assertThat(lista.stream().map(Matricula::getDisciplinaId).distinct().count())
                    .as("disciplina repetida em %s", chave).isEqualTo(lista.size());
        });

        for (Cobranca c : mongo.findAll(Cobranca.class)) {
            List<String> esperadas = porAlunoSemestre.getOrDefault(c.getAlunoId() + "|" + c.getSemestre(), List.of()).stream()
                    .map(m -> disciplinas.get(m.getDisciplinaId()).getCodigo()).sorted().toList();
            assertThat(c.getItens()).extracting(ItemCobranca::getDisciplinaCodigo)
                    .as("itens da cobrança de %s em %s", c.getAlunoId(), c.getSemestre())
                    .containsExactlyElementsOf(esperadas);
            BigDecimal soma = c.getItens().stream().map(ItemCobranca::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
            assertThat(c.getValorTotal()).isEqualByComparingTo(soma);
        }
    }
}
