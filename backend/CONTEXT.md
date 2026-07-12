Rastreador de Metas Financeiras (Backend)


Este arquivo orienta qualquer IA que auxiliar no desenvolvimento do backend deste projeto. Leia antes de gerar ou alterar código. Este é um projeto de portfólio técnico para vaga Full Stack Java + Spring Boot + Angular — qualidade e clareza de código importam mais que velocidade.




1. Objetivo do projeto

API REST de um sistema de rastreamento de metas financeiras. O usuário cadastra metas (ex: "Viagem para Europa", R$ 10.000,00, até 12/2026) e registra aportes ao longo do tempo. O backend calcula progresso, projeta data de conclusão com base no ritmo de aportes, e sugere valor de aporte mensal necessário.

O diferencial deste projeto em entrevista técnica é a lógica de negócio real na camada de Service (cálculos, regras derivadas) — não é um CRUD simples. Priorize isso ao gerar código.


2. Stack técnica


Java 21 (confirmar versão real no pom.xml antes de assumir)
Spring Boot — Spring Web, Spring Data JPA
PostgreSQL em produção / H2 em testes
Bean Validation (jakarta.validation)
JUnit 5 + Mockito


Não usar (a menos que eu peça explicitamente): Lombok (prefiro getters/records explícitos — fica mais claro para explicar em entrevista), MapStruct, arquitetura de microsserviços, filas de mensagens, Spring Security (fora do escopo atual, salvo indicação contrária).


3. Modelo de domínio

Goal (Meta)

CampoTipoRegraidLongPKtituloStringobrigatório, max 100 charsvalorAlvoBigDecimalobrigatório, > 0valorAtualBigDecimalderivado da soma de Contribution — nunca setado diretamente pelo cliente da APIdataAlvoLocalDateobrigatório, deve ser futura na criaçãocategoriaEnum: VIAGEM, RESERVA_EMERGENCIA, COMPRA, INVESTIMENTO, OUTROstatusEnum: EM_ANDAMENTO, CONCLUIDA, ATRASADAderivado, calculado no service (ver seção 4)

Contribution (Aporte)

CampoTipoRegraidLongPKgoalGoal (ManyToOne)obrigatóriovalorBigDecimalobrigatório, > 0dataLocalDateobrigatório, não pode ser futuraobservacaoStringopcional, max 255

Relacionamento: Goal 1:N Contribution. valorAtual é sempre a soma de Contribution.valor daquela meta — calcular no service, nunca deixar como campo que o client pode sobrescrever via API.


4. Regras de negócio (o coração do projeto)


Progresso (%) = valorAtual / valorAlvo * 100, arredondado a 2 casas (RoundingMode.HALF_UP). valorAlvo é validado como > 0 na entrada, então nunca deve chegar zero aqui — mas trate defensivamente mesmo assim.
Status automático (calculado, não persistido como fonte da verdade — pode ser persistido como cache se necessário, mas sempre recalculado nas leituras):

CONCLUIDA se valorAtual >= valorAlvo
ATRASADA se LocalDate.now() > dataAlvo e não concluída
EM_ANDAMENTO caso contrário



Projeção de conclusão: média mensal de aportes (últimos 3 meses, ou todos se houver menos histórico) → projetar quantos meses faltam no ritmo atual → data estimada. Se não houver aportes suficientes para calcular média, retornar null/indicador explícito — não estimar com dado insuficiente.
Sugestão de aporte mensal = (valorAlvo - valorAtual) / mesesRestantesAteDataAlvo. Tratar mesesRestantes <= 0 como caso especial (meta vencida ou já concluída), nunca dividir por zero/negativo sem checagem explícita.


Importante: use Clock injetável no service em vez de LocalDate.now() direto, para permitir testes determinísticos de "hoje".


5. Arquitetura e convenções

src/main/java/com/seuprojeto/metas
├── config/            (CorsConfig, config geral — sem Security por enquanto)
├── controller/         GoalController, ContributionController
├── service/            GoalService, ContributionService, ProjectionService (ou métodos dentro de GoalService, avaliar conforme crescer)
├── repository/          GoalRepository, ContributionRepository
├── model/               Goal, Contribution, StatusMeta (enum), CategoriaMeta (enum)
├── dto/
│   ├── request/          GoalRequestDTO, ContributionRequestDTO
│   └── response/          GoalResponseDTO, ContributionResponseDTO, ProjectionResponseDTO
├── exception/            GlobalExceptionHandler, ResourceNotFoundException, BusinessRuleException

Regras de convenção:


Fluxo estrito: Controller → Service → Repository. Controller nunca chama Repository diretamente.
DTOs de entrada e saída sempre separados da @Entity — a Entity nunca é retornada diretamente por um endpoint.
Validação via Bean Validation nos DTOs de entrada (@NotNull, @Positive, @Future, @PastOrPresent conforme o campo).
Erros tratados via @RestControllerAdvice centralizado — sem try/catch espalhado pelos controllers.
Nomes de classes/métodos em inglês (createGoal, calculateProgress, ResourceNotFoundException); mensagens de erro/validação retornadas pela API em português.
Toda regra de negócio deve ser testável isoladamente — dependências de tempo via Clock injetado, não LocalDate.now() hardcoded dentro do método.
@Transactional nos métodos de service que escrevem em mais de uma entidade (ex: registrar aporte e atualizar status derivado).



6. Endpoints REST esperados

GET    /api/goals                       → lista metas com progresso/status calculados
POST   /api/goals                       → cria meta
GET    /api/goals/{id}                  → detalhe da meta
PUT    /api/goals/{id}                  → edita meta
DELETE /api/goals/{id}                  → remove meta
POST   /api/goals/{id}/contributions    → registra aporte
GET    /api/goals/{id}/contributions    → lista aportes da meta
GET    /api/goals/{id}/projection       → projeção de conclusão + sugestão de aporte mensal

Status HTTP: 404 para meta/aporte inexistente, 400 para erro de validação, 201 para criação com Location header, 200/204 conforme o caso.


7. Testes

Prioridade máxima de cobertura: GoalService (cálculo de progresso, status, projeção, sugestão de aporte). Casos de borda a cobrir:


Meta sem nenhum aporte
Meta com valorAtual >= valorAlvo (deve virar CONCLUIDA mesmo com dataAlvo no passado)
Meta com dataAlvo no passado e não concluída (ATRASADA)
Projeção sem histórico suficiente (retorno null/indicador, não erro nem número inventado)
mesesRestantes <= 0 no cálculo de sugestão de aporte


Usar JUnit 5 + Mockito, mockar Clock para controlar "hoje" nos testes de status/atraso.


8. O que a IA NÃO deve fazer sem confirmação


Adicionar dependências novas ao pom.xml sem avisar antes.
Mudar a estrutura de pacotes já estabelecida.
Persistir valorAtual/status de forma dessincronizada da lógica de cálculo real.
Adicionar Spring Security/autenticação sem eu pedir explicitamente.
Sugerir Lombok, MapStruct ou arquitetura de microsserviços.
Expor @Entity diretamente em qualquer endpoint.



9. Skills / ferramentas sugeridas (se disponíveis no ambiente de IA)


Geração de testes JUnit: gerar testes de GoalService cobrindo os casos de borda da seção 7.
Revisão de código Spring: checar uso correto de @Transactional, vazamento de Entity em DTO, uso correto de ResponseEntity e status HTTP.
Geração de migrations (se usar Flyway/Liquibase futuramente): manter versionamento de schema separado do ddl-auto do Hibernate.



10. Status atual do backend


[x] Projeto Spring Boot criado com Spring Web + Spring Data JPA
[x] Entidades Goal e Contribution — criadas em model/; valorAtual derivado, nunca setado pelo client; relacionamento 1:N correto
[x] Enums StatusMeta e CategoriaMeta — criados em model/
[x] Driver PostgreSQL e spring-boot-starter-validation adicionados ao pom.xml; projeto compila sem erros
[x] Repositories — GoalRepository (CRUD via JpaRepository) e ContributionRepository (+ sumValorByGoalId, findByGoalIdOrderByDataDesc, findByGoalIdAndDataAfter para suporte às regras de negócio)
[x] DTOs (request/response) — GoalRequestDTO, ContributionRequestDTO (records com Bean Validation em PT-BR); GoalResponseDTO, ContributionResponseDTO, ProjectionResponseDTO (records com factory methods; campos nullable explícitos na projeção)
[x] GoalService com regras de negócio — calculateProgress (HALF_UP, 2 casas), calculateStatus (Clock injetável, prioridade: CONCLUIDA > ATRASADA > EM_ANDAMENTO), getProjection (média 3 meses ou histórico completo, sem divisão por zero), calcularSugestaoAporteMensal (retorna null se mesesRestantes <= 0); exceptions ResourceNotFoundException e BusinessRuleException; AppConfig com Bean Clock
[x] ContributionService — addContribution (@Transactional: grava aporte + recalcula valorAtual via sumValorByGoalId em uma única transação), listByGoal (404 se meta não existir)
[x] Controllers REST — GoalController (6 endpoints: GET/POST /api/goals, GET/PUT/DELETE /api/goals/{id}, GET /api/goals/{id}/projection; 201+Location no POST, 204 no DELETE); ContributionController (POST+GET /api/goals/{goalId}/contributions; @Valid em todos os request bodies)
[x] GlobalExceptionHandler — @RestControllerAdvice com ApiErrorResponse (record padronizado com timestamp/status/erro/mensagem/path/campos); handlers: ResourceNotFoundException→404, BusinessRuleException→400, MethodArgumentNotValidException→400 com mapa de campos, HttpMessageNotReadableException→400, Exception→500
[x] Testes unitários do GoalService — 17 testes, 0 falhas; @Nested por grupo (calculateProgress, calculateStatus, calcularSugestaoAporteMensal, getProjection); Clock.fixed() para controle determinístico de data; GoalRepository e ContributionRepository mockados com Mockito
[x] Configuração de CORS — CorsConfig via WebMvcConfigurer; /api/** liberado para localhost:4200 (Angular) e localhost:3000; métodos GET/POST/PUT/DELETE/OPTIONS; maxAge=3600


Atualizar esta seção conforme o projeto avança, para que a IA sempre saiba o que já existe antes de sugerir código novo.