# Documento técnico — API Controle de Bebidas

## 1. Identificação

| Item | Informação |
| --- | --- |
| Projeto | Projeto Integrador • Módulo 2 • Indústria de Bebidas |
| Disciplina | Programação de Aplicativos |
| Curso | Técnico em Desenvolvimento de Sistemas — SENAI |
| Objeto | API REST de controle de estoque, movimentações e alertas |
| Versão | 1.0 • Dezembro de 2026 |

## 2. Ferramentas e versões

| Ferramenta | Versão / observação |
| --- | --- |
| Java | 17+ (ambiente de desenvolvimento: JDK 25.0.1) |
| Spring Boot | 4.2.0 |
| Spring Web MVC | Incluído no Spring Boot |
| Spring Data JPA / Hibernate | Incluído no Spring Boot (Hibernate ORM 7.x) |
| Spring Security | Incluído no Spring Boot |
| JJWT | 0.12.6 |
| MySQL Connector/J | Gerenciado pelo Spring Boot |
| MySQL | 5.7/8.x (XAMPP) |
| H2 | 2.5.252 (somente testes automatizados) |
| Maven | 3.10.1 (wrapper `mvnw`) |
| Postman | Coleção v2.1 |
| IDE | IntelliJ IDEA / VS Code (opcional) |

## 3. Arquitetura

A aplicação segue a separação em camadas exigida pelo enunciado:

```text
Requisição HTTP
      │
      ▼
┌─────────────────┐
│   Controller    │  validação de formato, status HTTP, DTOs
└────────┬────────┘
         ▼
┌─────────────────┐
│     Service     │  regras de negócio, transações, concorrência
└────────┬────────┘
         ▼
┌─────────────────┐
│   Repository    │  Spring Data JPA
└────────┬────────┘
         ▼
┌─────────────────┐
│     Banco       │  MySQL (H2 nos testes)
└─────────────────┘
```

Pacotes principais:

```text
br.com.senai.controle_bebidas
├── controller    Usuario, Auth, Setor, Fornecedor, Insumo, Movimentacao, Alerta
├── service       regras de negócio e limites transacionais
├── repository    interfaces JpaRepository e consultas JPQL
├── model         entidades JPA
├── dtos          contratos de entrada e saída (JSON)
├── enums         UnidadeMedida, TipoMovimentacao, SituacaoAlerta
├── exception     ApiException, ErroResponse, GlobalExceptionHandler
├── security      JwtService, JwtAuthenticationFilter, SecurityConfig, EntryPoint
└── util          Validacao, DataLoader
```

Decisões arquiteturais:

- **DTOs** separados das entidades, evitando expor senha ou detalhes de persistência.
- **Services** concentram regras e são anotados com `@Transactional`.
- **Repositories** usam métodos derivados e JPQL; o bloqueio pessimista é declarado no repositório.
- **Tratamento global** de erros com `@RestControllerAdvice`, retornando o formato do contrato.
- **JWT stateless**: sem sessão HTTP; o token é validado em filtro por requisição.

## 4. Banco de dados

- Banco: `industria_bebidas`.
- Scripts: `src/main/resources/db/schema.sql` e `data.sql` (também em `entregáveis/Banco de dados/`).
- `spring.jpa.hibernate.ddl-auto=none`: o schema é criado pelos scripts SQL.
- `spring.sql.init.mode=always`: os scripts são executados na inicialização.
- O schema é **didático** e recria as tabelas a cada boot (`DROP TABLE IF EXISTS`), reaplicando a carga.

Tabelas: `usuarios`, `setores`, `fornecedores`, `insumos`, `movimentacoes`.

O DER e o dicionário de dados estão em `entregáveis/Modelagem/`.

## 5. Configuração

### 5.1 `application.properties`

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/industria_bebidas?createDatabaseIfNotExist=true&serverTimezone=America/Sao_Paulo}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
spring.jpa.hibernate.ddl-auto=none
spring.jpa.open-in-view=false
spring.sql.init.schema-locations=classpath:db/schema.sql
spring.sql.init.data-locations=classpath:db/data.sql
spring.sql.init.mode=always
jwt.secret=${JWT_SECRET:senai-controle-bebidas-chave-secreta-2026-com-mais-de-32-bytes}
jwt.expiration=3600
server.port=8080
```

### 5.2 Variáveis de ambiente

| Variável | Padrão | Observação |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/industria_bebidas?createDatabaseIfNotExist=true&...` | URL JDBC; cria o banco se necessário |
| `DB_USER` | `root` | Usuário do banco |
| `DB_PASSWORD` | vazio | Senha do banco (XAMPP) |
| `JWT_SECRET` | chave didática de 32+ bytes | Em produção, usar segredo forte e fora do código |
| `JWT_EXPIRATION` | `3600` | Segundos de validade do token |

> Nenhuma senha real é versionada. As credenciais de demonstração são públicas e didáticas.

## 6. Segurança

- **Senhas**: BCrypt (`BCryptPasswordEncoder`), com custo padrão.
- **JWT**: HMAC-SHA256 com chave de 32+ bytes; `sub` contém o ID do usuário.
- **Expiração**: 3600 segundos (1 hora).
- **Rotas públicas**: `POST /api/usuarios` e `POST /api/auth/login`.
- **Demais rotas**: exigem `Authorization: Bearer <JWT>`.
- **Usuário inativo**: token deixa de autenticar; login retorna 401.
- **Identidade**: `GET /api/usuarios/me` e `usuarioId` das movimentações vêm do JWT, nunca do cliente.
- **Respostas**: nunca incluem `senha` nem hash.
- **CSRF**: desabilitado por ser API stateless.
- **Sessão**: `SessionCreationPolicy.STATELESS`.

## 7. Regras de negócio e implementação

| Regra | Como foi implementada |
| --- | --- |
| RN-01 | `InsumoService.criar` grava `quantidadeAtual = 0`; nenhum `PUT` altera saldo |
| RN-02 | `Validacao.validarQuantidade` exige quantidade > 0 e respeita `UN`/`KG`/`L` |
| RN-03 | Verificação de saldo + `PESSIMISTIC_WRITE` em `findByIdForUpdate` + `CHECK (saldo_atual >= 0)` |
| RN-04 | `MovimentacaoService.registrar` é `@Transactional`; saldo e histórico na mesma transação |
| RN-05 | `usuario` vem do JWT; `dataMovimentacao` do cliente; `dataRegistro = OffsetDateTime.now()`; saldos anterior/atual persistidos |
| RN-06 | `SAIDA` exige setor existente e ativo; `ENTRADA` aceita `lote`/`validade` opcionais |
| RN-07 | Não há `PUT`/`DELETE` de movimentações |
| RN-08 | `DELETE` inativa quando há vínculos; exclusão física só sem vínculos |
| RN-09 | `GET /{id}` retorna inativos; listagens padrão mostram ativos; `?ativo=todos` e `?ativo=false` |
| RN-10 | `PUT` com `ativo=true` reativa setores, fornecedores, insumos e usuários |
| RN-11 | Cada insumo tem um `fornecedor_id`; novo vínculo exige fornecedor ativo |
| RN-12 | `InsumoRepository.buscarInsumosComEstoqueCritico`: `quantidadeAtual <= estoqueMinimo AND ativo = true` |
| RN-13 | `dataMovimentacao` não pode ser futura; `dataRegistro` define a ordem contábil |
| RN-14 | `SecurityConfig` libera apenas cadastro de usuário e login |
| RN-15 | Todos os autenticados têm as mesmas permissões; senha nunca é serializada |
| RN-16 | Filtro `contains` ignorando maiúsculas e ordenação por `nome ASC` |

## 8. Endpoints e respostas

As 26 operações estão implementadas conforme o contrato:

- **Usuários/autenticação (7)**: cadastro público, login, `/me`, listagem, consulta, atualização e inativação.
- **Setores (5)**: criação, listagem, consulta, atualização/reativação e exclusão/inativação.
- **Fornecedores (5)**: criação, listagem, consulta, atualização/reativação e exclusão/inativação.
- **Insumos (5)**: criação com saldo zero, listagem/pesquisa, consulta, atualização sem saldo e exclusão/inativação.
- **Movimentações (3)**: registro único de ENTRADA/SAIDA, histórico com filtros e consulta individual.
- **Alertas (1)**: insumos ativos com estoque crítico.

Status utilizados:

| Código | Uso |
| --- | --- |
| 200 | Consultas e atualizações |
| 201 | Criações e movimentações |
| 204 | Exclusões/inativações |
| 400 | Validação de entrada |
| 401 | Credenciais inválidas ou token ausente/inválido/expirado |
| 404 | Recurso não encontrado |
| 409 | Duplicidade, estoque insuficiente, insumo/setor/fornecedor inativo, conflito |
| 500 | Erro interno inesperado |

Formato de erro:

```json
{
  "status": 409,
  "mensagem": "Quantidade solicitada superior ao estoque disponível",
  "timestamp": "2026-11-05T15:20:00-03:00"
}
```

## 9. Transações e concorrência

- `MovimentacaoService.registrar` executa em uma única transação.
- O insumo é carregado com `LockModeType.PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`).
- Duas retiradas simultâneas são serializadas; se o saldo não comportar, a operação excedente
  falha com 409 antes de qualquer gravação.
- `MovimentacaoRollbackIntegrationTest` simula falha no `save` do histórico e confirma que o saldo
  é restaurado (rollback integral).
- O histórico é imutável: a API não expõe alteração/exclusão de movimentações.

## 10. Testes e evidências

- 25 testes automatizados (JUnit 5 + MockMvc + H2).
- Cobertura dos casos CT01 a CT22, exclusão física/lógica e rollback real.
- Relatório completo em `entregáveis/Testes/Relatorio_Testes.md`.
- Evidências em `entregáveis/Testes/evidencias/`.

## 11. Execução local

### MySQL (padrão)

1. Inicie o MySQL do XAMPP (porta 3306).
2. Execute `mvnw.cmd spring-boot:run`.
3. A API cria o banco/tabelas e aplica a carga automaticamente.
4. Acesse `http://localhost:8080/api`.

### Testes (sem MySQL)

```bat
mvnw.cmd test
```

O perfil `test` usa H2 em memória e não toca no banco MySQL.

### Postman

Importe `entregáveis/Postman/Controle_Bebidas.postman_collection.json` e o ambiente.
Execute o login (`admin` / `admin123`) e depois as demais pastas.

## 12. Decisões, limitações e observações

1. **Schema didático**: `schema.sql` recria as tabelas a cada inicialização. Em produção, usar
   migrações versionadas (Flyway/Liquibase) e remover os `DROP`.
2. **Sem front-end**: o escopo é exclusivamente back-end/API REST, conforme enunciado.
3. **Sem perfis de autorização**: todos os usuários autenticados têm as mesmas permissões (RN-15).
4. **Lote informativo**: não há saldo por lote nem bloqueio por validade (fora do escopo).
5. **H2 nos testes**: escolha para tornar a suíte reprodutível sem instalação de MySQL; a execução
   padrão permanece MySQL.
6. **Coleção Postman**: 33 requisições para 26 operações, incluindo registros descartáveis para
   demonstrar exclusão física e uma pasta opcional de exclusão com vínculos.
7. **Segurança didática**: a chave JWT padrão é pública; em produção, definir `JWT_SECRET` forte.

## 13. Checklist de entregáveis

- [x] Código-fonte Spring Boot completo e instruções de execução.
- [x] API integrada a banco relacional e preparada para execução local.
- [x] Coleção Postman com as 26 operações.
- [x] Relatório de testes com esperado, observado e evidência.
- [x] Documento técnico com ferramentas, versões, banco, configurações e arquitetura.
- [x] DER e dicionário de dados.
- [x] Scripts de criação e carga do banco.
- [x] Roteiro de demonstração prática.
