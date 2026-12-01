import { useState, type FormEvent } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { api, AREA, salvarSessao, usuarioLogado } from "../api";
import { AuthLayout } from "../components/AuthLayout";
import { Button, Field, Input, Notice } from "../components/ui";

export function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const aviso = (location.state as { aviso?: string } | null)?.aviso;
  const [login, setLogin] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  const logado = usuarioLogado();
  if (logado) return <Navigate to={AREA[logado.perfil]} replace />;

  const entrar = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const s = await api.login(login.trim(), senha);
      salvarSessao(s);
      navigate(AREA[s.usuario.perfil], { replace: true });
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  return (
    <AuthLayout
      titulo="Sua matrícula, do currículo à sala de aula."
      subtitulo="Alunos, professores e secretaria da Universidade Thales de Mileto entram com o usuário e a senha cadastrados pela UTM."
    >
      <form onSubmit={entrar} className="flex flex-col gap-5">
        {aviso && <Notice tone="success">{aviso}</Notice>}
        <Field label="Usuário">
          <Input
            id="login-usuario"
            placeholder="ana.souza"
            autoComplete="username"
            required
            value={login}
            onChange={(e) => setLogin(e.target.value)}
          />
        </Field>
        <Field label="Senha">
          <Input
            id="login-senha"
            type="password"
            placeholder="••••••••"
            autoComplete="current-password"
            required
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
          />
        </Field>
        <Link to="/recuperar-senha" className="-mt-2 self-end text-sm text-primary underline-offset-4 hover:underline">
          Esqueceu a senha?
        </Link>
        {erro && <Notice tone="danger">{erro}</Notice>}
        <Button type="submit" block size="lg" className="mt-2" disabled={enviando}>
          {enviando ? "Entrando…" : "Entrar"}
        </Button>
      </form>
    </AuthLayout>
  );
}
