import { FormEvent, useCallback, useEffect, useState } from "react";
import { Download, UserX } from "lucide-react";
import { api } from "../services/api";
import axios from "axios";

type Cliente = {
  id: number;
  nome: string;
  cpf: string;
  telefone: string;
  email: string;
  dataCadastro: string;
};

type PaginaClientes = {
  content: Cliente[];
  number: number;
  totalPages: number;
  totalElements: number;
};

export default function ClientesPage() {
  const [mensagem, setMensagem] = useState("");
  const [erroCadastro, setErroCadastro] = useState(false);
  const [salvando, setSalvando] = useState(false);
  const [clientes, setClientes] = useState<Cliente[]>([]);
  const [pagina, setPagina] = useState(0);
  const [totalPaginas, setTotalPaginas] = useState(0);
  const [totalClientes, setTotalClientes] = useState(0);
  const [carregandoClientes, setCarregandoClientes] = useState(true);
  const [erroLista, setErroLista] = useState("");
  const [mensagemLgpd, setMensagemLgpd] = useState("");

  const carregarClientes = useCallback(async () => {
    setCarregandoClientes(true);
    try {
      const { data } = await api.get<PaginaClientes>(`/clientes?page=${pagina}&size=10&sort=nome,asc`);
      setClientes(data.content);
      setTotalPaginas(data.totalPages);
      setTotalClientes(data.totalElements);
      setErroLista("");
    } catch {
      setErroLista("Não foi possível carregar os clientes cadastrados.");
    } finally {
      setCarregandoClientes(false);
    }
  }, [pagina]);

  useEffect(() => { void carregarClientes(); }, [carregarClientes]);

  async function cadastrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    setMensagem("");
    setErroCadastro(false);
    setSalvando(true);
    try {
      await api.post("/clientes", {
        nome: form.get("nome"),
        cpf: form.get("cpf"),
        telefone: form.get("telefone"),
        email: form.get("email"),
        senha: form.get("senha"),
        consentimentoLGPD: true
      });
      setMensagem("Cliente cadastrado.");
      formElement.reset();
      if (pagina === 0) {
        await carregarClientes();
      } else {
        setPagina(0);
      }
    } catch (erro) {
      if (axios.isAxiosError(erro)) {
        const resposta = erro.response?.data;
        const detalhe = typeof resposta?.message === "string" ? resposta.message : "";
        const mensagemFallback = erro.response?.status === 409
          ? "Ja existe um cadastro com esse CPF ou e-mail."
          : erro.response?.status === 400
            ? "Confira os dados: a senha deve ter pelo menos 8 caracteres e o e-mail deve ser valido."
            : erro.response?.status === 403
              ? "Sua sessao expirou ou voce nao tem permissao. Entre novamente."
              : "Nao foi possivel cadastrar o cliente. Tente novamente.";
        setMensagem(detalhe || mensagemFallback);
      } else {
        setMensagem("Nao foi possivel conectar ao servidor. Verifique sua conexao e tente novamente.");
      }
      setErroCadastro(true);
    } finally {
      setSalvando(false);
    }
  }

  async function exportarLgpd(clienteId: number, nome: string) {
    try {
      const { data } = await api.get(`/clientes/${clienteId}/lgpd/exportacao`);
      const json = JSON.stringify(data, null, 2);
      const blob = new Blob([json], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `lgpd-cliente-${clienteId}.json`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      URL.revokeObjectURL(url);
      setMensagemLgpd(`Dados de ${nome} exportados.`);
    } catch {
      setMensagemLgpd("Nao foi possivel exportar os dados.");
    }
  }

  async function anonimizarCliente(clienteId: number, nome: string) {
    if (!window.confirm(`Anonimizar os dados de "${nome}"? Esta acao nao pode ser desfeita.`)) return;
    try {
      await api.delete(`/clientes/${clienteId}/anonimizacao`);
      setMensagemLgpd(`Dados de ${nome} anonimizados.`);
      await carregarClientes();
    } catch {
      setMensagemLgpd("Nao foi possivel anonimizar o cliente.");
    }
  }

  return (
    <section className="mx-auto max-w-4xl space-y-6">
      <div>
        <p className="page-eyebrow">Relacionamento</p>
        <h1 className="mt-2 font-display text-2xl font-extrabold text-white sm:text-3xl">Clientes cadastrados</h1>
        <p className="mt-2 text-sm text-slate-400">Consulte os clientes e cadastre um novo quando necessário.</p>
      </div>
      <article className="panel-card space-y-4 p-5 sm:p-7">
        <div className="flex flex-wrap items-end justify-between gap-2">
          <div>
            <h2 className="font-display text-xl font-bold text-white">Lista de clientes</h2>
            <p className="mt-1 text-sm text-slate-400">{totalClientes} cadastro(s)</p>
          </div>
        </div>
        {erroLista && <p role="alert" className="text-sm text-red-300">{erroLista}</p>}
        {mensagemLgpd && (
          <p role="status" className="rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-2 text-sm text-brand-300">
            {mensagemLgpd}
          </p>
        )}
        {carregandoClientes ? (
          <p className="text-sm text-slate-400">Carregando clientes...</p>
        ) : clientes.length === 0 ? (
          <p className="text-sm text-slate-500">Nenhum cliente cadastrado.</p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[720px] text-left text-sm">
              <thead className="border-b border-white/10 text-xs uppercase tracking-wide text-slate-500">
                <tr>
                  <th className="px-3 py-3">ID</th>
                  <th className="px-3 py-3">Nome</th>
                  <th className="px-3 py-3">CPF</th>
                  <th className="px-3 py-3">Telefone</th>
                  <th className="px-3 py-3">E-mail</th>
                  <th className="px-3 py-3">Cadastro</th>
                  <th className="px-3 py-3">LGPD</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-white/5">
                {clientes.map((cliente) => (
                  <tr key={cliente.id} className="text-slate-300">
                    <td className="px-3 py-3 text-slate-500">{cliente.id}</td>
                    <td className="px-3 py-3 font-medium text-white">{cliente.nome}</td>
                    <td className="px-3 py-3">{cliente.cpf}</td>
                    <td className="px-3 py-3">{cliente.telefone}</td>
                    <td className="px-3 py-3">{cliente.email}</td>
                    <td className="px-3 py-3">
                      {cliente.dataCadastro ? new Date(`${cliente.dataCadastro}T12:00:00`).toLocaleDateString("pt-BR") : "—"}
                    </td>
                    <td className="px-3 py-3">
                      <div className="flex gap-1">
                        <button
                          type="button"
                          title="Exportar dados (LGPD)"
                          onClick={() => void exportarLgpd(cliente.id, cliente.nome)}
                          className="rounded-lg border border-white/10 p-1.5 text-slate-400 hover:text-brand-300"
                        >
                          <Download size={13} />
                        </button>
                        <button
                          type="button"
                          title="Anonimizar (LGPD)"
                          onClick={() => void anonimizarCliente(cliente.id, cliente.nome)}
                          className="rounded-lg border border-white/10 p-1.5 text-slate-400 hover:text-red-300"
                        >
                          <UserX size={13} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <div className="flex items-center justify-between gap-3">
          <button
            type="button"
            className="min-h-10 rounded-xl border border-white/10 px-4 text-sm text-slate-300 transition hover:bg-white/5 disabled:cursor-not-allowed disabled:opacity-40"
            disabled={pagina === 0 || carregandoClientes}
            onClick={() => setPagina((atual) => Math.max(0, atual - 1))}
          >
            Anterior
          </button>
          <span className="text-xs text-slate-500">
            {totalPaginas === 0 ? "Página 0 de 0" : `Página ${pagina + 1} de ${totalPaginas}`}
          </span>
          <button
            type="button"
            className="min-h-10 rounded-xl border border-white/10 px-4 text-sm text-slate-300 transition hover:bg-white/5 disabled:cursor-not-allowed disabled:opacity-40"
            disabled={pagina + 1 >= totalPaginas || carregandoClientes}
            onClick={() => setPagina((atual) => atual + 1)}
          >
            Próxima
          </button>
        </div>
      </article>
      <form onSubmit={cadastrar} className="panel-card grid gap-5 p-5 sm:p-7">
        <h2 className="font-display text-xl font-bold text-white">Cadastrar cliente</h2>
        {[
          ["nome", "Nome"],
          ["cpf", "CPF"],
          ["telefone", "Telefone"],
          ["email", "E-mail"],
          ["senha", "Senha"]
        ].map(([name, label]) => (
          <label key={name} className="field-label">
            {label}
            <input name={name} type={name === "senha" ? "password" : name === "email" ? "email" : "text"}
              autoComplete={name === "senha" ? "new-password" : name === "email" ? "email" : "off"}
              placeholder={name === "cpf" ? "000.000.000-00" : name === "telefone" ? "(00) 00000-0000" : undefined}
              minLength={name === "senha" ? 8 : undefined}
              className="field-control" required />
          </label>
        ))}
        <label className="flex items-start gap-3 text-sm leading-6 text-slate-300">
          <input type="checkbox" required className="mt-1 h-4 w-4 accent-brand-500" />
          <span>Autorizo o tratamento dos dados conforme a LGPD.</span>
        </label>
        <button disabled={salvando} className="primary-action w-full sm:w-auto">
          {salvando ? "Cadastrando..." : "Cadastrar"}
        </button>
        {mensagem && (
          <p role={erroCadastro ? "alert" : "status"} className={`rounded-xl border px-4 py-3 text-sm ${
            erroCadastro
              ? "border-red-400/20 bg-red-400/10 text-red-300"
              : "border-emerald-400/20 bg-emerald-400/10 text-emerald-300"
          }`}>
            {mensagem}
          </p>
        )}
      </form>
    </section>
  );
}
