import { FormEvent, useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ArrowLeft, ArrowRight, Droplets, ShieldCheck, Sparkles } from "lucide-react";
import { api } from "../services/api";
import type { LoginResponse } from "../types";
import espumaImage from "../assets/images/espuma-neon.jpg";
import Button from "../components/Button";
import { homeForRole, useAuth } from "../auth/AuthContext";

const DEMO_ACCOUNTS = [
  { role: "Gerente", email: "gerente@a1acarwash.com.br", password: "admin123" },
  { role: "Funcionário", email: "joao@a1acarwash.com.br", password: "senha123" },
  { role: "Cliente", email: "marcos@a1acarwash.com.br", password: "senha123" },
];

export default function LoginPage() {
  const navigate = useNavigate();
  const { login, user } = useAuth();
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);

  useEffect(() => {
    if (user) {
      navigate(homeForRole(user.perfil), { replace: true });
    }
  }, [navigate, user]);

  async function entrar(emailAcesso: string, senhaAcesso: string) {
    setErro("");
    setCarregando(true);
    try {
      const { data } = await api.post<LoginResponse>("/auth/login", {
        email: emailAcesso,
        senha: senhaAcesso,
      });
      login(data);
      navigate(homeForRole(data.perfil), { replace: true });
    } catch {
      setErro("E-mail ou senha invalidos.");
    } finally {
      setCarregando(false);
    }
  }

  async function submit(event: FormEvent) {
    event.preventDefault();
    await entrar(email, senha);
  }

  return (
    <main className="min-h-screen bg-ink-950 lg:grid lg:grid-cols-2">
      <section className="relative isolate hidden min-h-screen overflow-hidden lg:block">
        <img src={espumaImage} alt="Carro coberto de espuma em uma baia de lavagem iluminada em azul"
          width={678} height={452} className="absolute inset-0 -z-20 h-full w-full object-cover" />
        <div aria-hidden="true" className="absolute inset-0 -z-10 bg-gradient-to-t from-ink-950 via-ink-950/45 to-ink-950/20" />
        <div className="absolute left-10 top-10">
          <Link to="/" className="inline-flex items-center gap-2 rounded-lg text-white">
            <Droplets size={22} className="text-brand-400" aria-hidden="true" />
            <span className="font-display text-sm font-extrabold tracking-wide">A1A CAR WASH</span>
          </Link>
        </div>
        <div className="absolute inset-x-10 bottom-12 max-w-lg xl:inset-x-16 xl:bottom-16">
          <span className="inline-flex items-center gap-2 rounded-full border border-brand-400/25 bg-brand-500/15 px-3 py-1.5 text-xs font-semibold text-sky-200">
            <Sparkles size={14} aria-hidden="true" /> CUIDADO QUE VOCÊ PERCEBE
          </span>
          <h1 className="mt-5 font-display text-4xl font-extrabold leading-tight text-white xl:text-5xl">
            Cada detalhe faz o seu carro brilhar.
          </h1>
          <p className="mt-4 max-w-md text-sm leading-6 text-slate-300">
            Entre para agendar serviços, acompanhar sua ordem e consultar o histórico do seu veículo.
          </p>
          <div className="mt-8 flex items-center gap-3 text-sm text-slate-300">
            <ShieldCheck size={18} className="text-brand-400" aria-hidden="true" />
            Acesso seguro à sua conta
          </div>
        </div>
      </section>

      <section className="flex min-h-screen flex-col px-5 py-6 sm:px-8 lg:px-12">
        <div className="flex items-center justify-between lg:justify-end">
          <Link to="/" className="inline-flex items-center gap-2 text-sm font-semibold text-slate-300 transition hover:text-white lg:hidden">
            <Droplets size={18} className="text-brand-400" aria-hidden="true" /> A1A Car Wash
          </Link>
          <Link to="/" className="inline-flex items-center gap-2 rounded-lg px-2 py-2 text-sm text-slate-400 transition hover:text-white">
            <ArrowLeft size={16} aria-hidden="true" /> Voltar ao início
          </Link>
        </div>

        <div className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center py-10">
          <div className="mb-8">
            <p className="mb-3 text-xs font-bold uppercase tracking-[0.18em] text-brand-400">A1A Car Wash</p>
            <h2 className="font-display text-3xl font-extrabold tracking-tight text-white">Bem-vindo de volta.</h2>
            <p className="mt-2 text-sm leading-6 text-slate-400">Acesse sua conta para continuar.</p>
          </div>

          <form onSubmit={submit} className="space-y-5">
            <label className="block text-sm font-medium text-slate-200">
              E-mail
              <input className="mt-2 min-h-12 w-full rounded-xl border border-white/10 bg-white/[0.04] px-4 text-white placeholder:text-slate-500 transition focus:border-brand-400/60 focus:bg-white/[0.06] focus:outline-none focus:ring-4 focus:ring-brand-500/10"
                type="email" autoComplete="email" placeholder="voce@exemplo.com" value={email}
                onChange={(event) => setEmail(event.target.value)} required />
            </label>
            <label className="block text-sm font-medium text-slate-200">
              Senha
              <input className="mt-2 min-h-12 w-full rounded-xl border border-white/10 bg-white/[0.04] px-4 text-white placeholder:text-slate-500 transition focus:border-brand-400/60 focus:bg-white/[0.06] focus:outline-none focus:ring-4 focus:ring-brand-500/10"
                type="password" autoComplete="current-password" placeholder="Sua senha" value={senha}
                onChange={(event) => setSenha(event.target.value)} required />
            </label>
            {erro && <p role="alert" className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-300">{erro}</p>}
            <Button type="submit" disabled={carregando} className="w-full disabled:cursor-not-allowed disabled:opacity-60">
              {carregando ? "Entrando..." : "Entrar na conta"}
              {!carregando && <ArrowRight size={17} aria-hidden="true" />}
            </Button>
          </form>

          <section className="mt-5 rounded-xl border border-white/10 bg-white/[0.03] p-4">
            <h3 className="text-sm font-semibold text-slate-300">Acesso rápido para demonstração</h3>
            <div className="mt-3 grid gap-2 sm:grid-cols-3">
              {DEMO_ACCOUNTS.map((account) => (
                <button
                  key={account.role}
                  type="button"
                  disabled={carregando}
                  onClick={() => void entrar(account.email, account.password)}
                  className="rounded-lg border border-white/10 px-3 py-2 text-left text-xs text-slate-300 transition hover:border-brand-400/30 hover:bg-brand-500/10 disabled:opacity-50"
                >
                  <span className="block font-semibold text-white">Entrar como {account.role}</span>
                  <span className="mt-1 block">{carregando ? "Autenticando..." : "Um clique"}</span>
                </button>
              ))}
            </div>
          </section>

          <p className="mt-6 text-center text-sm text-slate-400">
            Ainda não tem conta?{" "}
            <Link to="/registrar" className="font-semibold text-brand-300 hover:text-brand-200">
              Criar conta
            </Link>
          </p>

          <p className="mt-8 text-center text-xs leading-5 text-slate-500">
            Ao continuar, você acessa o ambiente de gestão e atendimento da A1A Car Wash.
          </p>
        </div>

        <p className="text-center text-xs text-slate-600">Projeto acadêmico · IFTM Campus Paracatu</p>
      </section>
    </main>
  );
}
