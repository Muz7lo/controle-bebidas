# Documento Técnico — API REST Controle de Bebidas

## 1. Identificação

| Item | Informação |
| --- | --- |
| Projeto | Projeto Integrador — Módulo 2 — Indústria de Bebidas |
| Disciplina | Programação de Aplicativos |
| Entrega | API REST de controle de estoque de insumos |
| Equipe | Eduardo Ribeiro, Murilo Dorea, Jade Luiza, Ricardo do Santos, Ligia Guimarães e Ana Márcia |
| Data | 08/12/2026 |

## 2. Objetivo e escopo

A API permite cadastro e manutenção de usuários (com login validando credenciais, sem token),
cadastro e manutenção de setores, fornecedores e insumos,
registro de entradas e saídas de estoque, consulta do histórico de movimentações e emissão de
alertas de estoque crítico.

Não fazem parte do escopo: front-end, telas, notificações, compras, perfis de acesso, autenticação
por JWT, estornos, saldo por lote e relatórios em PDF/Excel.

## 3. Ferramentas e versões

| Ferramenta / biblioteca | Versão |
| --- | --- |
| Java (compilação) | 17 (`java.version` no `pom.xml`) |
| JDK usado no ambiente de desenvolvimento | 26.0.2.1 |
| Spring Boot | 4.2.0 |
| Spring Web MVC | gerenciado pelo Spring Boot |
| Spring Data JPA | gerenciado pelo Spring Boot |
| Hibernate ORM | 7.4.15.Final |
| Maven Wrapper | 3.3.4 (Maven 3.10.1) |
| MySQL Connector/J | gerenciado pelo Spring Boot |
| MySQL / MariaDB (XAMPP) | banco local `industria_bebidas` |
| H2 | 2.5.252 (testes automatizados) |
| Spring Security Crypto (BCrypt) | gerenciado pelo Spring Boot |
| Postman | evidências e testes manuais |

## 4. Banco de dados

- SGBD: MySQL/MariaDB (XAMPP), schema `industria_bebidas`.
- Scripts: `src/main/resources/db/schema.sql` (estrutura) e `src/main/resources/db/data.sql`
  (dados de demonstração), executados na inicialização via `spring.sql.init.*`.
- Testes automatizados: H2 em memória (dependência já declarada no `pom.xml`). O modelo de
  configuração está em `entregaveis/exemplos/application-test.properties`; copie-o para
  `src/test/resources/application.properties` para executar os testes sem o MySQL.

### Tabelas

| Tabela | Principais colunas | Relacionamentos |
| --- | --- | --- |
| `usuarios` | `id`, `nome`, `login` (único), `senha` (BCrypt), `ativo` | 1:N com `movimentacoes` |
| `setores` | `id`, `nome`, `descricao`, `ativo` | 1:N com `movimentacoes` |
| `fornecedores` | `id`, `nome`, `cnpj` (único, 14 dígitos), `telefone`, `ativo` | 1:N com `insumos` |
| `insumos` | `id`, `nome`, `unidade_medida`, `quantidade_atual`, `estoque_minimo`, `fornecedor_id`, `ativo` | N:1 com `fornecedores`; 1:N com `movimentacoes` |
| `movimentacoes` | `id`, `insumo_id`, `tipo`, `quantidade`, `setor_id`, `usuario_id`, `data_movimentacao`, `data_registro`, `lote`, `validade`, `saldo_anterior`, `saldo_atual` | N:1 com `insumos`, `setores` e `usuarios` |

### Integridade

- `usuarios.login` e `fornecedores.cnpj` são únicos.
- FKs impedem excluir fisicamente registros com histórico; nesses casos a API inativa logicamente.
- `CHECK` garante quantidades e saldos não negativos, tipo `ENTRADA`/`SAIDA` e unidades `UN`/`KG`/`L`.
- `data_registro` é gerada pelo servidor; `data_movimentacao` é informada pelo cliente.

## 5. Configuração e execução

### Pré-requisitos

- JDK 17 ou superior.
- MySQL/MariaDB do XAMPP em execução na porta 3306.
- Banco `industria_bebidas` (criado pelo script `schema.sql`).
- Postman (para os testes manuais).

### Configuração (`src/main/resources/application.properties`)

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/industria_bebidas?serverTimezone=America/Sao_Paulo
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=none
spring.sql.init.mode=always
server.port=8080
```

- A senha do banco não é versionada com valor real; no XAMPP local o usuário `root` está sem senha.
- Não há segredo JWT: a autenticação por token foi removida do projeto.
- Para outra instalação de banco, altere `spring.datasource.url`, `username` e `password`.

### Execução

```bash
# Linux/macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080/api`.

### Testes automatizados

```bash
mvnw.cmd test
```

Os testes automatizados podem ser executados com H2 em memória, sem depender do MySQL. O `pom.xml`
já declara a dependência H2 no escopo de teste. Copie o modelo de configuração:

```bash
# Windows
copy entregaveis\exemplos\application-test.properties src\test\resources\application.properties

# Linux/macOS
cp entregaveis/exemplos/application-test.properties src/test/resources/application.properties
```

Depois execute `mvnw.cmd test`. O H2 cria o schema em memória; como o seed não é executado nos
testes, não há usuário pré-cadastrado nesse cenário. Sem o arquivo de configuração de teste, o teste
de contexto usa a configuração principal e precisa do MySQL em execução.

## 6. Arquitetura

Organização em camadas, conforme exigido no contrato:

```text
Controller  →  Service  →  Repository  →  Banco de dados
     │            │
     └── DTOs     └── Entidades JPA / regras de negócio
```

| Pacote | Responsabilidade |
| --- | --- |
| `controller` | Endpoints REST, códigos HTTP e entrada/saída JSON. |
| `service` | Regras de negócio, validações e transações. |
| `repository` | Interfaces Spring Data JPA e consultas JPQL. |
| `model` | Entidades JPA (`Usuario`, `Setor`, `Fornecedor`, `Insumo`, `Movimentacao`). |
| `dtos` | Objetos de requisição e resposta. |
| `enums` | `TipoMovimentacao`, `UnidadeMedida`, `SituacaoAlerta`. |
| `config` | Configuração do `PasswordEncoder` (BCrypt). |
| `exception` | `ApiException`, `ErroResponse` e `GlobalExceptionHandler`. |
| `util` | `Validacao` (regras comuns). |

### Fluxo de uma requisição

1. O `Controller` recebe a requisição e o DTO.
2. O `Service` valida as regras e executa a operação em transação.
3. O `Repository` persiste/consulta via JPA.
4. O `Service` converte a entidade em DTO de resposta (sem senha/hash).
5. Exceções de negócio são traduzidas pelo `GlobalExceptionHandler` em JSON padronizado.

## 7. Senhas e login

- Senhas armazenadas com **BCrypt** (`BCryptPasswordEncoder`).
- A API **não exige autenticação**: todas as rotas são públicas e não há JWT nem token de sessão.
- `POST /api/auth/login` valida login/senha e devolve os dados do usuário (sem senha), ou `401` para
  credenciais inválidas.
- `GET /api/usuarios/me` foi removido junto com a autenticação.
- Como não há usuário autenticado, `POST /api/movimentacoes` recebe o campo obrigatório `usuarioId`
  no corpo; o usuário precisa existir e estar ativo.
- Todos os usuários têm as mesmas permissões (sem perfis).
- A senha/hash nunca é devolvida nos DTOs de resposta.
- O único `401` previsto é o de credenciais inválidas no login.

## 8. Endpoints (25 operações)

| # | Método | Rota | Sucesso |
| --- | --- | --- | --- |
| 1 | POST | `/api/usuarios` | 201 |
| 2 | POST | `/api/auth/login` | 200 |
| 3 | GET | `/api/usuarios` | 200 |
| 4 | GET | `/api/usuarios/{id}` | 200 |
| 5 | PUT | `/api/usuarios/{id}` | 200 |
| 6 | DELETE | `/api/usuarios/{id}` | 204 |
| 7 | POST | `/api/setores` | 201 |
| 8 | GET | `/api/setores` | 200 |
| 9 | GET | `/api/setores/{id}` | 200 |
| 10 | PUT | `/api/setores/{id}` | 200 |
| 11 | DELETE | `/api/setores/{id}` | 204 |
| 12 | POST | `/api/fornecedores` | 201 |
| 13 | GET | `/api/fornecedores` | 200 |
| 14 | GET | `/api/fornecedores/{id}` | 200 |
| 15 | PUT | `/api/fornecedores/{id}` | 200 |
| 16 | DELETE | `/api/fornecedores/{id}` | 204 |
| 17 | POST | `/api/insumos` | 201 |
| 18 | GET | `/api/insumos` | 200 |
| 19 | GET | `/api/insumos/{id}` | 200 |
| 20 | PUT | `/api/insumos/{id}` | 200 |
| 21 | DELETE | `/api/insumos/{id}` | 204 |
| 22 | POST | `/api/movimentacoes` | 201 |
| 23 | GET | `/api/movimentacoes` | 200 |
| 24 | GET | `/api/movimentacoes/{id}` | 200 |
| 25 | GET | `/api/alertas/estoque` | 200 |

> O endpoint `GET /api/usuarios/me` foi removido porque dependia do usuário autenticado. O login
> permanece apenas como validação de credenciais, sem emissão de token.

Listagens de cadastros aceitam `?ativo=true|false|todos` (padrão `true`). A listagem de insumos
também aceita `?nome=` (busca parcial, sem diferenciar maiúsculas). O histórico aceita `insumoId`,
`setorId`, `usuarioId`, `tipo`, `dataInicio` e `dataFim`.

## 9. Regras de negócio implementadas

| Regra | Descrição |
| --- | --- |
| RN-01 | O saldo começa em zero e só muda por ENTRADA/SAIDA, nunca por edição do cadastro. |
| RN-02 | Entradas aumentam e saídas diminuem o saldo; quantidades positivas e compatíveis com a unidade. |
| RN-03 | Não permite saldo negativo, inclusive em retiradas simultâneas. |
| RN-04 | Histórico e atualização de saldo ocorrem na mesma transação. |
| RN-05 | Toda movimentação registra o usuário informado em `usuarioId`, data operacional, data/hora de registro e saldos. |
| RN-06 | Saída exige setor ativo; entrada aceita lote/validade opcionais. |
| RN-07 | Movimentações são imutáveis (sem PUT/DELETE). |
| RN-08 | Registros com histórico são inativados, preservando referências. |
| RN-09 | Registros inativos continuam consultáveis por ID; listagens mostram ativos por padrão. |
| RN-10 | Reativação feita pelo `ativo=true` no PUT. |
| RN-11 | Cada insumo tem um único fornecedor principal; alterações respeitam vínculo e situação ativa. |
| RN-12 | Alerta quando `quantidadeAtual <= estoqueMinimo` e o insumo está ativo. |
| RN-13 | `dataMovimentacao` não pode ser futura e não altera a ordem contábil dos saldos. |
| RN-14 | Todas as rotas são públicas; o login apenas valida credenciais, sem emitir token. |
| RN-15 | Não há perfis de acesso; a senha nunca é devolvida pela API. |
| RN-16 | Pesquisa de insumos parcial, sem diferenciar maiúsculas, com ordenação alfabética. |

## 10. Transações e concorrência

- Operações de escrita usam `@Transactional`; falhas geram rollback integral.
- O registro de movimentação carrega o insumo com **lock pessimista** por meio da consulta nativa
  `SELECT ... FOR UPDATE` (`findByIdForUpdate`), evitando que duas saídas simultâneas consumam o
  mesmo saldo.
- O saldo é recalculado dentro da transação e persistido junto com a movimentação.
- Se o saldo não comportar a saída, a operação retorna `409` sem atualizar saldo nem criar histórico.

## 11. Tratamento de erros

Formato padrão:

```json
{
  "status": 409,
  "mensagem": "Quantidade solicitada superior ao estoque disponível",
  "timestamp": "2026-11-05T15:20:00-03:00"
}
```

| Código | Situação |
| --- | --- |
| 400 | Campo obrigatório, quantidade inválida, data futura, parâmetro inválido |
| 401 | Credenciais inválidas no login |
| 404 | Recurso não encontrado |
| 405 | Método HTTP não suportado no recurso |
| 406 | `Accept` não suportado (sem corpo) |
| 409 | Duplicidade, estoque insuficiente, insumo/fornecedor/setor inativo |
| 415 | `Content-Type` não suportado |
| 500 | Falha inesperada (sem detalhes técnicos) |

## 12. Estrutura do projeto

```text
controle-bebidas/
├── src/main/java/br/com/senai/controle_bebidas/
│   ├── controller/
│   ├── dtos/
│   ├── enums/
│   ├── exception/
│   ├── model/
│   ├── repository/
│   ├── config/
│   ├── service/
│   └── util/
├── src/main/resources/
│   ├── application.properties
│   └── db/
│       ├── schema.sql
│       └── data.sql
├── src/test/
├── entregaveis/
├── pom.xml
└── mvnw / mvnw.cmd
```

## 13. Observações de implementação

- A autenticação por JWT foi removida conforme comunicado do professor; por isso não há token,
  rotas protegidas nem `GET /api/usuarios/me`, e o `usuarioId` da movimentação vem do corpo.
- O `DataLoader` também foi removido: não há criação automática de usuário `admin`. O login usa os
  usuários do seed (senha `admin123`) ou um usuário cadastrado pela API.
- Os usuários do seed usam a senha `admin123` nesta versão de demonstração.
- O seed contém usuários, setores, fornecedores, insumos e movimentações de exemplo.
- Os scripts `schema.sql` e `data.sql` são executados na inicialização, recriando o schema e
  carregando os dados de demonstração.

## 14. Referências

- Contrato Técnico da API REST — Indústria de Bebidas, versão 1.0 (novembro/2026).
- Enunciado do Projeto Integrador — Módulo 2 (novembro/2026).
