import { AtSign, Clock3, Droplets, MapPin, MessagesSquare, Phone } from "lucide-react";

export default function Footer() {
  return (
    <footer id="contato" className="border-t border-white/[0.08] bg-ink-950">
      <div className="mx-auto grid max-w-7xl gap-10 px-4 py-12 sm:px-6 md:grid-cols-2 lg:grid-cols-[1.3fr_1fr_1fr_1fr] lg:px-8">
        <div>
          <a href="#inicio" className="inline-flex items-center gap-2.5">
            <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-600/20 text-brand-400">
              <Droplets size={18} aria-hidden="true" />
            </span>
            <span className="font-display text-sm font-extrabold">A1A CAR WASH</span>
          </a>
          <p className="mt-4 max-w-xs text-sm leading-6 text-slate-400">
            Brilho, cuidado e atenção em cada detalhe. Seu carro em boas mãos.
          </p>
        </div>

        <div>
          <h2 className="text-sm font-bold text-white">Fale com a gente</h2>
          <ul className="mt-4 space-y-3 text-sm text-slate-400">
            <li className="flex items-center gap-2.5"><MapPin size={16} className="text-brand-400" aria-hidden="true" /> Paracatu - MG</li>
            <li className="flex items-center gap-2.5"><Phone size={16} className="text-brand-400" aria-hidden="true" /> Atendimento na unidade</li>
          </ul>
        </div>

        <div>
          <h2 className="text-sm font-bold text-white">Funcionamento</h2>
          <p className="mt-4 flex items-start gap-2.5 text-sm leading-6 text-slate-400">
            <Clock3 size={16} className="mt-0.5 shrink-0 text-brand-400" aria-hidden="true" />
            Consulte os horários disponíveis no momento do agendamento.
          </p>
        </div>

        <div>
          <h2 className="text-sm font-bold text-white">Acompanhe</h2>
          <div className="mt-4 flex gap-2">
            <a href="https://instagram.com" target="_blank" rel="noreferrer" aria-label="Instagram"
              className="flex h-10 w-10 items-center justify-center rounded-xl border border-white/10 text-slate-300 transition hover:border-brand-400/40 hover:text-brand-400">
              <AtSign size={18} aria-hidden="true" />
            </a>
            <a href="https://facebook.com" target="_blank" rel="noreferrer" aria-label="Facebook"
              className="flex h-10 w-10 items-center justify-center rounded-xl border border-white/10 text-slate-300 transition hover:border-brand-400/40 hover:text-brand-400">
              <MessagesSquare size={18} aria-hidden="true" />
            </a>
          </div>
        </div>
      </div>
      <div className="border-t border-white/[0.08]">
        <div className="mx-auto flex max-w-7xl flex-col gap-2 px-4 py-5 text-xs text-slate-500 sm:px-6 md:flex-row md:items-center md:justify-between lg:px-8">
          <p>© {new Date().getFullYear()} A1A Car Wash. Todos os direitos reservados.</p>
          <p>Projeto acadêmico - IFTM Campus Paracatu</p>
        </div>
      </div>
    </footer>
  );
}
