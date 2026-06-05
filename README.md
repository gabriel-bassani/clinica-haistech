# Clínica — Acompanhamento Clínico de Pacientes

> Desafio técnico HaisTech · Desenvolvedor(a) Fullstack Júnior

Aplicação web fullstack para acompanhamento clínico de pacientes, com comunicação assíncrona via RabbitMQ, notificações em tempo real via WebSocket e resumo clínico gerado por IA (OpenAI GPT).

Se o desejo for somente visualizar a aplicação funcionando, aqui está o link: https://clinica-haistech.vercel.app/


OBS: Foi implementada a integração com OpenAI, mas a versão online está sem tokens associados à chave da API.
---

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Como executar localmente](#como-executar-localmente)
- [Variáveis de ambiente](#variáveis-de-ambiente)
- [Arquitetura da solução](#arquitetura-da-solução)
- [C4 Model](#c4-model)
- [Padrões utilizados](#padrões-utilizados)
- [Decisões técnicas](#decisões-técnicas)
- [Endpoints da API](#endpoints-da-api)
- [Testes](#testes)
- [Deploy](#deploy)
- [Melhorias futuras](#melhorias-futuras)

---

## Funcionalidades

- ✅ Cadastro, listagem, edição e exclusão de pacientes
- ✅ Registro de evoluções clínicas (consulta, exame, procedimento, retorno, emergência)
- ✅ Visualização do histórico clínico em timeline
- ✅ Notificações assíncronas ao registrar nova evolução (RabbitMQ + WebSocket)
- ✅ Resumo clínico gerado por IA (GPT-4o-mini)
- ✅ Badge de notificações não lidas em tempo real

---

## Tecnologias

| Camada | Tecnologia |
|---|---|
| Backend | Java 21, Spring Boot 3.3, Spring Data JPA, Spring AMQP, Spring WebSocket |
| Frontend | React 18, Vite, Tailwind CSS, TanStack Query, React Hook Form |
| Banco de dados | PostgreSQL 16 |
| Mensageria | RabbitMQ 3.13 |
| LLM | OpenAI GPT-4o-mini (via REST/WebClient) |
| Containerização | Docker, Docker Compose |
| Deploy | Railway (backend + PostgreSQL + RabbitMQ) · Vercel (frontend) |

---

## Como executar localmente

### Pré-requisitos

- Docker e Docker Compose instalados
- Git

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/clinica-haistech.git
cd clinica-haistech
```

### 2. Configure as variáveis de ambiente

```bash
cp .env.example .env
# Edite .env e adicione sua OPENAI_API_KEY (opcional — funciona sem ela em modo demo)
```

### 3. Suba tudo com Docker Compose

```bash
docker compose up -d
```

Aguarde todos os serviços ficarem saudáveis (cerca de 30s na primeira vez):

```bash
docker compose ps        # todos devem estar "healthy" ou "running"
docker compose logs -f backend   # acompanhe o startup do Spring Boot
```

### 4. Acesse a aplicação

| Serviço | URL |
|---|---|
| Frontend | http://localhost:5173 |
| API REST | http://localhost:8080/api |
| RabbitMQ Management | http://localhost:15672 (clinica_user / clinica_pass) |

### Executar apenas o banco e fila (para desenvolvimento)

```bash
# Sobe só PostgreSQL e RabbitMQ
docker compose up -d postgres rabbitmq

# Backend via Maven (com hot reload)
cd backend
./mvnw spring-boot:run

# Frontend via Vite
cd frontend
npm install
npm run dev
```

---

## Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `OPENAI_API_KEY` | _(vazio)_ | Chave da API OpenAI. Sem ela, usa modo demo. |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/clinica_db` | URL do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `clinica_user` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | `clinica_pass` | Senha do banco |
| `SPRING_RABBITMQ_HOST` | `localhost` | Host do RabbitMQ |
| `VITE_API_URL` | `http://localhost:8080` | URL base da API (frontend) |
| `VITE_WS_URL` | `http://localhost:8080/ws` | URL do WebSocket (frontend) |

---

## Arquitetura da solução

```
┌─────────────────────────────────────────────────────────────────┐
│                        Usuário (Browser)                        │
└──────────────────────────┬──────────────────────────────────────┘
                           │ HTTP + WebSocket
┌──────────────────────────▼──────────────────────────────────────┐
│                    Frontend (React + Vite)                       │
│  PacientesPage · PacienteDetailPage · Dashboard                 │
│  useWebSocket (STOMP) · TanStack Query · react-hot-toast        │
└──────────────────────────┬──────────────────────────────────────┘
                           │ HTTP /api/** + WS /ws
┌──────────────────────────▼──────────────────────────────────────┐
│                  Backend (Spring Boot 3)                         │
│                                                                  │
│  Controllers → Services → Repositories → PostgreSQL             │
│                   │                                              │
│                   ├── EvolucaoEventPublisher                     │
│                   │        │ publish                             │
│                   │   ┌────▼──────────────────┐                 │
│                   │   │  RabbitMQ              │                 │
│                   │   │  Exchange: clinica     │                 │
│                   │   │  Queue: evolucao       │                 │
│                   │   │  DLQ: evolucao.dlq     │                 │
│                   │   └────┬──────────────────┘                 │
│                   │        │ consume                             │
│                   │   NotificacaoConsumer                        │
│                   │        │                                     │
│                   │   SimpMessagingTemplate                      │
│                   │        │ /topic/notificacoes                 │
│                   └────────┘                                     │
│                                                                  │
│  ResumoClinicoService → LlmClient → OpenAI API                  │
└──────────────────────────────────────────────────────────────────┘
```

---

## C4 Model

### Nível 1 — Contexto

```
┌──────────────────────────────────────────────────────┐
│                    Sistema Clínica                    │
│                                                       │
│  Permite que profissionais de saúde gerenciem         │
│  pacientes, registrem evoluções clínicas e            │
│  recebam notificações em tempo real.                  │
└───────────┬───────────────────────────────┬──────────┘
            │                               │
     ┌──────▼──────┐                 ┌──────▼──────┐
     │ Profissional│                 │  OpenAI API │
     │ de Saúde   │                 │  (GPT-4o)   │
     └────────────┘                 └─────────────┘
```

### Nível 2 — Containers

```
┌──────────────────────────────────────────────────────────────────┐
│                         Sistema Clínica                          │
│                                                                  │
│  ┌──────────────┐    HTTP     ┌──────────────────┐              │
│  │   Frontend   │ ─────────► │     Backend       │              │
│  │  React/Vite  │ ◄───WS──── │  Spring Boot 3   │              │
│  │  Port: 5173  │            │  Port: 8080       │              │
│  └──────────────┘            └────┬────────┬─────┘              │
│                                   │        │                     │
│                          ┌────────▼──┐  ┌──▼──────────┐        │
│                          │PostgreSQL │  │  RabbitMQ   │        │
│                          │ Port:5432 │  │  Port:5672  │        │
│                          └───────────┘  └─────────────┘        │
└──────────────────────────────────────────────────────────────────┘
```

### Nível 3 — Componentes (Backend)

```
┌────────────────────────────────────────────────────────────────┐
│                      Spring Boot Backend                        │
│                                                                 │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ Controllers (REST)                                        │  │
│  │  PacienteController · EvolucaoController                 │  │
│  │  NotificacaoController · ResumoClinicoController         │  │
│  └───────────────────────┬──────────────────────────────────┘  │
│                          │                                      │
│  ┌───────────────────────▼──────────────────────────────────┐  │
│  │ Services (Business Logic)                                 │  │
│  │  PacienteService · EvolucaoClinicaService                │  │
│  │  NotificacaoService · ResumoClinicoService               │  │
│  │  LlmClient (Strategy) ← OpenAiLlmClient / Fallback      │  │
│  └───────────────────────┬──────────────────────────────────┘  │
│                          │                                      │
│  ┌───────────────────────▼──────────────────────────────────┐  │
│  │ Repositories (JPA)                                        │  │
│  │  PacienteRepository · EvolucaoClinicaRepository          │  │
│  │  NotificacaoRepository                                   │  │
│  └───────────────────────┬──────────────────────────────────┘  │
│                          │                                      │
│  ┌───────────────────────▼──────────────────────────────────┐  │
│  │ Messaging                                                 │  │
│  │  EvolucaoEventPublisher → RabbitMQ                       │  │
│  │  NotificacaoConsumer ← RabbitMQ → WebSocket              │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────┘
```

---

## Padrões utilizados

### 1. Layered Architecture (Arquitetura em Camadas)

**Onde:** Em todo o backend.

**Como:** Separação estrita em camadas — `Controller → Service → Repository`. Nenhuma camada acessa diretamente a camada dois níveis abaixo.

**Justificativa:** Facilita testes unitários (cada camada mockada independentemente), isola responsabilidades e é o padrão mais reconhecível em Spring Boot, tornando o código previsível para qualquer desenvolvedor Java.

---

### 2. Observer (via RabbitMQ)

**Onde:** `EvolucaoEventPublisher` (subject) → `NotificacaoConsumer` (observer).

**Como:** Ao registrar uma evolução, o `EvolucaoClinicaService` publica um evento no RabbitMQ sem saber quem vai consumi-lo. O `NotificacaoConsumer` reage de forma completamente desacoplada — persistindo a notificação e enviando via WebSocket.

**Justificativa:** Desacopla o fluxo principal (salvar evolução) das consequências secundárias (notificações, futuramente e-mail, SMS, auditoria). Novos observers podem ser adicionados sem alterar uma linha do service.

---

### 3. Strategy

**Onde:** `LlmClient` (interface) ← `OpenAiLlmClient` / `FallbackLlmClient`.

**Como:** O `ResumoClinicoService` depende da interface `LlmClient`, nunca da implementação concreta. O Spring injeta automaticamente o bean correto com base em `@ConditionalOnProperty`.

**Justificativa:** Permite trocar de provedor de LLM (OpenAI → Gemini → Claude) sem alterar o service ou o controller. Também habilita um `FallbackLlmClient` para desenvolvimento local sem chave de API.

---

## Decisões técnicas

| Decisão | Alternativas consideradas | Justificativa |
|---|---|---|
| `@Transactional(readOnly = true)` em leituras | Sem anotação | Hibernate otimiza flush; banco pode usar réplica de leitura futuramente |
| DTOs separados de entidades | Expor entidade diretamente | Evita vazamento de dados, problemas com lazy loading e acoplamento da API ao modelo de banco |
| `PageResponse<T>` genérico | `Page<T>` do Spring diretamente | Resposta padronizada e independente do Spring no contrato da API |
| Rotas aninhadas `/pacientes/{id}/evolucoes` | Rota flat `/evolucoes?pacienteId=` | Deixa explícito o relacionamento de recursos (REST semântico) |
| ACK manual no RabbitMQ | ACK automático | Garante que a mensagem só é removida da fila após processamento bem-sucedido |
| DLQ configurada | Sem DLQ | Mensagens com falha não são perdidas; podem ser inspecionadas e reprocessadas |
| `WebClient` (reativo) para OpenAI | `RestTemplate` | Não bloqueia thread durante chamada à API externa; preparado para alta carga |
| `@ConditionalOnProperty` para LLM | `@Profile` | Mais granular; ativa/desativa por variável de ambiente sem mudar perfil de execução |
| Multi-stage build no Docker | Build único | Imagem final ~180MB (só JRE) vs ~600MB (com JDK+Maven) |

---

## Endpoints da API

### Pacientes

```
GET    /api/pacientes?busca=&page=0&size=10   Lista paginada com filtro
GET    /api/pacientes/{id}                    Detalhe do paciente
POST   /api/pacientes                         Criar paciente
PUT    /api/pacientes/{id}                    Atualizar paciente
DELETE /api/pacientes/{id}                    Excluir paciente
```

### Evoluções Clínicas

```
GET    /api/pacientes/{id}/evolucoes          Lista paginada de evoluções
GET    /api/pacientes/{id}/evolucoes/historico  Histórico completo (sem paginação)
POST   /api/pacientes/{id}/evolucoes          Registrar evolução (dispara evento assíncrono)
```

### Notificações

```
GET    /api/notificacoes/recentes             Últimas 20 notificações
GET    /api/notificacoes/nao-lidas            Somente não lidas
GET    /api/notificacoes/contagem             { "total": N }
PATCH  /api/notificacoes/{id}/lida            Marcar como lida
PATCH  /api/notificacoes/marcar-todas-lidas   Marcar todas como lidas
```

### LLM

```
POST   /api/pacientes/{id}/resumo-ia          Gerar resumo clínico com IA
```

### WebSocket (STOMP)

```
Endpoint:  ws://host/ws  (com fallback SockJS)
Tópico:    /topic/notificacoes                Broadcast para todos os clientes
           /topic/pacientes/{id}/notificacoes  Específico do paciente
```

---

## Testes

```bash
# Executar todos os testes
cd backend
./mvnw test

# Testes disponíveis:
# PacienteServiceTest        — CRUD e validações de negócio
# NotificacaoConsumerTest    — ACK/NACK e broadcast WebSocket
# ResumoClinicoServiceTest   — montagem de prompt e Strategy pattern
```

---

## Deploy

### Backend + PostgreSQL + RabbitMQ — Railway

1. Crie uma conta em [railway.app](https://railway.app)
2. Novo projeto → **Deploy from GitHub repo** → selecione o repositório
3. Adicione os serviços:
   - **PostgreSQL** (plugin nativo do Railway)
   - **RabbitMQ** (plugin nativo do Railway)
4. Configure as variáveis de ambiente no serviço do backend:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
SPRING_DATASOURCE_USERNAME=${{Postgres.PGUSER}}
SPRING_DATASOURCE_PASSWORD=${{Postgres.PGPASSWORD}}
SPRING_RABBITMQ_ADDRESSES=${{RabbitMQ.RABBITMQ_PRIVATE_URL}}
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_PROFILES_ACTIVE=prod
OPENAI_API_KEY=sk-...
CORS_ALLOWED_ORIGINS=https://seu-app.vercel.app
```

5. O Railway detecta o `Dockerfile` automaticamente e faz o build.

### Frontend — Vercel

1. Importe o repositório no [vercel.com](https://vercel.com)
2. Configure o **Root Directory** como `frontend`
3. Adicione as variáveis de ambiente:

```env
VITE_API_URL=https://seu-backend.railway.app
VITE_WS_URL=https://seu-backend.up.railway.app/ws
```

4. O Vercel detecta o Vite automaticamente e faz o build.

---

## Melhorias futuras

| # | Melhoria | Impacto |
|---|---|---|
| 1 | **Autenticação JWT** com Spring Security e perfis (médico, admin, recepcionista) | Segurança |
| 2 | **Documentação Swagger/OpenAPI** gerada automaticamente com `springdoc-openapi` | DX |
| 3 | **Cache Redis** para resumos de IA gerados recentemente (evitar reprocessamento caro) | Performance |
| 4 | **Upload de arquivos** (exames, laudos em PDF) vinculados às evoluções com S3/MinIO | Funcional |
| 5 | **Testes de integração** com Testcontainers (PostgreSQL + RabbitMQ reais nos testes) | Qualidade |
| 6 | **Streaming da resposta da IA** via SSE para o frontend não precisar aguardar o timeout | UX |
| 7 | **Soft delete** em pacientes e evoluções (campo `deletado_em`) ao invés de DELETE físico | Integridade |
| 8 | **Auditoria** com Spring Data Envers para rastrear todas as alterações no histórico | Compliance |
| 9 | **Múltiplos provedores de LLM** (Gemini, Claude) via Strategy já preparado | Flexibilidade |
| 10 | **Busca full-text** no histórico clínico com PostgreSQL `tsvector` | UX |
