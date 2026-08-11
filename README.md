# Goals — Rastreador de Metas Financeiras

Uma solução full stack para organizar objetivos financeiros, acompanhar o progresso em tempo real e transformar planejamento em ação.

Designed for people who want to move from intention to execution: criar uma meta, registrar aportes e entender se o objetivo está no caminho certo.

## Visão Geral

Este projeto foi concebido como um produto de portfólio técnico para demonstrar capacidade de desenvolvimento full stack com Java, Spring Boot, Angular e arquitetura de software limpa. O foco não é apenas criar uma tela bonita, mas sim entregar uma aplicação funcional, com regras de negócio reais, consistência de dados e experiência útil para o usuário.

---

## O Problema

Muitas pessoas têm metas financeiras, como viagem, reserva de emergência, compra planejada ou investimento, mas não têm um mecanismo claro para acompanhar:

- quanto já foi acumulado;
- quanto falta para alcançar o objetivo;
- se a meta está atrasada;
- quanto precisa aportar por mês para fechar o prazo;
- como o histórico de contribuições impacta a projeção final.

Sem esse acompanhamento, o planejamento financeiro vira intenção inerte. O problema central é a falta de visibilidade, controle e previsibilidade sobre objetivos financeiros.

Goals resolve esse problema central, transformando metas em acompanhamento contínuo e orientado por dados.

---

## Sumário

- [Visão Geral](#visão-geral)
- [O Problema](#o-problema)
- [Objetivo da Solução](#objetivo-da-solução)
- [Principais Funcionalidades](#principais-funcionalidades)
- [Arquitetura do Sistema](#arquitetura-do-sistema)
- [Stack Tecnológica](#stack-tecnológica)
- [Fluxo de Uso](#fluxo-de-uso)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Diferenciais Técnicos](#diferenciais-técnicos)
- [Como Executar](#como-executar)
- [Próximos Passos](#próximos-passos)

---

## Objetivo da Solução

O objetivo do produto é permitir que o usuário cadastre metas financeiras, registre aportes ao longo do tempo e acompanhe automaticamente:

- progresso percentual;
- status da meta;
- projeção de conclusão;
- recomendação de aporte mensal necessário;
- evolução real de patrimônio ao longo do tempo.

Em outras palavras, o sistema ajuda a transformar planejamento em disciplina, e disciplina em resultado.

---

## Principais Funcionalidades

### 1. Cadastro e gestão de metas
- Criação de metas com título, valor alvo, data limite e categoria;
- Edição e remoção de metas;
- Organização por categoria, como viagem, reserva de emergência, compra e investimento.

### 2. Registro de aportes
- O usuário registra valores aportados em momentos específicos;
- Cada aporte pode receber observação opcional;
- O sistema recalcula automaticamente o valor atual acumulado da meta.

### 3. Cálculo automático de progresso
- O backend calcula o percentual de avanço da meta em relação ao alvo;
- O valor é derivado dos aportes e não depende de entrada manual inconsistente.

### 4. Status inteligente da meta
- Meta concluída;
- Meta em andamento;
- Meta atrasada.

A lógica é calculada pelo backend com base em regras de negócio, e não por simples visualização no frontend.

### 5. Projeção de conclusão
- O sistema estima quando a meta será alcançada com base no ritmo atual de aportes;
- Se houver histórico suficiente, calcula a média mensal dos aportes recentes;
- Quando o histórico é insuficiente, a API devolve indicador explícito em vez de inventar uma previsão.

### 6. Sugestão de aporte mensal
- O sistema indica o valor sugerido para atingir a meta até a data alvo;
- Esse valor é calculado com base no valor restante e no tempo disponível.

### 7. API REST robusta
- Endpoints bem definidos para metas e aportes;
- Validação de entrada;
- Tratamento centralizado de erros;
- Uso de DTOs para manter separação correta entre entidades e camada de apresentação.

### 8. Experiência de usuário moderna
- Frontend Angular responsivo;
- Fluxo de navegação por telas de listagem, detalhe, criação e edição;
- Feedback visual de erros, carregamento e ação do usuário.

---

## Arquitetura do Sistema

```mermaid
flowchart LR
    U[Usuário] --> F[Frontend Angular]
    F --> A[API REST - Spring Boot]
    A --> S[Services de Negócio]
    S --> G[GoalService]
    S --> C[ContributionService]
    G --> R1[GoalRepository]
    C --> R2[ContributionRepository]
    R1 --> DB[(PostgreSQL)]
    R2 --> DB

    subgraph App
        F
        A
        S
        G
        C
    end

    subgraph Infra
        DB
        D[Docker / Compose]
    end

    D --> F
    D --> A
```

### Visão arquitetural

A aplicação foi organizada em camadas bem definidas:

- Frontend: Angular, responsável por interface, navegação e interação do usuário;
- Backend: Spring Boot, responsável por regras de negócio e contratos de API;
- Camada de persistência: Spring Data JPA com PostgreSQL;
- Infraestrutura: Docker Compose para orquestração local do ambiente.

Essa estrutura reforça separação de responsabilidades, facilidade de manutenção e clareza para avaliação técnica.

---

## Stack Tecnológica

### Backend
- Java 21
- Spring Boot 3/4
- Spring Web MVC
- Spring Data JPA
- Bean Validation
- PostgreSQL em produção
- H2 em testes
- JUnit 5 + Mockito

### Frontend
- Angular
- TypeScript
- RxJS
- Componentes standalone
- Arquitetura modular por feature

### Infraestrutura
- Docker
- Docker Compose

---

## Fluxo de Uso

1. O usuário cria uma meta financeira;
2. Define valor alvo, prazo e categoria;
3. Registra aportes ao longo do tempo;
4. O backend recalcula o saldo atual e o status da meta;
5. A interface mostra progresso, projeção e sugestão de aporte mensal;
6. O usuário toma decisão com base em dados objetivos, não em estimativas vagas.

---

## Estrutura do Projeto

```text
goals/
├── backend/
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── src/test/java/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/
│   ├── src/
│   ├── package.json
│   ├── angular.json
│   └── Dockerfile
├── docker-compose.yml
├── env.example
├── .gitignore
└── README.md
```

---

## Diferenciais Técnicos

### 1. Regras de negócio no backend
O ponto mais forte do projeto está na lógica de negócio da camada de serviço. Não é apenas CRUD: o sistema calcula status, progresso e projeção com base em dados reais.

### 2. Consistência de dados
A atualização do valor atual da meta acontece a partir da soma dos aportes, evitando inconsistência entre estado da aplicação e dados persistidos.

### 3. Validação e controle de erro
A API possui tratamento centralizado de exceções e validação de payloads, reforçando robustez do sistema.

### 4. Separação clara entre camadas
O projeto evidencia boa organização em controller, service, repository, model e DTO, demonstrando compreensão de arquitetura limpa.

### 5. Preparado para crescer
A estrutura já deixa espaço para evoluções com mais regras, relatórios, filtros, dashboards e integrações futuras.

---

## Como Executar

### Opção 1: com Docker Compose
1. Copie o arquivo de exemplo para `.env`;
2. Ajuste as variáveis de ambiente;
3. Execute:

```bash
docker compose up --build
```

A aplicação fica disponível em:
- Frontend: http://localhost
- Backend: http://localhost:8080

### Opção 2: execução manual
- Inicie o backend com Maven;
- Inicie o frontend com Angular CLI;
- Garanta que a API e o banco estejam configurados corretamente.

---

## Impacto de Negócio

Este projeto demonstra capacidade de desenvolver soluções que entregam valor real ao usuário e não apenas código funcional isolado. Ele combina:

- domínio financeiro;
- lógica de previsão e acompanhamento;
- interface amigável;
- arquitetura consistente;
- apropriação de boas práticas de engenharia.

Para recrutadores, isso representa um produto com clara aplicação prática, pensamento orientado a usuários e maturidade técnica.

---

## Conclusão

Goals é mais do que um CRUD de metas financeiras: é uma solução que comunica capacidade técnica, atenção à lógica de negócio, organização de software e visão de produto.

É um projeto que demonstra que a pessoa por trás do código consegue ir além do básico e entregar uma aplicação com propósito, clareza e qualidade de implementação.

---

## Próximos Passos

Algumas evoluções naturais para este produto incluem:

- dashboard com visão consolidada de todas as metas;
- filtros por categoria, status e prazo;
- gráficos de evolução de aportes;
- autenticação e autorização;
- exportação de dados;
- histórico e relatórios financeiros.

Essas evoluções reforçam o potencial do projeto como base para um produto real, escalável e de valor contínuo.
