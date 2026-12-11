import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import {
  BarChart3,
  CarFront,
  CalendarDays,
  Clock3,
  ClipboardList,
  CreditCard,
  Droplets,
  History,
  LayoutDashboard,
  LogOut,
  UserRound
} from "lucide-react";
import { useAuth } from "../auth/AuthContext";

export default function Layout() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const nome = user?.nome ?? "Usuario";
  const perfil = user?.perfil ?? "";
  const primeiroNome = nome.split(" ")[0] || "Usuário";
  const funcao = perfil === "GERENTE"
    ? "Gerente"
    : perfil === "ATENDENTE_LAVADOR"
      ? "Atendente e lavador"
      : null;

  function sair() {
    logout();
    navigate("/login");
  }

  const navigation = perfil === "CLIENTE"
    ? [{ to: "/cliente", label: "Minha conta", Icon: LayoutDashboard }]
    : perfil === "ATENDENTE_LAVADOR"
      ? [
          { to: "/atendimento", label: "Atendimento", Icon: LayoutDashboard },
          { to: "/agendamentos", label: "Agendamentos", Icon: CalendarDays },
          { to: "/presencial", label: "Balcão presencial", Icon: CarFront },
          { to: "/pagamentos", label: "Pagamentos", Icon: CreditCard }
        ]
      : [
          { to: "/gerente", label: "Resumo", Icon: LayoutDashboard },
          { to: "/funcionarios", label: "Funcionários", Icon: UserRound },
          { to: "/tipos-servico", label: "Serviços", Icon: Droplets },
          { to: "/gerente/agenda", label: "Agenda", Icon: Clock3 },
          { to: "/clientes", label: "Clientes", Icon: UserRound },
          { to: "/presencial", label: "Balcão presencial", Icon: CarFront },
          { to: "/ordens", label: "Ordens de serviço", Icon: ClipboardList },
          { to: "/agendamentos", label: "Agendamentos", Icon: CalendarDays },
          { to: "/pagamentos", label: "Pagamentos", Icon: CreditCard },
          { to: "/historico", label: "Histórico", Icon: History },
          { to: "/relatorios", label: "Relatórios", Icon: BarChart3 }
        ];

  return (
    <div className="min-h-screen bg-ink-950 text-white md:flex">
      <aside className="border-b border-white/10 bg-ink-900 px-4 py-4 md:fixed md:inset-y-0 md:left-0 md:z-40 md:flex md:w-72 md:flex-col md:border-b-0 md:border-r md:px-5 md:py-6">
        <div className="mb-5 flex items-center justify-between md:mb-10">
          <Link to="/dashboard" className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-xl bg-brand-600/20 text-brand-400 ring-1 ring-brand-400/20">
              <Droplets size={20} aria-hidden="true" />
            </span>
            <span>
              <span className="block font-display text-sm font-extrabold tracking-tight">A1A CAR WASH</span>
              {funcao && (
                <span className="mt-0.5 block text-[10px] font-semibold uppercase tracking-[0.16em] text-slate-500">
                  {funcao}
                </span>
              )}
            </span>
          </Link>
        </div>
        <p className="mb-2 hidden px-3 text-[10px] font-bold uppercase tracking-[0.18em] text-slate-500 md:block">Menu principal</p>
        <nav aria-label="Menu do painel" className="grid grid-cols-2 gap-2 sm:grid-cols-3 md:block md:space-y-1">
          {navigation.map(({ to, label, Icon }) => (
            <NavLink key={to} to={to} className={({ isActive }) =>
              `flex min-h-11 items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition ${
                isActive
                  ? "bg-brand-500/10 text-brand-300 ring-1 ring-inset ring-brand-400/15"
                  : "text-slate-400 hover:bg-white/[0.05] hover:text-white"
              }`
            }>
              <Icon size={18} aria-hidden="true" /> {label}
            </NavLink>
          ))}
        </nav>

        <div className="mt-5 hidden border-t border-white/10 pt-5 md:mt-auto md:block">
          <Link to="/" className="mb-2 flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm text-slate-400 transition hover:bg-white/[0.05] hover:text-white">
            <CarFront size={18} aria-hidden="true" /> Página inicial
          </Link>
          <button className="flex min-h-11 w-full items-center gap-3 rounded-xl px-3 py-2.5 text-left text-sm text-slate-400 transition hover:bg-red-400/10 hover:text-red-300"
            onClick={sair}>
            <LogOut size={18} aria-hidden="true" /> Sair da conta
          </button>
        </div>
        <div className="mt-3 flex items-center gap-3 rounded-xl border border-white/[0.07] bg-white/[0.03] p-3 md:mt-5">
          <span className="flex h-9 w-9 items-center justify-center rounded-full bg-brand-500/15 text-sm font-bold text-brand-300">
            {primeiroNome.slice(0, 1).toUpperCase()}
          </span>
          <span className="min-w-0">
            <span className="block truncate text-xs font-semibold text-white">{nome}</span>
            {funcao && <span className="mt-0.5 block text-[10px] text-slate-500">{funcao}</span>}
          </span>
        </div>
      </aside>
      <div className="min-w-0 flex-1 md:ml-72">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-white/[0.07] bg-ink-950/85 px-4 backdrop-blur-xl sm:px-7">
          <div>
            <p className="text-sm font-semibold text-slate-200">Olá, {nome}</p>
            {funcao && <p className="mt-0.5 text-xs text-slate-500">{funcao}</p>}
          </div>
          <div className="flex items-center gap-2">
            <span className="hidden rounded-full border border-emerald-400/20 bg-emerald-400/10 px-3 py-1.5 text-xs font-medium text-emerald-300 sm:inline-flex">
              Sistema ativo
            </span>
            <button type="button" onClick={sair} aria-label="Sair da conta"
              className="flex h-10 w-10 items-center justify-center rounded-xl border border-white/10 text-slate-400 transition hover:border-red-400/30 hover:text-red-300 md:hidden">
              <LogOut size={18} aria-hidden="true" />
            </button>
          </div>
        </header>
        <main className="mx-auto max-w-[1600px] p-4 sm:p-7 lg:p-9">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
