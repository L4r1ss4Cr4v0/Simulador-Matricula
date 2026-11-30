package br.pucminas.matriculas.unitario;

import br.pucminas.matriculas.model.PeriodoMatricula;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unitario")
@DisplayName("Período de matrícula (RN01, RN05)")
class PeriodoMatriculaTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2027, 2, 1, 8, 0);
    private static final LocalDateTime FIM = LocalDateTime.of(2027, 2, 15, 18, 0);

    private static PeriodoMatricula periodo() {
        PeriodoMatricula p = new PeriodoMatricula();
        p.setSemestre("2027/1");
        p.setInicio(INICIO);
        p.setFim(FIM);
        return p;
    }

    @Test
    @DisplayName("está aberto entre o início e o fim, inclusive nas bordas")
    void abertoNoIntervalo() {
        PeriodoMatricula p = periodo();
        assertThat(p.estaAberto(INICIO)).isTrue();
        assertThat(p.estaAberto(INICIO.plusDays(3))).isTrue();
        assertThat(p.estaAberto(FIM)).isTrue();
    }

    @Test
    @DisplayName("está fechado antes do início e depois do fim")
    void fechadoForaDoIntervalo() {
        PeriodoMatricula p = periodo();
        assertThat(p.estaAberto(INICIO.minusMinutes(1))).isFalse();
        assertThat(p.estaAberto(FIM.plusMinutes(1))).isFalse();
    }

    @Test
    @DisplayName("venceu só depois do fim e enquanto não foi encerrado")
    void venceu() {
        PeriodoMatricula p = periodo();
        assertThat(p.venceu(FIM)).isFalse();
        assertThat(p.venceu(FIM.plusMinutes(1))).isTrue();
        p.encerrar(FIM.plusMinutes(1));
        assertThat(p.venceu(FIM.plusDays(1))).isFalse();
    }

    @Test
    @DisplayName("encerrado antes do fim fica fechado e guarda a data do encerramento")
    void encerrarAntecipado() {
        PeriodoMatricula p = periodo();
        LocalDateTime quando = INICIO.plusDays(2);
        p.encerrar(quando);
        assertThat(p.isEncerrado()).isTrue();
        assertThat(p.getEncerradoEm()).isEqualTo(quando);
        assertThat(p.estaAberto(INICIO.plusDays(3))).isFalse();
    }
}
