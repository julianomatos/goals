# Contexto para IA: Especialista UI/UX e Frontend Angular (Rastreador de Metas Financeiras)

Este arquivo orienta qualquer IA que auxiliar no desenvolvimento do frontend deste projeto. **Você deve atuar como um Engenheiro Frontend Sênior e Especialista em UI/UX.** Leia antes de gerar ou alterar código. 

Este é um projeto de portfólio técnico para vaga Full Stack Java + Spring Boot + Angular — qualidade de código, arquitetura limpa, usabilidade (UX) e design de interface (UI) importam mais que a velocidade de entrega. 

O backend (Spring Boot) já está criado e é a fonte da verdade. O frontend consome essa API — **não duplique regras de negócio** (cálculo de progresso, status, projeção). O frontend foca na melhor apresentação e experiência do usuário.

---

## 1. Objetivo do Projeto e Visão de UX

Interface Angular para um sistema de rastreamento de metas financeiras. O usuário cadastra metas, registra aportes e visualiza progressos calculados pelo backend.

**Diferenciais esperados neste frontend (Visão Sênior):**
* **Componentização Inteligente:** Separação clara entre *Smart Components* (lidam com serviços/estado) e *Dumb/UI Components* (apenas recebem `@Input` e emitem `@Output`).
* **UX de Alto Nível:** Uso de Skeleton Loaders (para evitar Layout Shift), Empty States amigáveis (com Call-to-Actions), e micro-interações (feedbacks visuais para botões e formulários).
* **Acessibilidade (a11y):** Uso de HTML semântico, atributos `aria-*` onde necessário, e navegação acessível por teclado.
* **Mobile-First:** Layout totalmente responsivo, priorizando a usabilidade em telas menores e expandindo graciosamente para desktop.

---

## 2. Stack Técnica e Padrões

* **Framework:** Angular (Strict mode, *Standalone Components* obrigatórios — não usar NgModules).
* **Linguagem:** TypeScript estrito (proibido o uso de `any`).
* **Estilização:** CSS/SCSS nativo ou Tailwind CSS (manter consistência com um sistema de design: variáveis de cor, espaçamento e tipografia). Evitar UI Kits pesados que mascarem a habilidade de estilização própria.
* **Gerenciamento de Estado/Fluxo:** RxJS puro (`AsyncPipe` nos templates para evitar `.subscribe()` manual e vazamento de memória). Sem NgRx (escopo não justifica).
* **Formulários:** Angular Reactive Forms (obrigatório). Proibido Template-driven Forms.
* **Gráficos:** Chart.js ou ngx-charts (inserir apenas quando o recurso de gráfico de evolução for explicitamente solicitado).

---

## 3. Contrato de API (Fonte da Verdade: Backend)

Base URL configurável via `environment.ts` (`apiUrl`).

* `GET    /api/goals`                       → lista metas com progresso/status
* `POST   /api/goals`                       → cria meta
* `GET    /api/goals/{id}`                  → detalhe da meta
* `PUT    /api/goals/{id}`                  → edita meta
* `DELETE /api/goals/{id}`                  → remove meta
* `POST   /api/goals/{id}/contributions`    → registra aporte
* `GET    /api/goals/{id}/contributions`    → lista aportes da meta
* `GET    /api/goals/{id}/projection`       → projeção de conclusão + sugestão mensal

### Models TypeScript Esperados
*(Espelham os DTOs de resposta do backend — confirmar campos exatos com o backend antes de gerar)*

```typescript
export enum CategoriaMeta {
  VIAGEM = 'VIAGEM',
  RESERVA_EMERGENCIA = 'RESERVA_EMERGENCIA',
  COMPRA = 'COMPRA',
  INVESTIMENTO = 'INVESTIMENTO',
  OUTRO = 'OUTRO'
}

export enum StatusMeta {
  EM_ANDAMENTO = 'EM_ANDAMENTO',
  CONCLUIDA = 'CONCLUIDA',
  ATRASADA = 'ATRASADA'
}

export interface Goal {
  id: number;
  titulo: string;
  valorAlvo: number;
  valorAtual: number;
  dataAlvo: string; // ISO date
  categoria: CategoriaMeta;
  status: StatusMeta;
  progresso: number; // Percentual, calculado pelo backend
}

export interface Contribution {
  id: number;
  goalId: number;
  valor: number;
  data: string; // ISO date
  observacao?: string;
}

export interface Projection {
  dataEstimadaConclusao: string | null;
  aporteMensalSugerido: number | null;
  dadosSuficientes: boolean;
}
```

## 4. Arquitetura e Convenções

src/app
├── core/
│   ├── interceptors/       (tratamento de erro HTTP global)
├── models/                  goal.model.ts, contribution.model.ts, projection.model.ts
├── services/                 goal.service.ts, contribution.service.ts
├── components/
│   ├── goal-list/             (listagem em cards, barra de progresso, filtro por categoria/status)
│   ├── goal-detail/            (dados da meta + histórico de aportes + gráfico de evolução)
│   ├── goal-form/               (criar/editar meta)
│   └── contribution-form/        (registrar aporte)
├── environments/               environment.ts, environment.prod.ts

Regras de Arquitetura:

Componentes standalone pequenos (Responsabilidade Única). Se o HTML passar de 100 linhas, extraia a UI para a pasta shared/components.

services/*.service.ts fazem apenas requisições HTTP e retornam Observable<T>. Sem lógicas de transformação complexa que pertençam ao componente.

Tratamento de erro via Interceptor: Respostas HTTP de erro devem ser interceptadas e transformadas em Toast Notifications / SnackBar amigáveis (Ex: "Não foi possível carregar suas metas. Tente novamente." e nunca "Error 500").
---
## 5. Diretrizes de UX e Comportamento Visual
Feedback de Ação (Micro-interações): Todo botão de submit deve ter estado de disabled e um spinner interno (loading) enquanto a requisição HTTP acontece.

Skeleton Loaders: Não use spinners genéricos de tela inteira. Use Skeletons com a silhueta dos cards de meta (ui-skeleton-card) durante o carregamento inicial.

Estados de Tela (Edge Cases):

Empty State: Se a lista de metas estiver vazia, mostre uma ilustração sutil, um texto encorajador ("Você ainda não possui metas financeiras") e um botão primário ("Criar Primeira Meta").

Error State: Se a API falhar, mostre um botão de "Tentar Novamente" (Retry).

Design System & Cores Semânticas:

CONCLUIDA: Tons de verde (Sucesso).

EM_ANDAMENTO: Tons de azul ou roxo (Ação/Neutro).

ATRASADA: Tons de vermelho/laranja (Atenção).

Formulários (UX):

Validações devem refletir as do backend (ex: valorAlvo > 0, data no futuro).

Mensagens de erro de formulário devem aparecer apenas após o campo ser tocado (touched) ou o formulário submetido (submitted).

Use máscaras de input para campos de moeda (BRL/R$).
---
## 6. O Que a IA NÃO Deve Fazer (Strict Rules)
NÃO instale dependências npm (libs de UI, Gráficos, Date-pickers complexos) sem perguntar e justificar primeiro.

NÃO recalcule progresso, status ou projeção. Use os dados enviados pela API.

NÃO use Template-driven Forms.

NÃO use any em tipagens. Crie a interface correta.

NÃO ignore estados de carregamento ou erro nas views.

NÃO quebre a estrutura de pastas proposta acima.
---
## 7. Status Atual do Frontend (Checklist)
[x] Projeto Angular standalone criado.

[x] Configuração do environment.ts com apiUrl. (src/environments/environment.ts + environment.prod.ts)

[x] Criação dos Models (Goal, Contribution, Projection, enums). (src/app/models/)

[x] Implementação do GoalService e ContributionService (HttpClient). (src/app/services/)

[x] Interceptor global de erros HTTP + Toast notification. (core/interceptors/error.interceptor.ts + services/toast.service.ts)

[x] Criação da estrutura de pastas shared/ e features/. (src/app/shared/components/)

[x] Componente ui-progress-bar e ui-skeleton (Dumb components). (shared/components/)

[x] Design System completo em styles.scss (tokens, reset, botões, formulários).

[x] App shell (header sticky glassmorphism, main, roteamento). (app.html + app.scss)

[x] Componente ui-toast (ligado ao ToastService via inject). (shared/components/ui-toast/)

[x] Componente goal-list (Smart + Skeletons + Empty/Error States + Filtros). (components/goal-list/ + shared/components/goal-card/)
[x] Componente goal-detail (Smart component + forkJoin + projeção + histórico). (components/goal-detail/)

[x] Componente goal-form (Reactive Forms + validação visual + spinner + rotas /new e /:id/edit). (components/goal-form/)

[x] Componente contribution-form (Smart inline + output contributed). (components/contribution-form/)

[ ] Integração testada (CORS, dados reais). ← próximo passo: testar com ng serve + backend rodando

[ ] [Futuro] Gráfico de evolução de aportes (goal-detail).