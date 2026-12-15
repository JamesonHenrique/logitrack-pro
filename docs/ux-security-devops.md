# LogiTrack Pro — auditoria de interface, segurança e execução

## O que vimos nas capturas originais

- A estrutura principal já era compreensível, mas a tipografia, os rótulos e as ações da tabela apareciam pequenos; a densidade da tabela e o pouco contraste diminuíam a leitura.
- O dashboard deixava espaço visual sem informação útil, enquanto KPIs e gráfico tinham pouca hierarquia entre si.
- A indicação fixa “NATAL, RN” com ponto verde parecia sinalizar local ou estado em tempo real, embora o MVP não possua localização GPS nem indicador operacional ao vivo.
- O pequeno logo rasterizado confundia a marca corporativa de referência com a identidade do produto; a interface também não tinha uma tela de login.

## Direção visual aplicada

A direção mantém azul-marinho e azul-claro derivados da referência LogAp, com fundo frio claro, cartões brancos, bordas discretas e texto mais escuro. Foi criado um símbolo original de rota/pontos e uma versão horizontal em SVG para o nome LogiTrack Pro. A marca LogAp não é redesenhada como se fosse o logo do produto.

O fluxo agora tem tela de login, navegação persistente e responsiva, dashboard, lista de viagens e confirmação de exclusão dentro da interface. No dashboard, a hierarquia começa no contexto e no filtro de quilometragem, segue para os indicadores, distribuição por categoria, ranking e cronograma de manutenção. A tabela mantém cabeçalhos de coluna em desktop e apresenta os campos por registro no celular. O donut expõe resumo acessível, os gráficos trazem números e rótulos, e controles têm estados de foco visíveis. Não há mapa, tendência ou “dado ao vivo” fictício: o MVP não tem telemetria.

## Desenho do sistema

```mermaid
flowchart TD
  Browser["Angular no navegador"] --> Nginx["Nginx: arquivos e proxy /api"]
  Nginx --> API["Spring Boot: sessão, CRUD e SQL do dashboard"]
  API --> DB["PostgreSQL: dados do desafio e usuários"]
```

O navegador e a API compartilham a origem servida pelo Nginx; assim, a sessão por cookie e o fluxo CSRF não dependem de CORS. Spring Boot aplica a validação e persiste mudanças via JPA; as cinco métricas do desafio usam SQL no repositório do dashboard. Flyway preserva as migrations existentes e a V4 adiciona apenas a tabela de usuários. Compose executa os três serviços e persiste os dados no volume do PostgreSQL.

## Referências usadas

- [Fleetio — Dashboard Overview](https://help.fleetio.com/en_US/dashboard-overview): referência de dashboard como resumo conciso de operação e manutenção, com contexto de filtros e fluxos frequentes. Aplicamos a ideia em escala menor; não reproduzimos a interface.
- [Samsara — New Platform Experience](https://www.samsara.com/blog/meet-the-new-samsara-platform-experience): referência de navegação organizada por fluxo operacional e acesso claro às tarefas. O produto do desafio não recebe a visualização de mapa porque não tem GPS.
- [Dashboard Design Patterns — revisão de 144 dashboards](https://arxiv.org/abs/2205.00757): padrões para organizar conteúdo, composição, interações e uso do espaço; orientou agrupamento de KPIs, visualizações e tabela.
- [W3C — WCAG 2.2](https://www.w3.org/TR/WCAG22/): referência para foco de teclado, rótulos, estrutura semântica, contraste e uso responsivo. Esta implementação aplica práticas relacionadas, mas ainda não passou por uma auditoria de conformidade.

## Segurança implementada

- Autenticação com Spring Security, conta inicial provisionada por configuração de ambiente e senha armazenada como hash BCrypt.
- Sessão server-side em cookie `HttpOnly`, `SameSite=Strict`, tempo limite configurável e `Secure` ativável para HTTPS.
- Troca do identificador da sessão no login; logout invalida a sessão.
- Proteção CSRF para requisições mutáveis; a interface solicita o token e não mantém bearer token ou ID de sessão no `localStorage`.
- Endpoints de negócio em `/api/v1/**` autenticados; login, obtenção do token CSRF e healthcheck têm acesso público.
- Cabeçalhos contra framing e HSTS em conexões HTTPS.

O escopo é um protótipo autenticado com um usuário inicial, sem cadastro público, recuperação de senha, administração de contas, papéis ou mitigação persistente de força bruta. Para uso público, também é necessário HTTPS, segredos próprios no gerenciador do host, proxy restrito, backup e uma política operacional de acesso.

## DevOps e disponibilidade

O `docker-compose.yml` sobe PostgreSQL, API e interface; a API espera o healthcheck do banco e o frontend espera a API. PostgreSQL tem volume persistente, a API roda como usuário não-root e as portas publicadas são limitadas a loopback. Isso oferece execução reproduzível e atende ao diferencial de disponibilizar o ambiente via Docker.

Nenhuma conta de nuvem ou domínio foi fornecida, então não houve publicação externa. Para hospedar em nuvem, termine TLS num proxy gerenciado, permita acesso externo somente pelo proxy, defina `SESSION_COOKIE_SECURE=true` e `SESSION_COOKIE_NAME=__Host-LOGITRACK_SESSION`, configure os segredos fora do repositório e crie backup/restore do banco. O Compose atual não é uma configuração completa de produção pública.

Fontes operacionais: [OWASP Session Management](https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html), [OWASP Password Storage](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html), [OWASP CSRF Prevention](https://cheatsheetseries.owasp.org/cheatsheets/Cross-Site_Request_Forgery_Prevention_Cheat_Sheet.html), [Docker Compose em produção](https://docs.docker.com/compose/how-tos/production/) e [Docker Compose secrets](https://docs.docker.com/compose/how-tos/use-secrets/).

## Validação desta revisão

Em 14/12/2026, `npm ci` e `npm run build` do frontend foram concluídos; o bundle inicial ficou em aproximadamente 402 kB. O YAML do Compose e o YAML do Spring foram analisados, e V1 foi comparada com o SQL original sem divergências. Não foram executadas suítes de teste. O ambiente de trabalho não possui Maven, wrapper Maven ou Docker, então o backend não foi compilado e o Compose não foi iniciado nesta revisão. Faça essa conferência ao abrir o pacote em uma máquina com Java 21, Maven e Docker Compose.
