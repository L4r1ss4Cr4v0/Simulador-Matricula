package br.pucminas.matriculas.regressao;

import br.pucminas.matriculas.IntegracaoBase;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusTurma;
import br.pucminas.matriculas.model.Turma;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.service.AlunoService;
import br.pucminas.matriculas.service.CobrancaService;
import br.pucminas.matriculas.service.CurriculoService;
import br.pucminas.matriculas.service.CursoService;
import br.pucminas.matriculas.service.DadosIniciaisService;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import br.pucminas.matriculas.service.ProfessorService;
import org.bson.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("regressao")
@DisplayName("Regressão · dados de demonstração respeitam as regras de negócio")
class DadosIniciaisRegressaoTest extends IntegracaoBase {

    @Autowired private DisciplinaService disciplinas;
    @Autowired private CursoService cursos;
    @Autowired private AlunoService alunos;
    @Autowired private ProfessorService professores;
    @Autowired private CurriculoService curriculos;
    @Autowired private PeriodoMatriculaService periodos;
    @Autowired private MatriculaService matriculas;
    @Autowired private CobrancaService cobrancas;

    private DadosIniciaisService seed() {
        return new DadosIniciaisService(mongo, auth, disciplinas, cursos, alunos, professores, curriculos, periodos,
                matriculas, cobrancas, relogio, true, SENHA);
    }

    @Test
    @DisplayName("o seed cria um semestre encerrado e um aberto, coerentes, e não duplica nada se rodar de novo")
    void seedCoerenteEIdempotente() throws Exception {
        for (String c : mongo.getCollectionNames()) mongo.getCollection(c).deleteMany(new Document());
        seed().run();
        long usuarios = mongo.count(new org.springframework.data.mongodb.core.query.Query(), Usuario.class);
        seed().run();
        assertThat(mongo.count(new org.springframework.data.mongodb.core.query.Query(), Usuario.class)).isEqualTo(usuarios);

        PeriodoMatricula passado = mongo.findOne(query(where("semestre").is("2026/2")), PeriodoMatricula.class);
        assertThat(passado.isEncerrado()).isTrue();
        assertThat(mongo.find(query(where("semestre").is("2026/2")), Turma.class))
                .extracting(Turma::getStatus).containsOnly(StatusTurma.ATIVA, StatusTurma.CANCELADA);
        assertThat(periodos.aberto()).get().extracting(PeriodoMatricula::getSemestre).isEqualTo("2027/1");
        Invariantes.verificar(mongo);

        String ana = token("ana.souza");
        GET(ana, "/api/matriculas/oferta").andExpect(status().isOk())
                .andExpect(jsonPath("$.obrigatorias").value(3))
                .andExpect(jsonPath("$.optativas").value(1));
        GET(token("carlos.menezes"), "/api/professores/eu/turmas").andExpect(jsonPath("$.length()", greaterThan(0)));
    }
}
