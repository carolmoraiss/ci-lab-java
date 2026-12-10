# tarefas-api — laboratório de CI no GitHub Actions

Aplicação Java pequena de propósito: ela existe só para dar o que uma pipeline
precisa ter — compilação, testes rápidos, testes que precisam de banco,
migrations, empacotamento e imagem Docker.

- Java 21, Spring Boot 4.2.0, Maven (via wrapper, não precisa instalar Maven)
- PostgreSQL 18 + Flyway (3 migrations)
- API REST de tarefas em `/api/tarefas`
- 16 testes unitários/de slice (sem banco) + 12 de integração (com banco real)
- Configuração em `application.yml`, alimentada por variáveis de ambiente:
  `.env` na sua máquina, **secrets do repositório** na pipeline

## Rodando na sua máquina

```bash
# 0. crie o seu .env a partir do modelo (ele é ignorado pelo git)
cp .env.example .env

# 1. sobe o PostgreSQL do lab (porta 5440, para não brigar com os seus outros bancos)
docker compose up -d --wait

# 2. testes que não precisam de banco — segundos
./mvnw verify -DskipITs

# 3. suíte completa, incluindo os *IT.java contra o Postgres
./mvnw verify

# 4. sobe a aplicação
./mvnw spring-boot:run
```

Smoke test rápido:

```bash
curl -s localhost:8080/actuator/health
curl -s -X POST localhost:8080/api/tarefas \
  -H 'Content-Type: application/json' \
  -d '{"titulo":"Escrever o ci.yml","prioridade":1}'
curl -s localhost:8080/api/tarefas
curl -s -X PATCH 'localhost:8080/api/tarefas/1/status?valor=CONCLUIDA'
```

Para derrubar e começar do zero (apaga o volume, então o Flyway roda de novo):

```bash
docker compose down -v
```

## O que tem dentro, e por que

| Peça | Para que serve na CI |
|---|---|
| `src/main/resources/db/migration/` | 3 migrations do Flyway. Rodam sozinhas quando a aplicação sobe. |
| `spring.jpa.hibernate.ddl-auto=validate` | Se uma migration não bater com a entidade, a aplicação **não sobe**. Sua pipeline pega isso. |
| `*Test.java` | Surefire. Sem banco, rodam em qualquer job. |
| `*IT.java` | Failsafe. Precisam de PostgreSQL → é o job com *service container*. |
| JaCoCo | Gera `target/site/jacoco/` para você treinar publicar relatório como artefato. |
| `Dockerfile` | Multi-stage, para o exercício de buildar e publicar imagem no GHCR. |
| `compose.yaml` | O mesmo banco da CI, na mesma porta, localmente. |

### As três migrations

1. `V1__cria_tabela_tarefa.sql` — tabela `tarefa`, com check constraint no status.
2. `V2__adiciona_prioridade.sql` — `ALTER TABLE` adicionando coluna com default.
3. `V3__cria_tabela_etiqueta.sql` — `etiqueta` + `tarefa_etiqueta` e um seed.

O teste `TarefaApiIT` confere que as três foram aplicadas, que a coluna da V2
existe com o default certo e que o seed da V3 está lá. Ou seja: **quebrar uma
migration quebra a pipeline**, que é exatamente o que você quer treinar.

## Os workflows

- `.github/workflows/ci.yml` — pipeline de referência, comentada linha por linha.
  Três jobs: testes unitários → testes de integração (com Postgres) → empacotar.
  Os dois primeiros rodam **em paralelo**; o terceiro espera os dois (`needs`).
- `.github/workflows/exercicio.yml` — rascunho quase vazio, só com o botão
  "Run workflow". É aqui que você escreve as suas.
- `.github/dependabot.yml` — PRs semanais de atualização de dependências e de
  versões das actions.

## Exercícios

Faça na ordem. Cada um cabe em um commit.

**Básico — mecânica**

1. Rode `exercicio.yml` pelo botão na aba Actions e leia o log inteiro.
2. Adicione `actions/checkout@v7` e um `run: ls -la`. Entenda que sem checkout o
   runner não tem o seu código.
3. Adicione `actions/setup-java@v6` (distribution `temurin`, java-version `21`) e
   rode `./mvnw -B -ntp test`.
4. Ligue `cache: maven` no setup-java. Rode duas vezes e compare a duração.

**Intermediário — estrutura**

5. Troque o gatilho para `pull_request`. Abra um PR e veja o check aparecer nele.
6. Transforme o job numa `strategy.matrix` com Java 21 e 25. Observe que o
   `pom.xml` fixa `<java.version>21</java.version>` — descubra por que a matrix
   passa mesmo assim, e o que mudar para ela realmente testar os dois.
7. Quebre de propósito o `TarefaServiceTest` e veja o PR ficar vermelho.
8. Faça um job depender de outro com `needs` e passe um valor do primeiro para o
   segundo usando `outputs`.
9. Suba os relatórios do surefire com `actions/upload-artifact@v7` e baixe o zip.

**Com banco — o pulo do gato**

10. Copie o bloco `services:` do `ci.yml` para o seu workflow e faça os `*IT`
    passarem lá.
11. Remova o `options: --health-cmd ...` do service e rode algumas vezes. Veja a
    falha intermitente de "connection refused" e entenda por que healthcheck
    não é opcional.
12. Adicione uma `V4__*.sql` que cria uma coluna, **sem** mexer na entidade
    `Tarefa`. A pipeline passa? E se você adicionar o campo na entidade sem
    criar a migration?
13. Crie um job que só roda o Flyway (`./mvnw flyway:migrate`) e falha se houver
    migration pendente.

**Avançado**

14. Build da imagem com `docker/build-push-action@v7` e push para o `ghcr.io`
    usando `GITHUB_TOKEN` (precisa de `permissions: packages: write`).
15. Publique o relatório do JaCoCo e faça a pipeline falhar abaixo de 70% de
    cobertura (`jacoco:check` com `<rules>` no `pom.xml`).
16. Adicione um job de release que dispara só em tag `v*` e anexa o jar.
17. Proteja a `main`: exija os checks da CI antes do merge (Settings → Branches).
18. Extraia os passos repetidos de setup para uma *composite action* em
    `.github/actions/setup/action.yml`.

## Subindo pro GitHub

```bash
git init -b main
git add -A
git commit -m "chore: bootstrap CI lab"
gh repo create ci-lab-java --public --source=. --push
```

A pipeline dispara no primeiro push. Acompanhe com `gh run watch`.
