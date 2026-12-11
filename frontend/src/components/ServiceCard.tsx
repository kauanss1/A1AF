import type { LucideIcon } from "lucide-react";
import { Clock3, Sparkles } from "lucide-react";
import type { TipoServico } from "../types";

interface ServiceCardProps {
  servico: TipoServico;
  resumo: string;
  detalhes: string;
  Icon: LucideIcon;
  imagem?: {
    src: string;
    alt: string;
  };
}

const moeda = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL"
});

export default function ServiceCard({ servico, resumo, detalhes, Icon, imagem }: ServiceCardProps) {
  return (
    <article tabIndex={0} className="group relative isolate flex min-h-[330px] flex-col overflow-hidden rounded-2xl border border-white/10 bg-ink-850 shadow-card transition duration-300 hover:-translate-y-1 hover:border-brand-400/30 hover:shadow-glow focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-400">
      {imagem && (
        <>
          <img src={imagem.src} alt={imagem.alt} width={680} height={420} loading="lazy"
            className="absolute inset-0 -z-20 h-full w-full object-cover transition duration-300 group-hover:scale-105" />
          <div aria-hidden="true" className="absolute inset-0 -z-10 bg-gradient-to-t from-ink-950 via-ink-950/65 to-ink-950/15" />
        </>
      )}
      {!imagem && <div aria-hidden="true" className="absolute inset-0 -z-10 bg-blue-glow opacity-70" />}
      <div className="flex flex-1 flex-col p-6 sm:p-7">
        <span className="mb-12 flex h-12 w-12 items-center justify-center rounded-2xl border border-brand-400/20 bg-brand-500/10 text-brand-400">
          <Icon size={22} strokeWidth={1.8} aria-hidden="true" />
        </span>
        <div className="mt-auto">
          <div className="mb-2 flex items-center gap-2 text-xs font-semibold uppercase tracking-[0.16em] text-brand-400">
            <Sparkles size={14} aria-hidden="true" /> A1A Care
          </div>
          <h3 className="font-display text-xl font-bold text-white">{servico.descricao}</h3>
          <div className="mt-2 min-h-[72px] max-w-sm">
            <p className="text-sm leading-6 text-slate-300 group-hover:hidden group-focus-visible:hidden">{resumo}</p>
            <p className="hidden text-sm leading-6 text-slate-200 group-hover:block group-focus-visible:block">{detalhes}</p>
          </div>
          <div className="mt-5 flex flex-wrap items-end justify-between gap-3 border-t border-white/15 pt-4">
            <span className="inline-flex items-center gap-1.5 text-xs text-slate-300">
              <Clock3 size={14} aria-hidden="true" /> {servico.duracaoMin} min
            </span>
            <span className="text-right">
              <span className="block text-[10px] uppercase tracking-wider text-slate-400">A partir de</span>
              <span className="font-display text-lg font-bold text-white">{moeda.format(servico.precoBase)}</span>
            </span>
          </div>
        </div>
      </div>
    </article>
  );
}
