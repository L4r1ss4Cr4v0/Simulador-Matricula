import { useEffect, useState, type FormEvent } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { api, AREA, usuarioLogado } from "../api";
import { AuthLayout } from "../components/AuthLayout";
import { Button, Field, Input, Notice } from "../components/ui";

const ESPERA_REENVIO = 60;

export function RecuperarSenha() {
  const navigate = useNavigate();
  const [etapa, setEtapa] = useState<"pedir" | "redefinir">("pedir");
  const [identificacao, setIdentificacao] = useState("");
  const [codigo, setCodigo] = useState("");
  const [senha, setSenha] = useState("");
  const [confirmacao, setConfirmacao] = useState("");
  const [aviso, setAviso] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [espera, setEspera] = useState(0);

  useEffect(() => {
    if (espera <= 0) return;
    const t = setTimeout(() => setEspera((s) => s - 1), 1000);
    return () => clearTimeout(t);
  }, [espera]);

  const logado = usuarioLogado();
  if (logado) return <Navigate to={AREA[logado.perfil]} replace />;

  const pedirCodigo = async (e?: FormEvent) => {
    e?.preventDefault();
    setErro("");
    setEnviando(true);
    try {
      const r = await api.esqueciSenha(identificacao.trim());
      setAviso(r.message);
      setEtapa("redefinir");
      setEspera(ESPERA_REENVIO);
    } catch (err) {
      setErro((err as Error).message);
    }
    setEnviando(false);
  };

  const redefinir = async (e: FormEvent) => {
    e.preventDefault();
    setErro("");
    if (senha !== confirmacao) {
      setErro("A confirmação não é igual à nova senha.");
      return;
    }
    setEnviando(true);
    try {
      const r = await api.redefinirSenha(identificacao.trim(), codigo.trim(), senha);
      navigate("/login", { replace: true, state: { aviso: r.message } });
    } catch (err) {
      setErro((err as Error).message);
      setEnviando(false);
    }
  };

  return (
    <AuthLayout
      titulo="Redefinir senha"
      subtitulo={
        etapa === "pedir"
          ? "Informe seu usuário ou o e-mail cadastrado na UTM. Vamos enviar um código de 6 números para o seu e-mail."
          : "Digite o código que enviamos para o seu e-mail e escolha uma nova senha."
      }
    >
      {etapa === "pedir" ? (
        <form onSubmit={pedirCodigo} className="flex flex-col gap-5">
          <Field label="Usuário ou e-mail">
            <Input
              id="recuperar-identificacao"
              placeholder="ana.souza ou ana.souza@utm.edu.br"
              autoComplete="username"
              required
              value={identificacao}
              onChange={(e) => setIdentificacao(e.target.value)}
            />
          </Field>
          {erro && <Notice tone="danger">{erro}</Notice>}
          <Button type="submit" block size="lg" className="mt-2" disabled={enviando}>
            {enviando ? "Enviando…" : "Enviar código"}
          </Button>
          <Link to="/login" className="text-sm text-muted underline-offset-4 hover:text-ink hover:underline">
            Voltar para o login
          </Link>
        </form>
      ) : (
        <form onSubmit={redefinir} className="flex flex-col gap-5">
          {aviso && <Notice tone="info">{aviso}</Notice>}
          <Field label="Código recebido por e-mail">
            <Input
              id="recuperar-codigo"
              inputMode="numeric"
              autoComplete="one-time-code"
              pattern="\d{6}"
              maxLength={6}
              placeholder="000000"
              required
              className="text-center text-[22px] tracking-[0.4em]"
              value={codigo}
              onChange={(e) => setCodigo(e.target.value.replace(/\D/g, ""))}
            />
          </Field>
          <Field label="Nova senha">
            <Input
              id="recuperar-senha"
              type="password"
              autoComplete="new-password"
              required
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
            />
          </Field>
          <Field label="Confirme a nova senha">
            <Input
              id="recuperar-confirmacao"
              type="password"
              autoComplete="new-password"
              required
              value={confirmacao}
              onChange={(e) => setConfirmacao(e.target.value)}
            />
          </Field>
          <p className="-mt-2 text-[13px] text-muted">Pelo menos 8 caracteres, com letras e números.</p>
          {erro && <Notice tone="danger">{erro}</Notice>}
          <Button type="submit" block size="lg" disabled={enviando}>
            {enviando ? "Salvando…" : "Redefinir senha"}
          </Button>
          <div className="flex items-center justify-between text-sm">
            <button
              type="button"
              className="text-primary underline-offset-4 enabled:hover:underline disabled:text-muted"
              disabled={espera > 0 || enviando}
              onClick={() => pedirCodigo()}
            >
              {espera > 0 ? `Reenviar código em ${espera}s` : "Reenviar código"}
            </button>
            <Link to="/login" className="text-muted underline-offset-4 hover:text-ink hover:underline">
              Voltar para o login
            </Link>
          </div>
        </form>
      )}
    </AuthLayout>
  );
}
