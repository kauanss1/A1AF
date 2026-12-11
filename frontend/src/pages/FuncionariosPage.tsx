import { FormEvent, useCallback, useEffect, useState } from "react";
import { UserRound, Pencil, UserX, Plus, X, ChevronDown, ChevronUp } from "lucide-react";
import { api } from "../services/api";

type StatusFuncionario = "DISPONIVEL" | "OCUPADO" | "FOLGA" | "INATIVO";

type Funcionario = {
  id: number;
  nome: string;
  cpf: string;
  telefone: string;
  email: string;
  salario: number;
  especialidade: string;
  status: StatusFuncionario;
  ativo: boolean;
};

type FuncionarioForm = {
  nome: string;
  cpf: string;
  telefone: string;
  email: string;
  senha: string;
  salario: string;
  dataAdmissao: string;
  especialidade: string;
  status: StatusFuncionario;
};

const FORM_VAZIO: FuncionarioForm = {
  nome: "",
  cpf: "",
  telefone: "",
  email: "",
  senha: "",
  salario: "",
  dataAdmissao: "",
  especialidade: "",
  status: "DISPONIVEL",
};

const STATUS_OPTIONS: { valor: StatusFuncionario; rotulo: string }[] = [
  { valor: "DISPONIVEL", rotulo: "Disponível" },
  { valor: "OCUPADO", rotulo: "Ocupado" },
  { valor: "FOLGA", rotulo: "De folga" },
  { valor: "INATIVO", rotulo: "Inativo" },
];

const statusCor: Record<StatusFuncionario, string> = {
  DISPONIVEL: "border-emerald-400/20 bg-emerald-400/10 text-emerald-300",
  OCUPADO: "border-blue-400/20 bg-blue-400/10 text-blue-300",
  FOLGA: "border-amber-400/20 bg-amber-400/10 text-amber-300",
  INATIVO: "border-slate-400/20 bg-slate-400/10 text-slate-400",
};

export default function FuncionariosPage() {
  const [lista, setLista] = useState<Funcionario[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erroLista, setErroLista] = useState("");

  /* Formulário de cadastro */
  const [mostrarFormCadastro, setMostrarFormCadastro] = useState(false);
  const [formCadastro, setFormCadastro] = useState<FuncionarioForm>(FORM_VAZIO);
  const [salvandoCadastro, setSalvandoCadastro] = useState(false);
  const [mensagemCadastro, setMensagemCadastro] = useState("");
  const [erroCadastro, setErroCadastro] = useState(false);

  /* Edição inline */
  const [editandoId, setEditandoId] = useState<number | null>(null);
  const [formEdicao, setFormEdicao] = useState<FuncionarioForm>(FORM_VAZIO);
  const [salvandoEdicao, setSalvandoEdicao] = useState(false);
  const [mensagemEdicao, setMensagemEdicao] = useState("");
  const [erroEdicao, setErroEdicao] = useState(false);

  /* Desativação */
  const [desativandoId, setDesativandoId] = useState<number | null>(null);

  const carregar = useCallback(async () => {
    setCarregando(true);
    setErroLista("");
    try {
      const { data } = await api.get<Funcionario[]>("/funcionarios");
      setLista(data);
    } catch (error: any) {
      setErroLista(error?.response?.data?.message ?? "Não foi possível carregar os funcionários.");
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => { void carregar(); }, [carregar]);

  function atualizarFormCadastro(campo: keyof FuncionarioForm, valor: string) {
    setFormCadastro((f) => ({ ...f, [campo]: valor }));
  }

  async function cadastrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSalvandoCadastro(true);
    setMensagemCadastro("");
    setErroCadastro(false);
    try {
      await api.post("/funcionarios", {
        ...formCadastro,
        salario: Number(formCadastro.salario),
      });
      setMensagemCadastro("Funcionário cadastrado com sucesso!");
      setFormCadastro(FORM_VAZIO);
      setMostrarFormCadastro(false);
      await carregar();
    } catch (error: any) {
      setMensagemCadastro(error?.response?.data?.message ?? "Não foi possível cadastrar o funcionário.");
      setErroCadastro(true);
    } finally {
      setSalvandoCadastro(false);
    }
  }

  function abrirEdicao(func: Funcionario) {
    setEditandoId(func.id);
    setFormEdicao({
      nome: func.nome,
      cpf: func.cpf,
      telefone: func.telefone,
      email: func.email,
      senha: "",
      salario: String(func.salario),
      dataAdmissao: "",
      especialidade: func.especialidade,
      status: func.status,
    });
    setMensagemEdicao("");
    setErroEdicao(false);
  }

  function atualizarFormEdicao(campo: keyof FuncionarioForm, valor: string) {
    setFormEdicao((f) => ({ ...f, [campo]: valor }));
  }

  async function salvarEdicao(event: FormEvent<HTMLFormElement>, id: number) {
    event.preventDefault();
    setSalvandoEdicao(true);
    setMensagemEdicao("");
    setErroEdicao(false);
    try {
      await api.put(`/funcionarios/${id}`, {
        ...formEdicao,
        salario: Number(formEdicao.salario),
      });
      setMensagemEdicao("Funcionário atualizado!");
      setEditandoId(null);
      await carregar();
    } catch (error: any) {
      setMensagemEdicao(error?.response?.data?.message ?? "Não foi possível atualizar o funcionário.");
      setErroEdicao(true);
    } finally {
      setSalvandoEdicao(false);
    }
  }

  async function desativar(id: number, nome: string) {
    if (!window.confirm(`Desativar o funcionário "${nome}"?`)) return;
    setDesativandoId(id);
    try {
      await api.delete(`/funcionarios/${id}`);
      await carregar();
    } catch (error: any) {
      alert(error?.response?.data?.message ?? "Não foi possível desativar o funcionário.");
    } finally {
      setDesativandoId(null);
    }
  }

  return (
    <section className="mx-auto max-w-5xl space-y-6">
      <header className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <p className="page-eyebrow">Equipe</p>
          <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Funcionários</h1>
          <p className="mt-2 text-sm text-slate-400">Gerencie os lavadores e atendentes da equipe.</p>
        </div>
        <button
          type="button"
          onClick={() => { setMostrarFormCadastro((v) => !v); setMensagemCadastro(""); }}
          className="flex items-center gap-2 primary-action"
        >
          {mostrarFormCadastro ? <X size={16} aria-hidden="true" /> : <Plus size={16} aria-hidden="true" />}
          {mostrarFormCadastro ? "Cancelar" : "Novo funcionário"}
        </button>
      </header>

      {/* Mensagem geral de cadastro */}
      {mensagemCadastro && !mostrarFormCadastro && (
        <p
          role={erroCadastro ? "alert" : "status"}
          className={`rounded-xl border px-4 py-3 text-sm ${
            erroCadastro
              ? "border-red-400/20 bg-red-400/10 text-red-300"
              : "border-emerald-400/20 bg-emerald-400/10 text-emerald-300"
          }`}
        >
          {mensagemCadastro}
        </p>
      )}

      {/* Formulário de cadastro */}
      {mostrarFormCadastro && (
        <form onSubmit={cadastrar} className="panel-card grid gap-4 p-5 sm:grid-cols-2 sm:p-7">
          <h2 className="font-display text-xl font-bold text-white sm:col-span-2">Cadastrar novo funcionário</h2>

          <label className="field-label sm:col-span-2">
            Nome completo
            <input
              className="field-control"
              value={formCadastro.nome}
              onChange={(e) => atualizarFormCadastro("nome", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            CPF
            <input
              className="field-control"
              placeholder="000.000.000-00"
              maxLength={14}
              value={formCadastro.cpf}
              onChange={(e) => atualizarFormCadastro("cpf", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            Telefone
            <input
              className="field-control"
              placeholder="(00) 00000-0000"
              value={formCadastro.telefone}
              onChange={(e) => atualizarFormCadastro("telefone", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            E-mail
            <input
              type="email"
              className="field-control"
              value={formCadastro.email}
              onChange={(e) => atualizarFormCadastro("email", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            Senha <span className="text-slate-500">(mín. 8 caracteres)</span>
            <input
              type="password"
              autoComplete="new-password"
              minLength={8}
              className="field-control"
              value={formCadastro.senha}
              onChange={(e) => atualizarFormCadastro("senha", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            Salário (R$)
            <input
              type="number"
              step="0.01"
              min="0"
              className="field-control"
              value={formCadastro.salario}
              onChange={(e) => atualizarFormCadastro("salario", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            Data de admissão
            <input
              type="date"
              className="field-control"
              value={formCadastro.dataAdmissao}
              onChange={(e) => atualizarFormCadastro("dataAdmissao", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            Especialidade
            <input
              className="field-control"
              placeholder="Ex.: Lavagem completa"
              value={formCadastro.especialidade}
              onChange={(e) => atualizarFormCadastro("especialidade", e.target.value)}
              required
            />
          </label>
          <label className="field-label">
            Status inicial
            <select
              className="field-control"
              value={formCadastro.status}
              onChange={(e) => atualizarFormCadastro("status", e.target.value)}
            >
              {STATUS_OPTIONS.map(({ valor, rotulo }) => (
                <option key={valor} value={valor}>{rotulo}</option>
              ))}
            </select>
          </label>

          <button
            type="submit"
            disabled={salvandoCadastro}
            className="primary-action sm:col-span-2 disabled:opacity-60"
          >
            {salvandoCadastro ? "Cadastrando..." : "Cadastrar funcionário"}
          </button>

          {mensagemCadastro && (
            <p
              role={erroCadastro ? "alert" : "status"}
              className={`rounded-xl border px-4 py-3 text-sm sm:col-span-2 ${
                erroCadastro
                  ? "border-red-400/20 bg-red-400/10 text-red-300"
                  : "border-emerald-400/20 bg-emerald-400/10 text-emerald-300"
              }`}
            >
              {mensagemCadastro}
            </p>
          )}
        </form>
      )}

      {/* Erros de lista */}
      {erroLista && (
        <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">
          {erroLista}
        </p>
      )}

      {/* Lista de funcionários */}
      {carregando ? (
        <p className="text-sm text-slate-400">Carregando funcionários...</p>
      ) : lista.length === 0 ? (
        <article className="panel-card p-8 text-center">
          <UserRound size={32} className="mx-auto mb-3 text-slate-600" aria-hidden="true" />
          <p className="text-sm text-slate-400">Nenhum funcionário cadastrado.</p>
        </article>
      ) : (
        <div className="space-y-3">
          {lista.map((func) => (
            <article key={func.id} className="panel-card overflow-hidden">
              <div className="flex flex-wrap items-center justify-between gap-4 p-5">
                <div className="flex items-center gap-4">
                  <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-brand-500/15 font-bold text-brand-300">
                    {func.nome.slice(0, 1).toUpperCase()}
                  </span>
                  <div>
                    <p className="font-semibold text-white">{func.nome}</p>
                    <p className="text-xs text-slate-400">{func.especialidade} · {func.email}</p>
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <span className={`inline-flex items-center rounded-full border px-2.5 py-1 text-xs font-semibold ${statusCor[func.status]}`}>
                    {STATUS_OPTIONS.find((s) => s.valor === func.status)?.rotulo ?? func.status}
                  </span>
                  {!func.ativo && (
                    <span className="rounded-full border border-red-400/20 bg-red-400/10 px-2.5 py-1 text-xs font-semibold text-red-300">
                      Inativo
                    </span>
                  )}
                  <button
                    type="button"
                    onClick={() => editandoId === func.id ? setEditandoId(null) : abrirEdicao(func)}
                    className="flex items-center gap-1.5 rounded-lg border border-white/10 px-3 py-1.5 text-xs text-slate-300 hover:bg-white/5"
                    aria-label={`Editar ${func.nome}`}
                  >
                    {editandoId === func.id
                      ? <><ChevronUp size={13} aria-hidden="true" /> Fechar</>
                      : <><Pencil size={13} aria-hidden="true" /> Editar</>
                    }
                  </button>
                  {func.ativo && (
                    <button
                      type="button"
                      onClick={() => void desativar(func.id, func.nome)}
                      disabled={desativandoId === func.id}
                      className="flex items-center gap-1.5 rounded-lg border border-red-400/20 px-3 py-1.5 text-xs text-red-300 hover:bg-red-500/10 disabled:opacity-50"
                      aria-label={`Desativar ${func.nome}`}
                    >
                      <UserX size={13} aria-hidden="true" />
                      {desativandoId === func.id ? "..." : "Desativar"}
                    </button>
                  )}
                </div>
              </div>

              {/* Formulário de edição inline */}
              {editandoId === func.id && (
                <form
                  onSubmit={(e) => void salvarEdicao(e, func.id)}
                  className="grid gap-4 border-t border-white/10 bg-white/[0.02] p-5 sm:grid-cols-2 sm:p-7"
                >
                  <h3 className="font-semibold text-white sm:col-span-2">Editar dados</h3>

                  <label className="field-label sm:col-span-2">
                    Nome completo
                    <input
                      className="field-control"
                      value={formEdicao.nome}
                      onChange={(e) => atualizarFormEdicao("nome", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    CPF
                    <input
                      className="field-control"
                      maxLength={14}
                      value={formEdicao.cpf}
                      onChange={(e) => atualizarFormEdicao("cpf", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    Telefone
                    <input
                      className="field-control"
                      value={formEdicao.telefone}
                      onChange={(e) => atualizarFormEdicao("telefone", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    E-mail
                    <input
                      type="email"
                      className="field-control"
                      value={formEdicao.email}
                      onChange={(e) => atualizarFormEdicao("email", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    Nova senha <span className="text-slate-500">(obrigatória)</span>
                    <input
                      type="password"
                      autoComplete="new-password"
                      minLength={8}
                      className="field-control"
                      value={formEdicao.senha}
                      onChange={(e) => atualizarFormEdicao("senha", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    Salário (R$)
                    <input
                      type="number"
                      step="0.01"
                      min="0"
                      className="field-control"
                      value={formEdicao.salario}
                      onChange={(e) => atualizarFormEdicao("salario", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    Data de admissão
                    <input
                      type="date"
                      className="field-control"
                      value={formEdicao.dataAdmissao}
                      onChange={(e) => atualizarFormEdicao("dataAdmissao", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    Especialidade
                    <input
                      className="field-control"
                      value={formEdicao.especialidade}
                      onChange={(e) => atualizarFormEdicao("especialidade", e.target.value)}
                      required
                    />
                  </label>
                  <label className="field-label">
                    Status
                    <select
                      className="field-control"
                      value={formEdicao.status}
                      onChange={(e) => atualizarFormEdicao("status", e.target.value)}
                    >
                      {STATUS_OPTIONS.map(({ valor, rotulo }) => (
                        <option key={valor} value={valor}>{rotulo}</option>
                      ))}
                    </select>
                  </label>

                  <div className="flex gap-3 sm:col-span-2">
                    <button
                      type="submit"
                      disabled={salvandoEdicao}
                      className="primary-action disabled:opacity-60"
                    >
                      {salvandoEdicao ? "Salvando..." : "Salvar alterações"}
                    </button>
                    <button
                      type="button"
                      onClick={() => setEditandoId(null)}
                      className="rounded-xl border border-white/10 px-4 text-sm text-slate-400 hover:text-white"
                    >
                      Cancelar
                    </button>
                  </div>

                  {mensagemEdicao && (
                    <p
                      role={erroEdicao ? "alert" : "status"}
                      className={`rounded-xl border px-4 py-3 text-sm sm:col-span-2 ${
                        erroEdicao
                          ? "border-red-400/20 bg-red-400/10 text-red-300"
                          : "border-emerald-400/20 bg-emerald-400/10 text-emerald-300"
                      }`}
                    >
                      {mensagemEdicao}
                    </p>
                  )}
                </form>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
