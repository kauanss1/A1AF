import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { ClipboardList, Play, CheckCircle2, Trash2, Search, Plus, RefreshCw, UserPlus } from "lucide-react";
import { api } from "../services/api";
import StatusBadge from "../components/StatusBadge";
import type { OrdemServico as OrdemServicoResponse, StatusOS } from "../types";

type OrdemServico = OrdemServicoResponse;

type Funcionario = { id: number; nome: string; especialidade: string; status: string; ativo: boolean };

const STATUS_FILTROS: { valor: StatusOS | "TODOS"; rotulo: string }[] = [
  { valor: "TODOS", rotulo: "Todos" },
  { valor: "AGUARDANDO", rotulo: "Aguardando" },
  { valor: "EM_LAVAGEM", rotulo: "Em lavagem" },
  { valor: "PRONTO", rotulo: "Pronto" },
  { valor: "FINALIZADO", rotulo: "Finalizado" },
  { valor: "CANCELADO", rotulo: "Cancelado" },
];

export default function OrdensPage() {
  /* ── Lista de OS ── */
  const [ordens, setOrdens] = useState<OrdemServico[]>([]);
  const [filtroStatus, setFiltroStatus] = useState<StatusOS | "TODOS">("AGUARDANDO");
  const [buscaTipo, setBuscaTipo] = useState<"placa" | "cpf">("placa");
  const [buscaValor, setBuscaValor] = useState("");
  const [carregando, setCarregando] = useState(false);
  const [erroLista, setErroLista] = useState("");
  const [atualizandoId, setAtualizandoId] = useState<number | null>(null);
  const [mensagemAcao, setMensagemAcao] = useState("");
  /* Atribuir lavador a OS existente */
  const [atribuindoLavadorOsId, setAtribuindoLavadorOsId] = useState<number | null>(null);
  const [lavadorAtribuirId, setLavadorAtribuirId] = useState("");

  const [funcionarios, setFuncionarios] = useState<Funcionario[]>([]);

  /* ── Carregamento de funcionários para atribuição ── */
  useEffect(() => {
    void api.get<Funcionario[]>("/funcionarios").then(({ data }) => setFuncionarios(data)).catch(() => {});
  }, []);

  const carregarOrdens = useCallback(async () => {
    setCarregando(true);
    setErroLista("");
    try {
      let url: string;
      if (buscaValor.trim()) {
        url = buscaTipo === "placa"
          ? `/ordens-servico/placa?placa=${encodeURIComponent(buscaValor.trim())}`
          : `/ordens-servico/cpf?cpf=${encodeURIComponent(buscaValor.trim())}`;
      } else if (filtroStatus === "TODOS") {
        const respostas = await Promise.all(
          ["AGUARDANDO", "EM_LAVAGEM", "PRONTO", "FINALIZADO", "CANCELADO"].map((s) =>
            api.get<OrdemServico[]>(`/ordens-servico/status/${s}`)
          )
        );
        setOrdens(respostas.flatMap((r) => r.data).sort((a, b) =>
          new Date(b.dataHora).getTime() - new Date(a.dataHora).getTime()
        ));
        return;
      } else {
        url = `/ordens-servico/status/${filtroStatus}`;
      }
      const { data } = await api.get<OrdemServico[]>(url);
      setOrdens(data);
    } catch (error: any) {
      setErroLista(error?.response?.data?.message ?? "Não foi possível carregar as ordens.");
    } finally {
      setCarregando(false);
    }
  }, [filtroStatus, buscaTipo, buscaValor]);

  useEffect(() => {
    void carregarOrdens();
  }, [carregarOrdens]);

  async function atualizarStatus(id: number, novoStatus: StatusOS, lavadorId?: number) {
    setAtualizandoId(id);
    setMensagemAcao("");
    try {
      const payload: Record<string, unknown> = { status: novoStatus };
      if (lavadorId) payload.lavadorAtendenteId = lavadorId;
      const { data } = await api.patch<OrdemServico>(`/ordens-servico/${id}/status`, payload);
      setOrdens((atuais) => atuais.map((os) => (os.id === id ? data : os)));
      setMensagemAcao(`OS #${id} atualizada para ${novoStatus}.`);
      setAtribuindoLavadorOsId(null);
      setLavadorAtribuirId("");
    } catch (error: any) {
      setMensagemAcao(error?.response?.data?.message ?? "Não foi possível atualizar o status.");
    } finally {
      setAtualizandoId(null);
    }
  }

  async function atribuirLavador(osId: number) {
    if (!lavadorAtribuirId) return;
    setAtualizandoId(osId);
    setMensagemAcao("");
    try {
      const os = ordens.find((o) => o.id === osId);
      if (!os) return;
      const payload = { status: os.status, lavadorAtendenteId: Number(lavadorAtribuirId) };
      const { data } = await api.patch<OrdemServico>(`/ordens-servico/${osId}/status`, payload);
      setOrdens((atuais) => atuais.map((o) => (o.id === osId ? data : o)));
      setMensagemAcao(`Lavador atribuído à OS #${osId}.`);
      setAtribuindoLavadorOsId(null);
      setLavadorAtribuirId("");
    } catch (error: any) {
      setMensagemAcao(error?.response?.data?.message ?? "Não foi possível atribuir o lavador.");
    } finally {
      setAtualizandoId(null);
    }
  }

  async function cancelarOS(id: number) {
    if (!window.confirm(`Cancelar a OS #${id}?`)) return;
    setAtualizandoId(id);
    setMensagemAcao("");
    try {
      await api.delete(`/ordens-servico/${id}`);
      setOrdens((atuais) => atuais.filter((os) => os.id !== id));
      setMensagemAcao(`OS #${id} cancelada.`);
    } catch (error: any) {
      setMensagemAcao(error?.response?.data?.message ?? "Não foi possível cancelar a OS.");
    } finally {
      setAtualizandoId(null);
    }
  }

  async function aplicarDesconto(id: number) {
    const entrada = window.prompt("Informe o desconto em reais (ex.: 10,00):");
    if (entrada === null) return;
    const desconto = Number(entrada.trim().replace(",", "."));
    if (!Number.isFinite(desconto) || desconto < 0) {
      setMensagemAcao("Informe um valor de desconto válido.");
      return;
    }
    setAtualizandoId(id);
    setMensagemAcao("");
    try {
      const { data } = await api.patch<OrdemServico>(`/ordens-servico/${id}/desconto`, { desconto });
      setOrdens((atuais) => atuais.map((os) => (os.id === id ? data : os)));
      setMensagemAcao(`Desconto aplicado à OS #${id}. Novo total: R$ ${Number(data.valorTotal).toFixed(2)}.`);
    } catch (error: any) {
      setMensagemAcao(error?.response?.data?.message ?? "Não foi possível aplicar o desconto.");
    } finally {
      setAtualizandoId(null);
    }
  }

  return (
    <section className="mx-auto max-w-5xl space-y-6">
      <header>
        <p className="page-eyebrow">Atendimento</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Ordens de serviço</h1>
        <p className="mt-2 text-sm text-slate-400">As OS são geradas quando um agendamento é confirmado ou no atendimento presencial.</p>
      </header>

      <div className="flex justify-end">
        <Link
          to="/presencial"
          className="flex items-center justify-center gap-2 rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-2.5 text-sm font-medium text-brand-300 transition hover:bg-brand-500/20"
        >
          <Plus size={16} aria-hidden="true" /> Atendimento presencial
        </Link>
      </div>

      <div className="space-y-5">
          {/* Filtros de status */}
          <div className="flex flex-wrap gap-2">
            {STATUS_FILTROS.map(({ valor, rotulo }) => (
              <button
                key={valor}
                type="button"
                onClick={() => { setBuscaValor(""); setFiltroStatus(valor as StatusOS | "TODOS"); }}
                className={`rounded-lg border px-3 py-1.5 text-xs font-semibold transition ${
                  filtroStatus === valor && !buscaValor
                    ? "border-brand-400/40 bg-brand-500/15 text-brand-300"
                    : "border-white/10 text-slate-400 hover:border-white/20 hover:text-white"
                }`}
              >
                {rotulo}
              </button>
            ))}
          </div>

          {/* Busca por placa/CPF */}
          <form
            onSubmit={(e) => { e.preventDefault(); void carregarOrdens(); }}
            className="flex flex-wrap gap-2"
          >
            <select
              value={buscaTipo}
              onChange={(e) => setBuscaTipo(e.target.value as "placa" | "cpf")}
              className="field-control w-36"
            >
              <option value="placa">Por placa</option>
              <option value="cpf">Por CPF</option>
            </select>
            <input
              className="field-control min-w-0 flex-1"
              placeholder={buscaTipo === "placa" ? "Ex.: ABC-1D23" : "000.000.000-00"}
              value={buscaValor}
              onChange={(e) => setBuscaValor(e.target.value)}
            />
            <button type="submit" className="primary-action gap-2">
              <Search size={16} aria-hidden="true" /> Buscar
            </button>
            {buscaValor && (
              <button
                type="button"
                className="rounded-xl border border-white/10 px-4 text-sm text-slate-400 hover:text-white"
                onClick={() => setBuscaValor("")}
              >
                Limpar
              </button>
            )}
            <button
              type="button"
              className="flex items-center gap-2 rounded-xl border border-white/10 px-3 py-2 text-sm text-slate-400 hover:text-white"
              onClick={() => void carregarOrdens()}
              disabled={carregando}
              aria-label="Atualizar lista"
            >
              <RefreshCw size={15} className={carregando ? "animate-spin" : ""} aria-hidden="true" />
            </button>
          </form>

          {mensagemAcao && (
            <p role="status" className="rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-3 text-sm text-brand-300">
              {mensagemAcao}
            </p>
          )}

          {erroLista && (
            <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">
              {erroLista}
            </p>
          )}

          {carregando ? (
            <p className="text-sm text-slate-400">Carregando ordens...</p>
          ) : ordens.length === 0 ? (
            <article className="panel-card p-6 text-sm text-slate-400">
              Nenhuma ordem de serviço encontrada.
            </article>
          ) : (
            <div className="space-y-3">
              {ordens.map((os) => (
                <article key={os.id} className="panel-card p-5">
                  <div className="flex flex-wrap items-start justify-between gap-4">
                    <div className="space-y-2">
                      <div className="flex items-center gap-3">
                        <span className="font-display text-base font-bold text-white">OS #{os.id}</span>
                        <StatusBadge status={os.status} />
                      </div>
                      <p className="text-sm text-slate-400">
                        {os.clienteNome} · {os.veiculoDescricao}
                        {os.lavadorAtendenteId && ` · Lavador #${os.lavadorAtendenteId}`}
                      </p>
                      <p className="text-sm text-slate-400">
                        {new Date(os.dataHora).toLocaleString("pt-BR")} · R$ {Number(os.valorTotal).toFixed(2)} · {os.duracaoMin} min
                      </p>
                      {os.desconto > 0 && (
                        <p className="text-xs text-emerald-300">Desconto aplicado: R$ {Number(os.desconto).toFixed(2)}</p>
                      )}
                      {os.servicos.length > 0 && (
                        <p className="text-xs text-slate-500">{os.servicos.join(", ")}</p>
                      )}
                    </div>
                    <div className="flex flex-wrap gap-2">
                      {/* Atribuir lavador (apenas OS AGUARDANDO sem lavador) */}
                      {os.status === "AGUARDANDO" && !os.lavadorAtendenteId && (
                        atribuindoLavadorOsId === os.id ? (
                          <div className="flex items-center gap-2">
                            <select
                              className="field-control text-xs"
                              value={lavadorAtribuirId}
                              onChange={(e) => setLavadorAtribuirId(e.target.value)}
                            >
                              <option value="">Selecionar lavador</option>
                              {funcionarios.filter((f) => f.ativo && f.status === "DISPONIVEL").map((f) => (
                                <option key={f.id} value={f.id}>{f.nome} · {f.especialidade}</option>
                              ))}
                            </select>
                            <button
                              type="button"
                              disabled={!lavadorAtribuirId || atualizandoId !== null}
                              onClick={() => void atribuirLavador(os.id)}
                              className="rounded-lg border border-brand-400/25 bg-brand-500/10 px-2 py-1.5 text-xs font-semibold text-brand-300 disabled:opacity-50"
                            >
                              Confirmar
                            </button>
                            <button
                              type="button"
                              onClick={() => { setAtribuindoLavadorOsId(null); setLavadorAtribuirId(""); }}
                              className="rounded-lg border border-white/10 px-2 py-1.5 text-xs text-slate-400"
                            >
                              Cancelar
                            </button>
                          </div>
                        ) : (
                          <button
                            type="button"
                            disabled={atualizandoId !== null}
                            onClick={() => setAtribuindoLavadorOsId(os.id)}
                            className="flex items-center gap-2 rounded-xl border border-brand-400/20 bg-brand-500/10 px-3 py-2 text-xs font-semibold text-brand-300 transition hover:bg-brand-500/20 disabled:opacity-50"
                          >
                            <UserPlus size={14} aria-hidden="true" /> Atribuir lavador
                          </button>
                        )
                      )}
                      {os.status === "AGUARDANDO" && (
                        <button
                          type="button"
                          disabled={atualizandoId !== null}
                          onClick={() => void atualizarStatus(os.id, "EM_LAVAGEM")}
                          className="flex items-center gap-2 rounded-xl border border-blue-400/25 bg-blue-500/10 px-3 py-2 text-xs font-semibold text-blue-300 transition hover:bg-blue-500/20 disabled:opacity-50"
                        >
                          <Play size={14} aria-hidden="true" /> Iniciar lavagem
                        </button>
                      )}
                      {os.status === "EM_LAVAGEM" && (
                        <button
                          type="button"
                          disabled={atualizandoId !== null}
                          onClick={() => void atualizarStatus(os.id, "PRONTO")}
                          className="flex items-center gap-2 rounded-xl border border-emerald-400/25 bg-emerald-500/10 px-3 py-2 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-500/20 disabled:opacity-50"
                        >
                          <CheckCircle2 size={14} aria-hidden="true" /> Marcar como pronta
                        </button>
                      )}
                      {["AGUARDANDO", "EM_LAVAGEM", "PRONTO"].includes(os.status) && (
                        <button
                          type="button"
                          disabled={atualizandoId !== null}
                          onClick={() => void aplicarDesconto(os.id)}
                          className="rounded-xl border border-amber-400/20 bg-amber-400/5 px-3 py-2 text-xs font-semibold text-amber-200 transition hover:bg-amber-400/10 disabled:opacity-50"
                        >
                          Aplicar desconto
                        </button>
                      )}
                      {["AGUARDANDO", "EM_LAVAGEM", "PRONTO"].includes(os.status) && (
                        <button
                          type="button"
                          disabled={atualizandoId !== null}
                          onClick={() => void cancelarOS(os.id)}
                          className="flex items-center gap-2 rounded-xl border border-red-400/20 bg-red-500/10 px-3 py-2 text-xs font-semibold text-red-300 transition hover:bg-red-500/20 disabled:opacity-50"
                        >
                          <Trash2 size={14} aria-hidden="true" /> Cancelar OS
                        </button>
                      )}
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
      </div>
    </section>
  );
}
