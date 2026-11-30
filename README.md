---

# 🎓 Simulador de Matrículas 👨‍💻

> [!NOTE]
> Sistema web de matrículas de uma universidade: a **secretaria** monta o currículo do semestre e abre o período de matrícula, os **alunos** se inscrevem nas disciplinas e os **professores** consultam quem está matriculado em cada turma.

---

## 📝 Sobre o Projeto

**Por que existe.** O Laboratório 03 da disciplina *Desenvolvimento e Integração de Aplicações Web* (Engenharia de Software, PUC Minas) pede o projeto e o protótipo de um Sistema de Matrículas para uma universidade.

**Que problema resolve.** A matrícula deixa de depender de papel e de filas na secretaria. A secretaria gera o currículo de cada semestre, o aluno escolhe as disciplinas pela internet dentro do período de matrícula e, ao fim do período, o sistema decide sozinho quais disciplinas vão acontecer. O sistema de cobranças é avisado sempre que a inscrição de um aluno muda.

---

## 📐 Modelo de Análise

### Requisitos funcionais

| Código | Requisito |
| :--- | :--- |
| RF01 | Todos os usuários (alunos, professores e secretaria) entram com usuário e senha. |
| RF02 | A secretaria mantém os cursos (nome, número de créditos e disciplinas que o compõem). |
| RF03 | A secretaria mantém as disciplinas. |
| RF04 | A secretaria mantém os alunos e os professores. |
| RF05 | A secretaria gera o currículo de cada semestre: as disciplinas oferecidas para cada curso e o professor de cada uma. |
| RF06 | A secretaria define os períodos de matrícula. |
| RF07 | Durante o período, o aluno se matricula em até 4 disciplinas como 1ª opção (obrigatórias) e em até 2 alternativas (optativas). |
| RF08 | Durante o período, o aluno cancela matrículas feitas anteriormente. |
| RF09 | Cada disciplina aceita no máximo 60 alunos; ao atingir 60, as inscrições dela são encerradas. |
| RF10 | No fim do período, a disciplina com pelo menos 3 alunos fica ativa; as demais são canceladas. |
| RF11 | Depois que o aluno se inscreve, o sistema de cobranças é notificado das disciplinas do semestre. |
| RF12 | O professor consulta os alunos matriculados em cada disciplina que leciona. |

### Regras de negócio

| Código | Regra |
| :--- | :--- |
| RN01 | Matrícula e cancelamento só são aceitos com um período de matrícula aberto (entre o início e o fim, e ainda não encerrado). |
| RN02 | Por semestre, cada aluno tem no máximo 4 matrículas obrigatórias e 2 optativas ativas. |
| RN03 | O aluno só se matricula em disciplinas do currículo do **seu curso** no semestre do período aberto, e não pode se inscrever duas vezes na mesma disciplina. |
| RN04 | Uma turma aceita até 60 alunos. Ao chegar a 60 ela fica **lotada**; se alguém cancelar durante o período, a vaga reabre. |
| RN05 | No encerramento do período (automático na data de fim ou antecipado pela secretaria), turmas com 3 ou mais alunos ficam **ativas** e as outras são **canceladas**; as matrículas das canceladas deixam de valer. |
| RN06 | A cada inscrição, cancelamento ou cancelamento de turma, o sistema de cobranças recebe a lista atualizada das disciplinas do aluno no semestre e o valor total. |
| RN07 | O professor só vê as turmas que leciona. |
| RN08 | Senhas são guardadas com hash BCrypt; cada perfil só acessa as próprias funções. |
| RN09 | Há um período de matrícula por semestre e um currículo por curso e semestre. |
| RN10 | Não se exclui disciplina que está em algum currículo, curso com alunos, nem professor com turmas. |

> [!NOTE]
> **Interpretação adotada.** O enunciado chama as 4 disciplinas de 1ª opção de "obrigatórias" e as 2 alternativas de "optativas". No sistema, o aluno escolhe o tipo ao se matricular. As duas são inscrições reais: ocupam vaga na turma e entram na cobrança.

### Diagrama de Casos de Uso

![Diagrama de casos de uso](docs/uml/v1/casos-de-uso.svg)

Fonte PlantUML: [`docs/uml/v1/casos-de-uso.puml`](docs/uml/v1/casos-de-uso.puml)

### Histórias de Usuário

#### US01 · Entrar no sistema
**Como** usuário (aluno, professor ou secretaria), **quero** entrar com meu usuário e senha **para** acessar só as funções do meu perfil.
- [ ] Usuário ou senha errados mostram "Usuário ou senha inválidos." sem dizer qual dos dois errou.
- [ ] Depois de 5 tentativas erradas seguidas, o login fica bloqueado por 5 minutos.
- [ ] Após o login, cada perfil vai para a sua área (secretaria, aluno ou professor).

#### US02 · Manter cursos
**Como** secretaria, **quero** cadastrar, editar e excluir cursos com nome, número de créditos e disciplinas **para** organizar a oferta da universidade.
- [ ] Nome e créditos (maior que zero) são obrigatórios.
- [ ] Posso escolher as disciplinas que compõem o curso.
- [ ] Um curso com alunos não pode ser excluído.

#### US03 · Manter disciplinas
**Como** secretaria, **quero** manter as disciplinas com código, nome, créditos e valor **para** montar cursos e currículos.
- [ ] O código é único.
- [ ] Uma disciplina que está em algum currículo não pode ser excluída.

#### US04 · Manter alunos
**Como** secretaria, **quero** cadastrar alunos com nome, matrícula (RA), e-mail, curso, usuário e senha **para** que eles possam se matricular.
- [ ] Usuário e RA são únicos.
- [ ] A senha tem pelo menos 8 caracteres, com letras e números, e é guardada com hash.

#### US05 · Manter professores
**Como** secretaria, **quero** cadastrar professores com nome, titulação, e-mail, usuário e senha **para** atribuí-los às turmas.
- [ ] Um professor com turmas não pode ser excluído.

#### US06 · Gerar o currículo do semestre
**Como** secretaria, **quero** escolher o curso e o semestre, selecionar as disciplinas oferecidas e o professor de cada uma **para** gerar as turmas em que os alunos vão se matricular.
- [ ] Só as disciplinas do curso podem entrar no currículo, cada uma uma vez.
- [ ] Existe um único currículo por curso e semestre.
- [ ] Posso incluir ou retirar turmas enquanto o período daquele semestre não for encerrado; turma com alunos não pode ser retirada.

#### US07 · Abrir período de matrícula
**Como** secretaria, **quero** definir o semestre e as datas de início e fim do período de matrícula **para** controlar quando os alunos podem se matricular.
- [ ] O fim precisa ser depois do início.
- [ ] Há um único período por semestre e os períodos não se sobrepõem.

#### US08 · Encerrar período e decidir as disciplinas
**Como** secretaria, **quero** que, no fim do período, as disciplinas com pelo menos 3 alunos fiquem ativas e as outras sejam canceladas **para** saber o que vai acontecer no semestre.
- [ ] O encerramento acontece sozinho quando passa a data de fim, e posso antecipá-lo.
- [ ] Matrículas de turmas canceladas mudam para "turma cancelada" e o sistema de cobranças é avisado.
- [ ] Depois do encerramento ninguém mais se matricula nem cancela naquele semestre.

#### US09 · Acompanhar as turmas
**Como** secretaria, **quero** ver as turmas do semestre agrupadas por situação (aberta, lotada, ativa, cancelada) com o número de inscritos **para** acompanhar a matrícula.

#### US10 · Consultar cobranças enviadas
**Como** secretaria, **quero** ver as notificações enviadas ao sistema de cobranças **para** conferir o que será cobrado de cada aluno.

#### US11 · Ver as disciplinas ofertadas
**Como** aluno, **quero** ver as disciplinas do currículo do meu curso no período aberto, com professor, créditos, valor e vagas **para** escolher em quais me matricular.
- [ ] Vejo quantas obrigatórias (de 4) e optativas (de 2) já usei.
- [ ] Turmas lotadas aparecem sem a opção de matrícula.

#### US12 · Matricular-me
**Como** aluno, **quero** me matricular em uma disciplina como obrigatória ou optativa **para** cursá-la no próximo semestre.
- [ ] O sistema recusa a matrícula fora do período, acima do limite do tipo, em turma lotada ou repetida.
- [ ] A 60ª matrícula encerra as inscrições da turma.
- [ ] O sistema de cobranças é notificado.

#### US13 · Cancelar matrícula
**Como** aluno, **quero** cancelar uma matrícula durante o período **para** trocar de disciplina.
- [ ] A vaga volta para a turma e o sistema de cobranças é notificado.

#### US14 · Consultar minhas matrículas e cobrança
**Como** aluno, **quero** ver minhas matrículas do semestre e o valor enviado para cobrança **para** acompanhar minha situação.

#### US15 · Ver os alunos das minhas disciplinas
**Como** professor, **quero** ver a lista de alunos matriculados em cada disciplina que leciono **para** me preparar para as aulas.
- [ ] Vejo apenas as minhas turmas, com nome, RA e e-mail dos alunos.

---

## 🏗 Projeto Estrutural

### Diagrama de Pacotes (arquitetura)

O back-end segue o MVC do Spring Boot (`controller` → `service` → `model`), com os pacotes `dto` (corpos de requisição e respostas montadas) e `security` (Spring Security com JWT). Os services acessam o MongoDB pelo `MongoTemplate`.

![Diagrama de pacotes](docs/uml/v1/pacotes.svg)

### Diagrama de Classes: domínio

![Diagrama de classes do domínio](docs/uml/v1/classes-dominio.svg)

### Diagrama de Classes: controllers, services e segurança

![Diagrama de classes das camadas](docs/uml/v1/classes-camadas.svg)

### Diagrama de Sequência: matricular-se

![Diagrama de sequência da matrícula](docs/uml/v1/sequencia-matricula.svg)

Fontes PlantUML em [`docs/uml/v1`](docs/uml/v1).

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 📤 Gmail |
|---------|----------|-----------------|-----------|
| Larissa Cravo | <div align="center"><img src="https://github.com/L4r1ss4Cr4v0.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/L4r1ss4Cr4v0"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:larissacravoccamara@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |
