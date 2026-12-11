import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import axios from "axios";
import { ArrowLeft, ArrowRight, Droplets } from "lucide-react";
import Button from "../components/Button";
import { api } from "../services/api";
import type { LoginResponse } from "../types";
import { homeForRole, useAuth } from "../auth/AuthContext";

export default function RegistroPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    setErro("");
    setCarregando(true);
    try {
      const { data } = await api.post<LoginResponse>("/auth/registro-cliente", {
        nome: form.get("nome"),
        cpf: form.get("cpf"),
        telefone: form.get("telefone"),
        email: form.get("email"),
        senha: form.get("senha"),
        confirmarSenha: form.get("confirmarSenha"),
        consentimentoLGPD: form.get("consentimentoLGPD") === "on"
      });
      login(data);
      navigate(homeForRole(data.perfil), { replace: true });
    } catch (error) {
      if (axios.isAxiosError(error)) {
        const status = error.response?.status;
        const detalhe = error.response?.data?.message;
        setErro(typeof detalhe === "string"
          ? detalhe
          : status === 409
            ? "Já existe uma conta com este CPF ou e-mail."
            : "Não foi possível criar sua conta. Confira os dados e tente novamente.");
      } else {
        setErro("Não foi possível conectar ao servidor. Tente novamente.");
      }
    } finally {
      setCarregando(false);
    }
  }

  return (
    <main className="min-h-screen bg-ink-950 px-5 py-6 text-white sm:px-8">
      <header className="mx-auto flex max-w-3xl items-center justify-between">
        <Link to="/" className="inline-flex items-center gap-2 font-display font-bold">
          <Droplets size={20} className="text-brand-400" aria-hidden="true" />
          A1A Car Wash
        </Link>
        <Link to="/login" className="inline-flex items-center gap-2 text-sm text-slate-400 hover:text-white">
          <ArrowLeft size={16} aria-hidden="true" /> Entrar
        </Link>
      </header>

      <section className="mx-auto mt-10 max-w-3xl">
        <p className="page-eyebrow">Bem-vindo à A1A</p>
        <h1 className="mt-2 font-display text-3xl font-extrabold">Crie sua conta</h1>
        <p className="mt-2 text-sm text-slate-400">Cadastre-se para acompanhar seus veículos e agendamentos.</p>

        <form onSubmit={submit} className="panel-card mt-7 grid gap-5 p-5 sm:grid-cols-2 sm:p-7">
          <label className="field-label sm:col-span-2">
            Nome completo
            <input name="nome" autoComplete="name" className="field-control" required />
          </label>
          <label className="field-label">
            CPF
            <input name="cpf" inputMode="numeric" autoComplete="off" placeholder="000.000.000-00" maxLength={14} className="field-control" required />
          </label>
          <label className="field-label">
            Telefone
            <input name="telefone" type="tel" autoComplete="tel" className="field-control" required />
          </label>
          <label className="field-label sm:col-span-2">
            E-mail
            <input name="email" type="email" autoComplete="email" className="field-control" required />
          </label>
          <label className="field-label">
            Senha
            <input name="senha" type="password" autoComplete="new-password" minLength={8} className="field-control" required />
            <span className="mt-1 block text-xs text-slate-500">Mínimo de 8 caracteres.</span>
          </label>
          <label className="field-label">
            Confirmar senha
            <input name="confirmarSenha" type="password" autoComplete="new-password" minLength={8} className="field-control" required />
          </label>
          <label className="flex items-start gap-3 text-sm leading-6 text-slate-300 sm:col-span-2">
            <input name="consentimentoLGPD" type="checkbox" required className="mt-1 h-4 w-4 accent-brand-500" />
            <span>
              Li e concordo com a{" "}
              <Link to="/privacidade" className="text-brand-300 underline underline-offset-2">
                Política de Privacidade
              </Link>{" "}
              e autorizo o tratamento dos meus dados para utilização do serviço.
            </span>
          </label>
          {erro && <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300 sm:col-span-2">{erro}</p>}
          <Button type="submit" disabled={carregando} className="w-full disabled:opacity-60 sm:col-span-2">
            {carregando ? "Criando conta..." : "Criar conta"}
            {!carregando && <ArrowRight size={17} aria-hidden="true" />}
          </Button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-400">
          Já tem uma conta? <Link to="/login" className="font-semibold text-brand-300 hover:text-brand-200">Entrar</Link>
        </p>
      </section>
    </main>
  );
}
