import { ArrowDown, ArrowRight, CalendarCheck2, CreditCard, Sparkles } from "lucide-react";
import heroImage from "../assets/images/hero-bmw.webp";
import Button from "./Button";
import Reveal from "./Reveal";
import { homeForRole, useAuth } from "../auth/AuthContext";

const highlights = [
  { icon: Sparkles, title: "4 serviços", detail: "para cuidar do seu carro" },
  { icon: CalendarCheck2, title: "Online", detail: "agendamento simples" },
  { icon: CreditCard, title: "Pix e cartão", detail: "pagamento facilitado" }
];

export default function Hero() {
  const { user } = useAuth();
  const destinoConta = user ? homeForRole(user.perfil) : "/login";

  return (
    <section id="inicio" className="relative isolate flex min-h-[760px] items-center overflow-hidden bg-ink-950 pt-24 sm:min-h-[820px]">
      <img
        src={heroImage}
        alt="BMW preta vista de frente, com os faróis acesos em um fundo escuro"
        width={1440}
        height={600}
        fetchPriority="high"
        className="absolute inset-0 -z-20 h-full w-full object-cover object-[68%_center]"
      />
      <div aria-hidden="true" className="absolute inset-0 -z-10 bg-[linear-gradient(90deg,#05070b_0%,rgba(5,7,11,0.96)_23%,rgba(5,7,11,0.72)_48%,rgba(5,7,11,0.2)_100%)]" />
      <div aria-hidden="true" className="absolute inset-0 -z-10 bg-gradient-to-t from-ink-950 via-transparent to-ink-950/15" />

      <div className="mx-auto grid w-full max-w-7xl items-center gap-12 px-4 pb-20 pt-16 sm:px-6 lg:grid-cols-[minmax(0,1.05fr)_minmax(280px,0.75fr)] lg:px-8 lg:pb-24">
        <Reveal className="max-w-2xl">
          <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-brand-400/25 bg-brand-500/10 px-3.5 py-2 text-xs font-semibold tracking-wide text-brand-400">
            <span className="h-1.5 w-1.5 rounded-full bg-brand-400 shadow-[0_0_10px_#38bdf8]" />
            CUIDADO AUTOMOTIVO EM PARACATU
          </div>
          <h1 className="font-display text-5xl font-extrabold leading-[1.05] tracking-tight text-white sm:text-6xl lg:text-7xl">
            Seu carro merece <span className="text-brand-400">brilhar.</span>
          </h1>
          <p className="mt-6 max-w-xl text-base leading-7 text-slate-300 sm:text-lg sm:leading-8">
            Mais que uma lavagem: cuidado nos detalhes, tecnologia e aquele acabamento que faz você olhar duas vezes.
          </p>
          <div className="mt-8 flex flex-col gap-3 sm:flex-row">
            <Button to={destinoConta} className="group">
              {user ? "Minha área" : "Agendar agora"}
              <ArrowRight size={17} className="transition group-hover:translate-x-1" aria-hidden="true" />
            </Button>
            <Button href="#servicos" variant="secondary">
              Conhecer serviços <ArrowDown size={16} aria-hidden="true" />
            </Button>
          </div>

          <div className="mt-12 grid grid-cols-1 gap-4 border-t border-white/10 pt-7 sm:grid-cols-3 sm:gap-3">
            {highlights.map(({ icon: Icon, title, detail }) => (
              <div key={title} className="flex items-center gap-3">
                <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-white/10 bg-white/[0.05] text-brand-400">
                  <Icon size={18} aria-hidden="true" />
                </span>
                <span>
                  <span className="block text-sm font-bold text-white">{title}</span>
                  <span className="mt-0.5 block text-xs text-slate-400">{detail}</span>
                </span>
              </div>
            ))}
          </div>
        </Reveal>

        <div aria-hidden="true" className="hidden lg:block" />
      </div>
    </section>
  );
}
