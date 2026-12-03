# Guia do código — Controle de Bebidas

> Documento de **estudo** do código-fonte. Explica a arquitetura, o caminho de uma requisição,
> o papel de cada pacote/arquivo e, principalmente, **onde cada regra de negócio está implementada**.
>
> Leia com o projeto aberto na IDE. Cada seção indica o arquivo e o método que você deve abrir.

---

## 1. Como usar este guia

Sugestão de leitura:

1. Leia a **visão geral** (seção 2) para entender as camadas.
2. Siga o **caminho de uma requisição** (seção 3). Isso dá o “mapa mental” do projeto.
3. Abra os arquivos na **ordem de leitura sugerida** (seção 4).
4. Use a tabela **“Onde está cada regra de negócio”** (seção 6) como índice de consulta.
5. Leia os **fluxos comentados** (seção 7) para ver as regras em ação.
6. Faça os **exercícios de estudo** (seção 12) para fixar.

Convenção: caminhos são relativos a `src/main/java/br/com/senai/controle_bebidas/`.

---

## 2. Visão geral da arquitetura

O projeto é uma API REST em **Java 17 + Spring Boot 4.2.0**, organizada em camadas. Cada camada
tem uma responsabilidade clara:

```text
Cliente (Postman / curl)
        │  HTTP + JSON
        ▼
┌──────────────────────────────────────────────────────────┐
│ Controller  (@RestController)                            │
│ - define rota, método HTTP e status                      │
│ - recebe @RequestBody / @PathVariable / @RequestParam    │
│ - NÃO contém regra de negócio                            │
└──────────────────────────┬───────────────────────────────┘
                           ▼
┌──────────────────────────────────────────────────────────┐
│ Service  (@Service)                                      │
│ - validações e regras de negócio                         │
│ - transações (@Transactional)                            │
│ - converte entidade → DTO de resposta                    │
└──────────────────────────┬───────────────────────────────┘
                           ▼
┌──────────────────────────────────────────────────────────┐
│ Repository  (interface JpaRepository)                    │
│ - acesso ao banco via Spring Data JPA                    │
│ - queries derivadas e JPQL                               │
│ - bloqueio pessimista (@Lock)                            │
└──────────────────────────┬───────────────────────────────┘
                           ▼
┌──────────────────────────────────────────────────────────┐
│ Banco de dados (MySQL em execução / H2 nos testes)       │
└──────────────────────────────────────────────────────────┘
```

Camadas transversais:

- **Security** (`security/`): autentica a requisição pelo JWT antes de chegar ao controller.
- **Exception** (`exception/`): converte exceções em JSON padronizado.
- **DTOs** (`dtos/`): definem o formato de entrada e saída (o “contrato” JSON).
- **Model** (`model/`): entidades JPA (tabelas).
- **Enums** (`enums/`): valores fixos (`ENTRADA`, `SAIDA`, `UN`, `KG`, `L`, `CRITICO`).

### Por que DTO e não a entidade direto?

Se o controller devolvesse a entidade `Usuario`, o campo `senha` (hash) iria no JSON.
Por isso existe `UsuarioResponseDTO`, que **não tem** o campo senha. Esse é o motivo da regra
“a resposta nunca expõe senha”.

---

## 3. Caminho de uma requisição (exemplo: `POST /api/movimentacoes`)

Este é o fluxo mais importante do sistema (entrada/saída de estoque):

```text
1. Cliente envia POST /api/movimentacoes com Authorization: Bearer <token>
2. SecurityConfig libera a rota apenas para autenticados.
3. JwtAuthenticationFilter:
   - lê o header Authorization
   - extrai o id do usuário do token
   - busca o usuário no banco
   - se o usuário existir e estiver ativo, coloca-o no SecurityContext
4. MovimentacaoController.registrar recebe:
   - @RequestBody MovimentacaoRequestDTO (JSON)
   - @AuthenticationPrincipal Usuario usuario (usuário do token)
5. MovimentacaoService.registrar (@Transactional):
   - valida campos obrigatórios
   - recusa data futura
   - carrega o insumo COM BLOQUEIO (findByIdForUpdate)
   - recusa insumo inativo
   - valida quantidade e casas decimais
   - se SAIDA: exige setor ativo e proíbe lote/validade
   - calcula saldo anterior/atual
   - recusa saldo negativo
   - salva o insumo (novo saldo)
   - salva a movimentação (histórico)
   - converte para MovimentacaoResponseDTO
6. Controller responde 201 Created com o JSON.
7. Se qualquer passo lançar exceção, a transação inteira sofre rollback.
8. GlobalExceptionHandler converte a exceção no JSON {status, mensagem, timestamp}.
```

Guarde esse caminho: **quase toda regra de negócio do projeto está no passo 5**.

---

## 4. Ordem de leitura sugerida

Leia nesta ordem para construir o entendimento de “fora para dentro”:

| # | Arquivo | O que observar |
| --- | --- | --- |
| 1 | `ControleBebidasApplication.java` | ponto de entrada (`@SpringBootApplication`) |
| 2 | `src/main/resources/application.properties` | banco, JWT, scripts SQL |
| 3 | `pom.xml` | dependências e versões |
| 4 | `controller/UsuarioController.java` e `controller/AuthController.java` | rotas mais simples |
| 5 | `service/UsuarioService.java` e `service/AuthService.java` | validações e login |
| 6 | `security/*` | como o JWT protege as rotas |
| 7 | `controller/InsumoController.java` + `service/InsumoService.java` | CRUD com regras |
| 8 | `controller/MovimentacaoController.java` + `service/MovimentacaoService.java` | **coração do sistema** |
| 9 | `repository/*` | queries, filtros e bloqueio |
| 10 | `exception/*` | formato de erro |
| 11 | `util/Validacao.java` | validações reutilizáveis |
| 12 | `src/test/java/...` | regras executáveis (CT01–CT22) |

---

## 5. Mapa de arquivos e responsabilidades

### 5.1 Ponto de entrada e configuração

| Arquivo | Responsabilidade |
| --- | --- |
| `ControleBebidasApplication.java` | `main` que sobe o Spring Boot |
| `src/main/resources/application.properties` | URL/usuário/senha do MySQL, JWT, localização de `schema.sql`/`data.sql`, porta 8080 |
| `src/test/resources/application-test.properties` | perfil `test` com H2 em memória |
| `pom.xml` | dependências: Web MVC, Data JPA, Security, Validation, MySQL, H2 (teste), JJWT |
| `util/DataLoader.java` | cria o usuário `admin` na primeira execução |

### 5.2 Controllers (porta de entrada HTTP)

| Arquivo | Rotas |
| --- | --- |
| `controller/UsuarioController.java` | `/api/usuarios` (POST, GET, GET/{id}, GET/me, PUT/{id}, DELETE/{id}) |
| `controller/AuthController.java` | `/api/auth/login` |
| `controller/SetorController.java` | `/api/setores` |
| `controller/FornecedorController.java` | `/api/fornecedores` |
| `controller/InsumoController.java` | `/api/insumos` |
| `controller/MovimentacaoController.java` | `/api/movimentacoes` |
| `controller/AlertaController.java` | `/api/alertas/estoque` |

Padrão dos controllers: recebem dados, chamam **um** método do service e devolvem
`ResponseEntity` com o status correto. Não há `if` de regra de negócio aqui — isso é proposital.

### 5.3 Services (regras de negócio)

| Arquivo | Responsabilidade |
| --- | --- |
| `service/UsuarioService.java` | cadastro, listagem, atualização e inativação de usuário |
| `service/AuthService.java` | validar credenciais e emitir JWT |
| `service/SetorService.java` | CRUD de setor + exclusão física/lógica |
| `service/FornecedorService.java` | CRUD de fornecedor + exclusão física/lógica |
| `service/InsumoService.java` | CRUD de insumo, saldo inicial, pesquisa, exclusão |
| `service/MovimentacaoService.java` | registrar entrada/saída, calcular saldo, filtrar histórico |
| `service/AlertaService.java` | montar a lista de estoque crítico |

### 5.4 Repositories (acesso ao banco)

| Arquivo | Destaques |
| --- | --- |
| `repository/UsuarioRepository.java` | `findByLogin`, `existsByLogin`, ordenação por id |
| `repository/SetorRepository.java` | unicidade de nome entre ativos |
| `repository/FornecedorRepository.java` | unicidade de CNPJ |
| `repository/InsumoRepository.java` | busca por nome, **`findByIdForUpdate` com lock** e consulta de alertas |
| `repository/MovimentacaoRepository.java` | `findByFiltros` (JPQL com parâmetros opcionais) e ordenação |

### 5.5 Model (entidades JPA → tabelas)

| Arquivo | Tabela | Relacionamentos |
| --- | --- | --- |
| `model/Usuario.java` | `usuarios` | 1 usuário → N movimentações |
| `model/Setor.java` | `setores` | 1 setor → N movimentações |
| `model/Fornecedor.java` | `fornecedores` | 1 fornecedor → N insumos |
| `model/Insumo.java` | `insumos` | N insumos → 1 fornecedor; 1 insumo → N movimentações |
| `model/Movimentacao.java` | `movimentacoes` | N movimentações → 1 insumo/usuário/setor |

### 5.6 DTOs (contrato JSON)

| Arquivo | Usado em |
| --- | --- |
| `dtos/UsuarioCadastroDTO.java` | entrada do `POST /api/usuarios` |
| `dtos/UsuarioAtualizacaoDTO.java` | entrada do `PUT /api/usuarios/{id}` |
| `dtos/UsuarioResponseDTO.java` | saída de usuário (sem senha) |
| `dtos/LoginRequestDTO.java` / `dtos/TokenResponseDTO.java` | login e resposta do token |
| `dtos/SetorRequestDTO.java` / `SetorAtualizacaoDTO.java` / `SetorResponseDTO.java` | setor |
| `dtos/FornecedorRequestDTO.java` / `FornecedorAtualizacaoDTO.java` / `FornecedorResponseDTO.java` | fornecedor |
| `dtos/InsumoRequestDTO.java` / `InsumoAtualizacaoDTO.java` / `InsumoResponseDTO.java` | insumo |
| `dtos/MovimentacaoRequestDTO.java` | entrada de movimentação |
| `dtos/MovimentacaoFiltroDTO.java` | query params do `GET /api/movimentacoes` |
| `dtos/MovimentacaoResponseDTO.java` | saída de movimentação |
| `dtos/AlertaResponseDTO.java` | saída de alerta |

### 5.7 Security, Exception e Util

| Arquivo | Responsabilidade |
| --- | --- |
| `security/SecurityConfig.java` | cadeia de filtros, rotas públicas, BCrypt, stateless |
| `security/JwtService.java` | gerar e validar o token |
| `security/JwtAuthenticationFilter.java` | ler o token e autenticar a requisição |
| `security/RestAuthenticationEntryPoint.java` | JSON de 401 quando falta autenticação |
| `exception/ApiException.java` | exceção com status HTTP |
| `exception/ErroResponse.java` | record `{status, mensagem, timestamp}` |
| `exception/GlobalExceptionHandler.java` | traduz exceções para o JSON de erro |
| `util/Validacao.java` | validações compartilhadas (texto, quantidade, CNPJ, filtro ativo) |
| `util/DataLoader.java` | cria `admin/admin123` se não existir |

---

## 6. Onde está cada regra de negócio

Esta é a tabela de consulta principal. As regras seguem a numeração do documento técnico
(RN-01 a RN-16).

| Regra | O que diz | Onde está no código |
| --- | --- | --- |
| **RN-01** | Insumo nasce com saldo zero e saldo só muda por movimentação | `InsumoService.criar` → `insumo.setQuantidadeAtual(BigDecimal.ZERO)`; `InsumoService.atualizar` **não** toca em `quantidadeAtual`; `MovimentacaoService.registrar` altera o saldo |
| **RN-02** | Quantidade > 0 e casas decimais conforme unidade | `Validacao.validarQuantidade` e `Validacao.validarCasasDecimais`; chamados em `MovimentacaoService.registrar` e em `InsumoService.criar/atualizar` (estoque mínimo) |
| **RN-03** | Nunca gerar saldo negativo | `MovimentacaoService.registrar` (`if (saldoAtual < 0) 409`) + `InsumoRepository.findByIdForUpdate` (`@Lock(PESSIMISTIC_WRITE)`) + `CHECK (saldo_atual >= 0)` no `schema.sql` |
| **RN-04** | Saldo e histórico na mesma transação | `@Transactional` em `MovimentacaoService.registrar` |
| **RN-05** | Usuário vem do JWT; `dataRegistro` é do servidor; saldos persistidos | `MovimentacaoController.registrar` (`@AuthenticationPrincipal`), `MovimentacaoService.registrar` (`OffsetDateTime.now()` e `setSaldoAnterior/Atual`) |
| **RN-06** | Saída exige setor ativo; entrada aceita lote/validade | `MovimentacaoService.registrar` — bloco `if (tipo == SAIDA) { ... } else { ... }` |
| **RN-07** | Movimentações são imutáveis | `MovimentacaoController` só tem `POST` e `GET`; não existe `PUT`/`DELETE` de movimentação |
| **RN-08** | Exclusão física sem vínculo, lógica com vínculo | `SetorService.excluir`, `FornecedorService.excluir`, `InsumoService.excluir`, `UsuarioService.inativar` |
| **RN-09** | `GET /{id}` inclui inativos; listas padrão só ativos; `?ativo=` | `Validacao.filtroAtivo` + `listar(...)` de cada service |
| **RN-10** | `PUT` com `ativo=true` reativa | `Atualizar` de setor/fornecedor/insumo/usuário (`setAtivo(dto.getAtivo())`) |
| **RN-11** | Cada insumo tem um fornecedor e ele deve estar ativo | `Insumo.fornecedor` (`@ManyToOne`, `nullable=false`); `InsumoService.criar` e `InsumoService.atualizar` |
| **RN-12** | Alerta = insumo ativo com `quantidadeAtual <= estoqueMinimo` | `InsumoRepository.buscarInsumosComEstoqueCritico` (JPQL) + `AlertaService` |
| **RN-13** | Data operacional não pode ser futura | `MovimentacaoService.registrar`: `if (dataMovimentacao.isAfter(LocalDate.now()))` |
| **RN-14** | Só cadastro de usuário e login são públicos | `SecurityConfig.securityFilterChain`: `.requestMatchers(POST, "/api/usuarios", "/api/auth/login").permitAll()` |
| **RN-15** | Todos autenticados têm as mesmas permissões; senha nunca é serializada | `JwtAuthenticationFilter` concede `ROLE_USER`; `UsuarioResponseDTO` não tem `senha`; `paraResponse` monta só id/nome/login/ativo |
| **RN-16** | Busca parcial sem diferenciar maiúsculas; ordenação definida | `InsumoService.listar` (`contains` + `toLowerCase`), `findAllByOrderByNomeAsc`, `findByAtivoOrderByNomeAsc`, `MovimentacaoRepository` (`ORDER BY dataRegistro DESC, id DESC`) |

### 6.1 Regras por arquivo (visão rápida)

```text
RN-01  InsumoService.criar / InsumoService.atualizar / MovimentacaoService.registrar
RN-02  Validacao.validarQuantidade / Validacao.validarCasasDecimais
RN-03  MovimentacaoService.registrar + InsumoRepository.findByIdForUpdate + schema.sql
RN-04  MovimentacaoService.registrar (@Transactional)
RN-05  MovimentacaoController.registrar + MovimentacaoService.registrar
RN-06  MovimentacaoService.registrar
RN-07  MovimentacaoController (ausência de PUT/DELETE)
RN-08  SetorService.excluir / FornecedorService.excluir / InsumoService.excluir / UsuarioService.inativar
RN-09  Validacao.filtroAtivo + services.listar
RN-10  services.atualizar
RN-11  InsumoService.criar / InsumoService.atualizar + model.Insumo
RN-12  InsumoRepository.buscarInsumosComEstoqueCritico + AlertaService
RN-13  MovimentacaoService.registrar
RN-14  SecurityConfig
RN-15  JwtAuthenticationFilter + UsuarioResponseDTO
RN-16  InsumoService.listar + repositories (OrderBy)
```

### 6.2 Onde estão as validações de campo

Todas as validações “de formato” estão centralizadas em `util/Validacao.java`:

| Método | Valida | Usado por |
| --- | --- | --- |
| `textoObrigatorio(valor, campo)` | texto não nulo e não vazio (faz `trim`) | usuário, setor, fornecedor, insumo, CNPJ |
| `objetoObrigatorio(valor, campo)` | objeto não nulo | ids, enums, datas, `ativo` |
| `filtroAtivo(ativo)` | `null/true` → `TRUE`; `false` → `FALSE`; `todos` → `null`; outro → 400 | listagens |
| `naoNegativo(valor, campo)` | `>= 0` | `estoqueMinimo` |
| `validarQuantidade(qtd, unidade)` | `> 0` + casas decimais | movimentação |
| `validarEstoqueMinimo(valor, unidade)` | `>= 0` + casas decimais | insumo |
| `validarCasasDecimais(valor, unidade)` | `UN` inteiro; `KG`/`L` até 3 casas | quantidade/estoque |
| `cnpj(valor)` | remove não dígitos e exige 14 dígitos | fornecedor |

Observação de estudo: `filtroAtivo` retorna `Boolean` (com “nulo” significando “todos”). É um
truque simples para representar três estados com um retorno só.

---

## 7. Fluxos comentados passo a passo

### 7.1 Cadastro de usuário (`POST /api/usuarios`)

Arquivos: `UsuarioController.cadastrar` → `UsuarioService.cadastrar`.

1. `Validacao.textoObrigatorio` valida `nome`, `login` e `senha`.
2. Se `senha.length() < 8` → `400 “A senha deve ter no mínimo 8 caracteres”`.
3. Se `usuarioRepository.existsByLogin(login)` → `409 “Login já cadastrado”`.
4. `passwordEncoder.encode(senha)` gera o hash BCrypt.
5. `setAtivo(true)` e `save`.
6. `paraResponse` devolve `UsuarioResponseDTO` (sem senha); controller responde `201`.

Conceitos: `@RestController`, `@PostMapping`, `@RequestBody`, injeção por construtor,
`@Transactional`, `PasswordEncoder`.

### 7.2 Login (`POST /api/auth/login`)

Arquivos: `AuthController.login` → `AuthService.login` → `JwtService.gerarToken`.

1. Normaliza `login` (trim) e `senha`.
2. `findByLogin(login)`; se não existir → `401 “Credenciais inválidas”`.
3. Se `ativo != true` → 401 (usuário inativo não entra).
4. `passwordEncoder.matches(senha, usuario.getSenha())` compara a senha com o hash.
5. `JwtService.gerarToken`: `subject = id`, claim `login`, emissão agora,
   expiração `agora + 3600s`, assinatura HMAC-SHA256.
6. Resposta: `{ token, tipo: "Bearer", expiraEm: 3600 }`.

Conceito importante: o token **não guarda a senha**; guarda o id e o login.

### 7.3 Proteção das rotas (`JwtAuthenticationFilter`)

1. Lê o header `Authorization`.
2. Se começar com `Bearer `, extrai o token.
3. `JwtService.extrairUsuarioId` valida assinatura/expiração e lê o `subject`.
4. Busca o usuário no banco.
5. Só autentica se `usuario != null && usuario.ativo == true`.
6. Coloca o `Usuario` no `SecurityContext` com `ROLE_USER`.
7. `SecurityConfig` exige autenticação em qualquer rota não pública.
8. Sem token/ inválido → `RestAuthenticationEntryPoint` devolve
   `401 {"status":401,"mensagem":"Autenticação necessária","timestamp":"..."}`.

Detalhe de estudo: mesmo com um token válido, se o usuário for inativado depois, o filtro
não autentica mais — por isso “inativar usuário derruba o acesso”.

### 7.4 Criar insumo (`POST /api/insumos`)

Arquivos: `InsumoController.criar` → `InsumoService.criar`.

1. Valida `nome`, `unidadeMedida`, `estoqueMinimo >= 0` e `fornecedorId`.
2. Busca o fornecedor; se não existir → `404`; se inativo → `409 “Fornecedor inativo”`.
3. Cria o insumo com `quantidadeAtual = 0`, `ativo = true`.
4. Salva e devolve DTO.

Ponto de atenção: o cliente **não envia** `quantidadeAtual`; se enviasse, seria ignorado
(porque o DTO de entrada não tem esse campo). Saldo inicial é sempre zero.

### 7.5 Atualizar insumo (`PUT /api/insumos/{id}`)

Arquivos: `InsumoService.atualizar`.

1. Busca o insumo (404 se não existir).
2. Valida campos, inclusive `ativo` obrigatório.
3. Se já existe movimentação e a unidade mudou → `409 “Unidade de medida não pode ser
   alterada após movimentações”`.
4. Busca o fornecedor; se mudou e está inativo → `409`.
5. Atualiza nome, unidade, mínimo, fornecedor e `ativo`.
6. **Não altera** `quantidadeAtual`.
7. `ativo=true` reativa o insumo (RN-10).

### 7.6 Exclusão (`DELETE`)

A regra é: **se tem vínculo, não apaga — inativa; se não tem, apaga de verdade.**

| Entidade | Vínculo verificado | Com vínculo | Sem vínculo |
| --- | --- | --- | --- |
| Setor | `movimentacaoRepository.existsBySetorId(id)` | `ativo=false` | `delete` |
| Fornecedor | `insumoRepository.existsByFornecedorId(id)` | `ativo=false` | `delete` |
| Insumo | `movimentacaoRepository.existsByInsumoId(id)` | `ativo=false` | `delete` |
| Usuário | (sempre lógico) | `ativo=false` | — |

Todos os `DELETE` devolvem **204 No Content** (sem corpo).

### 7.7 Registrar movimentação — ENTRADA

Arquivos: `MovimentacaoController.registrar` → `MovimentacaoService.registrar`.

1. Valida campos obrigatórios (`insumoId`, `tipo`, `quantidade`, `dataMovimentacao`).
2. Data futura → `400`.
3. Carrega insumo com **lock pessimista** (`findByIdForUpdate`).
4. Insumo inativo → `409 “Insumo inativo”`.
5. Valida quantidade (> 0 e casas decimais).
6. Como é ENTRADA: não exige setor; se veio validade, ela não pode ser anterior à data.
7. `saldoAtual = saldoAnterior + quantidade`.
8. Atualiza o insumo.
9. Cria `Movimentacao` com `usuario` do JWT, `dataRegistro = agora`,
   `lote`/`validade` opcionais e os dois saldos.
10. Salva o histórico e responde `201`.

### 7.8 Registrar movimentação — SAÍDA

Mesmo método, ramo `else` do `if (tipo == SAIDA)`:

1. `setorId` é obrigatório → senão `400`.
2. `lote`/`validade` não são permitidos em saída → `400`.
3. Busca o setor; se não existir → `404`; se inativo → `409 “Setor inativo”`.
4. `saldoAtual = saldoAnterior - quantidade`.
5. Se `saldoAtual < 0` → `409 “Quantidade solicitada superior ao estoque disponível”`.
6. Só então atualiza insumo e grava histórico.

### 7.9 Histórico e filtros (`GET /api/movimentacoes`)

Arquivos: `MovimentacaoController.listar` (`@ModelAttribute`) →
`MovimentacaoService.listar` → `MovimentacaoRepository.findByFiltros`.

1. O Spring liga os query params (`insumoId`, `setorId`, `usuarioId`, `tipo`, `dataInicio`,
   `dataFim`) ao `MovimentacaoFiltroDTO`.
2. Se `dataInicio > dataFim` → `400`.
3. A JPQL usa `(:param IS NULL OR ...)` para cada filtro, ou seja, filtro nulo não restringe.
4. Ordenação fixa: `dataRegistro DESC, id DESC` (mais recente primeiro).
5. Converte cada entidade em DTO.

### 7.10 Alertas (`GET /api/alertas/estoque`)

Arquivos: `AlertaController` → `AlertaService` → `InsumoRepository.buscarInsumosComEstoqueCritico`.

A consulta já filtra no banco:

```sql
SELECT i FROM Insumo i
WHERE i.quantidadeAtual <= i.estoqueMinimo
  AND i.ativo = true
ORDER BY i.nome ASC
```

O service só marca `situacao = CRITICO` e monta o DTO. Não existe tabela de alerta: o alerta é
**calculado** na hora. Se não houver nenhum crítico, a resposta é `[]`.

### 7.11 Listagens e `?ativo=`

Exemplo em `InsumoService.listar`:

1. `Validacao.filtroAtivo(ativo)` devolve `TRUE`, `FALSE` ou `null`.
2. `null` → `findAllByOrderByNomeAsc()` (todos).
3. `TRUE`/`FALSE` → `findByAtivoOrderByNomeAsc(filtro)`.
4. Depois aplica a busca por nome em memória (contains, ignorando maiúsculas).
5. Ordenação alfabética garantida pelo repositório.

O mesmo padrão aparece em usuários (ordem por id), setores (id) e fornecedores (id).

---

## 8. Conceitos de Spring/JPA usados (e onde ver)

| Conceito | Onde aparece | Para que serve |
| --- | --- | --- |
| `@SpringBootApplication` | `ControleBebidasApplication` | habilita auto-configuração e varredura de componentes |
| `@RestController` / `@RequestMapping` | todos os controllers | expõe a classe como API JSON |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` | controllers | mapeiam método HTTP + rota |
| `@RequestBody` | controllers | converte JSON em DTO |
| `@PathVariable` | controllers | lê `{id}` da URL |
| `@RequestParam` | controllers | lê query string |
| `@ModelAttribute` | `MovimentacaoController.listar` | liga vários query params a um DTO |
| `@AuthenticationPrincipal` | `UsuarioController.me`, `MovimentacaoController.registrar` | injeta o usuário autenticado |
| `@Service` | services | componente de regra de negócio |
| `@Transactional` | services de escrita | garante commit/rollback atômico |
| `@Entity` / `@Table` | models | mapeia classe ↔ tabela |
| `@Id` / `@GeneratedValue` | models | chave primária auto-incremento |
| `@Column` | models | nome/nulidade/tamanho/precisão |
| `@Enumerated(EnumType.STRING)` | `Insumo`, `Movimentacao` | grava o nome do enum, não o número |
| `@ManyToOne` / `@JoinColumn` | `Insumo`, `Movimentacao` | chaves estrangeiras |
| `JpaRepository` | repositories | CRUD pronto (`save`, `findById`, `delete`, ...) |
| Query method (`findBy...`, `existsBy...`) | repositories | SQL gerado pelo nome do método |
| `@Query` (JPQL) | `findByFiltros`, alertas | consulta customizada |
| `@Lock(PESSIMISTIC_WRITE)` | `findByIdForUpdate` | `SELECT ... FOR UPDATE` (concorrência) |
| `@RestControllerAdvice` | `GlobalExceptionHandler` | tratamento global de exceções |
| `OncePerRequestFilter` | `JwtAuthenticationFilter` | filtro executado uma vez por requisição |
| `BCryptPasswordEncoder` | `SecurityConfig` | hash de senha |
| `SecurityFilterChain` | `SecurityConfig` | regras de autorização e stateless |

### 8.1 Detalhes de JPA que valem prova

- **Dirty checking**: dentro de `@Transactional`, alterar um objeto carregado e chamar `save`
  (ou nem chamar) faz o Hibernate gerar `UPDATE` no commit. O projeto chama `save` explicitamente
  para deixar a intenção clara.
- **`open-in-view=false`**: sessions do Hibernate fecham ao fim do service. Por isso os services
  convertem para DTO **antes** de retornar; não se deve devolver entidade com relacionamento lazy
  para o controller.
- **`GenerationType.IDENTITY`**: o banco gera o id (auto incremento).
- **`EnumType.STRING`**: o banco guarda `"ENTRADA"`, não `0`. Isso deixa o banco legível e evita
  quebrar se a ordem do enum mudar.

---

## 9. Tratamento de erros e status HTTP

Arquivo central: `exception/GlobalExceptionHandler.java`.

| Situação | Exceção | Status | Mensagem |
| --- | --- | --- | --- |
| Regra de negócio | `ApiException` | o status definido nela | mensagem definida nela |
| Validação de bean (`@Valid`) | `MethodArgumentNotValidException` / `BindException` | 400 | mensagem do campo ou “Requisição inválida” |
| JSON malformado | `HttpMessageNotReadableException` | 400 | “Requisição inválida” |
| Tipo errado na URL/query | `MethodArgumentTypeMismatchException` | 400 | “Parâmetro inválido” |
| Query param faltando | `MissingServletRequestParameterException` | 400 | “O campo X é obrigatório” |
| Violação de integridade do banco | `DataIntegrityViolationException` | 409 | “Conflito de dados” |
| Qualquer outra | `Exception` | 500 | “Erro interno do servidor” |
| Sem autenticação | `RestAuthenticationEntryPoint` | 401 | “Autenticação necessária” |

Formato único:

```json
{
  "status": 409,
  "mensagem": "Quantidade solicitada superior ao estoque disponível",
  "timestamp": "2026-12-03T10:30:00-03:00"
}
```

O `ErroResponse` é um `record` — recurso do Java moderno que cria automaticamente
construtor, getters, `equals`, `hashCode` e `toString`.

---

## 10. Banco de dados e scripts

Arquivos: `src/main/resources/db/schema.sql` e `data.sql`.

- `application.properties` aponta:
  - `spring.sql.init.schema-locations=classpath:db/schema.sql`
  - `spring.sql.init.data-locations=classpath:db/data.sql`
  - `spring.sql.init.mode=always`
- `spring.jpa.hibernate.ddl-auto=none`: o Hibernate **não** cria tabelas; quem cria é o script.
- `schema.sql` executa `DROP TABLE IF EXISTS` antes de criar. É **didático** (recria tudo a cada
  boot). Em produção, isso apagaria dados — por isso a documentação alerta sobre o risco.
- `data.sql` insere usuários, setores, fornecedores, insumos e movimentações de demonstração.
  As senhas são hashes BCrypt (senha `Senha123`).
- `DataLoader` cria `admin/admin123` em tempo de execução, caso não exista.

### 10.1 Relacionamentos no banco

```text
fornecedores 1 ─── N insumos
insumos      1 ─── N movimentacoes
usuarios     1 ─── N movimentacoes
setores      1 ─── N movimentacoes  (setor_id pode ser NULL em entradas)
```

Restrições importantes no `schema.sql`:

- `usuarios.login UNIQUE`
- `fornecedores.cnpj UNIQUE`
- `insumos.fornecedor_id NOT NULL`
- `CHECK (quantidade_atual >= 0)`, `CHECK (estoque_minimo >= 0)`
- `CHECK (unidade_medida IN ('UN','KG','L'))`
- `CHECK (tipo IN ('ENTRADA','SAIDA'))`
- `CHECK (quantidade > 0)`
- `CHECK (saldo_anterior >= 0 AND saldo_atual >= 0)`

Estudo: as validações existem em **duas camadas** — no service (mensagem amigável) e no banco
(última linha de defesa). Isso é intencional.

---

## 11. Testes como documentação executável

Arquivos em `src/test/java/br/com/senai/controle_bebidas/`:

| Arquivo | O que cobre |
| --- | --- |
| `ControleBebidasApplicationTests.java` | sobe o contexto Spring (smoke test) |
| `ApiContratoIntegrationTest.java` | CT01–CT22 + exclusão física/lógica (23 testes) |
| `MovimentacaoRollbackIntegrationTest.java` | rollback real quando o histórico falha |

Como os testes “leem”:

- `@SpringBootTest` sobe a aplicação inteira.
- `@AutoConfigureMockMvc` permite chamar os endpoints sem rede.
- `@ActiveProfiles("test")` ativa o H2 em memória.
- `@TestMethodOrder(OrderAnnotation.class)` + `@Order(n)` mantêm a ordem dos cenários.
- `@TestInstance(PER_CLASS)` mantém o mesmo objeto de teste entre os métodos (guarda token/ids).
- `MockMvc` simula a requisição HTTP; `ObjectMapper` lê o JSON.

Exemplos de leitura:

- `ct20DuasSaidasConcorrentesNaoGeramSaldoNegativo`: dispara duas threads e espera
  `{201, 409}`; prova o lock.
- `falhaAoGravarHistoricoDesfazAtualizacaoDeSaldo`: usa `@MockitoSpyBean` para forçar erro no
  `save` do histórico e confirma saldo restaurado; prova o rollback.

Rodar:

```bat
mvnw.cmd test
```

---

## 12. Exercícios de estudo (faça no código)

1. **Rastrear a senha**: siga o campo `senha` do `UsuarioCadastroDTO` até o banco e confirme que
   ele nunca aparece no `UsuarioResponseDTO`.
2. **Quebrar o login**: altere temporariamente `jwt.expiration` para 10 segundos e observe o token
   expirar.
3. **Provocar 409**: tente uma SAÍDA maior que o saldo e veja `MovimentacaoService` lançar a
   exceção antes de salvar.
4. **Provar o rollback**: no `MovimentacaoService`, lance uma `RuntimeException` depois de
   `insumoRepository.save` e confirme que o saldo volta ao valor anterior.
5. **Testar o lock**: remova `@Lock(PESSIMISTIC_WRITE)` e rode `ct20` várias vezes; observe
   falhas intermitentes (não faça isso na entrega, apenas para entender).
6. **Exclusão**: crie um setor sem movimentação e outro com movimentação; compare `DELETE`
   (físico vs lógico) consultando o banco.
7. **`?ativo=`**: chame `GET /api/insumos`, `?ativo=false` e `?ativo=todos` e compare.
8. **Filtros**: registre uma entrada e uma saída e filtre por `tipo`, `insumoId` e período.
9. **Alerta**: crie um insumo com `estoqueMinimo` alto e saldo zero; ele deve aparecer em
   `/api/alertas/estoque` com `situacao=CRITICO`.
10. **Erro padronizado**: envie JSON inválido e confirme o formato `{status,mensagem,timestamp}`.

---

## 13. Perguntas de revisão (com respostas)

1. **Por que o controller não tem regra de negócio?**
   Para separar responsabilidades: o controller só traduz HTTP ↔ Java; a regra fica no service,
   que pode ser testada e reutilizada.

2. **O que garante que duas saídas simultâneas não deixem saldo negativo?**
   `findByIdForUpdate` com `PESSIMISTIC_WRITE` serializa o acesso ao insumo; a segunda transação
   espera e, ao ler o saldo já atualizado, falha com 409 se não houver saldo.

3. **Por que `@Transactional` é essencial em `registrar`?**
   Porque saldo e histórico precisam ser gravados juntos. Se o histórico falhar, o saldo precisa
   voltar (rollback).

4. **Como o sistema sabe quem fez a movimentação?**
   Pelo `@AuthenticationPrincipal Usuario`, preenchido pelo `JwtAuthenticationFilter` a partir do
   token. O cliente não envia `usuarioId`.

5. **Qual a diferença entre `dataMovimentacao` e `dataRegistro`?**
   `dataMovimentacao` é a data operacional informada (não pode ser futura); `dataRegistro` é o
   instante real do lançamento, gerado pelo servidor (`OffsetDateTime.now()`).

6. **Por que o alerta não tem tabela?**
   Porque é derivado: qualquer consulta `quantidadeAtual <= estoqueMinimo AND ativo = true`
   produz o alerta atualizado, sem risco de ficar desatualizado.

7. **O que acontece ao inativar um usuário que já tem token?**
   O filtro relê o usuário no banco a cada requisição; como `ativo=false`, ele não autentica mais.

8. **Quando o `DELETE` apaga de verdade?**
   Só quando não há vínculo (setor sem movimentação, fornecedor sem insumo, insumo sem
   movimentação). Usuário nunca é apagado, apenas inativado.

9. **Por que `?ativo=todos` retorna `null` em `filtroAtivo`?**
   Porque `null` é usado como “sem filtro” na consulta, trazendo ativos e inativos.

10. **Onde está a regra de casas decimais?**
    Em `Validacao.validarCasasDecimais`, chamada por `validarQuantidade` e
    `validarEstoqueMinimo`.

---

## 14. Glossário rápido

| Termo | Significado |
| --- | --- |
| **DTO** | Data Transfer Object: objeto só para transportar dados entre cliente e API |
| **Entidade** | Classe JPA mapeada para uma tabela |
| **Repository** | Interface que abstrai o acesso ao banco |
| **Service** | Camada de regras de negócio |
| **Controller** | Camada que expõe endpoints HTTP |
| **JWT** | Token assinado com id/login e tempo de expiração |
| **BCrypt** | Algoritmo de hash de senha (não reversível) |
| **Transação** | Conjunto de operações “tudo ou nada” |
| **Rollback** | Desfazer tudo que foi feito na transação em caso de erro |
| **Lock pessimista** | Bloqueia a linha no banco até a transação terminar |
| **JPQL** | Linguagem de consulta do JPA (parecida com SQL, mas em objetos) |
| **Dirty checking** | Hibernate detecta alterações em objetos gerenciados e gera UPDATE |
| **Stateless** | Servidor não guarda sessão; cada requisição se autentica pelo token |

---

## 15. Resumo final

- **Controller** = HTTP. **Service** = regra. **Repository** = banco.
- As regras de negócio estão concentradas em `service/*.java`, principalmente em
  `MovimentacaoService.registrar`.
- As validações de formato estão em `util/Validacao.java`.
- A segurança está em `security/*` (JWT + BCrypt + rotas públicas).
- Os erros padronizados estão em `exception/*`.
- O banco é criado por `schema.sql` e populado por `data.sql`.
- Os testes em `src/test` são a melhor documentação executável das regras.

Com este guia e o código aberto lado a lado, você consegue responder “onde está” e “por que”
para cada requisito do contrato.
