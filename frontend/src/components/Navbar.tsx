import { useState } from "react";
import { ArrowUpRight, Droplets, Menu, X } from "lucide-react";
import Button from "./Button";
import { homeForRole, useAuth } from "../auth/AuthContext";

const links = [
  { href: "#servicos", label: "Serviços" },
  { href: "#como-funciona", label: "Como funciona" },
  { href: "#agendar", label: "Agendar" },
  { href: "#contato", label: "Contato" }
];

export default function Navbar() {
  const [menuAberto, setMenuAberto] = useState(false);
  const { user } = useAuth();
  const destinoConta = user ? homeForRole(user.perfil) : "/login";

  function fecharMenu() {
    setMenuAberto(false);
  }

  return (
    <header className="fixed inset-x-0 top-0 z-50 border-b border-white/[0.07] bg-ink-950/75 backdrop-blur-xl">
      <nav aria-label="Navegação principal" className="mx-auto flex h-[4.5rem] max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
        <a href="#inicio" className="flex items-center gap-2.5 rounded-lg text-white" onClick={fecharMenu}>
          <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand-600/20 text-brand-400 ring-1 ring-brand-400/20">
            <Droplets size={19} aria-hidden="true" />
          </span>
          <span className="font-display text-sm font-extrabold tracking-tight sm:text-base">
            A1A <span className="text-brand-400">CAR WASH</span>
          </span>
        </a>

        <div className="hidden items-center gap-7 lg:flex">
          {links.map((link) => (
            <a key={link.href} className="text-sm text-slate-300 transition hover:text-white" href={link.href}>
              {link.label}
            </a>
          ))}
        </div>

        <div className="hidden items-center gap-3 lg:flex">
          {user ? (
            <Button to={destinoConta} className="min-h-10 px-4 py-2">Minha área</Button>
          ) : (
            <>
              <Button to="/registrar" variant="ghost" className="min-h-10 px-4 py-2">Criar conta</Button>
              <Button to="/login" variant="ghost" className="min-h-10 px-4 py-2">Entrar</Button>
              <Button href="#agendar" className="min-h-10 px-4 py-2">
                Agendar horário <ArrowUpRight size={16} aria-hidden="true" />
              </Button>
            </>
          )}
        </div>

        <button
          type="button"
          className="flex h-11 w-11 items-center justify-center rounded-xl border border-white/10 text-white lg:hidden"
          aria-label={menuAberto ? "Fechar menu" : "Abrir menu"}
          aria-expanded={menuAberto}
          aria-controls="mobile-navigation"
          onClick={() => setMenuAberto((aberto) => !aberto)}
        >
          {menuAberto ? <X size={20} /> : <Menu size={20} />}
        </button>
      </nav>

      {menuAberto && (
        <div id="mobile-navigation" className="border-t border-white/[0.07] bg-ink-950/95 px-4 py-4 backdrop-blur-xl lg:hidden">
          <div className="mx-auto grid max-w-7xl gap-1">
            {links.map((link) => (
              <a key={link.href} href={link.href} onClick={fecharMenu}
                className="rounded-lg px-3 py-3 text-sm text-slate-300 hover:bg-white/[0.06] hover:text-white">
                {link.label}
              </a>
            ))}
            <div className="mt-2 grid grid-cols-2 gap-2 border-t border-white/10 pt-4">
              {user ? (
                <Button to={destinoConta} className="col-span-2" onClick={fecharMenu}>Minha área</Button>
              ) : (
                <>
                  <Button to="/login" variant="secondary" onClick={fecharMenu}>Entrar</Button>
                  <Button to="/registrar" onClick={fecharMenu}>Criar conta</Button>
                </>
              )}
            </div>
          </div>
        </div>
      )}
    </header>
  );
}
