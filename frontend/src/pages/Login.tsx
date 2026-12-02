import { useState, type FormEvent } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { api, AREA, salvarSessao, usuarioLogado } from "../api";
import { AuthLayout, CampoIcone } from "../components/AuthLayout";
import { Icon } from "../components/Icon";
import { Button, Input, Notice } from "../components/ui";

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
    <AuthLayout titulo="Login">
      <form onSubmit={entrar} className="flex flex-col gap-3">
        {aviso && <Notice tone="success">{aviso}</Notice>}
        <CampoIcone icone={<Icon name="user" size={18} />}>
          <Input
            id="login-usuario"
            aria-label="Usuário"
            placeholder="Usuário"
            autoComplete="username"
            required
            value={login}
            onChange={(e) => setLogin(e.target.value)}
          />
        </CampoIcone>
        <CampoIcone icone={<Icon name="lock" size={18} />}>
          <Input
            id="login-senha"
            type="password"
            aria-label="Senha"
            placeholder="Senha"
            autoComplete="current-password"
            required
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
          />
        </CampoIcone>
        <Link to="/recuperar-senha" className="-mt-0.5 self-end text-[13px] text-primary underline-offset-4 hover:underline">
          Esqueceu a senha?
        </Link>
        {erro && <Notice tone="danger">{erro}</Notice>}
        <Button type="submit" block className="mt-3 h-11 text-[12px] tracking-[0.22em] uppercase" disabled={enviando}>
          {enviando ? "Entrando…" : "Entrar"}
        </Button>
      </form>
    </AuthLayout>
  );
}
