import { FormEvent, useCallback, useEffect, useMemo, useState } from "react";
import {
  BadgeCheck,
  CalendarDays,
  CarFront,
  Check,
  ChevronLeft,
  ChevronRight,
  ClipboardList,
  Clock3,
  Droplets,
  ShieldCheck,
  Sparkles
} from "lucide-react";
import type { LucideIcon } from "lucide-react";
import espumaImage from "../assets/images/espuma-neon.jpg";
import rodaImage from "../assets/images/lavagem-roda.jpg";
import ceraImage from "../assets/images/cera.jpg";
import higienizacaoImage from "../assets/images/higienizacao.jpg";
import { api } from "../services/api";
import type { Agendamento, OrdemServico, TipoServico } from "../types";

type ClienteResumo = { nome: string; email: string };
type Veiculo = { id: number; placa: string; modelo: string; cor: string };
type CalendarioDia = { data: string; disponivel: boolean; motivo: string | null };
type ApresentacaoServico = { Icon: LucideIcon; imagem: string; resumo: string };

const moeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

function apresentacaoServico(servico: TipoServico): ApresentacaoServico {
  const identificador = `${servico.categoria ?? ""} ${servico.descricao}`
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase();

  if (identificador.includes("higien")) {
    return {
      Icon: BadgeCheck,
      imagem: higienizacaoImage,
      resumo: "Atenção especial aos bancos, carpetes e detalhes do interior."
    };
  }
  if (identificador.includes("cera")) {
    return {
      Icon: ShieldCheck,
      imagem: ceraImage,
      resumo: "Proteção adicional e acabamento com brilho mais intenso."
    };
  }
  if (identificador.includes("completa")) {
    return {
      Icon: Sparkles,
      imagem: espumaImage,
      resumo: "Cuidado por dentro e por fora, com atenção aos acabamentos."
    };
  }
  return {
    Icon: Droplets,
    imagem: rodaImage,
    resumo: "Limpeza externa cuidadosa para renovar o brilho do dia a dia."
  };
}

function formatarDataLocal(ano: number, mes: number, dia: number) {
  return `${ano}-${String(mes + 1).padStart(2, "0")}-${String(dia).padStart(2, "0")}`;
}

export default function ClientePage() {
  const [cliente, setCliente] = useState<ClienteResumo | null>(null);
  const [veiculos, setVeiculos] = useState<Veiculo[]>([]);
  const [servicos, setServicos] = useState<TipoServico[]>([]);
  const [ordens, setOrdens] = useState<OrdemServico[]>([]);
  const [agendamentos, setAgendamentos] = useState<Agendamento[]>([]);
  const [veiculoId, setVeiculoId] = useState("");
  const [servicoIds, setServicoIds] = useState<number[]>([]);
  const [dataAgendamento, setDataAgendamento] = useState("");
  const [horarios, setHorarios] = useState<string[]>([]);
  const [horarioSelecionado, setHorarioSelecionado] = useState("");
  const [mesCalendario, setMesCalendario] = useState(() => {
    const hoje = new Date();
    return new Date(hoje.getFullYear(), hoje.getMonth(), 1);
  });
  const [calendarioAberto, setCalendarioAberto] = useState(false);
  const [diasCalendario, setDiasCalendario] = useState<CalendarioDia[]>([]);
  const [carregandoCalendario, setCarregandoCalendario] = useState(false);
  const [erroCalendario, setErroCalendario] = useState("");
  const [carregandoHorarios, setCarregandoHorarios] = useState(false);
  const [erroHorarios, setErroHorarios] = useState("");
  const [erro, setErro] = useState("");
  const [mensagem, setMensagem] = useState("");
  const [mensagemAgendamento, setMensagemAgendamento] = useState("");

  const carregar = useCallback(async () => {
    try {
      const [perfil, listaVeiculos, listaOrdens, listaAgendamentos, listaServicos] = await Promise.all([
        api.get("/cliente/perfil"),
        api.get("/cliente/veiculos"),
        api.get("/cliente/ordens"),
        api.get("/cliente/agendamentos"),
        api.get("/cliente/servicos-ativos")
      ]);
      setCliente(perfil.data);
      setVeiculos(listaVeiculos.data);
      setOrdens(listaOrdens.data);
      setAgendamentos(listaAgendamentos.data);
      setServicos(listaServicos.data);
      setErro("");
    } catch {
      setErro("Não foi possível carregar sua área. Tente entrar novamente.");
    }
  }, []);

  useEffect(() => { void carregar(); }, [carregar]);

  const chaveMes = `${mesCalendario.getFullYear()}-${String(mesCalendario.getMonth() + 1).padStart(2, "0")}`;
  useEffect(() => {
    let ativo = true;
    setCarregandoCalendario(true);
    setErroCalendario("");
    api.get<CalendarioDia[]>(`/cliente/calendario?mes=${chaveMes}`)
      .then(({ data }) => {
        if (ativo) setDiasCalendario(data);
      })
      .catch(() => {
        if (ativo) {
          setDiasCalendario([]);
          setErroCalendario("Não foi possível carregar a disponibilidade do calendário.");
        }
      })
      .finally(() => {
        if (ativo) setCarregandoCalendario(false);
      });
    return () => { ativo = false; };
  }, [chaveMes]);

  useEffect(() => {
    setHorarioSelecionado("");
    if (!dataAgendamento || servicoIds.length === 0) {
      setHorarios([]);
      setErroHorarios("");
      return;
    }

    let ativo = true;
    const parametros = new URLSearchParams({
      data: dataAgendamento,
    });
    servicoIds.forEach((id) => parametros.append("servicoIds", String(id)));
    setCarregandoHorarios(true);
    setErroHorarios("");
    api.get<string[]>(`/cliente/horarios-disponiveis?${parametros.toString()}`)
      .then(({ data }) => {
        if (ativo) setHorarios(data);
      })
      .catch(() => {
        if (ativo) {
          setHorarios([]);
          setErroHorarios("Não foi possível consultar os horários disponíveis.");
        }
      })
      .finally(() => {
        if (ativo) setCarregandoHorarios(false);
      });

    return () => { ativo = false; };
  }, [dataAgendamento, servicoIds]);

  async function cadastrarVeiculo(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    try {
      await api.post("/cliente/veiculos", {
        placa: form.get("placa"),
        modelo: form.get("modelo"),
        cor: form.get("cor")
      });
      formElement.reset();
      setMensagem("Veículo cadastrado.");
      await carregar();
    } catch (error: any) {
      setMensagem(error?.response?.data?.message ?? "Não foi possível cadastrar o veículo.");
    }
  }

  async function cancelarAgendamento(id: number) {
    if (!window.confirm(`Cancelar o agendamento #${id}?`)) return;
    try {
      await api.delete(`/cliente/agendamentos/${id}`);
      setMensagemAgendamento(`Agendamento #${id} cancelado.`);
      await carregar();
    } catch (error: any) {
      setMensagemAgendamento(error?.response?.data?.message ?? "Não foi possível cancelar o agendamento.");
    }
  }

  async function cancelarOrdem(id: number) {
    if (!window.confirm(`Cancelar a ordem #${id}?`)) return;
    try {
      await api.delete(`/cliente/ordens/${id}`);
      setMensagem(`Ordem #${id} cancelada.`);
      await carregar();
    } catch (error: any) {
      setMensagem(error?.response?.data?.message ?? "Não foi possível cancelar a ordem.");
    }
  }

  async function removerVeiculo(id: number) {
    if (!window.confirm("Remover este veículo da sua conta?")) return;
    try {
      await api.delete(`/cliente/veiculos/${id}`);
      setMensagem("Veículo removido.");
      await carregar();
    } catch (error: any) {
      setMensagem(error?.response?.data?.message ?? "Não foi possível remover o veículo.");
    }
  }

  async function solicitarAgendamento(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    try {
      const { data } = await api.post<Agendamento>("/cliente/agendamentos", {
        veiculoId: Number(veiculoId),
        servicoIds,
        dataHora: horarioSelecionado,
      });
      setMensagemAgendamento(`Agendamento #${data.id} enviado para confirmacao da equipe.`);
      setHorarioSelecionado("");
      setDataAgendamento("");
      setServicoIds([]);
      await carregar();
    } catch (error: any) {
      setMensagemAgendamento(error?.response?.data?.message ?? "Não foi possível solicitar o agendamento.");
    }
  }

  function alternarServico(id: number) {
    setServicoIds((selecionados) =>
      selecionados.includes(id)
        ? selecionados.filter((selecionado) => selecionado !== id)
        : [...selecionados, id]
    );
  }

  const totalEstimado = servicos
    .filter((servico) => servicoIds.includes(servico.id))
    .reduce((total, servico) => total + servico.precoBase, 0);
  const duracaoEstimada = servicos
    .filter((servico) => servicoIds.includes(servico.id))
    .reduce((total, servico) => total + servico.duracaoMin, 0);
  const diasNoMes = new Date(mesCalendario.getFullYear(), mesCalendario.getMonth() + 1, 0).getDate();
  const primeiroDiaSemana = new Date(mesCalendario.getFullYear(), mesCalendario.getMonth(), 1).getDay();
  const disponibilidade = useMemo(
    () => new Map(diasCalendario.map((dia) => [dia.data, dia])),
    [diasCalendario]
  );
  const mesAtual = new Date();
  const podeVoltarMes = mesCalendario.getFullYear() > mesAtual.getFullYear()
    || (mesCalendario.getFullYear() === mesAtual.getFullYear() && mesCalendario.getMonth() > mesAtual.getMonth());
  const nomeMes = mesCalendario.toLocaleDateString("pt-BR", { month: "long", year: "numeric" });

  return (
    <section className="space-y-8">
      <header>
        <p className="page-eyebrow">Minha conta</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">
          Olá, {cliente?.nome?.split(" ")[0] ?? "Cliente"}
        </h1>
        <p className="mt-2 text-sm text-slate-400">{cliente?.email}</p>
      </header>

      {erro && <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">{erro}</p>}

      <div className="grid gap-6 xl:grid-cols-2">
        <article className="panel-card space-y-5 p-5 sm:p-7">
          <div className="flex items-center gap-3">
            <CarFront className="text-brand-400" aria-hidden="true" />
            <h2 className="font-display text-xl font-bold text-white">Meus veículos</h2>
          </div>
          <form onSubmit={cadastrarVeiculo} className="grid gap-3 sm:grid-cols-3">
            <input name="placa" placeholder="Placa" aria-label="Placa" className="field-control" required />
            <input name="modelo" placeholder="Modelo" aria-label="Modelo" className="field-control" required />
            <input name="cor" placeholder="Cor" aria-label="Cor" className="field-control" required />
            <button className="primary-action sm:col-span-3">Adicionar veículo</button>
          </form>
          {mensagem && <p role="status" className="text-sm text-brand-300">{mensagem}</p>}
          <ul className="divide-y divide-white/5">
            {veiculos.map((veiculo) => (
              <li key={veiculo.id} className="flex justify-between gap-3 py-3 text-sm">
                <span className="font-semibold text-white">{veiculo.placa} · {veiculo.modelo} · {veiculo.cor}</span>
                <button
                  type="button"
                  onClick={() => void removerVeiculo(veiculo.id)}
                  className="text-xs font-semibold text-red-300 hover:text-red-200"
                >
                  Remover
                </button>
              </li>
            ))}
            {veiculos.length === 0 && <li className="py-2 text-sm text-slate-500">Você ainda não cadastrou veículos.</li>}
          </ul>
        </article>

        <article className="panel-card space-y-5 p-5 sm:p-7">
          <div className="flex items-center gap-3">
            <ClipboardList className="text-brand-400" aria-hidden="true" />
            <h2 className="font-display text-xl font-bold text-white">Minhas ordens de serviço</h2>
          </div>
          <ul className="divide-y divide-white/5">
            {ordens.map((ordem) => (
              <li key={ordem.id} className="flex flex-wrap items-center justify-between gap-2 py-3 text-sm">
                <span className="text-white">
                  OS #{ordem.id} · {ordem.status}
                  {ordem.servicos.length > 0 && ` · ${ordem.servicos.join(", ")}`}
                </span>
                <span className="flex items-center gap-3 text-slate-400">
                  <span>{new Date(ordem.dataHora).toLocaleString("pt-BR")} · R$ {Number(ordem.valorTotal).toFixed(2)}</span>
                  {ordem.status === "AGUARDANDO" && (
                    <button
                      type="button"
                      onClick={() => void cancelarOrdem(ordem.id)}
                      className="rounded-lg border border-red-400/20 bg-red-500/10 px-2 py-1 text-xs font-semibold text-red-300 hover:bg-red-500/20"
                    >
                      Cancelar
                    </button>
                  )}
                </span>
              </li>
            ))}
            {ordens.length === 0 && <li className="py-2 text-sm text-slate-500">Você ainda não possui ordens.</li>}
          </ul>
        </article>
      </div>

      <article className="panel-card space-y-5 p-5 sm:p-7">
        <div>
          <p className="page-eyebrow">Novo pedido</p>
          <h2 className="mt-2 font-display text-xl font-bold text-white">Agendar uma lavagem</h2>
          <p className="mt-2 text-sm text-slate-400">
            Escolha o veículo, os serviços e um horário. A equipe confirma o agendamento e então a OS entra na fila.
          </p>
        </div>
        {veiculos.length === 0 ? (
          <p className="text-sm text-slate-400">Cadastre um veículo antes de solicitar um agendamento.</p>
        ) : (
          <form onSubmit={solicitarAgendamento} className="grid gap-5 md:grid-cols-2">
            <label className="field-label">
              Veículo
              <select className="field-control" value={veiculoId} onChange={(event) => setVeiculoId(event.target.value)} required>
                <option value="">Selecione seu veículo</option>
                {veiculos.map((veiculo) => (
                  <option key={veiculo.id} value={veiculo.id}>{veiculo.placa} · {veiculo.modelo}</option>
                ))}
              </select>
            </label>
            <div className="relative z-30 space-y-2">
              <span className="field-label">Data</span>
              <button
                type="button"
                className="field-control w-full text-left"
                aria-haspopup="dialog"
                aria-expanded={calendarioAberto}
                onClick={() => setCalendarioAberto((aberto) => !aberto)}
              >
                {dataAgendamento
                  ? new Date(`${dataAgendamento}T12:00:00`).toLocaleDateString("pt-BR")
                  : "Selecionar data"}
              </button>
              {calendarioAberto && <div role="dialog" aria-label="Selecionar data do agendamento" className="absolute left-0 top-full z-50 mt-2 max-h-[min(80vh,34rem)] w-full overflow-y-auto rounded-xl border border-white/10 bg-ink-950 p-4 shadow-2xl shadow-black/50 md:w-[24rem]">
                <span className="mb-3 flex items-center justify-between gap-3">
                  <button
                    type="button"
                    aria-label="Mês anterior"
                    className="rounded-lg p-2 text-slate-300 hover:bg-white/10 disabled:opacity-30"
                    disabled={!podeVoltarMes || carregandoCalendario}
                    onClick={() => setMesCalendario((atual) => new Date(atual.getFullYear(), atual.getMonth() - 1, 1))}
                  >
                    <ChevronLeft size={18} />
                  </button>
                  <span className="text-sm font-semibold capitalize text-white">{nomeMes}</span>
                  <button
                    type="button"
                    aria-label="Próximo mês"
                    className="rounded-lg p-2 text-slate-300 hover:bg-white/10 disabled:opacity-30"
                    disabled={carregandoCalendario}
                    onClick={() => setMesCalendario((atual) => new Date(atual.getFullYear(), atual.getMonth() + 1, 1))}
                  >
                    <ChevronRight size={18} />
                  </button>
                </span>
                <span className="grid grid-cols-7 gap-1 text-center text-[11px] text-slate-500">
                  {["D", "S", "T", "Q", "Q", "S", "S"].map((dia, index) => <span key={`${dia}-${index}`}>{dia}</span>)}
                </span>
                <span className="mt-2 grid grid-cols-7 gap-1">
                  {Array.from({ length: primeiroDiaSemana }, (_, index) => <span key={`vazio-${index}`} />)}
                  {Array.from({ length: diasNoMes }, (_, index) => {
                    const dia = index + 1;
                    const data = formatarDataLocal(mesCalendario.getFullYear(), mesCalendario.getMonth(), dia);
                    const status = disponibilidade.get(data);
                    const selecionado = dataAgendamento === data;
                    return (
                      <button
                        key={data}
                        type="button"
                        disabled={carregandoCalendario || !status?.disponivel}
                        aria-label={status?.motivo ? `${dia}, indisponível: ${status.motivo}` : `${dia}`}
                        aria-pressed={selecionado}
                        title={status?.motivo ?? (status?.disponivel ? "Disponível" : "Indisponível")}
                        onClick={() => {
                          setDataAgendamento(data);
                          setCalendarioAberto(false);
                        }}
                        className={`aspect-square rounded-lg text-sm transition disabled:cursor-not-allowed disabled:text-slate-700 ${
                          selecionado
                            ? "bg-brand-500 font-bold text-white"
                            : status?.disponivel
                              ? "text-slate-200 hover:bg-white/10"
                              : "text-slate-700 line-through"
                        }`}
                      >
                        {dia}
                      </button>
                    );
                  })}
                </span>
                <span className="mt-3 block text-xs text-slate-400">
                  {dataAgendamento
                    ? `Data selecionada: ${new Date(`${dataAgendamento}T12:00:00`).toLocaleDateString("pt-BR")}`
                    : "Selecione uma data disponível."}
                </span>
              </div>}
              {carregandoCalendario && <span className="block text-xs text-slate-500">Consultando calendário...</span>}
              {erroCalendario && <span role="alert" className="block text-xs text-red-300">{erroCalendario}</span>}
            </div>

            <fieldset className="space-y-3 md:col-span-2">
              <legend className="field-label mb-1">Escolha um ou mais serviços</legend>
              <p className="text-xs text-slate-500">Selecione os serviços desejados para ver o total estimado.</p>
              <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
                {servicos.map((servico) => {
                  const selecionado = servicoIds.includes(servico.id);
                  const apresentacao = apresentacaoServico(servico);
                  const Icon = apresentacao.Icon;
                  return (
                    <label
                      key={servico.id}
                      className={`group relative isolate flex min-h-[230px] cursor-pointer flex-col overflow-hidden rounded-2xl border text-left shadow-card transition duration-300 hover:-translate-y-1 hover:shadow-glow focus-within:outline focus-within:outline-2 focus-within:outline-offset-2 focus-within:outline-brand-400 ${
                        selecionado
                          ? "border-brand-400/70 shadow-glow"
                          : "border-white/10 hover:border-brand-400/40"
                      }`}
                    >
                      <img
                        src={apresentacao.imagem}
                        alt=""
                        aria-hidden="true"
                        loading="lazy"
                        className="absolute inset-0 -z-20 h-full w-full object-cover transition duration-300 group-hover:scale-105"
                      />
                      <span aria-hidden="true" className="absolute inset-0 -z-10 bg-gradient-to-t from-ink-950 via-ink-950/75 to-ink-950/25" />
                      {selecionado && <span aria-hidden="true" className="absolute inset-0 -z-10 bg-brand-500/10" />}
                      <input
                        type="checkbox"
                        className="peer sr-only"
                        checked={selecionado}
                        onChange={() => alternarServico(servico.id)}
                      />
                      <span className="flex min-h-[230px] flex-1 flex-col justify-between p-4 sm:p-5">
                        <span className="flex items-start justify-between">
                          <span className="flex h-10 w-10 items-center justify-center rounded-xl border border-brand-400/30 bg-ink-950/50 text-brand-300 backdrop-blur-sm">
                            <Icon size={20} aria-hidden="true" />
                          </span>
                          <span
                            aria-hidden="true"
                            className={`flex h-6 w-6 items-center justify-center rounded-full border transition ${
                              selecionado
                                ? "border-brand-300 bg-brand-400 text-ink-950"
                                : "border-white/50 bg-ink-950/40 text-transparent group-hover:border-brand-300"
                            }`}
                          >
                            {selecionado && <Check size={15} strokeWidth={3} />}
                          </span>
                        </span>
                        <span>
                          <span className="mb-1 block text-[10px] font-bold uppercase tracking-[0.16em] text-brand-300">A1A Care</span>
                          <span className="block font-display text-lg font-bold leading-tight text-white">{servico.descricao}</span>
                          <span className="mt-1 block min-h-10 text-xs leading-5 text-slate-300">{apresentacao.resumo}</span>
                          <span className="mt-3 flex items-end justify-between gap-2 border-t border-white/20 pt-3">
                            <span className="inline-flex items-center gap-1.5 text-xs text-slate-300">
                              <Clock3 size={14} aria-hidden="true" /> {servico.duracaoMin} min
                            </span>
                            <span className="font-display text-base font-bold text-white">{moeda.format(servico.precoBase)}</span>
                          </span>
                        </span>
                      </span>
                    </label>
                  );
                })}
              </div>
              {servicos.length === 0 && <p className="text-sm text-slate-500">Nenhum serviço disponível.</p>}
            </fieldset>

            <label className="field-label">
              Horário disponível
              <select
                className="field-control"
                value={horarioSelecionado}
                onChange={(event) => setHorarioSelecionado(event.target.value)}
                disabled={carregandoHorarios || horarios.length === 0}
                required
              >
                <option value="">
                  {carregandoHorarios ? "Buscando horários..." : "Selecione um horário"}
                </option>
                {horarios.map((horario) => (
                  <option key={horario} value={horario}>{horario.slice(11, 16)}</option>
                ))}
              </select>
            </label>
            <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-brand-400/20 bg-brand-500/5 px-4 py-3 md:col-span-2">
              <span className="text-sm font-medium text-slate-300">Estimativa do pedido</span>
              <span className="flex items-center gap-3 text-sm font-semibold text-white">
                {moeda.format(totalEstimado)}
                <span className="text-slate-400">· {duracaoEstimada} min</span>
              </span>
            </div>
            {erroHorarios && <p role="alert" className="text-sm text-red-300 md:col-span-2">{erroHorarios}</p>}
            <button
              className="primary-action md:col-span-2"
              disabled={!veiculoId || servicoIds.length === 0 || !horarioSelecionado || carregandoHorarios}
            >
              Solicitar agendamento
            </button>
          </form>
        )}
      </article>
      {mensagemAgendamento && <p role="status" className="text-sm text-brand-300">{mensagemAgendamento}</p>}

      <article className="panel-card space-y-5 p-5 sm:p-7">
        <div className="flex items-center gap-3">
          <CalendarDays className="text-brand-400" aria-hidden="true" />
          <h2 className="font-display text-xl font-bold text-white">Meus agendamentos</h2>
        </div>
        <ul className="divide-y divide-white/5">
          {agendamentos.map((agendamento) => (
            <li key={agendamento.id} className="flex flex-wrap items-center justify-between gap-3 py-3 text-sm">
              <span className="text-white">
                Agendamento #{agendamento.id}
                {agendamento.ordemServicoId ? ` · OS #${agendamento.ordemServicoId}` : " · Aguardando confirmação"}
                {agendamento.servicos.length > 0 && ` · ${agendamento.servicos.join(", ")}`}
              </span>
              <span className="flex items-center gap-3 text-slate-400">
                <span>{new Date(agendamento.dataHora).toLocaleString()} · {agendamento.status}</span>
                {(agendamento.status === "AGENDADO" || agendamento.status === "CONFIRMADO") && (
                  <button
                    type="button"
                    onClick={() => void cancelarAgendamento(agendamento.id)}
                    className="rounded-lg border border-red-400/20 bg-red-500/10 px-2 py-1 text-xs font-semibold text-red-300 hover:bg-red-500/20"
                  >
                    Cancelar
                  </button>
                )}
              </span>
            </li>
          ))}
          {agendamentos.length === 0 && <li className="py-2 text-sm text-slate-500">Você ainda não possui agendamentos.</li>}
        </ul>
      </article>
    </section>
  );
}
