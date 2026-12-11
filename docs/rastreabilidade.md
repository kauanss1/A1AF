# Rastreabilidade RF -> UC -> dominio -> endpoint

| Requisito | Caso de uso | Classes/servicos | Endpoint principal |
|---|---|---|---|
| RF01 | UC02 | Cliente, Veiculo, ClienteService, VeiculoService | POST /clientes; POST /veiculos |
| RF02 | UC03 | AgendamentoService, OrdemServico, ItemServico, OrdemServicoService | PATCH /agendamentos/{id}/confirmar (gera OS automaticamente) |
| RF03 | UC04, UC05 | OrdemServico.atualizarStatus, OrdemServicoService | GET /ordens-servico/{id}; PATCH /ordens-servico/{id}/status |
| RF04 | UC06 | Pagamento, OperadoraCartaoGateway, PagamentoService | POST /pagamentos/ordens/{ordemServicoId} |
| RF05 | UC08 | Funcionario, Gerente, LavadorAtendente, FuncionarioService | /funcionarios |
| RF06 | UC01 | Pessoa, AuthService, JwtService | POST /auth/login; POST /auth/registro-cliente |
| RF07 | UC09 | TipoServico, TipoServicoService | GET/POST /tipos-servico; PUT /tipos-servico/{id}; PATCH /tipos-servico/{id}/ativo |
| RF08 | UC12 | Agendamento, AgendamentoService, AgendaConfiguracaoService | POST/GET /cliente/agendamentos; GET /cliente/calendario; GET /cliente/horarios-disponiveis; GET/PATCH /agendamentos; DELETE /agendamentos/{id}; DELETE /cliente/agendamentos/{id} |
| RF09 | UC07 | OrdemServico.cancelar (RN01: apenas AGUARDANDO), OrdemServicoService | DELETE /ordens-servico/{id}; DELETE /cliente/ordens/{id} |
| RF10 | UC06 | Pagamento.gerarRecibo, PagamentoService.gerarComprovante | GET /pagamentos/{id}/comprovante.pdf |
| RF11 | UC10 | RelatorioHistoricoService | GET /relatorios/faturamento; GET /relatorios/servicos-realizados; GET /relatorios/desempenho-lavadores |
| RF12 | UC11 | Cliente.consultarHistorico, RelatorioHistoricoService | GET /historico/clientes/{clienteId}; GET /historico/veiculos/{veiculoId} |

Uma Ordem de Serviço não é criada manualmente: ela é gerada pelo sistema quando
um agendamento é confirmado.

---

## Alteracoes entre modelagem (Entregas 1 e 2) e implementacao final

### 1. Orquestracao via Services (padrao Service Layer)

**Modelagem:** os metodos de dominio (Gerente.cadastrarFuncionario, LavadorAtendente.registrarPagamento etc.) foram modelados com logica de negocio diretamente nos objetos.

**Implementacao:** os metodos de dominio encapsulam a logica pura de objeto (criacao, validacao, transicao de estado), enquanto a persistencia e a orquestracao entre objetos ficam nos Services (FuncionarioService, PagamentoService, OrdemServicoService). Isso preserva a semântica OO sem acoplar o dominio ao Spring/JPA.

**Exemplo:** `LavadorAtendente.registrarPagamento(os, forma)` chama `os.calcularValorTotal()`, `pagamento.processar()` e `pagamento.gerarRecibo()` conforme o Diagrama de Sequencia (UC06). A autorizacao por cartao, que depende de sistema externo, e delegada ao `PagamentoService` via `OperadoraCartaoGateway`.

### 2. Padrao Strategy: Gateway de pagamento

**Modelagem:** `OperadoraCartao` como entidade do dominio com `autorizarPagamento(valor)`.

**Implementacao:** interface `OperadoraCartaoGateway` com implementacao `MockOperadoraCartaoGateway` (aprova ate R$5.000). O dominio mantem a classe `OperadoraCartao` como entidade JPA; o gateway de servico e injetado pelo Spring. Este e o padrao Gateway (variacao do Strategy), conforme previsto no README.

### 3. `Pagamento.processar()` retorna boolean

**Modelagem (Dicionario de Dados, Secao 6.2):** `processar(): boolean` — para DINHEIRO/PIX aprova diretamente; para cartao retorna false aguardando operadora.

**Implementacao:** o metodo implementa exatamente essa logica. `PagamentoService` usa o retorno: se `true`, o pagamento ja foi aprovado pelo dominio; se `false`, encaminha para o gateway de cartao.

### 4. Atributo `lavadorAtendenteId` em AtualizarStatusRequest

**Modelagem:** nao previsto explicitamente.

**Implementacao:** adicionado para suportar o caso em que um agendamento aprovado gera uma OS sem lavador. A tela de ordens permite atribuir um lavador disponivel antes de iniciar a lavagem, sem precisar criar uma nova OS.

### 5. AgendaConfiguracaoService / ExcecaoAgenda / HorarioFuncionamento

**Modelagem:** nao previstos nos diagramas.

**Justificativa:** adicionados para cumprir RF08 de forma robusta — o gerente configura horarios semanais e feriados; o calendario do cliente consulta essa configuracao para mostrar dias disponiveis. Sem isso, o agendamento nao funciona.

### 6. ClienteAreaController (fachada CLIENTE)

**Modelagem:** os endpoints do cliente nao foram mapeados explicitamente nos diagramas de sequencia.

**Implementacao:** `ClienteAreaController` concentra todos os endpoints do perfil CLIENTE (`/cliente/**`), isolando o contexto de acesso e garantindo que o cliente so acessa os proprios dados.

### 7. Metodos de dominio acrescentados (alinhamento com Diagrama de Classes revisado)

| Classe | Metodo | Situacao |
|---|---|---|
| Gerente | cadastrarFuncionario(), editarFuncionario(la), desativarFuncionario(la), gerarRelatorios(), cadastrarTipoServico(tipo) | Implementados (antes lancavam UnsupportedOperationException) |
| Cliente | consultarStatusOS(os), solicitarAgendamento(dataHora) | Adicionados |
| LavadorAtendente | registrarPagamento(os, forma), consultarHistorico(cliente), consultarStatusOS(os) | Adicionados |
| Pagamento | processar(): boolean | Assinatura alterada de void para boolean |

### 8. LGPD (anonimizacao e exportacao de dados)

**Modelagem:** nao previsto.

**Justificativa:** adicionado como extensao academica para demonstrar preocupacao com privacidade. `LgpdService` anonimiza os dados pessoais do cliente e exporta em JSON. Endpoints: `DELETE /clientes/{id}/anonimizacao` e `GET /clientes/{id}/lgpd/exportacao`.

### 9. Rate limiting no registro

**Modelagem:** nao previsto.

**Justificativa:** limite de 5 tentativas de registro por IP/minuto para seguranca basica do endpoint publico.

### 10. RN01 — cancelamento somente em AGUARDANDO

A regra RN01 ("OS em EM_LAVAGEM, PRONTO ou FINALIZADO nao podem ser canceladas") e aplicada tanto no dominio (`OrdemServico.cancelar()` lanca `IllegalStateException`) quanto na interface grafica, onde o botao cancelar so aparece para OS com status AGUARDANDO.

### 11. Tipos de servico: edicao e desativacao (RN09)

RN09 exige que somente o Gerente altere tipos de servico e precos. Foram adicionados `PUT /tipos-servico/{id}` e `PATCH /tipos-servico/{id}/ativo`. A tela do gerente lista todos os tipos com botoes de editar e ativar/desativar.
