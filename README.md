---

# 🎓 Simulador de Matrículas · Universidade Thales de Mileto (UTM) 👨‍💻

> [!NOTE]
> Sistema web de matrículas de uma universidade: a **secretaria** monta o currículo do semestre e abre o período de matrícula, os **alunos** se inscrevem nas disciplinas e os **professores** consultam quem está matriculado em cada turma.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>Simulador de Matrículas</b> da <b>Universidade Thales de Mileto (UTM)</b> é o protótipo do <b>Laboratório 03 (Sistema de Matrículas)</b> da disciplina <i>Desenvolvimento e Integração de Aplicações Web</i> do curso de Engenharia de Software da PUC Minas. A secretaria mantém cursos, disciplinas, alunos e professores, gera o currículo de cada semestre e define o período de matrícula. Durante o período, o aluno escolhe até <b>4 disciplinas obrigatórias</b> (1ª opção) e <b>2 optativas</b>, em turmas de no máximo <b>60 alunos</b>. No fim do período, as disciplinas com pelo menos <b>3 alunos</b> ficam ativas e as demais são canceladas. Cada mudança na inscrição é enviada ao <b>sistema de cobranças</b>. Todos os usuários entram com usuário e senha, validados pelo <b>Spring Security</b>.
      </div>
    </td>
    <td>
      <div>
        <img src="frontend/public/logo-utm.png" alt="Brasão da Universidade Thales de Mileto" width="160px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

[![Versão](https://img.shields.io/badge/Versão-v1.0.0-781d1c)](https://github.com/L4r1ss4Cr4v0/Simulador-Matricula)
[![GitHub last commit](https://img.shields.io/github/last-commit/L4r1ss4Cr4v0/Simulador-Matricula?color=781d1c)](https://github.com/L4r1ss4Cr4v0/Simulador-Matricula/commits)
[![GitHub repo size](https://img.shields.io/github/repo-size/L4r1ss4Cr4v0/Simulador-Matricula?color=781d1c)](https://github.com/L4r1ss4Cr4v0/Simulador-Matricula)
[![Licença](https://img.shields.io/badge/Licença-MIT-781d1c)](#-licença)

![React](https://img.shields.io/badge/React-19.1-781d1c?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-6.3-781d1c?style=for-the-badge&logo=vite&logoColor=white) ![TypeScript](https://img.shields.io/badge/TypeScript-5.8-781d1c?style=for-the-badge&logo=typescript&logoColor=white) ![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4.1-781d1c?style=for-the-badge&logo=tailwindcss&logoColor=white) ![Java](https://img.shields.io/badge/Java-25-781d1c?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.0-781d1c?style=for-the-badge&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-781d1c?style=for-the-badge&logo=springsecurity&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-3.9-781d1c?style=for-the-badge&logo=apachemaven&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-781d1c?style=for-the-badge&logo=mongodb&logoColor=white)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Modelo de Análise](#-modelo-de-análise)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 🗂️ **Repositório:** [github.com/L4r1ss4Cr4v0/Simulador-Matricula](https://github.com/L4r1ss4Cr4v0/Simulador-Matricula)
* 🧭 **Modelagem UML:** [`docs/uml`](docs/uml). A pasta `v1` guarda os diagramas do início do projeto, a `v2` a versão corrigida após a implementação e a `v3` a versão atual, com a recuperação de senha. Os arquivos `.puml` são a fonte (PlantUML) e os `.svg`, as imagens.
* 🖼️ **Telas:** [`docs/telas`](docs/telas)
* 📖 **Documentação da API:** [principais rotas](#3-principais-rotas) e [exemplos com cURL](#-exemplo-de-saída-no-terminal-para-back-end-api-cli)

---

## 📝 Sobre o Projeto

**Por que existe.** O Laboratório 03 pede o projeto e o protótipo de um Sistema de Matrículas para uma universidade, seguindo um processo em etapas: modelo de análise, projeto estrutural, autenticação, protótipo e correção dos diagramas.

**Que problema resolve.** A matrícula deixa de depender de papel e de filas na secretaria:

1. a secretaria cadastra disciplinas, cursos, alunos e professores;
2. gera o **currículo do semestre** de cada curso, escolhendo as disciplinas oferecidas e o professor de cada uma (cada disciplina oferecida vira uma **turma**);
3. abre o **período de matrícula**;
4. o aluno se matricula pela internet, escolhendo se cada disciplina é **obrigatória** (até 4) ou **optativa** (até 2), e pode cancelar enquanto o período estiver aberto;
5. o **sistema de cobranças** recebe a lista atualizada das disciplinas e o valor a cada mudança;
6. no fim do período (automático ou antecipado pela secretaria), as turmas com 3 ou mais alunos ficam **ativas** e as outras são **canceladas**;
7. o professor consulta os alunos de cada disciplina que leciona.

**Contexto.** Projeto acadêmico do 2º período de Engenharia de Software (PUC Minas): o sistema de matrículas da Universidade Thales de Mileto (UTM), com Spring Boot no back-end em MVC, SPA em React + Vite + Tailwind no front-end, MongoDB Atlas como banco e autenticação pelo Spring Security.

---

## ✨ Funcionalidades Principais

- 🔐 **Login para todos os perfis (Spring Security):** token JWT assinado, senhas com BCrypt, acesso por perfil (`ALUNO`, `PROFESSOR`, `SECRETARIA`) e bloqueio de 5 minutos após 5 tentativas erradas.
- 🔑 **Esqueci minha senha:** a pessoa informa o usuário ou o e-mail e recebe um código de 6 números no e-mail cadastrado; com ele define uma nova senha (código válido por 15 minutos, de uso único).
- 📚 **Cursos e disciplinas:** nome, créditos e disciplinas de cada curso; código, nome, créditos e valor de cada disciplina.
- 👥 **Alunos e professores:** cadastro com usuário e senha (mínimo de 8 caracteres, com letras e números). Excluir um aluno apaga em cascata as matrículas e cobranças dele e libera as vagas.
- 🗓️ **Currículo do semestre:** por curso, as disciplinas oferecidas e o professor de cada uma; turmas podem ser incluídas ou retiradas até o encerramento.
- ⏱️ **Períodos de matrícula:** um por semestre, sem sobreposição, com encerramento automático na data de fim (agendador do Spring) ou antecipado.
- 📝 **Matrícula do aluno:** até 4 obrigatórias e 2 optativas, só em disciplinas do seu curso, sem repetir disciplina; a vaga é reservada de forma atômica no MongoDB, então a turma nunca passa de 60 alunos.
- 🚦 **Turma lotada e reabertura:** a 60ª matrícula fecha as inscrições; um cancelamento durante o período reabre a vaga.
- ✅ **Ativação ou cancelamento das disciplinas:** no encerramento, turmas com 3 ou mais alunos ficam ativas; nas outras, as matrículas passam a "disciplina cancelada".
- 💳 **Sistema de cobranças:** a cada inscrição, cancelamento ou cancelamento de turma, o aluno recebe a cobrança atualizada (itens e valor total), visível para ele e para a secretaria.
- 👩‍🏫 **Alunos por disciplina:** o professor vê apenas as próprias turmas, com nome, RA, e-mail e tipo de inscrição de cada aluno.
- 📊 **Painel e quadro de turmas:** prazo do período, mosaico das turmas por situação e lista das turmas abaixo do mínimo; quadro com colunas por situação (aberta, lotada, ativa, cancelada).
- 🏠 **Início do aluno:** a grade do semestre (vagas de obrigatórias e optativas) e o prazo da matrícula; cada disciplina abre os detalhes (professor, créditos, valor e ocupação da turma).
- 💰 **Financeiro do aluno:** o valor total do semestre, a divisão por disciplina e os semestres anteriores.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Framework/Biblioteca:** React 19.1
* **Linguagem/Superset:** TypeScript 5.8
* **Estilização:** Tailwind CSS 4.1 com a identidade visual da UTM em `styles.css`: vermelho `#781d1c` como cor principal e verde `#0f432d` em detalhes, tirados do brasão. Fonte Plus Jakarta Sans, servida pelo próprio projeto (`@fontsource/plus-jakarta-sans`).
* **Rotas:** React Router 7
* **Gerenciamento de Estado:** estado local dos componentes; a sessão (token JWT e usuário) fica no `localStorage`
* **Build Tool:** Vite 6

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.0 (Spring Web MVC)
* **Banco de Dados:** MongoDB Atlas
* **ORM / Query Builder:** Spring Data MongoDB (`MongoTemplate`, sem repositories)
* **Autenticação:** Spring Security (OAuth2 Resource Server com JWT HS256, `@PreAuthorize` por perfil, senhas com BCrypt)
* **Validação:** Jakarta Bean Validation
* **Build e dependências:** Apache Maven

### ⚙️ Infraestrutura & DevOps

* **Containerização:** Docker (`backend/Dockerfile`, build em duas etapas: Maven + JRE 25)
* **Cloud:** Render (API), Vercel (front-end, com o `frontend/vercel.json`), MongoDB Atlas (banco) e Brevo (envio de e-mail)
* **CI/CD:** não configurado; o deploy acontece a cada push, pela integração do Render e da Vercel com o GitHub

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
| RF13 | Quem esqueceu a senha recebe um código no e-mail cadastrado e, com ele, define uma nova senha. *(Acréscimo ao enunciado, que não trata de recuperação de senha.)* |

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
| RN10 | Não se exclui disciplina que está em algum currículo, curso com alunos, nem professor com turmas. Excluir um aluno apaga em cascata tudo o que é dele (matrículas, cobranças e códigos de recuperação de senha) e libera as vagas que ele ocupava nas turmas. |
| RN11 | O código de recuperação tem 6 números, vale por 15 minutos, serve uma única vez e deixa de valer após 5 tentativas erradas; pedir outro só depois de 60 s e invalida o anterior. A resposta ao pedido é a mesma exista ou não a conta, e o código é guardado com hash. |

> [!NOTE]
> **Interpretação adotada.** O enunciado chama as 4 disciplinas de 1ª opção de "obrigatórias" e as 2 alternativas de "optativas". No sistema, o aluno escolhe o tipo ao se matricular. As duas são inscrições reais: ocupam vaga na turma e entram na cobrança.

### Diagrama de Casos de Uso

![Diagrama de casos de uso](docs/uml/v3/casos-de-uso.svg)

Fonte PlantUML: [`docs/uml/v3/casos-de-uso.puml`](docs/uml/v3/casos-de-uso.puml)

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
- [ ] Ao excluir um aluno, as matrículas e cobranças dele também são apagadas e as vagas nas turmas são liberadas.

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
- [ ] No início vejo minha grade (vagas preenchidas e livres) e o prazo da matrícula.
- [ ] Cada disciplina da grade abre os detalhes: professor, créditos, valor e quantos lugares da turma estão ocupados.
- [ ] Na aba Financeiro vejo o valor total do semestre, quanto cada disciplina representa e os semestres anteriores.

#### US15 · Ver os alunos das minhas disciplinas
**Como** professor, **quero** ver a lista de alunos matriculados em cada disciplina que leciono **para** me preparar para as aulas.
- [ ] Vejo apenas as minhas turmas, com nome, RA e e-mail dos alunos.

#### US16 · Recuperar a senha por e-mail
**Como** usuário que esqueceu a senha, **quero** receber um código no meu e-mail **para** definir uma nova senha sem depender da secretaria.
- [ ] Informo meu usuário ou e-mail e recebo um código de 6 números, válido por 15 minutos.
- [ ] Com o código certo defino uma nova senha (mínimo de 8 caracteres, com letras e números) e a antiga deixa de funcionar.
- [ ] O código serve uma vez só e para de valer após 5 tentativas erradas; posso pedir outro depois de 60 segundos.
- [ ] A tela não revela se o usuário ou e-mail existe.

---

## 🏗 Arquitetura

**Visão geral.** É uma aplicação web em três partes: uma **SPA em React** no navegador, uma **API REST em Spring Boot** (monólito organizado em camadas, padrão MVC) e o **MongoDB Atlas**. Dois serviços ficam fora do sistema: o **sistema de cobranças**, simulado na coleção `cobrancas`, e o **serviço de e-mail** (Brevo), usado na recuperação de senha. A escolha de um monólito em camadas mantém o projeto simples de executar e de entregar, deixa cada regra de negócio num único lugar (os services) e combina com o modelo de classes pedido no enunciado.

**Principais componentes**

- **`model`**: documentos do MongoDB. `Usuario` é abstrata e guarda `Aluno`, `Professor` e `Secretaria` na mesma coleção (`usuarios`), diferenciados por `@TypeAlias`. As associações são referências por id, porque cada entidade é um documento próprio. `ItemCobranca` fica embutido em `Cobranca`.
- **`service`**: regras de negócio e acesso ao banco pelo `MongoTemplate`.
- **`controller`**: rotas REST em `/api`, protegidas por perfil com `@PreAuthorize`. O `ErroController` converte qualquer exceção em `{status, message}` sem detalhes técnicos.
- **`dto`**: `records` com os corpos das requisições (validados) e as respostas montadas pelos services, como uma turma com o nome da disciplina e do professor.
- **`security`**: configuração do Spring Security, emissão do token e controle de tentativas de login.
- **Front-end**: `pages` (telas por perfil), `components` (layout com menu lateral recolhível e header, tela de acesso, componentes de UI) e `api.ts` (tipos, chamadas REST com o token e tratamento de erros).

**Padrões de projeto adotados**

- **MVC em camadas** (Controller → Service → banco): o controller só traduz HTTP; a regra fica no service.
- **Service Layer**: cada regra de negócio (RN01 a RN11) está em um único service.
- **DTO**: o contrato da API é separado dos documentos do banco.
- **Herança com coleção única**: os três perfis compartilham login e senha na mesma coleção.
- **Tratamento centralizado de erros** com `@RestControllerAdvice`.

**Fluxo de dados (exemplo: matrícula)**

1. A tela chama `api.ts`, que envia o token no cabeçalho `Authorization: Bearer`.
2. O Spring Security valida o JWT e o perfil (`ALUNO`) antes de chegar ao `MatriculaController`.
3. O `MatriculaService` confere o período aberto, o curso do aluno e os limites de 4 + 2 (RN01 a RN03).
4. O `TurmaService` reserva a vaga com uma única operação atômica no MongoDB, que só soma 1 se a turma tiver menos de 60 inscritos (RN04).
5. A matrícula é gravada e o `CobrancaService` recalcula e envia a cobrança do semestre (RN06).
6. A API devolve um DTO e a tela se atualiza.

**Decisões arquiteturais**

- **`MongoTemplate` em vez de repositories**: as regras de vaga e de código de recuperação precisam de atualizações condicionais e atômicas (`findAndModify` com `$inc`), que ficam explícitas e garantem o limite de 60 sem transações.
- **JWT sem sessão (OAuth2 Resource Server)**: a API não guarda sessão, o perfil vai no token e cada rota é liberada com `@PreAuthorize`.
- **Cobrança recalculada a cada mudança**: a notificação sempre leva a lista completa e o total, então reenvios não duplicam valores.
- **Encerramento automático** com `@Scheduled`: o período fecha sozinho na data de fim, sem depender de alguém clicar.
- **E-mail pela API HTTPS do Brevo**: o plano gratuito do Render bloqueia as portas SMTP.

**Trade-offs e limitações**

- Sem transações entre documentos: a consistência vem das operações atômicas e de uma trava por aluno e semestre no `CobrancaService`. Essa trava vale para uma instância da API; com várias instâncias seria preciso uma transação ou trava distribuída.
- O JWT não pode ser revogado antes de expirar: sair do sistema apaga o token só no navegador.
- O controle de tentativas de login fica em memória, então zera quando a API reinicia.
- O sistema de cobranças é simulado por uma coleção, sem integração com um sistema real.

### Diagramas principais

| Visão geral (pacotes e arquitetura) | Camadas: controllers, services e segurança |
| :---: | :---: |
| <a href="docs/uml/v3/pacotes.svg"><img src="docs/uml/v3/pacotes.svg" alt="Diagrama de pacotes" width="380px"></a> | <a href="docs/uml/v3/classes-camadas.svg"><img src="docs/uml/v3/classes-camadas.svg" alt="Diagrama de classes das camadas" width="380px"></a> |
| **Modelo de dados (domínio)** | **Fluxo principal: matricular-se** |
| <a href="docs/uml/v3/classes-dominio.svg"><img src="docs/uml/v3/classes-dominio.svg" alt="Diagrama de classes do domínio" width="380px"></a> | <a href="docs/uml/v3/sequencia-matricula.svg"><img src="docs/uml/v3/sequencia-matricula.svg" alt="Diagrama de sequência da matrícula" width="380px"></a> |
| **Fluxo de autenticação: recuperar a senha** | **API (rotas)** |
| <a href="docs/uml/v3/sequencia-recuperacao-senha.svg"><img src="docs/uml/v3/sequencia-recuperacao-senha.svg" alt="Diagrama de sequência da recuperação de senha" width="380px"></a> | [Tabela das principais rotas](#3-principais-rotas) |

Cada diagrama aparece em tamanho real nas seções abaixo.

### Diagrama de Pacotes

![Diagrama de pacotes](docs/uml/v3/pacotes.svg)

### Diagrama de Classes: domínio (`model`)

![Diagrama de classes do domínio](docs/uml/v3/classes-dominio.svg)

### Diagrama de Classes: controllers, services e segurança

![Diagrama de classes das camadas](docs/uml/v3/classes-camadas.svg)

### Diagrama de Classes: `dto`

![Diagrama de classes dos DTOs](docs/uml/v3/classes-dto.svg)

### Diagrama de Sequência: matricular-se

![Diagrama de sequência da matrícula](docs/uml/v3/sequencia-matricula.svg)

### Diagrama de Sequência: recuperar a senha por e-mail

![Diagrama de sequência da recuperação de senha](docs/uml/v3/sequencia-recuperacao-senha.svg)

### Nova funcionalidade nos diagramas (v2 → v3)

A recuperação de senha foi acrescentada depois da v2, então os diagramas ganharam uma versão 3:

| Diagrama | O que mudou na v3 |
| :--- | :--- |
| Casos de uso | UC18 · Recuperar senha por e-mail, com o ator externo **Serviço de E-mail**. |
| Classes · domínio | Classe `RecuperacaoSenha` (hash do código, validade, tentativas, uso) ligada a `Usuario`. |
| Classes · camadas | `AuthController` ganhou `esqueciSenha` e `redefinirSenha`; novos `RecuperacaoSenhaService` e `EmailService`. `AlunoService` passou a depender de `TurmaService` e `TentativasLogin`, porque a exclusão do aluno é em cascata e libera as vagas. |
| Classes · dto | `EsqueciSenhaRequest`, `RedefinirSenhaRequest` e `Mensagem`. |
| Pacotes | Nó externo do serviço de e-mail (Brevo, API HTTPS) e a tela `RecuperarSenha.tsx`. |
| Sequência | Diagrama novo da recuperação de senha. |

### Correção dos diagramas (v1 → v2)

A versão 1 foi feita antes do código (modelo de análise e projeto estrutural). Durante a implementação, os modelos foram corrigidos para acompanhar o que o software precisou ter:

| Diagrama | O que mudou na v2 | Por quê |
| :--- | :--- | :--- |
| Classes · camadas | `TurmaService` ganhou `buscar`, `porIds`, `criar` e `remover` | O currículo cria e retira turmas, e a matrícula busca turmas por id. |
| Classes · camadas | `PeriodoMatriculaService.buscar(id)` | O encerramento recebe o id do período. |
| Classes · camadas | `ProfessorService` passou a depender de `TurmaService` | A lista de alunos do professor reaproveita a montagem das turmas. |
| Classes · camadas | `encerrarVencidos()` marcado como agendado (a cada 60 s) | O encerramento automático no fim do período é feito pelo agendador do Spring. |
| Classes · camadas | `DadosIniciaisService` usa os services | Os dados de demonstração passam pelas mesmas regras de negócio. |
| Classes · dto | Diagrama novo | Explicita as requisições e respostas; `TurmaView` ganhou `cursoNome` para diferenciar a mesma disciplina oferecida em cursos diferentes. |
| Sequência | Nova verificação após gravar a matrícula | Duas requisições simultâneas do mesmo aluno poderiam passar do limite de 4 ou 2; a matrícula é desfeita, a vaga é liberada e a cobrança é recalculada. |
| Sequência | A cobrança é recalculada uma vez por aluno e semestre de cada vez | Um teste de regressão mostrou que recálculos simultâneos podiam gravar uma cobrança desatualizada. |
| Casos de uso, domínio e pacotes | Sem mudança de conteúdo | O código seguiu o modelo. |

**Requisitos atendidos**

| Requisito | Onde |
| :--- | :--- |
| RF01 Login com validação de senha | `SecurityConfig`, `AuthService.login`, `TokenService`; tela de login |
| RF02 / RF03 Cursos e disciplinas | `CursoService`, `DisciplinaService`; tela Cursos |
| RF04 Alunos e professores | `AlunoService`, `ProfessorService`; tela Pessoas |
| RF05 Currículo do semestre | `CurriculoService.gerar`; tela Currículos |
| RF06 Períodos de matrícula | `PeriodoMatriculaService`; tela Períodos |
| RF07 / RF08 Matricular e cancelar (4 + 2) | `MatriculaService.matricular` e `cancelar`; tela Matrícula do aluno |
| RF09 Máximo de 60 alunos | `TurmaService.reservarVaga` (`findAndModify` atômico) e `liberarVaga` |
| RF10 Mínimo de 3 alunos no fim do período | `EncerramentoPeriodoService` e `Turma.consolidar()` |
| RF11 Sistema de cobranças | `CobrancaService.notificar`; telas Cobranças e Minhas matrículas |
| RF12 Alunos por disciplina | `ProfessorService.turmasComAlunos`; tela Minhas turmas do professor |

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK:** versão **25**
* **Apache Maven:** 3.9 ou superior
* **Node.js:** versão LTS (v20.x ou superior) e **npm**
* **Conta no MongoDB Atlas** com um cluster criado (o plano gratuito M0 serve)

---

### 🔑 Variáveis de Ambiente

Cada parte tem um `.env.example`. Copie para `.env` na mesma pasta e preencha os valores. Os arquivos `.env` não são versionados.

#### 1 Back-end (Spring Boot)

O `application.properties` lê o arquivo `backend/.env` automaticamente.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | String de conexão do cluster no Atlas. | `mongodb+srv://usuario:senha@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority` |
| `MONGODB_DATABASE` | Nome do banco. | `matriculas` |
| `JWT_SECRET` | Chave que assina os tokens (pelo menos 32 caracteres). Sem ela, a API gera uma chave aleatória a cada início e as sessões caem ao reiniciar. | um texto aleatório longo |
| `CORS_ORIGINS` | Endereços do front-end que podem chamar a API, separados por vírgula. | `http://localhost:5173` |
| `APP_SEED` | Cria dados de demonstração se o banco estiver vazio. | `true` |
| `APP_SEED_SENHA` | Senha dos usuários de demonstração. | `senha123` |
| `PORT` | Porta da API (opcional). | `8080` |
| `BREVO_API_KEY` | Chave da API do [Brevo](https://www.brevo.com), usada para enviar o código de recuperação de senha. | `xkeysib-...` |
| `EMAIL_REMETENTE` | E-mail remetente, verificado no Brevo. | `seu-email@gmail.com` |
| `EMAIL_LOG_CODIGO` | Só em desenvolvimento: se o e-mail não puder ser enviado, o código aparece no log da API. Deixe `false` em produção. | `true` |

> [!NOTE]
> **E-mail da recuperação de senha.** O envio usa a API HTTPS do Brevo (plano gratuito com 300 e-mails por dia), e não SMTP, porque o plano gratuito do Render bloqueia as portas SMTP. Para configurar: crie uma conta no Brevo, cadastre e verifique o remetente em *Senders, Domains & Dedicated IPs*, gere a chave em *SMTP & API → API Keys* e preencha `BREVO_API_KEY` e `EMAIL_REMETENTE`. Os e-mails `@utm.edu.br` dos dados de demonstração são fictícios: para testar de verdade, cadastre um e-mail seu em algum usuário. Sem o Brevo configurado e com `EMAIL_LOG_CODIGO=true`, o código aparece no terminal da API.

#### 2 Front-end (React, Vite)

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base da API. | `http://localhost:8080/api` |

> **Obs:** em projetos **Vite**, só variáveis que começam com `VITE_` chegam ao código do navegador.

#### 3. Variáveis de Ambiente no deploy (Render e Vercel)

| Onde | Variáveis |
| :--- | :--- |
| **Render** (API) | `MONGODB_URI`, `MONGODB_DATABASE`, `JWT_SECRET`, `CORS_ORIGINS` (com a URL da Vercel), `APP_SEED`, `APP_SEED_SENHA`, `BREVO_API_KEY` e `EMAIL_REMETENTE` |
| **Vercel** (front-end) | `VITE_API_URL=https://<sua-api>.onrender.com/api` |

---

### 📦 Instalação de Dependências

```bash
git clone https://github.com/L4r1ss4Cr4v0/Simulador-Matricula.git
cd Simulador-Matricula
```

#### Front-end (React)

```bash
cd frontend
npm install
```

#### Back-end (Spring Boot)

```bash
cd backend
mvn clean install
```

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

1. No Atlas, crie um cluster, um usuário de banco (**Database Access**) e libere o seu IP em **Network Access** (para deploy, `0.0.0.0/0`).
2. Em **Connect > Drivers**, copie a string de conexão para `MONGODB_URI` no `backend/.env`.
3. Não há scripts: as coleções e os índices (login único, código de disciplina único, um currículo por curso e semestre) são criados na primeira execução.
4. Com `APP_SEED=true`, um banco vazio recebe dados de demonstração: um semestre **2026/2 já encerrado** (com turmas ativas e canceladas) e um período **2027/1 aberto** por 14 dias, com matrículas e cobranças. A senha de todos é a de `APP_SEED_SENHA` (padrão `senha123`).

| Usuário | Perfil |
| :--- | :--- |
| `secretaria` | Secretaria acadêmica |
| `carlos.menezes`, `juliana.ribeiro`, `rafael.torres`, `beatriz.lima`, `marcos.andrade` | Professores |
| `ana.souza`, `bruno.costa`, `camila.rocha`, ... | Alunos de Engenharia de Software |
| `isabela.castro`, `joao.silva`, `lucas.barbosa`, `mariana.teixeira` | Alunos de Ciência da Computação |

> [!WARNING]
> Em produção, troque a senha de demonstração (`APP_SEED_SENHA`) ou desligue o seed com `APP_SEED=false`.

---

### ⚡ Como Executar a Aplicação

Execute em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```
🚀 *A API fica disponível em **http://localhost:8080/api**.*

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm run dev
```
🎨 *O front-end fica disponível em **http://localhost:5173**.*

---

## 🚀 Deploy

1. **API no Render:** crie um *Web Service* do tipo **Docker** com *Root Directory* `backend` (o `Dockerfile` compila com Maven e roda com o JRE 25). Configure `MONGODB_URI`, `MONGODB_DATABASE`, `JWT_SECRET`, `CORS_ORIGINS` (com a URL da Vercel), `APP_SEED`, `BREVO_API_KEY` e `EMAIL_REMETENTE`.
2. **Front-end na Vercel:** importe o repositório com *Root Directory* `frontend`, framework **Vite** e a variável `VITE_API_URL` apontando para `https://<sua-api>.onrender.com/api`. O `vercel.json` faz as rotas do React (como `/login`) funcionarem ao recarregar a página.
3. **Atlas:** libere `0.0.0.0/0` em **Network Access**, porque o Render não tem IP fixo no plano gratuito.

Build manual, se preferir:

```bash
cd frontend && npm run build        # gera frontend/dist
cd ../backend && mvn clean package  # gera backend/target/simulador-matricula-backend-1.0.0.jar
java -jar target/simulador-matricula-backend-1.0.0.jar
```

---

## 📂 Estrutura de Pastas

```
.
├── README.md                              # 📘 Documentação principal (análise, projeto, execução).
├── /docs
│   ├── /uml/v1                            # 🧭 Diagramas iniciais (PlantUML + SVG).
│   ├── /uml/v2                            # 🧭 Diagramas corrigidos após a implementação.
│   ├── /uml/v3                            # 🧭 Versão atual, com a recuperação de senha (verificada por teste).
│   └── /telas                             # 🖼️ Capturas de tela.
│
├── /frontend                              # 📁 React + Vite + Tailwind
│   ├── .env.example                       # 🧩 VITE_API_URL.
│   ├── vercel.json                        # ☁️ Rotas da SPA na Vercel.
│   ├── /public                            # 🖼️ Brasão da UTM (logo-utm) e favicons.
│   └── /src
│       ├── main.tsx, App.tsx              # 🚪 Entrada e rotas por perfil.
│       ├── api.ts                         # 🔌 Tipos, chamadas REST com JWT e erros.
│       ├── api.test.ts                    # 🧪 Testes do front-end (Vitest).
│       ├── styles.css                     # 🎨 Tokens do design system.
│       ├── /components                    # 🧱 Layout (menu lateral e header), AuthLayout, ui, Icon.
│       └── /pages
│           ├── Login.tsx, RecuperarSenha.tsx
│           ├── /secretaria                # 🏛️ Painel, Cursos, Pessoas, Currículos, Períodos, Turmas, Cobranças
│           ├── /aluno                     # 🎓 Inicio, Matricula, MinhasMatriculas, Disciplina, Financeiro
│           └── /professor                 # 👩‍🏫 MinhasTurmas
│
└── /backend                               # 📁 Spring Boot
    ├── .env.example                       # 🧩 MongoDB, JWT, CORS e seed.
    ├── Dockerfile                         # 🐳 Imagem para o Render.
    ├── pom.xml                            # 🛠️ Dependências (Maven).
    ├── /src/main
    │   ├── /java/br/pucminas/matriculas
    │   │   ├── MatriculasApplication.java # 🚀 Classe principal (agendador ligado).
    │   │   ├── /model                     # 🧬 Documentos do MongoDB.
    │   │   ├── /dto                       # 📦 Requisições e respostas.
    │   │   ├── /service                   # ⚙️ Regras de negócio (MongoTemplate).
    │   │   ├── /controller                # 🎮 Endpoints REST e ErroController.
    │   │   └── /security                  # 🔐 Spring Security, JWT, tentativas de login.
    │   └── /resources
    │       └── application.properties     # ⚙️ Conexão, JWT, CORS, fuso e seed.
    └── /src/test/java/br/pucminas/matriculas
        ├── IntegracaoBase.java            # 🧪 Sobe a API com MongoDB em memória e relógio controlável.
        ├── /unitario                      # 🧪 Domínio e segurança, sem Spring.
        ├── /integracao                    # 🧪 API completa por área.
        └── /regressao                     # 🧪 Fluxo completo, bugs corrigidos e alinhamento UML/README.
```

---

## 🎥 Demonstração

### 🌐 Aplicação Web

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Painel da secretaria** |
| <img src="docs/telas/01-login.png" alt="Tela de login" width="420px"> | <img src="docs/telas/02-secretaria-painel.png" alt="Painel da secretaria" width="420px"> |
| **Cursos** | **Disciplinas** |
| <img src="docs/telas/03-secretaria-cursos.png" alt="Cursos" width="420px"> | <img src="docs/telas/04-secretaria-disciplinas.png" alt="Disciplinas" width="420px"> |
| **Alunos e professores** | **Currículos do semestre** |
| <img src="docs/telas/05-secretaria-pessoas.png" alt="Pessoas" width="420px"> | <img src="docs/telas/06-secretaria-curriculos.png" alt="Currículos" width="420px"> |
| **Gerar currículo** | **Períodos de matrícula** |
| <img src="docs/telas/07-secretaria-gerar-curriculo.png" alt="Gerar currículo" width="420px"> | <img src="docs/telas/08-secretaria-periodos.png" alt="Períodos" width="420px"> |
| **Turmas (período aberto)** | **Turmas (período encerrado)** |
| <img src="docs/telas/09-secretaria-turmas.png" alt="Quadro de turmas" width="420px"> | <img src="docs/telas/10-secretaria-turmas-encerrado.png" alt="Turmas ativas e canceladas" width="420px"> |
| **Cobranças enviadas** | **Matrícula do aluno** |
| <img src="docs/telas/11-secretaria-cobrancas.png" alt="Cobranças" width="420px"> | <img src="docs/telas/12-aluno-matricula.png" alt="Matrícula do aluno" width="420px"> |
| **Minhas matrículas** | **Turmas do professor** |
| <img src="docs/telas/13-aluno-minhas-matriculas.png" alt="Minhas matrículas" width="420px"> | <img src="docs/telas/14-professor-turmas.png" alt="Turmas do professor" width="420px"> |
| **Esqueci minha senha** | **Início do aluno** |
| <img src="docs/telas/15-recuperar-senha.png" alt="Redefinir senha com o código do e-mail" width="420px"> | <img src="docs/telas/16-aluno-inicio.png" alt="Início do aluno: grade e prazo do semestre" width="420px"> |
| **Detalhes da disciplina** | **Financeiro do aluno** |
| <img src="docs/telas/17-aluno-disciplina.png" alt="Detalhes da disciplina com a ocupação da turma" width="420px"> | <img src="docs/telas/18-aluno-financeiro.png" alt="Financeiro: total do semestre e divisão por disciplina" width="420px"> |

### 💻 Exemplo de Saída no Terminal (para Back-end, API, CLI)

#### 1. Demonstração da API (Exemplo com cURL)

```bash
curl -X POST 'http://localhost:8080/api/auth/login' \
     -H 'Content-Type: application/json' \
     -d '{"login": "ana.souza", "senha": "senha123"}'
```

**Saída esperada** (a senha nunca é devolvida):
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiraEm": "2027-02-10T20:00:00Z",
  "usuario": {
    "id": "6650f1c2a1b2c3d4e5f60789",
    "nome": "Ana Souza",
    "login": "ana.souza",
    "email": "ana.souza@utm.edu.br",
    "perfil": "ALUNO",
    "matricula": "20260001",
    "cursoId": "6650f1c2a1b2c3d4e5f60701"
  }
}
```

#### 2. Matrícula recusada por regra de negócio

```bash
curl -X POST 'http://localhost:8080/api/matriculas' \
     -H 'Authorization: Bearer <token do aluno>' \
     -H 'Content-Type: application/json' \
     -d '{"turmaId": "<id da turma>", "tipo": "OBRIGATORIA"}'
```

**Saída esperada** (HTTP 409, quando o aluno já tem 4 obrigatórias):
```json
{ "status": 409, "message": "Você já tem 4 disciplinas obrigatórias (1ª opção). Cancele uma ou escolha como optativa." }
```

#### 3. Principais rotas

| Método | Rota | Perfil | Uso |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | público | Login (devolve o token JWT) |
| `POST` | `/api/auth/senha/esqueci`, `/api/auth/senha/redefinir` | público | Pede o código por e-mail e redefine a senha com ele |
| `GET` | `/api/auth/eu` | todos | Usuário do token |
| `GET` `POST` `PUT` `DELETE` | `/api/cursos`, `/api/disciplinas` | secretaria | Cursos e disciplinas |
| `GET` `POST` `PUT` `DELETE` | `/api/alunos`, `/api/professores` | secretaria | Alunos e professores |
| `GET` `POST` | `/api/curriculos`, `/api/curriculos/{id}/turmas` | secretaria | Gerar currículo, incluir e retirar turmas |
| `GET` | `/api/turmas?semestre=` | secretaria | Turmas do semestre |
| `GET` `POST` | `/api/periodos`, `/api/periodos/{id}/encerrar` | secretaria | Períodos e encerramento antecipado |
| `GET` | `/api/periodos/atual` | todos | Período aberto agora (204 se não houver) |
| `GET` | `/api/matriculas/oferta`, `/api/matriculas/minhas` | aluno | Disciplinas ofertadas e histórico |
| `POST` | `/api/matriculas`, `/api/matriculas/{id}/cancelar` | aluno | Matricular e cancelar |
| `GET` | `/api/cobrancas`, `/api/cobrancas/minhas` | secretaria / aluno | Cobranças enviadas |
| `GET` | `/api/professores/eu/turmas` | professor | Alunos de cada turma do professor |

---

## 🧪 Testes

São **154 testes automatizados**: 131 no back-end (JUnit 5, Mockito, Spring Boot Test, Spring Security Test) e 23 no front-end (Vitest). Os testes de integração sobem a aplicação inteira contra um **MongoDB em memória** ([mongo-java-server](https://github.com/bwaldvogel/mongo-java-server)), então não precisam do Atlas, de Docker nem de internet. Um relógio controlável simula a abertura e o fim dos períodos.

### Testes Unitários e de Integração

Os testes de unidade, de integração e de regressão do back-end rodam com Maven; os do front-end, com Vitest:

```bash
cd backend
mvn test                          # todos os testes do back-end
mvn test -Dgroups=unitario        # só os unitários
mvn test -Dgroups=integracao      # só os de integração
mvn test -Dgroups=regressao       # só os de regressão

cd ../frontend
npm test                          # testes do front-end (Vitest)
```

### O que cada camada testa

| Camada | Quantidade | Onde | O que cobre |
| :--- | :---: | :--- | :--- |
| **Unitário** | 62 | `backend/src/test/.../unitario` | Regras das classes do domínio sem banco e sem Spring (turma, período, matrícula, cobrança, curso, currículo), bloqueio de login, token JWT e validação de credenciais no `AuthService` (com Mockito) e regras do código de recuperação de senha. |
| **Integração** | 51 | `backend/src/test/.../integracao` | A API de ponta a ponta: Spring Security (401, 403, CORS, bloqueio), funções da secretaria, matrícula do aluno, encerramento do período (manual e pelo agendador) lista de alunos do professor e recuperação de senha por e-mail (com um serviço de e-mail falso), gravando no MongoDB. |
| **Regressão** | 18 | `backend/src/test/.../regressao` | Um semestre completo seguindo UC01 a UC17; os defeitos já corrigidos (CORS, corrida pelas 60 vagas, cliques simultâneos, cancelamento duplo, nome do curso na turma, tempo de bloqueio, validade do token); consistência dos dados de demonstração; e o **alinhamento da documentação com o código**: diagramas UML v3 (atributos, métodos, enums, DTOs, classes de cada camada), requisitos e histórias do README e a tabela de rotas. |
| **Front-end** | 23 | `frontend/src/api.test.ts` | Sessão e expiração, situação do período, token no cabeçalho, mensagens de erro da API, nova tentativa em 503, saída automática em 401 e formatação de moeda e data e chamadas da recuperação de senha. |

Depois de cada falha, os testes de regressão verificam **invariantes** do banco inteiro: inscritos da turma = matrículas ativas; turma lotada só com 60; turma ativa só com 3 ou mais; no máximo 4 obrigatórias e 2 optativas por aluno; nenhuma disciplina repetida; e a cobrança igual à soma das disciplinas ativas.

### Rastreabilidade: requisitos e regras → testes

| Requisito / regra | Testes |
| :--- | :--- |
| RF01, RN08, US01 · login e perfis | `AuthServiceTest`, `TokenServiceTest`, `TentativasLoginTest`, `SegurancaIntegracaoTest` |
| RF02, RF03 · cursos e disciplinas | `MatriculaECobrancaTest$CursoECurriculo`, `SecretariaIntegracaoTest$CursosEDisciplinas` |
| RF04 · alunos e professores | `AuthServiceTest$Credenciais`, `SecretariaIntegracaoTest$Pessoas` |
| RF05, RN09 · currículo do semestre | `SecretariaIntegracaoTest$Curriculos` |
| RF06, RN01 · período de matrícula | `PeriodoMatriculaTest`, `SecretariaIntegracaoTest$Periodos`, `MatriculaIntegracaoTest.periodoAgendado` |
| RF07, RN02, RN03 · 4 obrigatórias + 2 optativas, curso do aluno | `MatriculaECobrancaTest$Tipo`, `MatriculaIntegracaoTest.limites` e `mesmaDisciplinaEOutroCurso`, `BugsCorrigidosRegressaoTest.corridaDoMesmoAluno` |
| RF08 · cancelamento | `MatriculaECobrancaTest$Situacao`, `MatriculaIntegracaoTest.cancelar`, `BugsCorrigidosRegressaoTest.cancelamentoDuplo` |
| RF09, RN04 · máximo de 60 | `TurmaTest`, `MatriculaIntegracaoTest.lotacao`, `BugsCorrigidosRegressaoTest.corridaPelasVagas` |
| RF10, RN05 · mínimo de 3 no fim do período | `TurmaTest.consolidar`, `EncerramentoIntegracaoTest` |
| RF11, RN06 · sistema de cobranças | `MatriculaECobrancaTest$CobrancaDoSemestre`, `MatriculaIntegracaoTest.cancelar`, `EncerramentoIntegracaoTest.encerrarManual`, invariantes |
| RF12, RN07 · alunos por disciplina | `ProfessorIntegracaoTest` |
| RN10 · exclusões protegidas e exclusão de aluno em cascata | `SecretariaIntegracaoTest$Exclusoes` |
| RF13, RN11, US16 · recuperação de senha | `RecuperacaoSenhaTest`, `RecuperacaoSenhaIntegracaoTest` |
| Diagramas e documentação | `AlinhamentoDocumentacaoRegressaoTest` |
| Todos os casos de uso em sequência | `FluxoCompletoRegressaoTest` |

### Defeitos encontrados pelos testes

| Defeito | Teste que encontrou | Correção |
| :--- | :--- | :--- |
| A mensagem de bloqueio dizia "6 min" para um bloqueio de 5 | `TentativasLoginTest` | corrigido no commit `test: add unit, integration, regression and frontend tests` |
| O `expiraEm` do login tinha frações de segundo que o token não tem | `TokenServiceTest` | mesmo commit |
| Com matrículas simultâneas do mesmo aluno, a cobrança podia ficar com uma disciplina desfeita | `BugsCorrigidosRegressaoTest.corridaDoMesmoAluno` (invariantes) | trava por aluno e semestre no `CobrancaService`, no mesmo commit |

### Testes End-to-End (E2E)

O projeto não tem testes E2E automatizados no navegador. O caminho de ponta a ponta é coberto pelos testes de integração, que sobem a API inteira com o Spring Security e um MongoDB em memória, e pelo `FluxoCompletoRegressaoTest`, que percorre um semestre completo (UC01 a UC17). Pela interface, siga o roteiro manual abaixo.

#### Roteiro manual com os dados de demonstração

1. Entre como `ana.souza`: ela já tem 3 obrigatórias e 1 optativa em 2027/1. Tente uma 5ª obrigatória (recusada) e veja o valor em **Minhas matrículas**.
2. Cancele uma matrícula e veja a vaga voltar para a turma e a cobrança mudar.
3. Entre como `secretaria`, abra **Turmas** e depois **Períodos > Encerrar agora**: as turmas com menos de 3 alunos são canceladas e as matrículas delas passam a "Disciplina cancelada".
4. Entre como `carlos.menezes` e veja os alunos de cada turma dele.

---

## 🔗 Documentações utilizadas

* 📖 **Biblioteca (front-end):** [Documentação oficial do **React**](https://react.dev/reference/react)
* 📖 **Build tool (front-end):** [Guia de configuração do **Vite**](https://vitejs.dev/config/)
* 📖 **Estilização:** [Documentação do **Tailwind CSS**](https://tailwindcss.com/docs)
* 📖 **Framework (back-end):** [Documentação oficial do **Spring Boot**](https://docs.spring.io/spring-boot/index.html)
* 📖 **Segurança:** [**Spring Security** · OAuth2 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
* 📖 **Banco de dados:** [**Spring Data MongoDB**](https://docs.spring.io/spring-data/mongodb/reference/) e [**MongoDB Atlas**](https://www.mongodb.com/docs/atlas/)
* 📖 **Diagramas:** [**PlantUML**](https://plantuml.com/)
* 📖 **Testes:** [**JUnit 5**](https://junit.org/junit5/docs/current/user-guide/), [**Spring Boot Testing**](https://docs.spring.io/spring-boot/reference/testing/index.html), [**Spring Security Test**](https://docs.spring.io/spring-security/reference/servlet/test/index.html), [**mongo-java-server**](https://github.com/bwaldvogel/mongo-java-server) e [**Vitest**](https://vitest.dev/)
* 📖 **Guia de estilo:** [**Conventional Commits**](https://www.conventionalcommits.org/en/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 📤 Gmail |
|---------|----------|-----------------|-----------|
| Larissa Cravo | <div align="center"><img src="https://github.com/L4r1ss4Cr4v0.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/L4r1ss4Cr4v0"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:larissacravoccamara@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

---

## 🤝 Contribuição

1.  Faça um `fork` do projeto.
2.  Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3.  Faça commit das mudanças (`git commit -m 'feat: add feature X'`), seguindo os [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).
4.  Faça o `push` para a branch (`git push origin feature/minha-feature`).
5.  Abra um **Pull Request (PR)**.

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional, estrutura acadêmica e fomento à inovação e boas práticas de engenharia.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pela orientação na disciplina e pelos ensinamentos sobre **Arquitetura de Software** e **Padrões de Projeto**.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](LICENSE)**.

---
