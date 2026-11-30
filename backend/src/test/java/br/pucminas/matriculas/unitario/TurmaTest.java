package br.pucminas.matriculas.unitario;

import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.Turma;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unitario")
@DisplayName("Turma (RN04, RN05)")
class TurmaTest {

    private static Turma turma(int inscritos, StatusTurma status) {
        Turma t = new Turma();
        t.setInscritos(inscritos);
        t.setStatus(status);
        return t;
    }

    @Test
    @DisplayName("os limites do enunciado são 60 alunos no máximo e 3 no mínimo")
    void limitesDoEnunciado() {
        assertThat(Turma.MAXIMO_ALUNOS).isEqualTo(60);
        assertThat(Turma.MINIMO_ALUNOS).isEqualTo(3);
    }

    @Test
    @DisplayName("uma turma nova começa aberta e sem inscritos")
    void turmaNova() {
        Turma t = new Turma();
        assertThat(t.getStatus()).isEqualTo(StatusTurma.ABERTA);
        assertThat(t.getInscritos()).isZero();
        assertThat(t.getVagas()).isEqualTo(60);
    }

    @ParameterizedTest(name = "{0} inscritos, {1} -> aceita inscrições: {2}")
    @CsvSource({
            "0, ABERTA, true",
            "59, ABERTA, true",
            "60, ABERTA, false",
            "60, LOTADA, false",
            "10, ATIVA, false",
            "1, CANCELADA, false"
    })
    @DisplayName("só aceita inscrições aberta e com menos de 60 alunos")
    void aceitaInscricoes(int inscritos, StatusTurma status, boolean esperado) {
        assertThat(turma(inscritos, status).aceitaInscricoes()).isEqualTo(esperado);
    }

    @ParameterizedTest(name = "{0} inscritos -> {1} vagas")
    @CsvSource({"0, 60", "45, 15", "60, 0", "61, 0"})
    @DisplayName("as vagas nunca ficam negativas")
    void vagas(int inscritos, int vagas) {
        assertThat(turma(inscritos, StatusTurma.ABERTA).getVagas()).isEqualTo(vagas);
    }

    @ParameterizedTest(name = "{0} inscritos, {1} -> {2}")
    @CsvSource({
            "0, ABERTA, CANCELADA",
            "2, ABERTA, CANCELADA",
            "3, ABERTA, ATIVA",
            "30, ABERTA, ATIVA",
            "60, LOTADA, ATIVA"
    })
    @DisplayName("no encerramento, 3 ou mais alunos ativa a turma; menos que isso cancela")
    void consolidar(int inscritos, StatusTurma antes, StatusTurma depois) {
        Turma t = turma(inscritos, antes);
        t.consolidar();
        assertThat(t.getStatus()).isEqualTo(depois);
    }

    @ParameterizedTest(name = "{0} continua {0}")
    @CsvSource({"ATIVA", "CANCELADA"})
    @DisplayName("consolidar de novo não muda uma turma já decidida")
    void consolidarIdempotente(StatusTurma status) {
        Turma t = turma(1, status);
        t.consolidar();
        assertThat(t.getStatus()).isEqualTo(status);
    }
}
