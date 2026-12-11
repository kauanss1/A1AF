import { useEffect, useState } from "react";
import { ArrowRight, CarFront, ClipboardList, CreditCard, UsersRound, TrendingUp, AlertCircle } from "lucide-react";
import { Link } from "react-router-dom";
import StatusBadge from "../components/StatusBadge";
import { api } from "../services/api";
import type { StatusOS } from "../types";

type FaturamentoResponse = { faturamento: number; ordensFinalizadas: number };
type OrdemServico = { id: number; status: StatusOS };

export default function DashboardPage() {
  const nome = localStorage.getItem("a1a-nome") ?? "";
  const perfil = localStorage.getItem("a1a-perfil") ?? "";

  const [faturamento, setFaturamento] = useState<number | null>(null);
  const [contagemOS, setContagemOS] = useState<Record<string, number>>({});
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    async function carregarMetricas() {
      try {
        const [fatResp, ordensResp] = await Promise.allSettled([
          api.get<FaturamentoResponse>("/relatorios/faturamento"),
          Promise.all(
            (["AGUARDANDO", "EM_LAVAGEM", "PRONTO"] as StatusOS[]).map((s) =>
              api.get<OrdemServico[]>(`/ordens-servico/status/${s}`).then(({ data }) => ({ status: s, count: data.length }))
            )
          ),
        ]);

        if (fatResp.status === "fulfilled") {
          setFaturamento(fatResp.value.data.faturamento);
        }
        if (ordensResp.status === "fulfilled") {
          const contagem: Record<string, number> = {};
          ordensResp.value.forEach(({ status, count }) => { contagem[status] = count; });
          setContagemOS(contagem);
        }
      } finally {
        setCarregando(false);
      }
    }
    void carregarMetricas();
  }, []);

  const totalAtivas = (contagemOS["AGUARDANDO"] ?? 0) + (contagemOS["EM_LAVAGEM"] ?? 0) + (contagemOS["PRONTO"] ?? 0);

  return (
    <section className="space-y-8">
      <div>
        <p className="page-eyebrow">Visão geral</p>
        <h1 className="mt-2 font-display text-2xl font-extrabold tracking-tight text-white sm:text-3xl">
          Bem-vindo, {nome.split(" ")[0] || "à A1A"}
        </h1>
        <p className="mt-2 text-sm text-slate-400">
          Acesse rapidamente as ferramentas do seu painel.
        </p>
      </div>

      {/* Métricas */}
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <Link to="/relatorios" className="panel-card group p-5 transition hover:-translate-y-0.5 hover:border-brand-400/25 hover:bg-white/[0.055]">
          <div className="flex items-start justify-between">
            <span className="flex h-11 w-11 items-center justify-center rounded-xl border border-brand-400/15 bg-brand-500/10 text-brand-400">
              <TrendingUp size={20} aria-hidden="true" />
            </span>
            <ArrowRight size={17} className="text-slate-600 transition group-hover:translate-x-1 group-hover:text-brand-400" aria-hidden="true" />
          </div>
          <h2 className="mt-5 font-display text-base font-bold text-white">Faturamento do mês</h2>
          <p className="mt-1 text-lg font-bold text-emerald-300">
            {carregando ? "..." : faturamento != null ? `R$ ${Number(faturamento).toFixed(2)}` : "—"}
          </p>
        </Link>

        <Link to="/ordens" className="panel-card group p-5 transition hover:-translate-y-0.5 hover:border-brand-400/25 hover:bg-white/[0.055]">
          <div className="flex items-start justify-between">
            <span className="flex h-11 w-11 items-center justify-center rounded-xl border border-brand-400/15 bg-brand-500/10 text-brand-400">
              <ClipboardList size={20} aria-hidden="true" />
            </span>
            <ArrowRight size={17} className="text-slate-600 transition group-hover:translate-x-1 group-hover:text-brand-400" aria-hidden="true" />
          </div>
          <h2 className="mt-5 font-display text-base font-bold text-white">Ordens ativas</h2>
          <p className="mt-1 text-xs text-slate-400">
            {carregando ? "..." : (
              <>
                {contagemOS["AGUARDANDO"] ?? 0} aguardando ·{" "}
                {contagemOS["EM_LAVAGEM"] ?? 0} em lavagem ·{" "}
                {contagemOS["PRONTO"] ?? 0} prontas
              </>
            )}
          </p>
          <p className="mt-1 text-lg font-bold text-white">{carregando ? "..." : totalAtivas}</p>
        </Link>

        <Link to="/clientes" className="panel-card group p-5 transition hover:-translate-y-0.5 hover:border-brand-400/25 hover:bg-white/[0.055]">
          <div className="flex items-start justify-between">
            <span className="flex h-11 w-11 items-center justify-center rounded-xl border border-brand-400/15 bg-brand-500/10 text-brand-400">
              <UsersRound size={20} aria-hidden="true" />
            </span>
            <ArrowRight size={17} className="text-slate-600 transition group-hover:translate-x-1 group-hover:text-brand-400" aria-hidden="true" />
          </div>
          <h2 className="mt-5 font-display text-base font-bold text-white">Clientes</h2>
          <p className="mt-1 text-xs text-slate-400">Cadastros e relacionamento</p>
        </Link>

        <Link to="/pagamentos" className="panel-card group p-5 transition hover:-translate-y-0.5 hover:border-brand-400/25 hover:bg-white/[0.055]">
          <div className="flex items-start justify-between">
            <span className="flex h-11 w-11 items-center justify-center rounded-xl border border-brand-400/15 bg-brand-500/10 text-brand-400">
              <CreditCard size={20} aria-hidden="true" />
            </span>
            <ArrowRight size={17} className="text-slate-600 transition group-hover:translate-x-1 group-hover:text-brand-400" aria-hidden="true" />
          </div>
          <h2 className="mt-5 font-display text-base font-bold text-white">Pagamentos</h2>
          <p className="mt-1 text-xs text-slate-400">
            {carregando ? "..." : `${contagemOS["PRONTO"] ?? 0} ordens prontas aguardando`}
          </p>
        </Link>
      </div>

      <div className="grid gap-4 lg:grid-cols-[1.4fr_1fr]">
        <article className="panel-card relative overflow-hidden p-6 sm:p-8">
          <div aria-hidden="true" className="absolute -right-10 -top-20 h-56 w-56 rounded-full bg-brand-600/10 blur-3xl" />
          <p className="page-eyebrow">Fluxo de atendimento</p>
          <h2 className="mt-2 font-display text-xl font-bold text-white">Do primeiro contato à entrega.</h2>
          <p className="mt-2 max-w-xl text-sm leading-6 text-slate-400">
            Acompanhe as OS criadas pelos agendamentos, monitore a lavagem e confira o pagamento vinculado.
          </p>
          <div className="mt-6 flex flex-wrap gap-2" aria-label="Legenda dos status das ordens de serviço">
            <StatusBadge status="AGUARDANDO" />
            <StatusBadge status="EM_LAVAGEM" />
            <StatusBadge status="PRONTO" />
            <StatusBadge status="FINALIZADO" />
            <StatusBadge status="CANCELADO" />
          </div>
        </article>
        <article className="panel-card flex flex-col justify-between p-6">
          <div>
            <p className="page-eyebrow">Seu perfil</p>
            <h2 className="mt-2 font-display text-xl font-bold text-white">{perfil.replaceAll("_", " ")}</h2>
            <p className="mt-2 text-sm leading-6 text-slate-400">
              As opções do menu refletem as ferramentas disponíveis para o seu acesso.
            </p>
            {contagemOS["PRONTO"] != null && contagemOS["PRONTO"] > 0 && (
              <div className="mt-4 flex items-center gap-2 rounded-xl border border-amber-400/20 bg-amber-500/10 px-3 py-2 text-xs text-amber-300">
                <AlertCircle size={14} aria-hidden="true" />
                {contagemOS["PRONTO"]} OS pronta(s) aguardando pagamento
              </div>
            )}
          </div>
          <Link to="/ordens" className="mt-6 inline-flex items-center gap-2 text-sm font-semibold text-brand-400 transition hover:text-brand-300">
            Acessar ordens <ArrowRight size={16} aria-hidden="true" />
          </Link>
        </article>
      </div>
    </section>
  );
}
