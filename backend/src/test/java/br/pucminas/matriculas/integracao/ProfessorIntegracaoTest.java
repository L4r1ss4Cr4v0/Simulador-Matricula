package br.pucminas.matriculas.integracao;

import br.pucminas.matriculas.IntegracaoBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("integracao")
@DisplayName("Integração · alunos por disciplina do professor (RF12, RN07, US15)")
class ProfessorIntegracaoTest extends IntegracaoBase {

    @Test
    @DisplayName("o professor vê só as próprias turmas e só os alunos com matrícula ativa")
    void turmasDoProfessor() throws Exception {
        String d1 = criarDisciplina("ES101", "100.00");
        String d2 = criarDisciplina("ES102", "100.00");
        String curso = criarCurso("Engenharia de Software", d1, d2);
        String carlos = criarProfessor("carlos");
        String juliana = criarProfessor("juliana");
        String c = ler(POST(secretaria, "/api/curriculos", json("semestre", "2027/1", "cursoId", curso, "turmas",
                List.of(new RawJson(json("disciplinaId", d1, "professorId", carlos)),
                        new RawJson(json("disciplinaId", d2, "professorId", juliana))))).andExpect(status().isCreated()), "$.id");
        List<String> es101 = ler(GET(secretaria, "/api/curriculos/" + c), "$.turmas[?(@.disciplina.codigo=='ES101')].id");
        List<String> es102 = ler(GET(secretaria, "/api/curriculos/" + c), "$.turmas[?(@.disciplina.codigo=='ES102')].id");
        Map<String, String> turma = Map.of(d1, es101.getFirst(), d2, es102.getFirst());
        abrirPeriodo("2027/1");

        criarAluno("ana", curso);
        criarAluno("bruno", curso);
        matricular(token("ana"), turma.get(d1), "OBRIGATORIA").andExpect(status().isCreated());
        String mb = ler(matricular(token("bruno"), turma.get(d1), "OPTATIVA").andExpect(status().isCreated()), "$.id");
        matricular(token("ana"), turma.get(d2), "OBRIGATORIA").andExpect(status().isCreated());
        POST(token("bruno"), "/api/matriculas/" + mb + "/cancelar", null).andExpect(status().isOk());

        GET(token("carlos"), "/api/professores/eu/turmas").andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].turma.disciplina.codigo").value("ES101"))
                .andExpect(jsonPath("$[0].alunos", hasSize(1)))
                .andExpect(jsonPath("$[0].alunos[0].nome").value("Aluno ana"))
                .andExpect(jsonPath("$[0].alunos[0].matricula").value("RA-ana"))
                .andExpect(jsonPath("$[0].alunos[0].email").value("ana@teste.br"))
                .andExpect(jsonPath("$[0].alunos[0].tipo").value("OBRIGATORIA"));
        GET(token("juliana"), "/api/professores/eu/turmas")
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].turma.disciplina.codigo").value("ES102"));
    }
}
