import { Link } from "react-router-dom";

export default function PrivacidadePage() {
  return (
    <main className="min-h-screen bg-ink-950 px-5 py-10 text-slate-300 sm:px-8">
      <article className="panel-card mx-auto max-w-3xl space-y-5 p-6 sm:p-9">
        <Link to="/registrar" className="text-sm text-brand-300 hover:text-brand-200">Voltar ao cadastro</Link>
        <h1 className="font-display text-3xl font-extrabold text-white">Política de Privacidade</h1>
        <p>A A1A Car Wash utiliza os dados informados no cadastro para identificar o cliente, administrar veículos, ordens de serviço, agendamentos e histórico de atendimento.</p>
        <p>O CPF, telefone e e-mail são utilizados para manter o cadastro e prestar o serviço. A senha é armazenada como hash BCrypt e não pode ser consultada pela equipe.</p>
        <p>O cliente pode solicitar acesso, exportação ou anonimização dos dados pelos canais de atendimento do estabelecimento, observadas as obrigações legais de retenção.</p>
        <p>Este sistema é um projeto acadêmico do IFTM Campus Paracatu. Os dados demonstrativos não devem ser substituídos por dados pessoais reais sem autorização e controles adequados.</p>
      </article>
    </main>
  );
}
