import { useState } from "react";
import { History, Search } from "lucide-react";
import { api } from "../services/api";

type HistoricoItem = {
  ordemServicoId: number;
  dataHora: string;
  status: string;
  valorTotal: number;
  cliente: string;
  veiculo: string;
};

export default function HistoricoPage() {
  const [tipo, setTipo] = useState("clientes");
  const [id, setId] = useState("");
  const [dados, setDados] = useState<HistoricoItem[]>([]);
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);

  async function buscar() {
    if (!id.trim()) return;
    const path = tipo === "clientes"
      ? `/historico/clientes/${id}`
      : `/historico/veiculos/${id}`;
    setCarregando(true);
    setErro("");
    setDados([]);
    try {
      const { data } = await api.get<HistoricoItem[]>(path);
      setDados(data);
      if (data.length === 0) setErro("Nenhum registro encontrado.");
    } catch {
      setErro("Histórico não encontrado para o ID informado.");
    } finally {
      setCarregando(false);
    }
  }

  return (
    <section className="mx-auto max-w-4xl space-y-6">
      <div>
        <p className="page-eyebrow">Consulta</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Histórico</h1>
        <p className="mt-2 text-sm text-slate-400">Consulte o histórico de ordens por cliente ou veículo (use o ID numérico).</p>
      </div>

      <div className="panel-card flex flex-wrap gap-3 p-5">
        <select
          value={tipo}
          onChange={(e) => setTipo(e.target.value)}
          className="field-control"
        >
          <option value="clientes">Por cliente (ID)</option>
          <option value="veiculos">Por veículo (ID)</option>
        </select>
        <input
          value={id}
          onChange={(e) => setId(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && void buscar()}
          type="number"
          min="1"
          placeholder="ID"
          className="field-control w-32"
        />
        <button onClick={() => void buscar()} disabled={carregando} className="primary-action gap-2">
          <Search size={16} aria-hidden="true" />
          {carregando ? "Buscando..." : "Consultar"}
        </button>
      </div>

      {erro && (
        <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">
          {erro}
        </p>
      )}

      {dados.length > 0 && (
        <article className="panel-card overflow-hidden">
          <div className="flex items-center gap-3 border-b border-white/10 p-5">
            <History size={18} className="text-brand-400" aria-hidden="true" />
            <h2 className="font-display text-lg font-bold text-white">
              {dados.length} ordem(ns) encontrada(s)
            </h2>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full min-w-[560px] text-left text-sm">
              <thead className="border-b border-white/10 text-xs uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-4 py-3">OS #</th>
                  <th className="px-4 py-3">Data/Hora</th>
                  <th className="px-4 py-3">Cliente</th>
                  <th className="px-4 py-3">Veículo</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3 text-right">Valor</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-white/5">
                {dados.map((item) => (
                  <tr key={item.ordemServicoId} className="text-slate-300 hover:bg-white/[0.02]">
                    <td className="px-4 py-3 font-semibold text-white">#{item.ordemServicoId}</td>
                    <td className="px-4 py-3">{new Date(item.dataHora).toLocaleString("pt-BR")}</td>
                    <td className="px-4 py-3">{item.cliente}</td>
                    <td className="px-4 py-3">{item.veiculo}</td>
                    <td className="px-4 py-3">
                      <span className={`rounded-full px-2 py-0.5 text-xs font-semibold ${
                        item.status === "FINALIZADO" ? "bg-emerald-500/15 text-emerald-300"
                        : item.status === "CANCELADO" ? "bg-red-500/15 text-red-300"
                        : item.status === "EM_LAVAGEM" ? "bg-blue-500/15 text-blue-300"
                        : item.status === "PRONTO" ? "bg-amber-500/15 text-amber-300"
                        : "bg-slate-700/40 text-slate-400"
                      }`}>
                        {item.status}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right text-emerald-300">
                      R$ {Number(item.valorTotal).toFixed(2)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </article>
      )}
    </section>
  );
}
