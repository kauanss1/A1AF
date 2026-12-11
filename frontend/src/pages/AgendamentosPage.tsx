import { useCallback, useEffect, useState } from "react";
import { CheckCircle2, Clock3, XCircle } from "lucide-react";
import { api } from "../services/api";
import type { Agendamento } from "../types";

export default function AgendamentosPage() {
  const [agendamentos, setAgendamentos] = useState<Agendamento[]>([]);
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(true);
  const [aprovandoId, setAprovandoId] = useState<number | null>(null);
  const [recusandoId, setRecusandoId] = useState<number | null>(null);

  const carregar = useCallback(async () => {
    try {
      const { data } = await api.get<Agendamento[]>("/agendamentos");
      setAgendamentos(data);
      setErro("");
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível carregar os agendamentos.");
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => { void carregar(); }, [carregar]);

  async function aprovar(id: number) {
    setAprovandoId(id);
    try {
      const { data } = await api.patch<Agendamento>(`/agendamentos/${id}/confirmar`);
      setAgendamentos((atuais) => atuais.map((agendamento) =>
        agendamento.id === id ? data : agendamento
      ));
      setErro("");
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível aprovar o agendamento.");
    } finally {
      setAprovandoId(null);
    }
  }

  async function recusar(id: number) {
    if (!window.confirm(`Recusar o agendamento #${id}?`)) return;
    setRecusandoId(id);
    try {
      await api.delete(`/agendamentos/${id}`);
      setAgendamentos((atuais) => atuais.filter((agendamento) => agendamento.id !== id));
      setErro("");
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível recusar o agendamento.");
    } finally {
      setRecusandoId(null);
    }
  }

  const pendentes = agendamentos.filter((agendamento) => agendamento.status === "AGENDADO");

  return (
    <section className="mx-auto max-w-5xl space-y-6">
      <header>
        <p className="page-eyebrow">Agenda</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Agenda de lavagens</h1>
        <p className="mt-2 text-sm text-slate-400">
          Os agendamentos confirmados geram uma OS automaticamente e ficam disponíveis na fila dos lavadores.
        </p>
      </header>

      {erro && <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">{erro}</p>}
      {carregando ? (
        <p className="text-sm text-slate-400">Carregando agendamentos...</p>
      ) : agendamentos.length === 0 ? (
        <article className="panel-card p-6 text-sm text-slate-400">Ainda não há solicitações de agendamento.</article>
      ) : (
        <div className="space-y-4">
          {agendamentos.map((agendamento) => (
            <article key={agendamento.id} className="panel-card flex flex-col gap-5 p-5 sm:flex-row sm:items-center sm:justify-between">
              <div className="space-y-2">
                <p className="font-semibold text-white">
                  {agendamento.clienteNome ?? "Cliente"} · {agendamento.veiculoDescricao ?? "Veículo"}
                </p>
                <p className="text-sm text-slate-400">
                  {new Date(agendamento.dataHora).toLocaleString()} · {agendamento.servicos.join(", ") || "Serviços não informados"}
                </p>
                <p className="flex items-center gap-2 text-xs text-slate-500">
                  {agendamento.status === "AGENDADO"
                    ? <Clock3 size={14} aria-hidden="true" />
                    : <CheckCircle2 size={14} aria-hidden="true" />}
                  {agendamento.status === "AGENDADO"
                    ? "Aguardando confirmação"
                    : `Confirmado · OS #${agendamento.ordemServicoId ?? "—"}`}
                </p>
              </div>
              {agendamento.status === "AGENDADO" && (
                <div className="flex shrink-0 flex-wrap gap-2">
                  <button
                    type="button"
                    className="primary-action"
                    disabled={aprovandoId !== null || recusandoId !== null}
                    onClick={() => void aprovar(agendamento.id)}
                  >
                    {aprovandoId === agendamento.id ? "Aprovando..." : "Aprovar e gerar OS"}
                  </button>
                  <button
                    type="button"
                    className="flex items-center gap-2 rounded-xl border border-red-400/20 bg-red-500/10 px-4 py-2 text-sm font-semibold text-red-300 transition hover:bg-red-500/20 disabled:opacity-50"
                    disabled={aprovandoId !== null || recusandoId !== null}
                    onClick={() => void recusar(agendamento.id)}
                  >
                    <XCircle size={15} aria-hidden="true" />
                    {recusandoId === agendamento.id ? "Recusando..." : "Recusar"}
                  </button>
                </div>
              )}
            </article>
          ))}
          {pendentes.length === 0 && (
            <p className="text-sm text-slate-500">Não há solicitações pendentes de aprovação.</p>
          )}
        </div>
      )}
    </section>
  );
}
