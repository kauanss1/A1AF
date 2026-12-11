import { Navigate, Route, Routes } from "react-router-dom";
import type { ReactNode } from "react";
import Layout from "./components/Layout";
import LoginPage from "./pages/LoginPage";
import HomePage from "./pages/HomePage";
import DashboardPage from "./pages/DashboardPage";
import ClientesPage from "./pages/ClientesPage";
import OrdensPage from "./pages/OrdensPage";
import PagamentosPage from "./pages/PagamentosPage";
import RelatoriosPage from "./pages/RelatoriosPage";
import AgendamentosPage from "./pages/AgendamentosPage";
import HistoricoPage from "./pages/HistoricoPage";
import FuncionariosPage from "./pages/FuncionariosPage";
import TiposServicoPage from "./pages/TiposServicoPage";
import VeiculosPage from "./pages/VeiculosPage";
import RegistroPage from "./pages/RegistroPage";
import PrivacidadePage from "./pages/PrivacidadePage";
import ClientePage from "./pages/ClientePage";
import AgendaConfigPage from "./pages/AgendaConfigPage";
import LavadorFilaPage from "./pages/LavadorFilaPage";
import AtendimentoPresencialPage from "./pages/AtendimentoPresencialPage";
import { homeForRole, useAuth } from "./auth/AuthContext";
import type { PerfilUsuario } from "./types";

function RequireAuth({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
}

function RequireRole({ roles, children }: { roles: PerfilUsuario[]; children: ReactNode }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  return roles.includes(user.perfil)
    ? children
    : <Navigate to={homeForRole(user.perfil)} replace />;
}

function RoleHome() {
  const { user } = useAuth();
  return <Navigate to={user ? homeForRole(user.perfil) : "/login"} replace />;
}

const staffRoles: PerfilUsuario[] = ["GERENTE", "ATENDENTE_LAVADOR"];

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/registrar" element={<RegistroPage />} />
      <Route path="/privacidade" element={<PrivacidadePage />} />
      <Route element={<RequireAuth><Layout /></RequireAuth>}>
        <Route path="/dashboard" element={<RoleHome />} />
        <Route path="/gerente" element={
          <RequireRole roles={["GERENTE"]}><DashboardPage /></RequireRole>
        } />
        <Route path="/atendimento" element={
          <RequireRole roles={["ATENDENTE_LAVADOR"]}><LavadorFilaPage /></RequireRole>
        } />
        <Route path="/cliente" element={
          <RequireRole roles={["CLIENTE"]}><ClientePage /></RequireRole>
        } />
        <Route path="/clientes" element={
          <RequireRole roles={staffRoles}><ClientesPage /></RequireRole>
        } />
        <Route path="/ordens" element={
          <RequireRole roles={["GERENTE"]}><OrdensPage /></RequireRole>
        } />
        <Route path="/pagamentos" element={
          <RequireRole roles={staffRoles}><PagamentosPage /></RequireRole>
        } />
        <Route path="/presencial" element={
          <RequireRole roles={staffRoles}><AtendimentoPresencialPage /></RequireRole>
        } />
        <Route path="/agendamentos" element={
          <RequireRole roles={staffRoles}><AgendamentosPage /></RequireRole>
        } />
        <Route path="/historico" element={
          <RequireRole roles={staffRoles}><HistoricoPage /></RequireRole>
        } />
        <Route path="/veiculos" element={
          <RequireRole roles={staffRoles}><VeiculosPage /></RequireRole>
        } />
        <Route path="/relatorios" element={
          <RequireRole roles={["GERENTE"]}><RelatoriosPage /></RequireRole>
        } />
        <Route path="/funcionarios" element={
          <RequireRole roles={["GERENTE"]}><FuncionariosPage /></RequireRole>
        } />
        <Route path="/tipos-servico" element={
          <RequireRole roles={["GERENTE"]}><TiposServicoPage /></RequireRole>
        } />
        <Route path="/gerente/agenda" element={
          <RequireRole roles={["GERENTE"]}><AgendaConfigPage /></RequireRole>
        } />
      </Route>
      <Route path="*" element={<RoleHome />} />
    </Routes>
  );
}
