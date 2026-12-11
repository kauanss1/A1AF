import { useState } from "react";
import { BarChart3, TrendingUp, Users, List } from "lucide-react";
import { api } from "../services/api";

type FaturamentoResponse = {
  inicio: string | null;
  fim: string | null;
  faturamento: number;
  ordensFinalizadas: number;
};

type ServicoRealizadoResponse = {
  tipoServicoId: number;
  descricao: string;
  quantidade: number;
  faturamento: number;
};

type DesempenhoLavadorResponse = {
  lavadorId: number;
  nome: string;
  ordensFinalizadas: number;
  faturamentoGerado: number;
};

function dataLocalParaISO(dataLocal: string): string {
  // "2026-01-01" → "2026-01-01T00:00:00"
  return dataLocal ? `${dataLocal}T00:00:00` : "";
}

export default function RelatoriosPage() {
  /* Filtros comuns */
  const [inicio, setInicio] = useState("");
  const [fim, setFim] = useState("");

  /* Faturamento */
  const [faturamento, setFaturamento] = useState<FaturamentoResponse | null>(null);
  const [carregandoFat, setCarregandoFat] = useState(false);
  const [erroFat, setErroFat] = useState("");

  /* Serviços realizados */
  const [servicos, setServicos] = useState<ServicoRealizadoResponse[]>([]);
  const [servicosAberto, setServicosAberto] = useState(false);
  const [carregandoServ, setCarregandoServ] = useState(false);
  const [erroServ, setErroServ] = useState("");

  /* Desempenho lavadores */
  const [lavadores, setLavadores] = useState<DesempenhoLavadorResponse[]>([]);
  const [carregandoLav, setCarregandoLav] = useState(false);
  const [erroLav, setErroLav] = useState("");

  function montarParams(): string {
    const params = new URLSearchParams();
    if (inicio) params.append("inicio", dataLocalParaISO(inicio));
    if (fim) params.append("fim", `${fim}T23:59:59`);
    const str = params.toString();
    return str ? `?${str}` : "";
  }

  async function carregarFaturamento() {
    setCarregandoFat(true);
    setErroFat("");
    setFaturamento(null);
    try {
      const { data } = await api.get<FaturamentoResponse>(`/relatorios/faturamento${montarParams()}`);
      setFaturamento(data);
    } catch (error: any) {
      setErroFat(error?.response?.data?.message ?? "Não foi possível carregar o relatório de faturamento.");
    } finally {
      setCarregandoFat(false);
    }
  }

  async function carregarServicos() {
    if (servicosAberto) {
      setServicosAberto(false);
      return;
    }
    setServicosAberto(true);
    setCarregandoServ(true);
    setErroServ("");
    setServicos([]);
    try {
      const { data } = await api.get<ServicoRealizadoResponse[]>(`/relatorios/servicos-realizados${montarParams()}`);
      setServicos(data);
    } catch (error: any) {
      setErroServ(error?.response?.data?.message ?? "Não foi possível carregar o relatório de serviços.");
    } finally {
      setCarregandoServ(false);
    }
  }

  async function carregarLavadores() {
    setCarregandoLav(true);
    setErroLav("");
    setLavadores([]);
    try {
      const { data } = await api.get<DesempenhoLavadorResponse[]>("/relatorios/desempenho-lavadores");
      setLavadores(data);
    } catch (error: any) {
      setErroLav(error?.response?.data?.message ?? "Não foi possível carregar o relatório de desempenho.");
    } finally {
      setCarregandoLav(false);
    }
  }

  return (
    <section className="mx-auto max-w-5xl space-y-8">
      <header>
        <p className="page-eyebrow">Análise</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Relatórios</h1>
        <p className="mt-2 text-sm text-slate-400">Consulte indicadores de faturamento e operação.</p>
      </header>

      {/* Filtros de período (compartilhados) */}
      <article className="panel-card p-5">
        <p className="mb-3 text-sm font-semibold text-slate-300">Filtrar por período</p>
        <div className="flex flex-wrap items-end gap-3">
          <label className="field-label">
            Data inicial
            <input
              type="date"
              className="field-control"
              value={inicio}
              onChange={(e) => setInicio(e.target.value)}
            />
          </label>
          <label className="field-label">
            Data final
            <input
              type="date"
              className="field-control"
              value={fim}
              onChange={(e) => setFim(e.target.value)}
            />
          </label>
          {(inicio || fim) && (
            <button
              type="button"
              className="rounded-xl border border-white/10 px-4 py-2 text-sm text-slate-400 hover:text-white"
              onClick={() => { setInicio(""); setFim(""); }}
            >
              Limpar período
            </button>
          )}
        </div>
        <p className="mt-2 text-xs text-slate-500">
          Deixe em branco para considerar todos os registros.
        </p>
      </article>

      {/* ── Faturamento ── */}
      <article className="panel-card space-y-5 p-5 sm:p-7">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <TrendingUp className="text-brand-400" aria-hidden="true" />
            <h2 className="font-display text-xl font-bold text-white">Faturamento</h2>
          </div>
          <button
            type="button"
            onClick={() => void carregarFaturamento()}
            disabled={carregandoFat}
            className="primary-action disabled:opacity-60"
          >
            {carregandoFat ? "Carregando..." : "Consultar faturamento"}
          </button>
        </div>

        {erroFat && (
          <p role="alert" className="text-sm text-red-300">{erroFat}</p>
        )}

        {faturamento && (
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4">
              <p className="text-xs text-slate-400">Faturamento total</p>
              <p className="mt-1 font-display text-2xl font-bold text-emerald-300">
                R$ {Number(faturamento.faturamento).toFixed(2)}
              </p>
            </div>
            <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4">
              <p className="text-xs text-slate-400">Ordens finalizadas</p>
              <p className="mt-1 font-display text-2xl font-bold text-white">
                {faturamento.ordensFinalizadas}
              </p>
            </div>
            <div className="sm:col-span-2 rounded-xl border border-white/10 bg-white/[0.03] p-4">
              <p className="text-xs text-slate-400">Período consultado</p>
              <p className="mt-1 text-sm text-slate-300">
                {faturamento.inicio
                  ? new Date(faturamento.inicio).toLocaleDateString("pt-BR")
                  : "Desde o início"}{" "}
                até{" "}
                {faturamento.fim
                  ? new Date(faturamento.fim).toLocaleDateString("pt-BR")
                  : "hoje"}
              </p>
            </div>
          </div>
        )}
      </article>

      {/* ── Serviços realizados ── */}
      <article className="panel-card space-y-5 p-5 sm:p-7">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <List className="text-brand-400" aria-hidden="true" />
            <h2 className="font-display text-xl font-bold text-white">Serviços realizados</h2>
          </div>
          <button
            type="button"
            onClick={() => void carregarServicos()}
            disabled={carregandoServ}
            className="primary-action disabled:opacity-60"
          >
            {carregandoServ ? "Carregando..." : servicosAberto ? "Ocultar serviços" : "Consultar serviços"}
          </button>
        </div>

        {servicosAberto && erroServ && (
          <p role="alert" className="text-sm text-red-300">{erroServ}</p>
        )}

        {servicosAberto && servicos.length > 0 && (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[480px] text-left text-sm">
              <thead className="border-b border-white/10 text-xs uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-3 py-3">Serviço</th>
                  <th className="px-3 py-3 text-right">Quantidade</th>
                  <th className="px-3 py-3 text-right">Faturamento</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-white/5">
                {servicos.map((s) => (
                  <tr key={s.tipoServicoId} className="text-slate-300">
                    <td className="px-3 py-3 font-medium text-white">{s.descricao}</td>
                    <td className="px-3 py-3 text-right">{s.quantidade}</td>
                    <td className="px-3 py-3 text-right text-emerald-300">
                      R$ {Number(s.faturamento).toFixed(2)}
                    </td>
                  </tr>
                ))}
                <tr className="border-t border-white/10 font-semibold text-white">
                  <td className="px-3 py-3">Total</td>
                  <td className="px-3 py-3 text-right">
                    {servicos.reduce((acc, s) => acc + s.quantidade, 0)}
                  </td>
                  <td className="px-3 py-3 text-right text-emerald-300">
                    R$ {servicos.reduce((acc, s) => acc + Number(s.faturamento), 0).toFixed(2)}
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        )}
        {servicosAberto && servicos.length === 0 && !carregandoServ && !erroServ && (
          <p className="text-sm text-slate-500">Clique em "Consultar serviços" para ver os dados.</p>
        )}
      </article>

      {/* ── Desempenho dos lavadores ── */}
      <article className="panel-card space-y-5 p-5 sm:p-7">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <Users className="text-brand-400" aria-hidden="true" />
            <h2 className="font-display text-xl font-bold text-white">Desempenho dos lavadores</h2>
          </div>
          <button
            type="button"
            onClick={() => void carregarLavadores()}
            disabled={carregandoLav}
            className="primary-action disabled:opacity-60"
          >
            {carregandoLav ? "Carregando..." : "Consultar desempenho"}
          </button>
        </div>

        {erroLav && (
          <p role="alert" className="text-sm text-red-300">{erroLav}</p>
        )}

        {lavadores.length > 0 && (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[480px] text-left text-sm">
              <thead className="border-b border-white/10 text-xs uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-3 py-3">Lavador</th>
                  <th className="px-3 py-3 text-right">OS finalizadas</th>
                  <th className="px-3 py-3 text-right">Faturamento gerado</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-white/5">
                {lavadores
                  .sort((a, b) => b.ordensFinalizadas - a.ordensFinalizadas)
                  .map((l) => (
                    <tr key={l.lavadorId} className="text-slate-300">
                      <td className="px-3 py-3 font-medium text-white">{l.nome}</td>
                      <td className="px-3 py-3 text-right">{l.ordensFinalizadas}</td>
                      <td className="px-3 py-3 text-right text-emerald-300">
                        R$ {Number(l.faturamentoGerado).toFixed(2)}
                      </td>
                    </tr>
                  ))}
              </tbody>
            </table>
          </div>
        )}
        {lavadores.length === 0 && !carregandoLav && !erroLav && (
          <p className="text-sm text-slate-500">Clique em "Consultar desempenho" para ver os dados.</p>
        )}
      </article>
    </section>
  );
}
