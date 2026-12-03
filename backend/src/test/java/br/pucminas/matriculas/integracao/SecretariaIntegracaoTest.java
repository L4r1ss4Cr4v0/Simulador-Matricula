package br.pucminas.matriculas.integracao;

import br.pucminas.matriculas.IntegracaoBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integracao")
@DisplayName("Integração · funções da secretaria (RF02 a RF06, RN09, RN10)")
class SecretariaIntegracaoTest extends IntegracaoBase {

    private String d1;
    private String d2;
    private String fora;
    private String curso;
    private String professor;

    @BeforeEach
    void cenario() throws Exception {
        d1 = criarDisciplina("ES101", "890.00");
        d2 = criarDisciplina("ES102", "790.50");
        fora = criarDisciplina("MA999", "100.00");
        curso = criarCurso("Engenharia de Software", d1, d2);
        professor = criarProfessor("carlos");
    }

    @Nested
    @DisplayName("Cursos e disciplinas (RF02, RF03, US02, US03)")
    class CursosEDisciplinas {

        @Test
        @DisplayName("o código da disciplina é único, sem diferenciar maiúsculas")
        void codigoUnico() throws Exception {
            POST(secretaria, "/api/disciplinas", json("codigo", "es101", "nome", "Outra", "creditos", 2,
                    "valor", new RawJson("10")))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Já existe uma disciplina com o código ES101."));
        }

        @Test
        @DisplayName("créditos e valor são validados")
        void validacoes() throws Exception {
            POST(secretaria, "/api/disciplinas", json("codigo", "X1", "nome", "X", "creditos", 0, "valor", new RawJson("10")))
                    .andExpect(status().isBadRequest());
            POST(secretaria, "/api/disciplinas", json("codigo", "X1", "nome", "X", "creditos", 2, "valor", new RawJson("-1")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("O valor não pode ser negativo."));
            POST(secretaria, "/api/cursos", json("nome", "Curso", "creditos", 0, "disciplinaIds", List.of()))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("o curso guarda nome, créditos e disciplinas, e recusa disciplina inexistente")
        void curso() throws Exception {
            GET(secretaria, "/api/cursos/" + curso).andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Engenharia de Software"))
                    .andExpect(jsonPath("$.creditos").value(200))
                    .andExpect(jsonPath("$.disciplinaIds", hasSize(2)));
            POST(secretaria, "/api/cursos", json("nome", "X", "creditos", 10, "disciplinaIds", List.of("nao-existe")))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("excluir uma disciplina a retira dos cursos")
        void excluirDisciplina() throws Exception {
            DELETE(secretaria, "/api/disciplinas/" + d2).andExpect(status().isNoContent());
            GET(secretaria, "/api/cursos/" + curso).andExpect(jsonPath("$.disciplinaIds", hasSize(1)));
        }
    }

    @Nested
    @DisplayName("Alunos e professores (RF04, US04, US05)")
    class Pessoas {

        @Test
        @DisplayName("RA e usuário são únicos")
        void unicos() throws Exception {
            criarAluno("ana", curso);
            POST(secretaria, "/api/alunos", json("nome", "Outra", "login", "ana2", "senha", SENHA, "matricula", "RA-ana",
                    "cursoId", curso)).andExpect(status().isConflict());
            POST(secretaria, "/api/professores", json("nome", "Outro", "login", "ANA", "senha", SENHA))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("Esse usuário já está em uso."));
        }

        @Test
        @DisplayName("senha fraca e curso inexistente são recusados")
        void validacoes() throws Exception {
            POST(secretaria, "/api/alunos", json("nome", "Ana", "login", "ana", "senha", "abc", "matricula", "1",
                    "cursoId", curso)).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", containsString("8 caracteres")));
            POST(secretaria, "/api/alunos", json("nome", "Ana", "login", "ana", "senha", SENHA, "matricula", "1",
                    "cursoId", "nao-existe")).andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("a edição sem senha mantém a senha antiga")
        void edicaoSemSenha() throws Exception {
            String id = criarAluno("ana", curso);
            PUT(secretaria, "/api/alunos/" + id, json("nome", "Ana Souza", "login", "ana", "senha", "",
                    "matricula", "RA-ana", "cursoId", curso)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome").value("Ana Souza"));
            token("ana");
        }
    }

    @Nested
    @DisplayName("Currículo do semestre (RF05, RN09, US06)")
    class Curriculos {

        @Test
        @DisplayName("gera uma turma por disciplina, aberta e com 60 vagas")
        void gerar() throws Exception {
            Map<String, String> turmas = gerarCurriculo("2027/1", curso, professor, d1, d2);
            GET(secretaria, "/api/turmas?semestre=2027/1").andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].status").value("ABERTA"))
                    .andExpect(jsonPath("$[0].vagas").value(60))
                    .andExpect(jsonPath("$[0].professorNome").value("Prof carlos"))
                    .andExpect(jsonPath("$[0].cursoNome").value("Engenharia de Software"));
            org.assertj.core.api.Assertions.assertThat(turmas).hasSize(2);
        }

        @Test
        @DisplayName("só aceita disciplinas do curso, sem repetir, e com professor válido")
        void regras() throws Exception {
            String turma = "{\"disciplinaId\":\"%s\",\"professorId\":\"%s\"}";
            POST(secretaria, "/api/curriculos", json("semestre", "2027/1", "cursoId", curso,
                    "turmas", List.of(new RawJson(turma.formatted(fora, professor)))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("A disciplina MA999 não faz parte do curso Engenharia de Software."));
            POST(secretaria, "/api/curriculos", json("semestre", "2027/1", "cursoId", curso,
                    "turmas", List.of(new RawJson(turma.formatted(d1, professor)), new RawJson(turma.formatted(d1, professor)))))
                    .andExpect(status().isBadRequest());
            POST(secretaria, "/api/curriculos", json("semestre", "2027/1", "cursoId", curso,
                    "turmas", List.of(new RawJson(turma.formatted(d1, "nao-existe")))))
                    .andExpect(status().isBadRequest());
            POST(secretaria, "/api/curriculos", json("semestre", "20271", "cursoId", curso,
                    "turmas", List.of(new RawJson(turma.formatted(d1, professor)))))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("um único currículo por curso e semestre")
        void unico() throws Exception {
            gerarCurriculo("2027/1", curso, professor, d1);
            POST(secretaria, "/api/curriculos", json("semestre", "2027/1", "cursoId", curso,
                    "turmas", List.of(new RawJson(json("disciplinaId", d2, "professorId", professor)))))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("inclui turma depois e só retira turma sem alunos")
        void incluirERetirar() throws Exception {
            gerarCurriculo("2027/1", curso, professor, d1);
            String curriculo = ler(GET(secretaria, "/api/curriculos?semestre=2027/1"), "$[0].id");
            POST(secretaria, "/api/curriculos/" + curriculo + "/turmas", json("disciplinaId", d2, "professorId", professor))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.turmas", hasSize(2)));
            POST(secretaria, "/api/curriculos/" + curriculo + "/turmas", json("disciplinaId", d2, "professorId", professor))
                    .andExpect(status().isConflict());

            abrirPeriodo("2027/1");
            List<String> ids = ler(GET(secretaria, "/api/curriculos/" + curriculo), "$.turmas[*].id");
            criarAluno("ana", curso);
            matricular(token("ana"), ids.get(0), "OBRIGATORIA").andExpect(status().isCreated());
            DELETE(secretaria, "/api/curriculos/" + curriculo + "/turmas/" + ids.get(0))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value("A turma tem alunos matriculados e não pode ser retirada."));
            DELETE(secretaria, "/api/curriculos/" + curriculo + "/turmas/" + ids.get(1))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.turmas", hasSize(1)));
        }
    }

    @Nested
    @DisplayName("Períodos de matrícula (RF06, RN09, US07)")
    class Periodos {

        @Test
        @DisplayName("sem período aberto, /periodos/atual responde 204")
        void semPeriodo() throws Exception {
            GET(secretaria, "/api/periodos/atual").andExpect(status().isNoContent());
            abrirPeriodo("2027/1");
            GET(secretaria, "/api/periodos/atual").andExpect(status().isOk()).andExpect(jsonPath("$.semestre").value("2027/1"));
        }

        @Test
        @DisplayName("o fim precisa ser depois do início e no futuro")
        void datas() throws Exception {
            POST(secretaria, "/api/periodos", json("semestre", "2027/1", "inicio", data(HOJE.plusDays(5)), "fim", data(HOJE.plusDays(1))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("O fim do período precisa ser depois do início."));
            POST(secretaria, "/api/periodos", json("semestre", "2027/1", "inicio", data(HOJE.minusDays(5)), "fim", data(HOJE.minusDays(1))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("O fim do período precisa estar no futuro."));
        }

        @Test
        @DisplayName("um período por semestre e sem sobreposição de datas")
        void unicoESemSobreposicao() throws Exception {
            abrirPeriodo("2027/1");
            POST(secretaria, "/api/periodos", json("semestre", "2027/1", "inicio", data(HOJE.plusMonths(5)), "fim", data(HOJE.plusMonths(6))))
                    .andExpect(status().isConflict());
            POST(secretaria, "/api/periodos", json("semestre", "2027/2", "inicio", data(HOJE.plusDays(2)), "fim", data(HOJE.plusDays(20))))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message", containsString("não podem se sobrepor")));
        }
    }

    @Nested
    @DisplayName("Exclusões protegidas (RN10)")
    class Exclusoes {

        @Test
        @DisplayName("não exclui disciplina em currículo, curso com alunos nem professor com turmas")
        void protegidas() throws Exception {
            Map<String, String> turmas = gerarCurriculo("2027/1", curso, professor, d1);
            abrirPeriodo("2027/1");
            String ana = criarAluno("ana", curso);
            matricular(token("ana"), turmas.get(d1), "OBRIGATORIA").andExpect(status().isCreated());

            DELETE(secretaria, "/api/disciplinas/" + d1).andExpect(status().isConflict());
            DELETE(secretaria, "/api/cursos/" + curso).andExpect(status().isConflict());
            DELETE(secretaria, "/api/professores/" + professor).andExpect(status().isConflict());
        }

        @Test
        @DisplayName("excluir um aluno apaga em cascata matrículas, cobranças e códigos de recuperação, e libera as vagas")
        void alunoEmCascata() throws Exception {
            Map<String, String> turmas = gerarCurriculo("2027/1", curso, professor, d1);
            abrirPeriodo("2027/1");
            String ana = criarAluno("ana", curso);
            String bia = criarAluno("bia", curso);
            matricular(token("ana"), turmas.get(d1), "OBRIGATORIA").andExpect(status().isCreated());
            matricular(token("bia"), turmas.get(d1), "OBRIGATORIA").andExpect(status().isCreated());
            POST(null, "/api/auth/senha/esqueci", json("identificacao", "ana")).andExpect(status().isAccepted());
            assertThat(inscritos(turmas.get(d1))).isEqualTo(2);

            DELETE(secretaria, "/api/alunos/" + ana).andExpect(status().isNoContent());

            assertThat(mongo.exists(query(where("id").is(ana)), br.pucminas.matriculas.model.Usuario.class)).isFalse();
            assertThat(mongo.exists(query(where("alunoId").is(ana)), br.pucminas.matriculas.model.Matricula.class)).isFalse();
            assertThat(mongo.exists(query(where("alunoId").is(ana)), br.pucminas.matriculas.model.Cobranca.class)).isFalse();
            assertThat(mongo.exists(query(where("usuarioId").is(ana)), br.pucminas.matriculas.model.RecuperacaoSenha.class)).isFalse();
            assertThat(inscritos(turmas.get(d1))).isEqualTo(1);
            assertThat(mongo.exists(query(where("alunoId").is(bia)), br.pucminas.matriculas.model.Cobranca.class)).isTrue();
            POST(null, "/api/auth/login", json("login", "ana", "senha", SENHA)).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("não troca o curso de um aluno com matrículas ativas")
        void trocaDeCurso() throws Exception {
            Map<String, String> turmas = gerarCurriculo("2027/1", curso, professor, d1);
            abrirPeriodo("2027/1");
            String outro = criarCurso("Outro", fora);
            String ana = criarAluno("ana", curso);
            matricular(token("ana"), turmas.get(d1), "OBRIGATORIA").andExpect(status().isCreated());
            PUT(secretaria, "/api/alunos/" + ana, json("nome", "Ana", "login", "ana", "matricula", "RA-ana", "cursoId", outro))
                    .andExpect(status().isConflict());
        }
    }
}
