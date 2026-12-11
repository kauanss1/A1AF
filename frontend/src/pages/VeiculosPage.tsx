import { FormEvent, useState } from "react";
import { Search, CarFront } from "lucide-react";
import { api } from "../services/api";

type Cliente = { id: number; nome: string; cpf: string };
type Veiculo = { id: number; placa: string; modelo: string; cor: string };

export default function VeiculosPage() {
  const [cpf, setCpf] = useState("");
  const [cliente, setCliente] = useState<Cliente | null>(null);
  const [veiculos, setVeiculos] = useState<Veiculo[]>([]);
  const [erroBusca, setErroBusca] = useState("");
  const [mensagem, setMensagem] = useState("");
  const [carregando, setCarregando] = useState(false);

  async function buscarCliente(event: FormEvent) {
    event.preventDefault();
    setErroBusca("");
    setCliente(null);
    setVeiculos([]);
    setMensagem("");
    setCarregando(true);
    try {
      const { data: c } = await api.get<Cliente>(`/clientes/buscar?cpf=${encodeURIComponent(cpf.trim())}`);
      setCliente(c);
      const { data: vs } = await api.get<Veiculo[]>(`/veiculos/cliente/${c.id}`);
      setVeiculos(vs);
    } catch (erro: any) {
      setErroBusca(erro?.response?.data?.message ?? "Cliente não encontrado com esse CPF.");
    } finally {
      setCarregando(false);
    }
  }

  async function cadastrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!cliente) return;
    const form = new FormData(event.currentTarget);
    try {
      await api.post("/veiculos", {
        clienteId: cliente.id,
        placa: form.get("placa"),
        modelo: form.get("modelo"),
        cor: form.get("cor"),
      });
      setMensagem("Veículo cadastrado com sucesso.");
      event.currentTarget.reset();
      const { data: vs } = await api.get<Veiculo[]>(`/veiculos/cliente/${cliente.id}`);
      setVeiculos(vs);
    } catch (erro: any) {
      setMensagem(erro?.response?.data?.message ?? "Nao foi possivel cadastrar o veiculo.");
    }
  }

  return (
    <section className="mx-auto max-w-2xl space-y-6">
      <div>
        <p className="page-eyebrow">Cadastro rápido</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Veículos</h1>
        <p className="mt-2 text-sm text-slate-400">Busque o cliente por CPF e cadastre um veículo para ele.</p>
      </div>

      {/* Busca por CPF */}
      <form onSubmit={buscarCliente} className="panel-card flex flex-wrap gap-3 p-5">
        <input
          value={cpf}
          onChange={(e) => setCpf(e.target.value)}
          placeholder="CPF do cliente (000.000.000-00)"
          className="field-control flex-1"
          required
        />
        <button type="submit" disabled={carregando} className="primary-action gap-2">
          <Search size={16} aria-hidden="true" />
          {carregando ? "Buscando..." : "Buscar"}
        </button>
      </form>

      {erroBusca && (
        <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">
          {erroBusca}
        </p>
      )}

      {cliente && (
        <>
          <div className="rounded-xl border border-emerald-400/20 bg-emerald-400/5 px-4 py-3">
            <p className="text-sm font-semibold text-emerald-300">✓ {cliente.nome}</p>
            <p className="mt-0.5 text-xs text-slate-400">CPF: {cliente.cpf} · ID: {cliente.id}</p>
          </div>

          {/* Veículos existentes */}
          {veiculos.length > 0 && (
            <article className="panel-card p-5">
              <div className="flex items-center gap-2 mb-3">
                <CarFront size={16} className="text-brand-400" aria-hidden="true" />
                <h2 className="font-display text-sm font-bold text-white">Veículos cadastrados</h2>
              </div>
              <ul className="divide-y divide-white/5">
                {veiculos.map((v) => (
                  <li key={v.id} className="flex justify-between py-2.5 text-sm">
                    <span className="font-semibold text-white">{v.placa} · {v.modelo}</span>
                    <span className="text-slate-400">{v.cor}</span>
                  </li>
                ))}
              </ul>
            </article>
          )}

          {/* Formulário de cadastro */}
          <form onSubmit={cadastrar} className="panel-card grid gap-5 p-7">
            <h2 className="font-display text-lg font-bold text-white">Cadastrar novo veículo</h2>
            <label className="field-label">Placa<input name="placa" placeholder="Placa do veículo" className="field-control" required /></label>
            <label className="field-label">Modelo<input name="modelo" className="field-control" required /></label>
            <label className="field-label">Cor<input name="cor" className="field-control" required /></label>
            <button className="primary-action">Cadastrar veículo</button>
            {mensagem && (
              <p role="status" className="rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-3 text-sm text-brand-300">
                {mensagem}
              </p>
            )}
          </form>
        </>
      )}
    </section>
  );
}
