# LogiTrack Pro

Protótipo técnico de gestão de viagens e análise de frota para o desafio da LogAp. A aplicação usa Angular, Spring Boot, Java 21 e PostgreSQL. Viagens têm CRUD completo; veículos são consultados para seleção; o dashboard lê as métricas diretamente do PostgreSQL.

## Demonstração online

- Interface: [LogiTrack Pro](https://logitrack-pro-orcin.vercel.app)
- Saúde da API: [Render health check](https://logitrack-pro-api-jameson-20261214.onrender.com/actuator/health)

O frontend está na Vercel; `/api/*` é encaminhado à API Spring Boot no Render, que usa PostgreSQL no Neon. A primeira requisição à API pode levar mais tempo quando o serviço gratuito acorda após inatividade. As credenciais de demonstração são configuradas no Render e não são publicadas neste repositório.

O endpoint de saúde é monitorado no UptimeRobot a cada 5 minutos, mantendo a API acordada para a demonstração. Isso pode consumir quase toda a franquia mensal gratuita do Render; veja as [regras de inatividade do Render](https://render.com/docs/faq) e o [intervalo do plano gratuito UptimeRobot](https://uptimerobot.com/pricing/).

```mermaid
flowchart LR
  Browser[Angular no navegador] --> Vercel[Vercel e proxy /api]
  Vercel --> API[Spring Boot no Render]
  API --> DB[PostgreSQL no Neon]
```

## Executar com Docker Compose

Requisitos: Docker Engine e Docker Compose. Na raiz do projeto:

```bash
cp .env.example .env
```

Edite `.env` e troque todas as senhas `CHANGE_ME_*` por valores locais fortes. A senha de `AUTH_BOOTSTRAP_PASSWORD` deve ter ao menos 12 caracteres. Depois:

```bash
docker compose up --build
```

Acesse [http://localhost:8088](http://localhost:8088) e entre com `AUTH_BOOTSTRAP_EMAIL` e `AUTH_BOOTSTRAP_PASSWORD` definidos em `.env`. A conta é criada no primeiro início, com a senha armazenada como hash BCrypt. Não há cadastro público.

A interface usa a API no mesmo domínio; a API também fica disponível em `http://localhost:8080`. O PostgreSQL é publicado apenas em `127.0.0.1:5433`. O volume `logitrack_data` preserva os dados quando os containers são removidos com `docker compose down`.

Para parar sem remover os dados:

```bash
docker compose down
```

As credenciais do PostgreSQL e a conta inicial são lidas por `.env`. Alterar a senha do bootstrap depois de a conta ter sido criada não redefine a senha salva no banco. `.env` contém segredos e não deve ser commitado ou compartilhado. Se um banco local já inicializado recusar novas senhas, use as credenciais originais daquele volume.

## Deploy gratuito para demonstração

O projeto está preparado para Vercel (Angular), Render (API Spring Boot em Docker) e Neon (PostgreSQL). O proxy `/api` do Vercel mantém a interface e a API na mesma origem, preservando o cookie de sessão e o CSRF.

1. Crie um projeto PostgreSQL no plano Free do Neon e copie a conexão direta. No Render, informe `DB_URL` como `jdbc:postgresql://<host>/<database>?sslmode=require`, além de `DB_USERNAME` e `DB_PASSWORD` como variáveis secretas.
2. Crie no Render um Blueprint usando `render.yaml`. Informe também `AUTH_BOOTSTRAP_EMAIL` e `AUTH_BOOTSTRAP_PASSWORD` (mínimo 12 caracteres). A API aceita a porta `PORT` do Render e ativa cookies `Secure` em HTTPS.
3. Publique a pasta raiz na Vercel com `vercel --prod`. `vercel.json` encaminha `/api/*` para o endereço Render definido no arquivo.

Use apenas os planos gratuitos e não adicione método de pagamento se quiser evitar cobrança. A Vercel Hobby é para uso pessoal e não comercial; Render Free pode suspender serviços por limites de uso e dorme após 15 minutos sem tráfego, podendo levar cerca de um minuto para acordar. O plano Free do Neon inclui limites de computação, armazenamento e tráfego; confira o uso no painel. Essa composição serve para protótipo e demonstração, não oferece disponibilidade garantida ou backup gerenciado. Os dados de demonstração são fictícios; não use informações pessoais ou dados reais de operação.

## Desenvolvimento do frontend

Com Java 21, Maven, Node.js 24 e PostgreSQL disponíveis, configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `AUTH_BOOTSTRAP_EMAIL`, `AUTH_BOOTSTRAP_NAME` e `AUTH_BOOTSTRAP_PASSWORD` para o backend. Alternativamente, inicie o banco e a API pelo Compose e rode o Angular localmente:

```bash
docker compose up --build db api
cd frontend
npm ci
npm start
```

A interface de desenvolvimento fica em `http://localhost:4200`; o proxy Angular encaminha `/api` para a API. Mantenha o mesmo `.env` para os serviços do Compose. Para uma sessão segura via HTTPS, defina `SESSION_COOKIE_SECURE=true` e `SESSION_COOKIE_NAME=__Host-LOGITRACK_SESSION`.

## Funcionalidades

- Login por e-mail e senha, sessão no servidor, encerramento de sessão e proteção CSRF nas operações que alteram dados.
- CRUD de viagens com paginação, busca, filtros por veículo e período, validação e ordenação.
- Consulta de veículos para seleção no formulário.
- Dashboard com quilometragem, viagens concluídas por categoria, ranking por quilometragem, próximas manutenções e estimativa mensal.
- Estados de carregamento, erro e ausência de dados; layouts adaptados a desktop e celular.

## Segurança e limites do protótipo

As senhas são verificadas com BCrypt (work factor 12). A API exige autenticação em `/api/v1/**`, com exceção dos endpoints de login e CSRF. A sessão fica em cookie `HttpOnly` e `SameSite=Strict`; o Angular não guarda token de sessão no `localStorage`. O login renova o ID da sessão, a API usa token CSRF e o logout invalida a sessão. O cookie `Secure` fica desativado no desenvolvimento HTTP e deve ser ativado em HTTPS. As portas do Compose são vinculadas a `127.0.0.1`; para uma exposição pública, coloque TLS em um proxy confiável, proteja as portas internas, injete segredos pelo gerenciador da plataforma e planeje backup do volume PostgreSQL. A configuração Docker deste repositório é para execução e demonstração, não é por si só um deploy público.

O primeiro usuário é provisionado por variáveis de ambiente. Não há recuperação de senha, cadastro, gerenciamento de contas, papéis ou limitação de tentativas de login. Esses recursos devem ser definidos antes de usar o protótipo com usuários reais.

## Dados e métricas

As migrations V1–V3 existentes foram preservadas. V1 carrega os dados originais do desafio; V2 adiciona restrições e índices; V3 acrescenta poucos registros de demonstração relacionados ao período atual. V4 cria a tabela de usuários. Flyway aplica cada migration uma vez; não renomeie ou edite migrations que já foram executadas num banco.

As consultas ficam em `backend/src/main/java/br/com/logitrack/dashboard/DashboardRepository.java`:

- **Quilometragem:** soma `viagens.km_percorrida`, com filtro opcional por veículo.
- **Viagens por categoria:** conta viagens com chegada informada e agrupa `LEVE` e `PESADO`.
- **Próximas manutenções:** retorna até cinco registros futuros ou em andamento, ordenados pela data de início; a lista vazia é apresentada quando não há itens.
- **Veículo mais utilizado e ranking:** soma quilômetros por veículo, incluindo veículos sem viagem.
- **Custo estimado do mês:** soma `custo_estimado` das manutenções iniciadas no mês atual. É uma estimativa, não um valor efetivamente pago.

## Endpoints principais

Prefixo `/api/v1`:

- `GET /auth/csrf`, `POST /auth/login`, `GET /auth/me`, `POST /auth/logout`
- `GET /vehicles`, `GET /vehicles/{id}`
- `GET /trips`, `GET /trips/{id}`, `POST /trips`, `PUT /trips/{id}`, `DELETE /trips/{id}`
- `GET /dashboard/summary?vehicleId=`
- `GET /dashboard/maintenance-schedule?limit=5`
- `GET /dashboard/vehicle-utilization?limit=5`
- `GET /actuator/health` (saúde da aplicação; não expõe detalhes)

O contrato original do desafio e o SQL estão em `source/`; o logo de referência recebido está em `assets/`. O símbolo vetorial próprio do produto está em `frontend/public/logitrack-logo.svg`. A identidade LogAp é referência de cor; o protótipo não representa um lançamento oficial ou endosso.

## Referências de UX e segurança

Veja [`docs/ux-security-devops.md`](docs/ux-security-devops.md) para a auditoria visual, decisões de interface e fontes consultadas.
