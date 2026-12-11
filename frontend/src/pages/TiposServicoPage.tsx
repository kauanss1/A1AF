import { FormEvent, useEffect, useState } from "react";
import { Pencil, X, ToggleLeft, ToggleRight, Trash2 } from "lucide-react";
import { api } from "../services/api";

type TipoServico = {
  id: number;
  descricao: string;
  precoBase: number;
  duracaoMin: number;
  categoria: string;
  ativo: boolean;
};

const CATEGORIAS = ["LAVAGEM_SIMPLES", "LAVAGEM_COMPLETA", "CERA", "HIGIENIZACAO"];

export default function TiposServicoPage() {
  const [lista, setLista] = useState<TipoServico[]>([]);
  const [mensagem, setMensagem] = useState("");
  const [erroMensagem, setErroMensagem] = useState(false);
  const [editando, setEditando] = useState<TipoServico | null>(null);

  async function carregar() {
    const { data } = await api.get<TipoServico[]>("/tipos-servico");
    setLista(data);
  }
  useEffect(() => { void carregar(); }, []);

  function mostrarMensagem(texto: string, erro = false) {
    setMensagem(texto);
    setErroMensagem(erro);
  }

  async function cadastrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await api.post("/tipos-servico", {
        descricao: form.get("descricao"),
        precoBase: Number(form.get("precoBase")),
        duracaoMin: Number(form.get("duracaoMin")),
        categoria: form.get("categoria")
      });
      mostrarMensagem("Tipo de serviço cadastrado.");
      event.currentTarget.reset();
      await carregar();
    } catch (erro: any) {
      mostrarMensagem(erro?.response?.data?.message ?? "Nao foi possivel cadastrar.", true);
    }
  }

  async function salvarEdicao(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!editando) return;
    const form = new FormData(event.currentTarget);
    try {
      await api.put(`/tipos-servico/${editando.id}`, {
        descricao: form.get("descricao"),
        precoBase: Number(form.get("precoBase")),
        duracaoMin: Number(form.get("duracaoMin")),
        categoria: form.get("categoria")
      });
      mostrarMensagem("Tipo de serviço atualizado.");
      setEditando(null);
      await carregar();
    } catch (erro: any) {
      mostrarMensagem(erro?.response?.data?.message ?? "Nao foi possivel atualizar.", true);
    }
  }

  async function alternarAtivo(tipo: TipoServico) {
    try {
      await api.patch(`/tipos-servico/${tipo.id}/ativo?ativo=${!tipo.ativo}`);
      mostrarMensagem(`Serviço "${tipo.descricao}" ${tipo.ativo ? "desativado" : "ativado"}.`);
      await carregar();
    } catch (erro: any) {
      mostrarMensagem(erro?.response?.data?.message ?? "Nao foi possivel alterar.", true);
    }
  }

  async function remover(tipo: TipoServico) {
    if (!window.confirm(`Deseja excluir o serviço "${tipo.descricao}"?`)) return;
    try {
      await api.delete(`/tipos-servico/${tipo.id}`);
      mostrarMensagem(`Serviço "${tipo.descricao}" excluído.`);
      if (editando?.id === tipo.id) setEditando(null);
      await carregar();
    } catch (erro: any) {
      mostrarMensagem(erro?.response?.data?.message ?? "Não foi possível excluir o serviço.", true);
    }
  }

  return (
    <section className="space-y-6">
      <div>
        <p className="page-eyebrow">Catálogo</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Tipos de serviço</h1>
      </div>

      {/* Formulário de cadastro */}
      <form onSubmit={cadastrar} className="panel-card grid gap-4 p-6 sm:grid-cols-2">
        <h2 className="font-display text-lg font-bold text-white sm:col-span-2">Cadastrar novo</h2>
        <label className="field-label">Descrição<input name="descricao" className="field-control" required /></label>
        <label className="field-label">
          Categoria
          <select name="categoria" className="field-control">
            {CATEGORIAS.map((c) => <option key={c}>{c}</option>)}
          </select>
        </label>
        <label className="field-label">Preço base<input name="precoBase" type="number" step="0.01" min="0.01" className="field-control" required /></label>
        <label className="field-label">Duração (min)<input name="duracaoMin" type="number" min="1" className="field-control" required /></label>
        <button className="primary-action sm:col-span-2">Cadastrar tipo</button>
      </form>

      {mensagem && (
        <p role={erroMensagem ? "alert" : "status"} className={`rounded-xl border px-4 py-3 text-sm ${erroMensagem ? "border-red-400/20 bg-red-400/10 text-red-300" : "border-brand-400/20 bg-brand-500/10 text-brand-300"}`}>
          {mensagem}
        </p>
      )}

      {/* Formulário de edição */}
      {editando && (
        <div className="panel-card space-y-4 border-brand-400/20 p-6">
          <div className="flex items-center justify-between">
            <h2 className="font-display text-lg font-bold text-white">Editando: {editando.descricao}</h2>
            <button type="button" onClick={() => setEditando(null)} className="text-slate-400 hover:text-white">
              <X size={18} />
            </button>
          </div>
          <form onSubmit={salvarEdicao} className="grid gap-4 sm:grid-cols-2">
            <label className="field-label">Descrição<input name="descricao" defaultValue={editando.descricao} className="field-control" required /></label>
            <label className="field-label">
              Categoria
              <select name="categoria" defaultValue={editando.categoria} className="field-control">
                {CATEGORIAS.map((c) => <option key={c}>{c}</option>)}
              </select>
            </label>
            <label className="field-label">Preço base<input name="precoBase" type="number" step="0.01" min="0.01" defaultValue={editando.precoBase} className="field-control" required /></label>
            <label className="field-label">Duração (min)<input name="duracaoMin" type="number" min="1" defaultValue={editando.duracaoMin} className="field-control" required /></label>
            <button className="primary-action sm:col-span-2">Salvar alterações</button>
          </form>
        </div>
      )}

      {/* Lista */}
      <div className="grid gap-3 sm:grid-cols-2">
        {lista.map((tipo) => (
          <article key={tipo.id} className={`panel-card p-5 ${!tipo.ativo ? "opacity-50" : ""}`}>
            <div className="flex items-start justify-between gap-2">
              <div>
                <p className="font-bold text-white">{tipo.descricao}</p>
                <p className="mt-1 text-sm text-slate-400">
                  R$ {Number(tipo.precoBase).toFixed(2)} · {tipo.duracaoMin} min · {tipo.categoria}
                </p>
                <span className={`mt-2 inline-block rounded-full px-2 py-0.5 text-xs font-semibold ${tipo.ativo ? "bg-emerald-500/15 text-emerald-300" : "bg-slate-700/50 text-slate-400"}`}>
                  {tipo.ativo ? "Ativo" : "Inativo"}
                </span>
              </div>
              <div className="flex gap-1">
                <button
                  type="button"
                  onClick={() => setEditando(tipo)}
                  aria-label={`Editar ${tipo.descricao}`}
                  className="rounded-lg border border-white/10 p-2 text-slate-400 hover:text-white"
                >
                  <Pencil size={15} />
                </button>
                <button
                  type="button"
                  onClick={() => void alternarAtivo(tipo)}
                  aria-label={tipo.ativo ? `Desativar ${tipo.descricao}` : `Ativar ${tipo.descricao}`}
                  className="rounded-lg border border-white/10 p-2 text-slate-400 hover:text-white"
                >
                  {tipo.ativo ? <ToggleRight size={15} className="text-emerald-400" /> : <ToggleLeft size={15} />}
                </button>
                <button
                  type="button"
                  onClick={() => void remover(tipo)}
                  aria-label={`Excluir ${tipo.descricao}`}
                  className="rounded-lg border border-red-400/20 p-2 text-red-300 hover:bg-red-400/10"
                >
                  <Trash2 size={15} />
                </button>
              </div>
            </div>
          </article>
        ))}
        {lista.length === 0 && (
          <p className="col-span-2 text-sm text-slate-500">Nenhum tipo de serviço cadastrado.</p>
        )}
      </div>
    </section>
  );
}
