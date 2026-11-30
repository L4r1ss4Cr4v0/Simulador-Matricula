import { NOME_PERFIL, usuarioLogado } from "../api";
import { PageHeader } from "../components/ui";

export function Inicio() {
  const usuario = usuarioLogado()!;
  return (
    <PageHeader
      title={`Olá, ${usuario.nome.split(" ")[0]}`}
      subtitle={`Você entrou como ${NOME_PERFIL[usuario.perfil].toLowerCase()}.`}
    />
  );
}
