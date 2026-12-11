import {
  ArrowRight,
  BadgeCheck,
  CarFront,
  Check,
  ClipboardCheck,
  CreditCard,
  Droplets,
  ShieldCheck,
  Sparkles,
  CalendarDays
} from "lucide-react";
import espumaImage from "../assets/images/espuma-neon.jpg";
import rodaImage from "../assets/images/lavagem-roda.jpg";
import detalhamentoImage from "../assets/images/detalhamento.webp";
import ceraImage from "../assets/images/cera.jpg";
import higienizacaoImage from "../assets/images/higienizacao.jpg";
import Footer from "../components/Footer";
import Hero from "../components/Hero";
import Navbar from "../components/Navbar";
import Reveal from "../components/Reveal";
import ServiceCard from "../components/ServiceCard";
import StepCard from "../components/StepCard";
import Button from "../components/Button";
import type { TipoServico } from "../types";
import type { LucideIcon } from "lucide-react";
import { homeForRole, useAuth } from "../auth/AuthContext";

interface ServicoApresentacao {
  servico: TipoServico;
  resumo: string;
  detalhes: string;
  Icon: LucideIcon;
  imagem?: {
    src: string;
    alt: string;
  };
}

const servicos: ServicoApresentacao[] = [
  {
    servico: { id: 1, descricao: "Lavagem simples", precoBase: 40, duracaoMin: 30 },
    resumo: "Limpeza externa cuidadosa para renovar o brilho do dia a dia.",
    detalhes: "Começamos pelo enxágue para soltar a sujeira, limpamos a lataria com shampoo e luva apropriada, cuidamos das rodas e finalizamos com enxágue e secagem.",
    Icon: Droplets,
    imagem: { src: rodaImage, alt: "Jato de água limpando a roda de um carro escuro" }
  },
  {
    servico: { id: 2, descricao: "Lavagem completa", precoBase: 80, duracaoMin: 60 },
    resumo: "Cuidado por dentro e por fora, com atenção a cada acabamento.",
    detalhes: "Além da limpeza externa, aspiramos o interior e limpamos painéis e superfícies, com atenção aos acabamentos e às áreas de contato.",
    Icon: Sparkles,
    imagem: { src: espumaImage, alt: "Carro coberto de espuma em uma baia de lavagem com iluminação azul" }
  },
  {
    servico: { id: 3, descricao: "Aplicação de cera", precoBase: 50, duracaoMin: 40 },
    resumo: "Proteção adicional e acabamento com brilho mais intenso.",
    detalhes: "Com a superfície limpa e seca, aplicamos a cera de maneira uniforme e fazemos o acabamento para realçar o brilho e proteger a pintura.",
    Icon: ShieldCheck,
    imagem: { src: ceraImage, alt: "Profissional aplicando cera e polindo a lataria de um carro preto" }
  },
  {
    servico: { id: 4, descricao: "Higienização", precoBase: 120, duracaoMin: 90 },
    resumo: "Limpeza detalhada para deixar o interior renovado e agradável.",
    detalhes: "Aspiramos bancos, carpetes e cantos internos; limpamos superfícies e áreas de difícil acesso com cuidado aos materiais, sem deixar passar os mínimos detalhes.",
    Icon: BadgeCheck,
    imagem: { src: higienizacaoImage, alt: "Detalhe da higienização do interior de um carro com uma escova" }
  }
];

const etapas = [
  {
    numero: "01",
    titulo: "Escolha o serviço e o horário",
    descricao: "Na sua área de cliente, selecione seu veículo, os serviços desejados e uma data e horário disponíveis.",
    Icon: CalendarDays
  },
  {
    numero: "02",
    titulo: "A equipe confirma",
    descricao: "Depois da confirmação, seu agendamento gera uma Ordem de Serviço e entra na fila de atendimento.",
    Icon: CarFront
  },
  {
    numero: "03",
    titulo: "Cuidamos do seu carro",
    descricao: "Um lavador assume o serviço, realiza a lavagem e atualiza o andamento para você acompanhar.",
    Icon: ClipboardCheck
  },
  {
    numero: "04",
    titulo: "Pague e retire",
    descricao: "Quando o veículo estiver pronto, realize o pagamento por Pix, dinheiro ou cartão e retire seu carro.",
    Icon: CreditCard
  }
];

export default function HomePage() {
  const { user } = useAuth();
  const destinoConta = user ? homeForRole(user.perfil) : "/login";

  return (
    <div className="min-h-screen bg-ink-950 text-white">
      <Navbar />
      <main>
        <Hero />

        <section id="servicos" className="relative overflow-hidden bg-ink-900 py-20 sm:py-28">
          <div aria-hidden="true" className="pointer-events-none absolute -right-40 top-12 h-96 w-96 rounded-full bg-brand-600/10 blur-[120px]" />
          <div className="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
            <Reveal className="mb-10 flex flex-col gap-5 md:mb-12 md:flex-row md:items-end md:justify-between">
              <div>
                <p className="mb-3 text-xs font-bold uppercase tracking-[0.2em] text-brand-400">Cuidado sob medida</p>
                <h2 className="font-display text-3xl font-extrabold tracking-tight text-white sm:text-4xl">
                  Um serviço para cada detalhe.
                </h2>
                <p className="mt-3 max-w-xl text-sm leading-6 text-slate-400 sm:text-base">
                  Da lavagem essencial ao cuidado completo, escolha o que seu carro precisa hoje.
                </p>
                <p className="mt-2 text-xs text-slate-500">
                  Passe o mouse ou foque um serviço para ver como ele é realizado.
                </p>
              </div>
              <span className="inline-flex items-center gap-2 text-sm text-slate-400">
                <Check size={16} className="text-brand-400" aria-hidden="true" />
                Equipe atenta aos detalhes
              </span>
            </Reveal>

            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
              {servicos.map((item) => (
                <Reveal key={item.servico.id}>
                  <ServiceCard {...item} />
                </Reveal>
              ))}
            </div>
            <p className="mt-5 text-xs text-slate-500">
              Valores e durações demonstrativos conforme a tabela de serviços do sistema.
            </p>
          </div>
        </section>

        <section id="como-funciona" className="bg-ink-950 py-20 sm:py-28">
          <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
            <Reveal className="mx-auto mb-12 max-w-2xl text-center">
              <p className="mb-3 text-xs font-bold uppercase tracking-[0.2em] text-brand-400">Agendamento e atendimento</p>
              <h2 className="font-display text-3xl font-extrabold tracking-tight text-white sm:text-4xl">
                Agende sua lavagem. A gente cuida do resto.
              </h2>
              <p className="mt-3 text-sm leading-6 text-slate-400 sm:text-base">
                Veja como reservar um horário e como nossa equipe cuida do seu veículo até a entrega.
              </p>
            </Reveal>
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
              {etapas.map((etapa) => (
                <Reveal key={etapa.numero}>
                  <StepCard {...etapa} />
                </Reveal>
              ))}
            </div>
          </div>
        </section>

        <section id="agendar" className="bg-ink-900 px-4 py-10 sm:px-6 sm:py-14 lg:px-8">
          <Reveal className="mx-auto max-w-7xl">
            <div className="relative isolate min-h-[330px] overflow-hidden rounded-3xl border border-brand-400/20 bg-ink-850 shadow-glow">
              <img src={detalhamentoImage} alt="Profissional aplicando produto de detalhamento em um carro azul"
                width={1920} height={650} loading="lazy"
                className="absolute inset-0 -z-20 h-full w-full object-cover object-center" />
              <div aria-hidden="true" className="absolute inset-0 -z-10 bg-[linear-gradient(90deg,rgba(5,7,11,0.96)_0%,rgba(5,7,11,0.85)_42%,rgba(8,29,60,0.55)_100%)]" />
              <div className="flex min-h-[330px] flex-col items-start justify-center p-7 sm:p-12 lg:max-w-3xl lg:p-16">
                <span className="mb-4 inline-flex items-center gap-2 rounded-full border border-brand-400/25 bg-brand-500/15 px-3 py-1.5 text-xs font-semibold text-sky-200">
                  <CalendarDays size={14} aria-hidden="true" /> HORÁRIO RESERVADO PARA VOCÊ
                </span>
                <h2 className="font-display text-3xl font-extrabold leading-tight text-white sm:text-4xl">
                  Agende com 1 hora de antecedência.
                </h2>
                <p className="mt-4 max-w-xl text-sm leading-6 text-slate-300 sm:text-base">
                  Reserve seu horário com facilidade e deixe o cuidado do seu carro com a nossa equipe.
                </p>
                <Button to={destinoConta} className="mt-7">
                  {user ? "Acessar minha área" : "Encontrar meu horário"}
                  <ArrowRight size={17} aria-hidden="true" />
                </Button>
              </div>
            </div>
          </Reveal>
        </section>

        <section className="bg-ink-950 py-16 sm:py-20">
          <div className="mx-auto flex max-w-7xl flex-col items-start justify-between gap-6 px-4 sm:px-6 md:flex-row md:items-center lg:px-8">
            <div>
              <p className="mb-2 text-xs font-bold uppercase tracking-[0.2em] text-brand-400">Pronto para sentir a diferença?</p>
              <h2 className="font-display text-2xl font-bold text-white sm:text-3xl">Seu próximo brilho começa aqui.</h2>
            </div>
            <Button to={destinoConta}>
              {user ? "Continuar" : "Acessar minha conta"}
              <ArrowRight size={17} aria-hidden="true" />
            </Button>
          </div>
        </section>
      </main>
      <Footer />
    </div>
  );
}
