import { FormEvent, useCallback, useEffect, useMemo, useState } from "react";
import { api } from "../services/api";
import type { Agendamento, TipoServico } from "../types";

type Cliente = { id: number; nome: string; cpf: string; email: string };
type Veiculo = { id: number; placa: string; modelo: string; cor: string };
type PaginaClientes = { content: Cliente[]; totalPages: number };

export default function AtendimentoPresencialPage() {
  const [clientes, setClientes] = useState<Cliente[]>([]);
  const [servicos, setServicos] = useState<TipoServico[]>([]);
  const [cliente, setCliente] = useState<Cliente | null>(null);
  const [veiculos, setVeiculos] = useState<Veiculo[]>([]);
  const [veiculoId, setVeiculoId] = useState("");
  const [servicoIds, setServicoIds] = useState<number[]>([]);
  const [busca, setBusca] = useState("");
  const [cpf, setCpf] = useState("");
  const [placa, setPlaca] = useState("");
  const [novoCliente, setNovoCliente] = useState(false);
  const [erro, setErro] = useState("");
  const [mensagem, setMensagem] = useState("");
  const [enviando, setEnviando] = useState(false);

  const carregar = useCallback(async () => {
    try {
      const todos: Cliente[] = [];
      let pagina = 0;
      let totalPaginas = 1;
      while (pagina < totalPaginas) {
        const { data } = await api.get<PaginaClientes>(`/clientes?page=${pagina}&size=100&sort=nome,asc`);
        todos.push(...data.content);
        totalPaginas = data.totalPages;
        pagina += 1;
      }
      const { data: listaServicos } = await api.get<TipoServico[]>("/tipos-servico");
      setClientes(todos);
      setServicos(listaServicos.filter((servico) => servico.ativo !== false));
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível carregar os dados do atendimento.");
    }
  }, []);

  useEffect(() => { void carregar(); }, [carregar]);

  const clientesFiltrados = useMemo(() => {
    const termo = busca.trim().toLocaleLowerCase("pt-BR");
    return termo
      ? clientes.filter((item) =>
          `${item.nome} ${item.cpf} ${item.email}`.toLocaleLowerCase("pt-BR").includes(termo)
        )
      : clientes;
  }, [busca, clientes]);

  async function selecionarCliente(selecionado: Cliente) {
    setErro("");
    setMensagem("");
    setCliente(selecionado);
    setVeiculos([]);
    setVeiculoId("");
    try {
      const { data } = await api.get<Veiculo[]>(`/veiculos/cliente/${selecionado.id}`);
      setVeiculos(data);
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível carregar os veículos.");
    }
  }

  async function buscarCpf(event: FormEvent) {
    event.preventDefault();
    setErro("");
    try {
      const { data } = await api.get<Cliente>(`/clientes/buscar?cpf=${encodeURIComponent(cpf)}`);
      await selecionarCliente(data);
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Cliente não encontrado.");
    }
  }

  async function buscarPlaca(event: FormEvent) {
    event.preventDefault();
    setErro("");
    try {
      const { data: veiculo } = await api.get<Veiculo & { clienteId: number }>(
        `/veiculos/placa/${encodeURIComponent(placa)}`
      );
      const { data: dono } = await api.get<Cliente>(`/clientes/${veiculo.clienteId}`);
      await selecionarCliente(dono);
      setVeiculoId(String(veiculo.id));
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Veículo não encontrado.");
    }
  }

  async function cadastrarCliente(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    setErro("");
    try {
      const { data } = await api.post<Cliente>("/clientes", {
        nome: form.get("nome"),
        cpf: form.get("cpf"),
        telefone: form.get("telefone"),
        email: form.get("email"),
        senha: form.get("senha"),
        consentimentoLGPD: true,
      });
      setClientes((atuais) => [...atuais, data]);
      await selecionarCliente(data);
      setNovoCliente(false);
      setMensagem(`Cliente ${data.nome} cadastrado.`);
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível cadastrar o cliente.");
    }
  }

  async function cadastrarVeiculo(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!cliente) return;
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    setErro("");
    try {
      const { data } = await api.post<Veiculo>("/veiculos", {
        placa: form.get("placa"),
        modelo: form.get("modelo"),
        cor: form.get("cor"),
        clienteId: cliente.id,
      });
      setVeiculos((atuais) => [...atuais, data]);
      setVeiculoId(String(data.id));
      formElement.reset();
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível cadastrar o veículo.");
    }
  }

  function alternarServico(id: number) {
    setServicoIds((selecionados) =>
      selecionados.includes(id)
        ? selecionados.filter((item) => item !== id)
        : [...selecionados, id]
    );
  }

  async function registrarAtendimento(event: FormEvent) {
    event.preventDefault();
    if (!cliente || !veiculoId || servicoIds.length === 0) return;
    setEnviando(true);
    setErro("");
    setMensagem("");
    try {
      const { data } = await api.post<Agendamento>("/agendamentos/presencial", {
        clienteId: cliente.id,
        veiculoId: Number(veiculoId),
        servicoIds,
      });
      setMensagem(`Atendimento confirmado: agendamento #${data.id} e OS #${data.ordemServicoId} criada na fila.`);
      setServicoIds([]);
    } catch (error: any) {
      setErro(error?.response?.data?.message ?? "Não foi possível registrar o atendimento.");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <section className="mx-auto max-w-4xl space-y-6">
      <header>
        <p className="page-eyebrow">Balcão</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Atendimento presencial</h1>
        <p className="mt-2 text-sm text-slate-400">
          Confirme o cliente e o veículo, selecione os serviços e crie uma OS na fila sem atribuir um lavador.
        </p>
      </header>

      {erro && <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">{erro}</p>}
      {mensagem && <p role="status" className="rounded-xl border border-emerald-400/20 bg-emerald-400/10 px-4 py-3 text-sm text-emerald-300">{mensagem}</p>}

      <article className="panel-card space-y-4 p-5 sm:p-7">
        <h2 className="font-display text-lg font-bold text-white">1. Localizar ou cadastrar cliente</h2>
        <div className="grid gap-3 md:grid-cols-2">
          <form onSubmit={buscarCpf} className="flex gap-2">
            <input className="field-control min-w-0 flex-1" placeholder="Buscar por CPF" value={cpf} onChange={(event) => setCpf(event.target.value)} />
            <button className="primary-action shrink-0">Buscar CPF</button>
          </form>
          <form onSubmit={buscarPlaca} className="flex gap-2">
            <input className="field-control min-w-0 flex-1" placeholder="Buscar por placa" value={placa} onChange={(event) => setPlaca(event.target.value)} />
            <button className="primary-action shrink-0">Buscar placa</button>
          </form>
        </div>
        <label className="field-label">
          Clientes cadastrados
          <input className="field-control mb-2" placeholder="Filtrar por nome, CPF ou e-mail" value={busca} onChange={(event) => setBusca(event.target.value)} />
          <select className="field-control" value={cliente?.id ?? ""} onChange={(event) => {
            const encontrado = clientes.find((item) => String(item.id) === event.target.value);
            if (encontrado) void selecionarCliente(encontrado);
          }}>
            <option value="">Selecione um cliente</option>
            {clientesFiltrados.map((item) => <option key={item.id} value={item.id}>{item.nome} · {item.cpf}</option>)}
          </select>
        </label>
        <button type="button" className="text-sm font-semibold text-brand-300 hover:text-brand-200" onClick={() => setNovoCliente((atual) => !atual)}>
          {novoCliente ? "Cancelar cadastro" : "Cadastrar novo cliente"}
        </button>
        {novoCliente && (
          <form onSubmit={cadastrarCliente} className="grid gap-3 sm:grid-cols-2">
            <input name="nome" className="field-control" placeholder="Nome completo" required />
            <input name="cpf" className="field-control" placeholder="CPF" required />
            <input name="telefone" className="field-control" placeholder="Telefone" required />
            <input name="email" type="email" className="field-control" placeholder="E-mail" required />
            <input name="senha" type="password" minLength={8} className="field-control sm:col-span-2" placeholder="Senha inicial (mín. 8 caracteres)" required />
            <button className="primary-action sm:col-span-2">Cadastrar cliente</button>
          </form>
        )}
      </article>

      {cliente && (
        <div className="space-y-5">
          <article className="panel-card space-y-4 p-5 sm:p-7">
            <h2 className="font-display text-lg font-bold text-white">2. Veículo de {cliente.nome}</h2>
            <label className="field-label">
              Veículo
              <select className="field-control" value={veiculoId} onChange={(event) => setVeiculoId(event.target.value)} required>
                <option value="">Selecione um veículo</option>
                {veiculos.map((item) => <option key={item.id} value={item.id}>{item.placa} · {item.modelo} · {item.cor}</option>)}
              </select>
            </label>
            <form onSubmit={cadastrarVeiculo} className="grid gap-2 sm:grid-cols-4">
              <input name="placa" className="field-control" placeholder="Placa" required />
              <input name="modelo" className="field-control" placeholder="Modelo" required />
              <input name="cor" className="field-control" placeholder="Cor" required />
              <button className="rounded-xl border border-white/10 px-3 py-2 text-sm text-slate-300 hover:bg-white/5">Adicionar veículo</button>
            </form>
          </article>
          <form onSubmit={registrarAtendimento}>
            <article className="panel-card space-y-4 p-5 sm:p-7">
              <h2 className="font-display text-lg font-bold text-white">3. Serviços</h2>
              <fieldset className="space-y-2">
                <legend className="sr-only">Selecione serviços</legend>
                {servicos.map((servico) => (
                  <label key={servico.id} className="flex items-center justify-between gap-3 rounded-xl border border-white/10 p-3 text-sm">
                    <span className="flex items-center gap-3 text-white">
                      <input type="checkbox" checked={servicoIds.includes(servico.id)} onChange={() => alternarServico(servico.id)} />
                      {servico.descricao}
                    </span>
                    <span className="text-slate-400">R$ {Number(servico.precoBase).toFixed(2)} · {servico.duracaoMin} min</span>
                  </label>
                ))}
              </fieldset>
              <button disabled={enviando || !veiculoId || servicoIds.length === 0} className="primary-action w-full disabled:opacity-50">
                {enviando ? "Registrando..." : "Confirmar atendimento e criar OS"}
              </button>
            </article>
          </form>
        </div>
      )}
    </section>
  );
}
