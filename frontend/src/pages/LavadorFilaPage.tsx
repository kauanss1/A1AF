import { useCallback, useEffect, useState } from "react";
import { CheckCircle2, Clock3, Play, RefreshCw } from "lucide-react";
import { Link } from "react-router-dom";
import axios from "axios";
import { useAuth } from "../auth/AuthContext";
import { api } from "../services/api";
import type { OrdemServico } from "../types";

function mensagemErro(error: unknown, fallback: string) {
  if (axios.isAxiosError<{ message?: string }>(error)) {
    return error.response?.data?.message ?? fallback;
  }
  return fallback;
}

export default function LavadorFilaPage() {
  const { user } = useAuth();
  const [ordens, setOrdens] = useState<OrdemServico[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [atualizandoId, setAtualizandoId] = useState<number | null>(null);
  const [erro, setErro] = useState("");
  const [mensagem, setMensagem] = useState("");

  const carregar = useCallback(async () => {
    setCarregando(true);
    try {
      const { data } = await api.get<OrdemServico[]>("/lavador/ordens");
      setOrdens(data);
      setErro("");
    } catch (error) {
      setErro(mensagemErro(error, "Não foi possível carregar a fila de serviços."));
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => { void carregar(); }, [carregar]);

  const minhasOrdens = ordens.filter((ordem) => ordem.lavadorAtendenteId === user?.id);
  const fila = ordens.filter((ordem) => ordem.status === "AGUARDANDO" && !ordem.lavadorAtendenteId);
  const ocupado = minhasOrdens.some((ordem) =>
    ordem.status === "EM_LAVAGEM" || ordem.status === "PRONTO"
  );

  async function executarAcao(ordem: OrdemServico, acao: "aceitar" | "concluir") {
    setAtualizandoId(ordem.id);
    setErro("");
    setMensagem("");
    try {
      await api.patch(`/lavador/ordens/${ordem.id}/${acao}`);
      setMensagem(
        acao === "aceitar"
          ? `OS #${ordem.id} aceita. O serviço começou.`
          : `OS #${ordem.id} concluída. Ela já pode ser paga.`
      );
      await carregar();
    } catch (error) {
      setErro(mensagemErro(error, "Não foi possível atualizar a ordem."));
    } finally {
      setAtualizandoId(null);
    }
  }

  function cartao(ordem: OrdemServico, minha: boolean) {
    return (
      <article key={ordem.id} className="panel-card space-y-4 p-5 sm:p-6">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-3">
              <h3 className="font-display text-lg font-bold text-white">OS #{ordem.id}</h3>
              <span className="rounded-full border border-white/10 bg-white/5 px-2.5 py-1 text-xs font-semibold text-slate-300">
                {ordem.status.replaceAll("_", " ")}
              </span>
            </div>
            <p className="text-sm text-white">{ordem.clienteNome} · {ordem.veiculoDescricao}</p>
            <p className="text-sm text-slate-400">
              {new Date(ordem.dataHora).toLocaleString("pt-BR")} · {ordem.duracaoMin} min
            </p>
            {ordem.servicos.length > 0 && (
              <p className="text-xs text-slate-500">{ordem.servicos.join(", ")}</p>
            )}
          </div>
          <p className="font-display text-xl font-bold text-brand-300">
            R$ {Number(ordem.valorTotal).toFixed(2)}
          </p>
        </div>

        {ordem.status === "EM_LAVAGEM" && minha && (
          <button
            type="button"
            disabled={atualizandoId !== null}
            onClick={() => void executarAcao(ordem, "concluir")}
            className="flex items-center gap-2 rounded-xl border border-emerald-400/25 bg-emerald-500/10 px-4 py-2.5 text-sm font-semibold text-emerald-300 transition hover:bg-emerald-500/20 disabled:opacity-50"
          >
            <CheckCircle2 size={16} aria-hidden="true" />
            {atualizandoId === ordem.id ? "Atualizando..." : "Concluir serviço"}
          </button>
        )}

        {ordem.status === "PRONTO" && minha && (
          <Link to="/pagamentos" className="primary-action inline-flex items-center gap-2">
            <CheckCircle2 size={16} aria-hidden="true" /> Ir para pagamento
          </Link>
        )}

        {ordem.status === "AGUARDANDO" && minha && (
          <button
            type="button"
            disabled={atualizandoId !== null || ocupado}
            onClick={() => void executarAcao(ordem, "aceitar")}
            className="flex items-center gap-2 rounded-xl border border-brand-400/25 bg-brand-500/10 px-4 py-2.5 text-sm font-semibold text-brand-300 transition hover:bg-brand-500/20 disabled:opacity-50"
          >
            <Play size={16} aria-hidden="true" />
            {atualizandoId === ordem.id ? "Iniciando..." : "Iniciar lavagem"}
          </button>
        )}

        {ordem.status === "AGUARDANDO" && !minha && (
          <button
            type="button"
            disabled={atualizandoId !== null || ocupado}
            onClick={() => void executarAcao(ordem, "aceitar")}
            className="flex items-center gap-2 rounded-xl border border-brand-400/25 bg-brand-500/10 px-4 py-2.5 text-sm font-semibold text-brand-300 transition hover:bg-brand-500/20 disabled:cursor-not-allowed disabled:opacity-50"
          >
            <Play size={16} aria-hidden="true" />
            {atualizandoId === ordem.id ? "Aceitando..." : "Aceitar e iniciar"}
          </button>
        )}
      </article>
    );
  }

  return (
    <section className="mx-auto max-w-5xl space-y-7">
      <header className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <p className="page-eyebrow">Área do lavador</p>
          <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Fila de serviços</h1>
          <p className="mt-2 text-sm text-slate-400">
            Aceite uma OS pendente, conclua a lavagem e registre o pagamento.
          </p>
        </div>
        <button
          type="button"
          onClick={() => void carregar()}
          disabled={carregando}
          className="flex items-center gap-2 rounded-xl border border-white/10 px-4 py-2 text-sm text-slate-300 hover:bg-white/5 disabled:opacity-50"
        >
          <RefreshCw size={15} className={carregando ? "animate-spin" : ""} aria-hidden="true" />
          Atualizar fila
        </button>
      </header>

      {ocupado && (
        <p className="rounded-xl border border-blue-400/20 bg-blue-500/10 px-4 py-3 text-sm text-blue-200">
          Você tem um serviço em andamento ou aguardando pagamento. Conclua esse atendimento antes de aceitar outro.
        </p>
      )}
      {erro && <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">{erro}</p>}
      {mensagem && <p role="status" className="rounded-xl border border-emerald-400/20 bg-emerald-400/10 px-4 py-3 text-sm text-emerald-300">{mensagem}</p>}

      <section className="space-y-4">
        <div>
          <p className="page-eyebrow">Disponíveis</p>
          <h2 className="mt-1 font-display text-xl font-bold text-white">Ordens pendentes</h2>
        </div>
        {carregando ? (
          <p className="text-sm text-slate-400">Carregando fila...</p>
        ) : fila.length === 0 ? (
          <article className="panel-card flex items-center gap-3 p-5 text-sm text-slate-400">
            <Clock3 size={18} aria-hidden="true" />
            Nenhuma OS pendente. Novos agendamentos entram automaticamente nesta fila.
          </article>
        ) : (
          <div className="space-y-3">{fila.map((ordem) => cartao(ordem, false))}</div>
        )}
      </section>

      <section className="space-y-4">
        <div>
          <p className="page-eyebrow">Acompanhamento</p>
          <h2 className="mt-1 font-display text-xl font-bold text-white">Minhas ordens</h2>
        </div>
        {minhasOrdens.length === 0 ? (
          <p className="text-sm text-slate-500">Você ainda não aceitou uma ordem.</p>
        ) : (
          <div className="space-y-3">{minhasOrdens.map((ordem) => cartao(ordem, true))}</div>
        )}
      </section>
    </section>
  );
}
