import { useCallback, useEffect, useState } from "react";
import { CreditCard, Download, RefreshCw } from "lucide-react";
import { api } from "../services/api";
import type { OrdemServico } from "../types";

type OrdemComPagamento = OrdemServico;

type PagamentoResponse = {
  id: number;
  valor: number;
  formaPagamento: string;
  status: "PENDENTE" | "AUTORIZADO" | "APROVADO" | "RECUSADO";
  dataPagamento: string | null;
  ordemServicoId: number;
};

type FormaPagamento = "DINHEIRO" | "PIX" | "CARTAO_CREDITO" | "CARTAO_DEBITO";

const FORMAS: { valor: FormaPagamento; rotulo: string }[] = [
  { valor: "DINHEIRO", rotulo: "Dinheiro" },
  { valor: "PIX", rotulo: "Pix" },
  { valor: "CARTAO_CREDITO", rotulo: "Cartão de crédito" },
  { valor: "CARTAO_DEBITO", rotulo: "Cartão de débito" },
];

type PagamentoOSState = {
  ordemId: number;
  forma: FormaPagamento;
  processando: boolean;
  resultado: PagamentoResponse | null;
  erro: string;
};

export default function PagamentosPage() {
  const [ordens, setOrdens] = useState<OrdemComPagamento[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erroLista, setErroLista] = useState("");
  const [pagamentos, setPagamentos] = useState<Record<number, PagamentoOSState>>({});

  const carregarOrdens = useCallback(async () => {
    setCarregando(true);
    setErroLista("");
    try {
      const { data } = await api.get<OrdemComPagamento[]>("/ordens-servico/status/PRONTO");
      setOrdens(data);
      setPagamentos((atual) => {
        const novo: Record<number, PagamentoOSState> = {};
        data.forEach((os) => {
          novo[os.id] = atual[os.id] ?? {
            ordemId: os.id,
            forma: "DINHEIRO",
            processando: false,
            resultado: null,
            erro: "",
          };
        });
        return novo;
      });
    } catch (error: any) {
      setErroLista(error?.response?.data?.message ?? "Não foi possível carregar as ordens prontas.");
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    void carregarOrdens();
  }, [carregarOrdens]);

  function atualizarForma(osId: number, forma: FormaPagamento) {
    setPagamentos((atual) => ({
      ...atual,
      [osId]: { ...atual[osId], forma },
    }));
  }

  async function baixarComprovante(pagamentoId: number) {
    try {
      const resposta = await api.get(`/pagamentos/${pagamentoId}/comprovante.pdf`, {
        responseType: "blob",
      });
      const url = URL.createObjectURL(new Blob([resposta.data], { type: "application/pdf" }));
      const link = document.createElement("a");
      link.href = url;
      link.download = `comprovante-${pagamentoId}.pdf`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      URL.revokeObjectURL(url);
    } catch {
      alert("Não foi possível baixar o comprovante. Tente novamente.");
    }
  }

  async function processarPagamento(osId: number, simularCartaoAprovado?: boolean) {
    const estado = pagamentos[osId];
    if (!estado) return;
    setPagamentos((atual) => ({
      ...atual,
      [osId]: { ...atual[osId], processando: true, erro: "", resultado: null },
    }));
    try {
      const { data } = await api.post<PagamentoResponse>(`/pagamentos/ordens/${osId}`, {
        formaPagamento: estado.forma,
        simularCartaoAprovado,
      });
      setPagamentos((atual) => ({
        ...atual,
        [osId]: { ...atual[osId], resultado: data, processando: false },
      }));
      if (data.status === "APROVADO") {
        // Remove da lista após breve delay para o usuário ver o resultado
        setTimeout(() => {
          setOrdens((atuais) => atuais.filter((os) => os.id !== osId));
        }, 3000);
      }
    } catch (error: any) {
      setPagamentos((atual) => ({
        ...atual,
        [osId]: {
          ...atual[osId],
          processando: false,
          erro: error?.response?.data?.message ?? "Erro ao processar o pagamento.",
        },
      }));
    }
  }

  const statusCorBadge = (status: PagamentoResponse["status"]) => {
    switch (status) {
      case "APROVADO": return "border-emerald-400/20 bg-emerald-400/10 text-emerald-300";
      case "RECUSADO": return "border-red-400/20 bg-red-400/10 text-red-300";
      case "AUTORIZADO": return "border-blue-400/20 bg-blue-400/10 text-blue-300";
      default: return "border-amber-400/20 bg-amber-400/10 text-amber-300";
    }
  };

  return (
    <section className="mx-auto max-w-4xl space-y-6">
      <header className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <p className="page-eyebrow">Financeiro</p>
          <h1 className="mt-2 font-display text-3xl font-extrabold text-white">Pagamentos</h1>
          <p className="mt-2 text-sm text-slate-400">
            Ordens com status <span className="font-semibold text-emerald-300">PRONTO</span> aguardando pagamento.
          </p>
        </div>
        <button
          type="button"
          onClick={() => void carregarOrdens()}
          disabled={carregando}
          className="flex items-center gap-2 rounded-xl border border-white/10 px-4 py-2 text-sm text-slate-300 hover:bg-white/5 disabled:opacity-50"
        >
          <RefreshCw size={15} className={carregando ? "animate-spin" : ""} aria-hidden="true" />
          Atualizar
        </button>
      </header>

      {erroLista && (
        <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">
          {erroLista}
        </p>
      )}

      {carregando ? (
        <p className="text-sm text-slate-400">Carregando ordens prontas...</p>
      ) : ordens.length === 0 ? (
        <article className="panel-card p-8 text-center">
          <CreditCard size={32} className="mx-auto mb-3 text-slate-600" aria-hidden="true" />
          <p className="text-sm text-slate-400">Não há ordens prontas aguardando pagamento.</p>
          <p className="mt-1 text-xs text-slate-500">
            Ordens aparecem aqui quando o status muda para <strong className="text-slate-400">PRONTO</strong> na página de Ordens.
          </p>
        </article>
      ) : (
        <div className="space-y-4">
          {ordens.map((os) => {
            const estado = pagamentos[os.id];
            if (!estado) return null;
            return (
              <article key={os.id} className="panel-card p-5 sm:p-7">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div className="space-y-1">
                    <p className="font-display text-lg font-bold text-white">OS #{os.id}</p>
                    <p className="text-sm text-slate-400">
                      {os.clienteNome} · {os.veiculoDescricao}
                      {os.lavadorAtendenteId && ` · Lavador #${os.lavadorAtendenteId}`}
                    </p>
                    {os.servicos.length > 0 && (
                      <p className="text-xs text-slate-500">{os.servicos.join(", ")}</p>
                    )}
                    <p className="text-sm text-slate-400">
                      {new Date(os.dataHora).toLocaleString("pt-BR")} · {os.duracaoMin} min
                    </p>
                  </div>
                  <div className="rounded-xl border border-emerald-400/20 bg-emerald-400/5 px-4 py-2 text-center">
                    <p className="text-xs text-slate-400">Valor total</p>
                    <p className="font-display text-xl font-bold text-emerald-300">
                      R$ {Number(os.valorTotal).toFixed(2)}
                    </p>
                  </div>
                </div>

                {/* Resultado do pagamento */}
                {estado.resultado ? (
                  <div className="mt-5 space-y-3">
                    <div className={`rounded-xl border px-4 py-3 ${statusCorBadge(estado.resultado.status)}`}>
                      <p className="text-sm font-semibold">
                        {estado.resultado.status === "APROVADO" ? "Pagamento aprovado!" : `Pagamento ${estado.resultado.status}`} · {estado.resultado.formaPagamento.replace(/_/g, " ")}
                      </p>
                      {estado.resultado.dataPagamento && (
                        <p className="mt-0.5 text-xs opacity-75">
                          {new Date(estado.resultado.dataPagamento).toLocaleString("pt-BR")}
                        </p>
                      )}
                    </div>
                    {estado.resultado.status === "APROVADO" && (
                      <>
                        <div className="rounded-xl border border-emerald-400/20 bg-emerald-400/5 p-4 text-sm text-slate-200">
                          <p className="font-display font-bold text-white">A1A Car Wash · Recibo #{estado.resultado.id}</p>
                          <p className="mt-1">OS #{os.id} · R$ {Number(estado.resultado.valor).toFixed(2)}</p>
                          <p className="text-xs text-slate-400">{estado.resultado.formaPagamento.replace(/_/g, " ")} · {estado.resultado.dataPagamento ? new Date(estado.resultado.dataPagamento).toLocaleString("pt-BR") : ""}</p>
                        </div>
                        <button
                          type="button"
                          onClick={() => void baixarComprovante(estado.resultado!.id)}
                          className="flex w-fit items-center gap-2 rounded-xl border border-brand-400/25 bg-brand-500/10 px-4 py-2 text-sm font-semibold text-brand-300 transition hover:bg-brand-500/20"
                        >
                          <Download size={15} aria-hidden="true" />
                          Baixar comprovante PDF
                        </button>
                      </>
                    )}
                    {estado.resultado.status === "RECUSADO" && (
                      <button
                        type="button"
                        className="text-sm text-slate-400 hover:text-white underline"
                        onClick={() =>
                          setPagamentos((atual) => ({
                            ...atual,
                            [os.id]: { ...atual[os.id], resultado: null, erro: "" },
                          }))
                        }
                      >
                        Tentar novamente
                      </button>
                    )}
                  </div>
                ) : (
                  /* Formulário de pagamento */
                  <div className="mt-5 flex flex-wrap items-end gap-3">
                    <label className="field-label flex-1">
                      Forma de pagamento
                      <select
                        className="field-control"
                        value={estado.forma}
                        onChange={(e) => atualizarForma(os.id, e.target.value as FormaPagamento)}
                        disabled={estado.processando}
                      >
                        {FORMAS.map(({ valor, rotulo }) => (
                          <option key={valor} value={valor}>{rotulo}</option>
                        ))}
                      </select>
                    </label>
                    {estado.forma === "CARTAO_CREDITO" || estado.forma === "CARTAO_DEBITO" ? (
                      <div className="w-full rounded-xl border border-brand-400/20 bg-brand-500/5 p-4">
                        <p className="text-sm font-semibold text-white">Operadora Demo · Maquininha emulada</p>
                        <p className="mt-1 text-xs text-slate-400">Escolha o resultado para demonstrar a autorização do cartão.</p>
                        <div className="mt-3 flex flex-wrap gap-2">
                          <button
                            type="button"
                            onClick={() => void processarPagamento(os.id, true)}
                            disabled={estado.processando}
                            className="primary-action disabled:opacity-60"
                          >
                            {estado.processando ? "Processando..." : "Simular Cartão Aprovado"}
                          </button>
                          <button
                            type="button"
                            onClick={() => void processarPagamento(os.id, false)}
                            disabled={estado.processando}
                            className="rounded-xl border border-red-400/25 bg-red-500/10 px-4 py-2 text-sm font-semibold text-red-300 hover:bg-red-500/20 disabled:opacity-60"
                          >
                            Simular Cartão Recusado (Saldo/Limite)
                          </button>
                        </div>
                      </div>
                    ) : (
                      <button
                        type="button"
                        onClick={() => void processarPagamento(os.id)}
                        disabled={estado.processando}
                        className="primary-action shrink-0 disabled:opacity-60"
                      >
                        {estado.processando ? "Processando..." : "Aprovar pagamento"}
                      </button>
                    )}
                  </div>
                )}

                {estado.erro && (
                  <p role="alert" className="mt-3 text-sm text-red-300">{estado.erro}</p>
                )}
              </article>
            );
          })}
        </div>
      )}
    </section>
  );
}
