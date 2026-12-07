# Roteiro de Demonstração — API Controle de Bebidas

Sugestão de roteiro de 15 a 20 minutos para a apresentação prática. A ordem segue o checklist do
enunciado e usa as requisições da coleção Postman.

## Preparação (antes de começar)

1. Iniciar o MySQL/MariaDB do XAMPP.
2. Subir a API:

   ```bash
   mvnw.cmd spring-boot:run
   ```

3. Confirmar que a API responde em `http://localhost:8080/api`.
4. Abrir o Postman e importar
   `entregaveis/postman/Controle-Bebidas-API.postman_collection.json`.
5. Executar `02 - POST /auth/login` com `admin` / `admin123` para gravar o token.
6. Deixar aberto o `Relatorio_Testes.md` para registrar os resultados.

## Roteiro sugerido

### 1. Autenticação e proteção das rotas (2–3 min)

1. Executar `01 - POST /usuarios` e mostrar o `201` sem senha no corpo.
2. Executar `02 - POST /auth/login` e mostrar o token, `tipo=Bearer` e `expiraEm=3600`.
3. Executar `03 - GET /usuarios/me` e explicar que a identidade vem do JWT.
4. Executar `GET /usuarios` **sem** o header `Authorization` e mostrar o `401` (CT05).

**Fala sugerida:** “A API é stateless; o token identifica o usuário em todas as requisições. A senha
é armazenada com BCrypt e nunca é devolvida.”

### 2. Cadastros básicos (3 min)

1. `08 - POST /setores` → `201`.
2. `13 - POST /fornecedores` → `201` (CNPJ com 14 dígitos).
3. `18 - POST /insumos` usando um fornecedor ativo → `201` com `quantidadeAtual=0` (CT07).
4. `GET` por ID de cada cadastro para evidenciar a persistência (CT06).

**Fala sugerida:** “O saldo inicial é sempre zero; ele só muda por movimentação, nunca por edição do
cadastro (RN-01).”

### 3. Entrada, saída e saldo (3–4 min)

1. `23a - POST /movimentacoes (ENTRADA)` com lote e validade → `201`; mostrar
   `saldoAnterior`, `quantidade` e `saldoAtual` (CT09 e CT22).
2. `20 - GET /insumos/{id}` para conferir o saldo atualizado.
3. `23b - POST /movimentacoes (SAÍDA)` com setor ativo → `201`; mostrar o saldo reduzido (CT10).
4. `24 - GET /movimentacoes` para mostrar o histórico ordenado por `dataRegistro` decrescente e
   `id` decrescente (CT14).
5. `25 - GET /movimentacoes/{id}` para consultar um lançamento individual.

**Fala sugerida:** “O histórico e o saldo são atualizados na mesma transação. A data operacional é
informada pelo cliente, mas o `dataRegistro` é gerado pelo servidor.”

### 4. Validações e falhas (2–3 min)

1. Repetir a SAÍDA com quantidade maior que o saldo → `409` (CT11).
2. Conferir no `GET /insumos/{id}` que o saldo não mudou e no `GET /movimentacoes` que não há
   registro novo (CT19 — rollback).
3. Enviar quantidade `0` ou negativa → `400` (CT12).
4. Enviar `dataMovimentacao` futura → `400` (CT21).
5. Inativar um insumo por PUT e tentar movimentá-lo → `409` (CT13).

**Fala sugerida:** “Falhas de negócio retornam 409 e não deixam efeitos parciais; erros de formato e
validação retornam 400.”

### 5. Alertas, filtros e consultas (2 min)

1. `26 - GET /alertas/estoque` → somente insumos ativos com `quantidadeAtual <= estoqueMinimo`
   (CT15).
2. `19 - GET /insumos?nome=garrafa&ativo=todos` → busca parcial, sem diferenciar maiúsculas, em
   ordem alfabética (CT08).
3. `24 - GET /movimentacoes` com filtros de insumo, tipo e período (CT14).

### 6. Inativação, exclusão e reativação (3 min)

1. `22 - DELETE /insumos/1` (insumo com histórico) → `204`.
2. `GET /insumos/1` → `ativo=false`; `GET /movimentacoes?insumoId=1` → histórico preservado (CT16).
3. `GET /insumos?ativo=todos` → o inativo aparece na listagem (CT18).
4. `21 - PUT /insumos/1` com `ativo=true` → `200` e reativação (CT17).

**Fala sugerida:** “O contrato pede exclusão definitiva apenas quando não há vínculos. Com histórico,
o registro é inativado para preservar as referências (RN-08 e RN-09).”

> Os endpoints de exclusão seguem o contrato (`DELETE /{id}`): usuários sempre são inativados;
> setores, fornecedores e insumos são excluídos fisicamente quando não há vínculos e inativados
> quando o histórico precisa ser preservado.

### 7. Encerramento técnico (2–3 min)

Mostrar rapidamente:

- Estrutura `controller → service → repository` e as entidades JPA.
- `JwtAuthenticationFilter` e `SecurityConfig`.
- `GlobalExceptionHandler` e o formato padronizado de erro.
- `@Transactional` e o lock pessimista na movimentação.
- Scripts `src/main/resources/db/schema.sql` e `data.sql`.
- Coleção Postman e relatório de testes.

## Perguntas prováveis

| Pergunta | Resposta curta |
| --- | --- |
| Por que JWT e não sessão? | A API é stateless; o token carrega a identidade e expira em 3600 s. |
| Como a senha é protegida? | Hash BCrypt; o DTO de resposta nunca inclui senha ou hash. |
| Como evitar saldo negativo em saídas simultâneas? | Transação + lock pessimista (`PESSIMISTIC_WRITE`) no insumo; a segunda operação relê o saldo e falha com 409. |
| O que acontece se a saída for maior que o saldo? | 409, rollback integral, sem histórico e sem alteração de saldo. |
| Por que o saldo não muda no PUT do insumo? | RN-01: o saldo só muda por ENTRADA/SAIDA; o PUT altera apenas o cadastro. |
| Por que `dataRegistro` é diferente de `dataMovimentacao`? | A primeira é o instante do lançamento no servidor; a segunda é a data operacional informada e usada em filtros. |
| Por que a ordem do histórico é `dataRegistro DESC, id DESC`? | É a ordenação exigida pelo contrato; o `id` desempata lançamentos no mesmo instante. |
| O que é exclusão lógica? | `ativo=false`, mantendo o registro e as referências históricas. |
| Quando ocorre exclusão física? | Somente em setores, fornecedores e insumos sem vínculos; usuários sempre são inativados. |
| Como funciona a busca de insumos? | Parcial por nome, sem diferenciar maiúsculas, com ordenação alfabética. |
| Quais rotas são públicas? | `POST /api/usuarios` e `POST /api/auth/login`; as demais exigem Bearer token. |
| O que está fora do escopo? | Front-end, perfis de acesso, renovação de token, estornos, saldo por lote, relatórios e integrações externas. |

## Checklist do enunciado

- [ ] Cadastro de usuário e login retornando token JWT.
- [ ] Bloqueio de endpoint sem autenticação.
- [ ] Cadastros e consultas de setores, fornecedores e insumos.
- [ ] Pesquisa ordenada e consulta de registros inativos.
- [ ] Entrada, saída e conferência do saldo após cada operação.
- [ ] Rejeição de retirada superior ao estoque e de entrada inválida.
- [ ] Consulta do histórico e dos alertas de estoque.
- [ ] Preservação do histórico após inativação e teste de consistência.
