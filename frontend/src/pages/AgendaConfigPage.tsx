import { FormEvent, useEffect, useState } from "react";
import { api } from "../services/api";

type DiaSemana = "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY";
type Horario = {
  diaSemana: DiaSemana;
  aberto: boolean;
  horaAbertura: string | null;
  horaFechamento: string | null;
};
type Excecao = {
  id: number;
  data: string;
  descricao: string;
  fechado: boolean;
  horaAbertura: string | null;
  horaFechamento: string | null;
};

const dias: { valor: DiaSemana; rotulo: string }[] = [
  { valor: "MONDAY", rotulo: "Segunda-feira" },
  { valor: "TUESDAY", rotulo: "Terça-feira" },
  { valor: "WEDNESDAY", rotulo: "Quarta-feira" },
  { valor: "THURSDAY", rotulo: "Quinta-feira" },
  { valor: "FRIDAY", rotulo: "Sexta-feira" },
  { valor: "SATURDAY", rotulo: "Sábado" },
  { valor: "SUNDAY", rotulo: "Domingo" }
];

const opcoesHorario = Array.from({ length: 48 }, (_, indice) => {
  const hora = Math.floor(indice / 2).toString().padStart(2, "0");
  const minuto = indice % 2 === 0 ? "00" : "30";
  return `${hora}:${minuto}`;
});

function dataLocal(date: Date) {
  const ajuste = date.getTimezoneOffset() * 60_000;
  return new Date(date.getTime() - ajuste).toISOString().slice(0, 10);
}

export default function AgendaConfigPage() {
  const [horarios, setHorarios] = useState<Horario[]>([]);
  const [excecoes, setExcecoes] = useState<Excecao[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [salvandoHorarios, setSalvandoHorarios] = useState(false);
  const [mensagem, setMensagem] = useState("");
  const [erroMensagem, setErroMensagem] = useState(false);
  const [excecaoFechada, setExcecaoFechada] = useState(true);

  function mostrarMensagem(texto: string, erro = false) {
    setMensagem(texto);
    setErroMensagem(erro);
  }

  async function carregar() {
    setCarregando(true);
    try {
      const [horariosResponse, excecoesResponse] = await Promise.all([
        api.get<Horario[]>("/gerente/agenda/horarios-funcionamento"),
        api.get<Excecao[]>("/gerente/agenda/excecoes")
      ]);
      setHorarios(horariosResponse.data);
      setExcecoes(excecoesResponse.data);
      mostrarMensagem("");
    } catch (error: any) {
      mostrarMensagem(error?.response?.data?.message ?? "Não foi possível carregar a configuração da agenda.", true);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => { void carregar(); }, []);

  function atualizarDia(dia: DiaSemana, alteracoes: Partial<Horario>) {
    setHorarios((atuais) => atuais.map((horario) =>
      horario.diaSemana === dia ? { ...horario, ...alteracoes } : horario
    ));
  }

  async function salvarHorarios() {
    const horarioInvalido = horarios.find((horario) =>
      horario.aberto
      && (!horario.horaAbertura || !horario.horaFechamento || horario.horaFechamento <= horario.horaAbertura)
    );
    if (horarioInvalido) {
      mostrarMensagem(`Confira os horários de abertura e fechamento de ${dias.find((dia) => dia.valor === horarioInvalido.diaSemana)?.rotulo ?? "cada dia aberto"}.`, true);
      return;
    }
    setSalvandoHorarios(true);
    try {
      const payload = dias.map(({ valor }) => {
        const horario = horarios.find((item) => item.diaSemana === valor);
        return {
          diaSemana: valor,
          aberto: horario?.aberto ?? false,
          horaAbertura: horario?.aberto ? horario.horaAbertura : null,
          horaFechamento: horario?.aberto ? horario.horaFechamento : null
        };
      });
      const { data } = await api.put<Horario[]>("/gerente/agenda/horarios-funcionamento", payload);
      setHorarios(data);
      mostrarMensagem("Horários de funcionamento atualizados.");
    } catch (error: any) {
      mostrarMensagem(error?.response?.data?.message ?? "Não foi possível salvar os horários.", true);
    } finally {
      setSalvandoHorarios(false);
    }
  }

  async function criarExcecao(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    const fechado = form.get("fechado") === "true";
    try {
      await api.post("/gerente/agenda/excecoes", {
        data: form.get("data"),
        descricao: form.get("descricao"),
        fechado,
        horaAbertura: fechado ? null : form.get("horaAbertura"),
        horaFechamento: fechado ? null : form.get("horaFechamento")
      });
      formElement.reset();
      setExcecaoFechada(true);
      mostrarMensagem("Exceção de agenda cadastrada.");
      await carregar();
    } catch (error: any) {
      mostrarMensagem(error?.response?.data?.message ?? "Não foi possível cadastrar a exceção.", true);
    }
  }

  async function removerExcecao(excecao: Excecao) {
    if (!window.confirm(`Remover a exceção de ${excecao.data}?`)) return;
    try {
      await api.delete(`/gerente/agenda/excecoes/${excecao.id}`);
      setExcecoes((atuais) => atuais.filter((item) => item.id !== excecao.id));
      mostrarMensagem("Exceção removida. A data voltou a seguir o horário semanal.");
    } catch (error: any) {
      mostrarMensagem(error?.response?.data?.message ?? "Não foi possível remover a exceção.", true);
    }
  }

  if (carregando) {
    return <p className="text-sm text-slate-400">Carregando configuração da agenda...</p>;
  }

  return (
    <section className="space-y-6">
      <header>
        <p className="page-eyebrow">Configurações</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Agenda e funcionamento</h1>
        <p className="mt-2 text-sm text-slate-400">
          Defina o horário semanal e cadastre feriados ou horários especiais. Agendamentos ocupam apenas o período do serviço e não podem se sobrepor.
        </p>
      </header>

      {mensagem && (
        <p
          role={erroMensagem ? "alert" : "status"}
          className={`rounded-xl border px-4 py-3 text-sm ${erroMensagem
            ? "border-red-400/20 bg-red-400/10 text-red-300"
            : "border-brand-400/20 bg-brand-500/10 text-brand-300"}`}
        >
          {mensagem}
        </p>
      )}

      <article className="panel-card space-y-4 p-5 sm:p-7">
        <h2 className="font-display text-xl font-bold text-white">Horário por dia da semana</h2>
        <div className="space-y-3">
          {dias.map(({ valor, rotulo }) => {
            const horario = horarios.find((item) => item.diaSemana === valor);
            return (
              <div key={valor} className="grid items-center gap-3 rounded-xl border border-white/10 p-4 sm:grid-cols-[1fr_auto_1fr_1fr]">
                <span className="font-medium text-white">{rotulo}</span>
                <label className="flex items-center gap-2 text-sm text-slate-300">
                  <input
                    type="checkbox"
                    checked={horario?.aberto ?? false}
                    onChange={(event) => atualizarDia(valor, { aberto: event.target.checked })}
                  />
                  Aberto
                </label>
                <label className="field-label">
                  Abertura
                  <select
                    className="field-control"
                    value={horario?.horaAbertura?.slice(0, 5) ?? ""}
                    disabled={!horario?.aberto}
                    onChange={(event) => atualizarDia(valor, { horaAbertura: event.target.value })}
                  >
                    <option value="">Selecione</option>
                    {opcoesHorario.map((hora) => <option key={hora} value={hora}>{hora}</option>)}
                  </select>
                </label>
                <label className="field-label">
                  Fechamento
                  <select
                    className="field-control"
                    value={horario?.horaFechamento?.slice(0, 5) ?? ""}
                    disabled={!horario?.aberto}
                    onChange={(event) => atualizarDia(valor, { horaFechamento: event.target.value })}
                  >
                    <option value="">Selecione</option>
                    {opcoesHorario.map((hora) => <option key={hora} value={hora}>{hora}</option>)}
                  </select>
                </label>
              </div>
            );
          })}
        </div>
        <button type="button" className="primary-action" onClick={salvarHorarios} disabled={salvandoHorarios}>
          {salvandoHorarios ? "Salvando..." : "Salvar horário semanal"}
        </button>
      </article>

      <article className="panel-card space-y-5 p-5 sm:p-7">
        <div>
          <h2 className="font-display text-xl font-bold text-white">Feriados e exceções</h2>
          <p className="mt-1 text-sm text-slate-400">Uma exceção substitui o horário semanal somente na data selecionada.</p>
        </div>
        <form onSubmit={criarExcecao} className="grid gap-4 sm:grid-cols-2">
          <label className="field-label">
            Data
            <input name="data" type="date" min={dataLocal(new Date())} className="field-control" required />
          </label>
          <label className="field-label">
            Descrição
            <input name="descricao" maxLength={160} className="field-control" placeholder="Ex.: Feriado" required />
          </label>
          <label className="field-label">
            Funcionamento
            <select
              name="fechado"
              className="field-control"
              value={excecaoFechada ? "true" : "false"}
              onChange={(event) => setExcecaoFechada(event.target.value === "true")}
            >
              <option value="true">Fechado</option>
              <option value="false">Horário especial</option>
            </select>
          </label>
          <div className="grid grid-cols-2 gap-3">
            <label className="field-label">
              Abertura
              <select
                name="horaAbertura"
                className="field-control"
                disabled={excecaoFechada}
                required={!excecaoFechada}
                defaultValue=""
              >
                <option value="">Selecione</option>
                {opcoesHorario.map((hora) => <option key={hora} value={hora}>{hora}</option>)}
              </select>
            </label>
            <label className="field-label">
              Fechamento
              <select
                name="horaFechamento"
                className="field-control"
                disabled={excecaoFechada}
                required={!excecaoFechada}
                defaultValue=""
              >
                <option value="">Selecione</option>
                {opcoesHorario.map((hora) => <option key={hora} value={hora}>{hora}</option>)}
              </select>
            </label>
          </div>
          <button className="primary-action sm:col-span-2">Adicionar exceção</button>
        </form>

        <ul className="divide-y divide-white/5">
          {excecoes.map((excecao) => (
            <li key={excecao.id} className="flex flex-wrap items-center justify-between gap-3 py-3 text-sm">
              <span className="text-white">
                {new Date(`${excecao.data}T12:00:00`).toLocaleDateString("pt-BR")} · {excecao.descricao}
                <span className="ml-2 text-slate-400">
                  {excecao.fechado ? "Fechado" : `${excecao.horaAbertura}–${excecao.horaFechamento}`}
                </span>
              </span>
              <button type="button" className="text-red-300 hover:text-red-200" onClick={() => void removerExcecao(excecao)}>
                Remover
              </button>
            </li>
          ))}
          {excecoes.length === 0 && <li className="py-2 text-sm text-slate-500">Nenhuma exceção cadastrada.</li>}
        </ul>
      </article>
    </section>
  );
}
