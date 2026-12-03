import { Navigate, Route, Routes } from "react-router-dom";
import { AREA, usuarioLogado } from "./api";
import { Layout } from "./components/Layout";
import { Login } from "./pages/Login";
import { RecuperarSenha } from "./pages/RecuperarSenha";
import { Painel } from "./pages/secretaria/Painel";
import { Cursos } from "./pages/secretaria/Cursos";
import { Pessoas } from "./pages/secretaria/Pessoas";
import { Periodos } from "./pages/secretaria/Periodos";
import { Curriculos } from "./pages/secretaria/Curriculos";
import { Cobrancas } from "./pages/secretaria/Cobrancas";
import { Turmas } from "./pages/secretaria/Turmas";
import { MinhasTurmas } from "./pages/professor/MinhasTurmas";
import { DisciplinaAluno } from "./pages/aluno/Disciplina";
import { Financeiro } from "./pages/aluno/Financeiro";
import { InicioAluno } from "./pages/aluno/Inicio";
import { Matricula } from "./pages/aluno/Matricula";
import { MinhasMatriculas } from "./pages/aluno/MinhasMatriculas";

function Raiz() {
  const u = usuarioLogado();
  return <Navigate to={u ? AREA[u.perfil] : "/login"} replace />;
}

export function App() {
  return (
    <Routes>
      <Route path="/" element={<Raiz />} />
      <Route path="/login" element={<Login />} />
      <Route path="/recuperar-senha" element={<RecuperarSenha />} />
      <Route
        path="/secretaria"
        element={
          <Layout perfil="SECRETARIA">
            <Painel />
          </Layout>
        }
      />
      <Route
        path="/secretaria/cursos"
        element={
          <Layout perfil="SECRETARIA">
            <Cursos />
          </Layout>
        }
      />
      <Route
        path="/secretaria/pessoas"
        element={
          <Layout perfil="SECRETARIA">
            <Pessoas />
          </Layout>
        }
      />
      <Route
        path="/secretaria/periodos"
        element={
          <Layout perfil="SECRETARIA">
            <Periodos />
          </Layout>
        }
      />
      <Route
        path="/secretaria/curriculos"
        element={
          <Layout perfil="SECRETARIA">
            <Curriculos />
          </Layout>
        }
      />
      <Route
        path="/secretaria/turmas"
        element={
          <Layout perfil="SECRETARIA">
            <Turmas />
          </Layout>
        }
      />
      <Route
        path="/secretaria/cobrancas"
        element={
          <Layout perfil="SECRETARIA">
            <Cobrancas />
          </Layout>
        }
      />
      <Route
        path="/aluno"
        element={
          <Layout perfil="ALUNO">
            <InicioAluno />
          </Layout>
        }
      />
      <Route
        path="/aluno/disciplinas/:turmaId"
        element={
          <Layout perfil="ALUNO">
            <DisciplinaAluno />
          </Layout>
        }
      />
      <Route
        path="/aluno/financeiro"
        element={
          <Layout perfil="ALUNO">
            <Financeiro />
          </Layout>
        }
      />
      <Route
        path="/aluno/matricula"
        element={
          <Layout perfil="ALUNO">
            <Matricula />
          </Layout>
        }
      />
      <Route
        path="/aluno/matriculas"
        element={
          <Layout perfil="ALUNO">
            <MinhasMatriculas />
          </Layout>
        }
      />
      <Route
        path="/professor"
        element={
          <Layout perfil="PROFESSOR">
            <MinhasTurmas />
          </Layout>
        }
      />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
