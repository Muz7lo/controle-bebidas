# Controle de Bebidas — API REST

API REST em Java/Spring Boot para controle de estoque de insumos de uma indústria de bebidas.
Implementa o contrato de 26 operações descrito em `Contrato_Tecnico_API_Industria_Bebidas.docx.pdf`
e os requisitos de `Enunciado_Projeto_Integrador_Industria_Bebidas.docx.pdf`.

## Requisitos

- Java 17 ou superior (testado com JDK 25)
- Maven 3.9+ (use o wrapper incluído)
- MySQL 5.7/8.x (XAMPP) para execução padrão
- H2 é usado automaticamente nos testes automatizados

## Banco de dados

Configuração padrão (MySQL/XAMPP):

```text
URL:      jdbc:mysql://localhost:3306/industria_bebidas
Usuário:  root
Senha:    (vazia)
```

Os scripts `src/main/resources/db/schema.sql` e `data.sql` são executados na inicialização.
O `schema.sql` é didático e **recria as tabelas a cada boot**, reaplicando a carga de demonstração.

Para sobrescrever a configuração:

```text
DB_URL=jdbc:mysql://localhost:3306/industria_bebidas?createDatabaseIfNotExist=true&serverTimezone=America/Sao_Paulo
DB_USER=root
DB_PASSWORD=sua_senha
JWT_SECRET=uma-chave-com-pelo-menos-32-bytes
```

## Executar

```bat
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080/api`.

## Testes automatizados

Os testes usam H2 em memória (perfil `test`) e não dependem de MySQL:

```bat
mvnw.cmd test
```

A suíte `ApiContratoIntegrationTest` cobre os casos CT01 a CT22 do contrato, além das regras de
exclusão física/lógica.

## Credenciais de demonstração

| Login | Senha | Origem |
| --- | --- | --- |
| `joao.silva` | `Senha123` | carga `data.sql` |
| `maria.santos` | `Senha123` | carga `data.sql` |
| `admin` | `admin123` | `DataLoader` |

As senhas são armazenadas com BCrypt e nunca são devolvidas pela API.

## Autenticação

`POST /api/usuarios` e `POST /api/auth/login` são públicos. Os demais endpoints exigem
`Authorization: Bearer <JWT>`. O token expira em 3600 segundos.

```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nome":"João Silva","login":"joao.silva","senha":"Senha123"}'

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"joao.silva","senha":"Senha123"}'
```

## Endpoints (26 operações)

| Método | Rota | Descrição |
| --- | --- | --- |
| POST | `/api/usuarios` | Cadastro público de usuário |
| POST | `/api/auth/login` | Login público (JWT) |
| GET | `/api/usuarios/me` | Usuário autenticado |
| GET | `/api/usuarios` | Listar usuários (`ativo=true/false/todos`) |
| GET | `/api/usuarios/{id}` | Consultar usuário |
| PUT | `/api/usuarios/{id}` | Atualizar/reativar usuário |
| DELETE | `/api/usuarios/{id}` | Inativar usuário |
| POST | `/api/setores` | Criar setor |
| GET | `/api/setores` | Listar setores |
| GET | `/api/setores/{id}` | Consultar setor |
| PUT | `/api/setores/{id}` | Atualizar/reativar setor |
| DELETE | `/api/setores/{id}` | Excluir sem vínculos ou inativar |
| POST | `/api/fornecedores` | Criar fornecedor |
| GET | `/api/fornecedores` | Listar fornecedores |
| GET | `/api/fornecedores/{id}` | Consultar fornecedor |
| PUT | `/api/fornecedores/{id}` | Atualizar/reativar fornecedor |
| DELETE | `/api/fornecedores/{id}` | Excluir sem vínculos ou inativar |
| POST | `/api/insumos` | Criar insumo (saldo inicial zero) |
| GET | `/api/insumos` | Listar/pesquisar (`nome`, `ativo`) |
| GET | `/api/insumos/{id}` | Consultar insumo |
| PUT | `/api/insumos/{id}` | Atualizar cadastro (sem alterar saldo) |
| DELETE | `/api/insumos/{id}` | Excluir sem movimentações ou inativar |
| POST | `/api/movimentacoes` | Registrar ENTRADA ou SAIDA |
| GET | `/api/movimentacoes` | Histórico com filtros |
| GET | `/api/movimentacoes/{id}` | Consultar movimentação |
| GET | `/api/alertas/estoque` | Insumos ativos no mínimo ou abaixo |

Filtros de movimentação: `insumoId`, `setorId`, `usuarioId`, `tipo`, `dataInicio`, `dataFim`.
Listagens de cadastros aceitam `?ativo=true|false|todos` (padrão: ativos).

## Regras de negócio implementadas

- Saldo só muda por ENTRADA/SAIDA; cadastro de insumo sempre começa em zero.
- Saída exige setor ativo; entrada aceita lote/validade opcionais.
- Data operacional não pode ser futura; `dataRegistro` é gerado pelo servidor.
- Saldo e histórico são gravados na mesma transação (`@Transactional`).
- Concorrência controlada com bloqueio pessimista (`PESSIMISTIC_WRITE`), impedindo saldo negativo.
- Movimentações são imutáveis (não há PUT/DELETE).
- Exclusão é física quando não há vínculos; caso contrário, inativação lógica.
- Alertas consideram somente insumos ativos com `quantidadeAtual <= estoqueMinimo`.
- Erros padronizados: `{ "status", "mensagem", "timestamp" }` com 400/401/404/409/500.

## Estrutura

```text
src/main/java/br/com/senai/controle_bebidas
├── controller   (8 controllers REST)
├── service      (regras de negócio e transações)
├── repository   (Spring Data JPA)
├── model        (entidades JPA)
├── dtos         (contratos JSON)
├── enums
├── exception    (tratamento padronizado)
├── security     (JWT, BCrypt, filtro e configuração)
└── util         (validações e DataLoader)

src/main/resources/db   (schema.sql e data.sql)
src/test               (testes de aceitação com H2)
```

## Entregáveis

A pasta `entregáveis/` reúne cópia do código, scripts de banco, DER/dicionário, coleção Postman,
relatório de testes e documento técnico.

Para estudar o código, comece por `docs/Guia_do_Codigo.md` (também em
`entregáveis/Documentacao/Guia_do_Codigo.md`): ele explica a arquitetura, o caminho de uma
requisição e **onde está cada regra de negócio** no código.

Para os diagramas de sequência, use `docs/Roteiro_Diagramas_Sequencia.md` (também em
`entregáveis/Modelagem/Roteiro_Diagramas_Sequencia.md`): há 7 diagramas Mermaid prontos
(login, cadastro, insumo, entrada, saída, exclusão e alertas) e o passo a passo para desenhá-los.
