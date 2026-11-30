package br.pucminas.matriculas.unitario;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.ItemCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("unitario")
@DisplayName("Matrícula, cobrança, curso e currículo")
class MatriculaECobrancaTest {

    @Nested
    @DisplayName("Tipo de matrícula (RN02)")
    class Tipo {
        @Test
        @DisplayName("até 4 obrigatórias (1ª opção) e até 2 optativas por semestre")
        void limites() {
            assertThat(TipoMatricula.OBRIGATORIA.getLimite()).isEqualTo(4);
            assertThat(TipoMatricula.OPTATIVA.getLimite()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Matrícula (RF08, RN05)")
    class Situacao {
        @Test
        @DisplayName("nasce ativa")
        void nasceAtiva() {
            Matricula m = new Matricula();
            assertThat(m.getStatus()).isEqualTo(StatusMatricula.ATIVA);
            assertThat(m.estaAtiva()).isTrue();
        }

        @Test
        @DisplayName("cancelada pelo aluno deixa de valer e guarda quando")
        void cancelar() {
            Matricula m = new Matricula();
            Instant agora = Instant.parse("2027-02-03T12:00:00Z");
            m.cancelar(agora);
            assertThat(m.getStatus()).isEqualTo(StatusMatricula.CANCELADA);
            assertThat(m.estaAtiva()).isFalse();
            assertThat(m.getCanceladaEm()).isEqualTo(agora);
        }

        @Test
        @DisplayName("cancelada junto com a turma fica marcada como turma cancelada")
        void cancelarPorTurma() {
            Matricula m = new Matricula();
            m.cancelarPorTurma(Instant.EPOCH);
            assertThat(m.getStatus()).isEqualTo(StatusMatricula.TURMA_CANCELADA);
            assertThat(m.estaAtiva()).isFalse();
        }
    }

    @Nested
    @DisplayName("Cobrança (RF11, RN06)")
    class CobrancaDoSemestre {
        @Test
        @DisplayName("soma o valor das disciplinas e conta cada notificação")
        void atualizar() {
            Cobranca c = new Cobranca();
            c.atualizar(List.of(
                    new ItemCobranca("BD202", "Banco de Dados", 4, new BigDecimal("850.00")),
                    new ItemCobranca("TS303", "Testes de Software", 2, new BigDecimal("640.50"))),
                    Instant.parse("2027-02-03T12:00:00Z"));
            assertThat(c.getValorTotal()).isEqualByComparingTo("1490.50");
            assertThat(c.getItens()).hasSize(2);
            assertThat(c.getNotificacoes()).isEqualTo(1);

            c.atualizar(List.of(), Instant.parse("2027-02-04T12:00:00Z"));
            assertThat(c.getValorTotal()).isEqualByComparingTo("0");
            assertThat(c.getItens()).isEmpty();
            assertThat(c.getNotificacoes()).isEqualTo(2);
            assertThat(c.getNotificadaEm()).isEqualTo(Instant.parse("2027-02-04T12:00:00Z"));
        }
    }

    @Nested
    @DisplayName("Curso e currículo (RF02, RF05)")
    class CursoECurriculo {
        @Test
        @DisplayName("o curso sabe quais disciplinas o compõem")
        void contemDisciplina() {
            Curso c = new Curso();
            c.setDisciplinaIds(List.of("d1", "d2"));
            assertThat(c.contemDisciplina("d1")).isTrue();
            assertThat(c.contemDisciplina("d3")).isFalse();
        }

        @Test
        @DisplayName("o currículo não repete turma e permite retirá-la")
        void turmasDoCurriculo() {
            Curriculo c = new Curriculo();
            c.adicionarTurma("t1");
            c.adicionarTurma("t1");
            c.adicionarTurma("t2");
            assertThat(c.getTurmaIds()).containsExactly("t1", "t2");
            c.removerTurma("t1");
            assertThat(c.getTurmaIds()).containsExactly("t2");
        }
    }
}
