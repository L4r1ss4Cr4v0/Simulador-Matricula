import { useState } from "react";
import type {
  ButtonHTMLAttributes,
  InputHTMLAttributes,
  ReactNode,
  SelectHTMLAttributes,
  TextareaHTMLAttributes,
} from "react";
import { Icon, type IconName } from "./Icon";

const VARIANTES = {
  primary: "bg-primary text-white hover:bg-primary-600",
  dark: "bg-verde text-white hover:bg-verde-escuro",
  outline: "border border-line bg-white hover:border-ink",
  success: "bg-verde text-white hover:bg-verde-escuro",
  danger: "border border-line bg-white text-bad hover:border-bad",
  ghost: "text-ink underline-offset-4 hover:underline",
};

export function Button({
  variant = "primary",
  size = "md",
  block,
  className = "",
  ...props
}: ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: keyof typeof VARIANTES;
  size?: "sm" | "md" | "lg";
  block?: boolean;
}) {
  const tamanho =
    size === "sm"
      ? "h-9 px-3.5 text-[13px]"
      : size === "lg"
        ? "h-12 px-6 text-[15px]"
        : "h-11 px-5 text-[15px]";
  return (
    <button
      type="button"
      {...props}
      className={`inline-flex items-center justify-center gap-2 rounded-[3px] font-medium tracking-wide whitespace-nowrap transition disabled:cursor-not-allowed disabled:opacity-50 ${tamanho} ${VARIANTES[variant]} ${block ? "w-full" : ""} ${className}`}
    />
  );
}

export function IconButton({
  icon,
  className = "",
  ...props
}: ButtonHTMLAttributes<HTMLButtonElement> & { icon: IconName }) {
  return (
    <button
      type="button"
      {...props}
      className={`grid h-9 w-9 place-items-center rounded-[3px] border border-line bg-white text-ink transition hover:border-primary hover:text-primary ${className}`}
    >
      <Icon name={icon} size={16} />
    </button>
  );
}

const caixa =
  "h-11 w-full rounded-[3px] border border-line bg-white px-3.5 text-[15px] outline-none transition placeholder:text-[#a9a6a1] focus:border-primary";

export function Field({
  label,
  children,
  className = "",
}: {
  label: string;
  children: ReactNode;
  className?: string;
}) {
  return (
    <label className={`flex min-w-0 flex-col gap-1.5 ${className}`}>
      <span className="text-[13px] text-muted">{label}</span>
      {children}
    </label>
  );
}

export function Input({
  className = "",
  ...props
}: InputHTMLAttributes<HTMLInputElement>) {
  return <input {...props} className={`${caixa} ${className}`} />;
}

export function Select({
  className = "",
  ...props
}: SelectHTMLAttributes<HTMLSelectElement>) {
  return (
    <select {...props} className={`${caixa} cursor-pointer ${className}`} />
  );
}

export function TextArea({
  className = "",
  ...props
}: TextareaHTMLAttributes<HTMLTextAreaElement>) {
  return (
    <textarea
      {...props}
      className={`${caixa} h-auto min-h-24 py-3 leading-relaxed ${className}`}
    />
  );
}

export function Notice({
  tone = "info",
  children,
}: {
  tone?: "info" | "danger" | "success" | "warning";
  children: ReactNode;
}) {
  const cor = {
    info: "border-verde text-verde",
    danger: "border-bad text-bad",
    success: "border-ok text-ok",
    warning: "border-warn text-warn",
  }[tone];
  return (
    <div
      role={tone === "danger" ? "alert" : undefined}
      className={`border-l-2 py-1 pl-3.5 text-[13px] leading-relaxed ${cor}`}
    >
      {children}
    </div>
  );
}

export function Seg<T extends string>({
  value,
  options,
  onChange,
}: {
  value: T;
  options: [T, string][];
  onChange: (v: T) => void;
}) {
  return (
    <div className="inline-flex flex-wrap gap-7 border-b border-line">
      {options.map(([v, rotulo]) => (
        <button
          key={v}
          type="button"
          onClick={() => onChange(v)}
          className={`-mb-px h-10 border-b-2 text-[12px] tracking-[0.14em] whitespace-nowrap uppercase transition ${
            v === value
              ? "border-primary text-primary"
              : "border-transparent text-muted hover:text-ink"
          }`}
        >
          {rotulo}
        </button>
      ))}
    </div>
  );
}

export function Card({
  children,
  className = "",
}: {
  children: ReactNode;
  className?: string;
}) {
  return (
    <div className={`rounded-[4px] border border-line bg-white ${className}`}>
      {children}
    </div>
  );
}

export function PageHeader({
  title,
  subtitle,
  actions,
}: {
  title: string;
  subtitle?: string;
  actions?: ReactNode;
}) {
  return (
    <div className="flex flex-wrap items-end justify-between gap-4 border-b border-line pb-5">
      <div className="max-w-[680px]">
        <h1 className="font-display text-[30px] leading-tight font-extrabold tracking-[-0.02em] text-ink">
          {title}
        </h1>
        {subtitle && <p className="mt-1 text-[15px] text-muted">{subtitle}</p>}
      </div>
      {actions && (
        <div className="flex flex-wrap items-center gap-2.5">{actions}</div>
      )}
    </div>
  );
}

export function Pill({
  children,
  className = "",
}: {
  children: ReactNode;
  className?: string;
}) {
  return (
    <span
      className={`inline-flex h-6 items-center gap-1.5 rounded-full px-2.5 text-[12px] font-medium whitespace-nowrap ${className}`}
    >
      {children}
    </span>
  );
}

export function Avatar({
  nome,
  id = 0,
  size = 36,
}: {
  nome: string;
  id?: string | number;
  size?: number;
}) {
  const iniciais = nome
    .split(" ")
    .filter(Boolean)
    .map((p) => p[0])
    .slice(0, 2)
    .join("")
    .toUpperCase();
  return (
    <span
      className="inline-grid shrink-0 place-items-center rounded-full border border-line bg-white font-medium text-ink"
      data-id={id}
      style={{ width: size, height: size, fontSize: size * 0.34 }}
    >
      {iniciais}
    </span>
  );
}

export function InfoStrip({
  items,
  cols = 3,
}: {
  items: [IconName, string, ReactNode][];
  cols?: number;
}) {
  return (
    <div
      className="grid border-t border-line"
      style={{ gridTemplateColumns: `repeat(${cols}, minmax(0, 1fr))` }}
    >
      {items.map(([, rotulo, valor], n) => (
        <div
          key={rotulo}
          className={`min-w-0 py-3.5 ${n % cols ? "border-l border-line pl-4" : ""} ${n % cols === cols - 1 ? "" : "pr-4"} ${n >= cols ? "border-t border-line" : ""}`}
        >
          <div className="flex items-center gap-1.5 text-[11px] tracking-wider text-muted uppercase">
            {rotulo}
          </div>
          <div className="mt-1 text-[15px]">{valor}</div>
        </div>
      ))}
    </div>
  );
}

export function Loading({ texto = "Carregando…" }: { texto?: string }) {
  return (
    <div className="grid place-items-center py-20 text-sm text-muted">
      {texto}
    </div>
  );
}

export function Empty({ children }: { children: ReactNode }) {
  return (
    <div className="rounded-[4px] border border-dashed border-[#d9d2c8] bg-white px-5 py-8 text-center text-sm text-muted">
      {children}
    </div>
  );
}

export function Modal({
  title,
  subtitle,
  onClose,
  children,
  footer,
  width = 560,
}: {
  title: string;
  subtitle?: string;
  onClose: () => void;
  children: ReactNode;
  footer?: ReactNode;
  width?: number;
}) {
  return (
    <div
      className="fixed inset-0 z-50 grid place-items-center overflow-y-auto bg-vinho-escuro/70 p-6"
      onMouseDown={onClose}
    >
      <div
        className="w-full overflow-hidden rounded-[4px] border-t-[3px] border-primary bg-white"
        style={{ maxWidth: width }}
        onMouseDown={(e) => e.stopPropagation()}
        role="dialog"
        aria-label={title}
      >
        <div className="flex items-start justify-between gap-4 border-b border-line px-7 py-5">
          <div>
            <h2 className="font-display text-[19px] leading-tight font-extrabold tracking-tight">{title}</h2>
            {subtitle && (
              <p className="mt-0.5 text-[13px] text-muted">{subtitle}</p>
            )}
          </div>
          <IconButton icon="x" onClick={onClose} aria-label="Fechar" />
        </div>
        <div className="px-7 py-6">{children}</div>
        {footer && (
          <div className="flex justify-end gap-2.5 border-t border-line px-7 py-4">
            {footer}
          </div>
        )}
      </div>
    </div>
  );
}

export function Tabela({
  colunas,
  children,
}: {
  colunas: (string | [string, string])[];
  children: ReactNode;
}) {
  return (
    <div className="overflow-x-auto rounded-[4px] border border-line bg-white">
      <table className="w-full min-w-[640px] border-collapse text-left text-sm">
        <thead className="border-b border-line text-[11px] tracking-wider text-muted uppercase">
          <tr>
            {colunas.map((c) => {
              const [rotulo, classe] = typeof c === "string" ? [c, ""] : c;
              return (
                <th key={rotulo} className={`px-4 py-3 font-medium ${classe}`}>
                  {rotulo}
                </th>
              );
            })}
          </tr>
        </thead>
        <tbody className="divide-y divide-line">{children}</tbody>
      </table>
    </div>
  );
}

export function Td({
  children,
  className = "",
}: {
  children?: ReactNode;
  className?: string;
}) {
  return <td className={`px-4 py-3 align-middle ${className}`}>{children}</td>;
}

export function Busca({
  valor,
  onChange,
  placeholder,
}: {
  valor: string;
  onChange: (v: string) => void;
  placeholder: string;
}) {
  return (
    <div className="flex h-11 w-[260px] max-w-full items-center gap-2.5 rounded-[3px] border border-line bg-white px-3.5 text-muted focus-within:border-primary">
      <Icon name="search" size={17} />
      <input
        className="w-full bg-transparent text-sm text-ink outline-none"
        placeholder={placeholder}
        aria-label={placeholder}
        value={valor}
        onChange={(e) => onChange(e.target.value)}
      />
    </div>
  );
}

export function Confirmar({
  titulo,
  texto,
  acao,
  onConfirmar,
  onFechar,
}: {
  titulo: string;
  texto: ReactNode;
  acao: string;
  onConfirmar: () => Promise<void>;
  onFechar: () => void;
}) {
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);
  return (
    <Modal
      title={titulo}
      onClose={onFechar}
      width={460}
      footer={
        <>
          <Button variant="outline" onClick={onFechar}>
            Voltar
          </Button>
          <Button
            variant="danger"
            disabled={enviando}
            onClick={async () => {
              setEnviando(true);
              setErro("");
              try {
                await onConfirmar();
                onFechar();
              } catch (e) {
                setErro((e as Error).message);
                setEnviando(false);
              }
            }}
          >
            {acao}
          </Button>
        </>
      }
    >
      <div className="flex flex-col gap-4 text-[15px]">
        <div>{texto}</div>
        {erro && <Notice tone="danger">{erro}</Notice>}
      </div>
    </Modal>
  );
}

export function StatusTurmaPill({
  status,
  rotulo,
  cor,
}: {
  status: string;
  rotulo: string;
  cor: string;
}) {
  return (
    <Pill className="border border-line">
      <span className="h-1.5 w-1.5 rounded-full" style={{ background: cor }} data-status={status} />
      <span style={{ color: cor }}>{rotulo}</span>
    </Pill>
  );
}

export function Ocupacao({ inscritos, maximo }: { inscritos: number; maximo: number }) {
  const pct = Math.min(100, (inscritos / maximo) * 100);
  return (
    <div className="flex items-center gap-2.5">
      <div
        className="h-1.5 w-24 overflow-hidden rounded-full bg-stage-2"
        role="progressbar"
        aria-valuenow={inscritos}
        aria-valuemax={maximo}
        aria-label="Ocupação da turma"
      >
        <div className="h-full rounded-full bg-verde" style={{ width: `${pct}%` }} />
      </div>
      <span className="text-[13px] whitespace-nowrap tabular-nums">
        {inscritos}/{maximo}
      </span>
    </div>
  );
}
