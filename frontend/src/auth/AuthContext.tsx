import { createContext, ReactNode, useContext, useEffect, useMemo, useState } from "react";
import type { LoginResponse, PerfilUsuario } from "../types";

type AuthUser = {
  token: string;
  perfil: PerfilUsuario;
  nome: string;
  id: number;
};

type AuthContextValue = {
  user: AuthUser | null;
  login: (response: LoginResponse) => void;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | null>(null);
const STORAGE_KEYS = ["a1a-token", "a1a-perfil", "a1a-nome", "a1a-id"];
const KNOWN_ROLES: PerfilUsuario[] = ["GERENTE", "ATENDENTE_LAVADOR", "CLIENTE"];

function decodeToken(token: string): { role?: string; id?: number; exp?: number } | null {
  try {
    const part = token.split(".")[1];
    if (!part) return null;
    const base64 = part.replace(/-/g, "+").replace(/_/g, "/");
    const payload = JSON.parse(atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, "=")));
    return payload;
  } catch {
    return null;
  }
}

function readStoredUser(): AuthUser | null {
  const token = localStorage.getItem("a1a-token");
  if (!token) return null;
  const claims = decodeToken(token);
  const perfil = localStorage.getItem("a1a-perfil");
  const nome = localStorage.getItem("a1a-nome");
  const id = Number(localStorage.getItem("a1a-id") ?? claims?.id);
  if (!claims?.exp || claims.exp <= Date.now() / 1000
      || !perfil || !KNOWN_ROLES.includes(perfil as PerfilUsuario)
      || claims.role !== perfil || !nome || !Number.isFinite(id) || id <= 0) {
    STORAGE_KEYS.forEach((key) => localStorage.removeItem(key));
    return null;
  }
  return { token, perfil: perfil as PerfilUsuario, nome, id };
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(() => readStoredUser());

  const logout = () => {
    STORAGE_KEYS.forEach((key) => localStorage.removeItem(key));
    setUser(null);
  };

  const login = (response: LoginResponse) => {
    const claims = decodeToken(response.token);
    if (!claims?.exp || claims.exp <= Date.now() / 1000
        || claims.role !== response.perfil || claims.id !== response.id
        || !KNOWN_ROLES.includes(response.perfil)) {
      throw new Error("Resposta de autenticacao invalida.");
    }
    const nextUser: AuthUser = {
      token: response.token,
      perfil: response.perfil,
      nome: response.nome,
      id: response.id
    };
    localStorage.setItem("a1a-token", nextUser.token);
    localStorage.setItem("a1a-perfil", nextUser.perfil);
    localStorage.setItem("a1a-nome", nextUser.nome);
    localStorage.setItem("a1a-id", String(nextUser.id));
    setUser(nextUser);
  };

  useEffect(() => {
    const interval = window.setInterval(() => {
      const current = readStoredUser();
      if (!current) setUser(null);
    }, 30_000);
    return () => window.clearInterval(interval);
  }, []);

  const value = useMemo(() => ({ user, login, logout }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth precisa estar dentro de AuthProvider.");
  return context;
}

export function homeForRole(perfil: PerfilUsuario): string {
  switch (perfil) {
    case "GERENTE": return "/gerente";
    case "ATENDENTE_LAVADOR": return "/atendimento";
    case "CLIENTE": return "/cliente";
  }
}
