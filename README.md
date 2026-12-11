# A1A Car Wash

Sistema web academico de gestao de lava-rapido, desenvolvido para a disciplina de Analise e Projetos Orientado a Objetos do IFTM Campus Paracatu.

## Stack

1. **Backend:** Java 21 + Spring Boot 3, com Web, Data JPA, Validation e Security; vantagem: tipagem forte e ecossistema maduro; desvantagem: maior configuracao inicial.
2. **Persistencia local:** H2 em arquivo (`backend/a1a-car-wash.mv.db`), sem servidor ou Docker; os dados permanecem entre execucoes. O perfil Docker opcional usa PostgreSQL + Flyway.
3. **Seguranca e API:** JWT, BCrypt, perfis de acesso e SpringDoc OpenAPI; vantagem: autenticacao stateless e contratos documentados; desvantagem: exige cuidar expiracao, revogacao e separacao de papeis.
4. **Frontend:** React + TypeScript + Vite + Tailwind CSS; vantagem: responsividade, tipagem no cliente e ecossistema amplo; desvantagem: exige coordenacao do contrato com a API.
5. **Infra e testes:** Docker Compose, JUnit 5, Mockito e Testcontainers/H2; vantagem: ambiente reproduzivel e testes em camadas; desvantagem: containers e integrações elevam o custo da execucao local.

**Alternativa considerada:** Node.js + NestJS com TypeScript seria mais homogeneo no frontend/backend e rapido para MVP, mas perde parte da compatibilidade academica com Java/Spring e da maturidade de ferramentas JPA/migrations adotadas aqui.

## Estrutura do projeto

```text
A1Anew/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/a1acarwash/
│       │   │   ├── controller/
│       │   │   ├── service/
│       │   │   ├── repository/
│       │   │   ├── domain/
│       │   │   ├── dto/
│       │   │   └── config/
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/
│       └── test/java/com/a1acarwash/
├── frontend/
│   ├── src/
│   │   ├── assets/
│   │   ├── auth/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── App.tsx
│   │   ├── main.tsx
│   │   └── types.ts
│   └── package.json
├── docs/rastreabilidade.md
├── docker-compose.yml
└── README.md
```

## Arquitetura em camadas

- **controller:** recebe HTTP, valida DTOs e documenta os endpoints.
- **service:** implementa regras de negocio e orquestra transacoes.
- **repository:** acessa dados por Spring Data JPA.
- **domain:** representa entidades, enums e metodos de negocio do diagrama.
- **dto:** isola o modelo de API das entidades JPA.
- **config:** configura seguranca, OpenAPI, banco e componentes do sistema.

Os padroes previstos sao Service, Repository, Strategy para formas de pagamento/politicas, Factory para criacao de comprovantes/recibos e Gateway para a operadora de cartao.

## Decisoes do modelo

- **JPA JOINED:** sera usada heranca entre Pessoa/Funcionario e suas especializacoes. Ela evita campos nulos em uma tabela unica e preserva a semantica das classes, mas gera joins nas consultas. TABLE_PER_CLASS ficaria fragmentada e SINGLE_TABLE adicionaria varias colunas nulas.
- Os nomes de classes, atributos e metodos do diagrama serao mantidos com a nomenclatura Java correspondente.
- O gateway real nao sera usado na demonstracao: a `OperadoraCartao` e emulada e o resultado do cartao e escolhido explicitamente na tela.
- Dados sensiveis de pagamento nao serao armazenados em texto puro; apenas metadados necessarios serao persistidos, com dados criptograficos protegidos por AES-256.

## Ambiguidades a validar

1. **Agendamento:** toda OS possui exatamente um agendamento de origem; solicitacoes online aguardam confirmacao antes da criacao da OS.
2. **Gerente 1:0..* LavadorAtendente:** essa associacao pode representar cadastro gerencial. Como lavadores podem existir sem gerente registrado, sera modelada como relacao opcional no banco.
3. **Pagamento confirmado:** sera considerado o status APROVADO; AUTORIZADO sera um estado intermediario usado principalmente por cartoes.
4. **Desconto:** somente o gerente pode aplicar desconto antes da finalizacao; o atendente nao altera o valor.

## Fases

1. Setup, Docker, banco, migrations e entidades.
2. JWT, perfis e gestao basica de funcionarios.
3. Clientes, veiculos e tipos de servico.
4. OS, agendamento e transicoes de status.
5. Pagamento, gateway mock e comprovante.
6. Relatorios e historico.
7. Frontend por perfil.
8. Testes, LGPD/AES-256, Swagger e deploy local.

O sistema inclui autenticacao por perfil, cadastro, agenda, atendimento online e presencial,
fila de OS, pagamentos emulados, historico, relatorios e dados persistentes para demonstracao.

## Executar localmente (sem Docker)

Requisitos: Java 21, Maven e Node.js 20+. Abra dois terminais PowerShell:

```powershell
# Terminal 1 - API e banco H2 persistente
cd backend
mvn.cmd spring-boot:run
```

```powershell
# Terminal 2 - interface
cd frontend
npm.cmd install
npm.cmd run dev
```

Abra `http://localhost:5173`. A API fica em `http://localhost:8080`.
O banco local e o seed de demonstração são criados automaticamente no primeiro
start. Para usar PostgreSQL em containers, o Compose continua disponível com
`docker compose up --build`.

## Credenciais de teste

- Gerente: `gerente@a1acarwash.com.br` / `admin123`
- Cliente Marcos: `marcos@a1acarwash.com.br` / `senha123`
- Kauan Silva: `carlos@a1acarwash.com.br` / `senha123`
- Gustavo Solis: `joao@a1acarwash.com.br` / `senha123`
- Pedro Alves: `mariana@a1acarwash.com.br` / `senha123`

O login também oferece os botões de acesso rápido para os três perfis. Os dados
incluem três funcionários disponíveis, três clientes com veículos, os quatro
serviços padrão e OS concluídas para demonstrar histórico e relatórios.

URLs locais:

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Banco local: arquivo H2 persistente em `backend/a1a-car-wash.mv.db`

Novo cliente pode criar a conta em `http://localhost:5173/registrar` ou via
`POST http://localhost:8080/auth/registro-cliente`. O cadastro exige CPF preenchido,
senha com pelo menos 8 caracteres, confirmação da senha e consentimento LGPD.
Após o cadastro, a API devolve o mesmo formato do login (JWT, perfil e nome) e a
tela abre a área autenticada do cliente. Há limite local de 5 tentativas por IP
a cada minuto.

### Clientes cadastrados

A tela `/clientes` lista os clientes com paginação de 10 registros e mantém o
formulário para novos cadastros. A equipe pode consultar a lista pelo endpoint
`GET /clientes?page=0&size=10&sort=nome,asc`; o CPF é retornado mascarado.

### Agendamento de lavagem pelo cliente

Na área `/cliente`, o cliente escolhe um veículo, um ou mais serviços ativos,
uma data disponível no calendário e um horário. É possível reservar mais de
um horário por dia, desde que os serviços não se sobreponham. O horário respeita
a antecedência mínima de uma hora e a configuração semanal ou exceção definida
pela gerência.
O agendamento nasce `AGENDADO`; ao confirmá-lo, a equipe cria automaticamente
uma OS `AGUARDANDO`, sem funcionário atribuído e com os preços reservados.

O atendimento presencial está disponível para a equipe em `/presencial`. Ele
permite localizar cliente por CPF/placa, cadastrar cliente e veículo na hora e
criar um agendamento confirmado com OS na fila. Não existe criação avulsa de OS.
Na área do lavador (`/atendimento`), a OS aparece na fila. O lavador aceita e
inicia o serviço, marca a lavagem como concluída e registra o pagamento em
`/pagamentos`. Dinheiro e Pix são aprovados automaticamente na simulação; cartões
usam a operadora emulada; no cartão, o operador pode escolher aprovação ou recusa
e tentar novamente. A aprovação finaliza a OS e libera o funcionário. O gerente
acompanha a agenda e administra os funcionários
em `/funcionarios`, incluindo cadastro, edição e desativação de lavadores.

Endpoints da fila do lavador:

- `GET /lavador/ordens`
- `PATCH /lavador/ordens/{id}/aceitar`
- `PATCH /lavador/ordens/{id}/concluir`

Endpoints principais:

- `GET /cliente/servicos-ativos`
- `GET /cliente/calendario?mes=AAAA-MM`
- `GET /cliente/horarios-disponiveis?data=AAAA-MM-DD&servicoIds=1&servicoIds=2`
- `POST /cliente/agendamentos` com `veiculoId`, `servicoIds` e `dataHora`
- `GET /agendamentos` (gerente ou atendente)
- `PATCH /agendamentos/{id}/confirmar` (gerente ou atendente; cria a OS)

Na página `/gerente/agenda`, o gerente pode editar os horários de cada dia e
cadastrar/remover feriados (fechamento) ou horários especiais. A API de gestão
fica em `/gerente/agenda/horarios-funcionamento` (GET/PUT) e
`/gerente/agenda/excecoes` (GET/POST; remoção por DELETE
`/gerente/agenda/excecoes/{id}`).

Gerente inicial configuravel:

- E-mail: `gerente@a1acarwash.com.br`
- Senha: `admin123`

Altere os valores com `APP_GERENTE_EMAIL` e `APP_GERENTE_SENHA` antes do primeiro start em ambiente compartilhado.

## Testes

```powershell
cd backend
mvn test
```

Os testes unitarios cobrem calculo de OS, cancelamento e gateway mock. Testcontainers/H2 ficam disponiveis para testes de integracao nas evolucoes posteriores.
