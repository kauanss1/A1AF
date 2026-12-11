import type { StatusOS } from "../types";

interface StatusBadgeProps {
  status: StatusOS;
}

const estilos: Record<StatusOS, string> = {
  AGUARDANDO: "border-amber-400/20 bg-amber-400/10 text-amber-300",
  EM_LAVAGEM: "border-blue-400/20 bg-blue-400/10 text-blue-300",
  PRONTO: "border-emerald-400/20 bg-emerald-400/10 text-emerald-300",
  FINALIZADO: "border-slate-400/20 bg-slate-400/10 text-slate-300",
  CANCELADO: "border-red-400/20 bg-red-400/10 text-red-300"
};

const nomes: Record<StatusOS, string> = {
  AGUARDANDO: "Aguardando",
  EM_LAVAGEM: "Em lavagem",
  PRONTO: "Pronto",
  FINALIZADO: "Finalizado",
  CANCELADO: "Cancelado"
};

export default function StatusBadge({ status }: StatusBadgeProps) {
  return (
    <span className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-xs font-semibold ${estilos[status]}`}>
      <span className="h-1.5 w-1.5 rounded-full bg-current" aria-hidden="true" />
      {nomes[status]}
    </span>
  );
}
