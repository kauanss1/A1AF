import type { LucideIcon } from "lucide-react";

interface StepCardProps {
  numero: string;
  titulo: string;
  descricao: string;
  Icon: LucideIcon;
}

export default function StepCard({ numero, titulo, descricao, Icon }: StepCardProps) {
  return (
    <article className="relative rounded-2xl border border-white/10 bg-white/[0.035] p-5 transition hover:border-brand-400/30 hover:bg-white/[0.055] sm:p-6">
      <div className="flex items-start justify-between">
        <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-500/10 text-brand-400 ring-1 ring-brand-400/20">
          <Icon size={20} aria-hidden="true" />
        </span>
        <span className="font-display text-sm font-bold tracking-widest text-slate-500">{numero}</span>
      </div>
      <h3 className="mt-6 font-display text-lg font-bold text-white">{titulo}</h3>
      <p className="mt-2 text-sm leading-6 text-slate-400">{descricao}</p>
    </article>
  );
}
