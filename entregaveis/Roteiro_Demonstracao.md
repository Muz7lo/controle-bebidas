# Roteiro de Demonstração — API Controle de Bebidas

Sugestão de roteiro de 15 a 20 minutos (até 25 minutos com a passagem opcional pelas operações
restantes) para a apresentação prática. A ordem segue o checklist do enunciado e usa as requisições
da coleção Postman, de acordo com o **Contrato Técnico da API REST v1.0** e com o **Enunciado do
Projeto Integrador**.

> **Antes de começar:** os scripts `schema.sql` e `data.sql` são executados na inicialização; ao
> reiniciar a API, os dados voltam ao estado do seed. Faça a demonstração sem reiniciar o servidor.
> Esta versão **não exige autenticação**: todas as rotas são públicas e não há token. O login serve
> apenas para validar credenciais; use um usuário do seed (ex.: `joao.silva` / `admin123`) ou
> cadastre um usuário novo.

## Preparação (antes de começar)

1. Iniciar o MySQL/MariaDB do XAMPP.
2. Subir a API:

   ```bash
   mvnw.cmd spring-boot:run
   ```

3. Confirmar que a API responde em `http://localhost:8080/api`.
4. Abrir o Postman e importar
   `entregaveis/postman/Controle-Bebidas-API.postman_collection.json`.
5. Conferir as variáveis da coleção:
   - `baseUrl = http://localhost:8080/api`
   - `login = joao.silva` e `senha = admin123`
   - `usuarioMovimentacaoId = 1` (gravada pelo login com um usuário ativo; é o `usuarioId` usado nas
     movimentações)
   - `dataMovimentacao = 2026-11-05` e `validade = 2027-05-10` (são apenas valores de exemplo; se a
     data da demo exigir, ajuste `dataMovimentacao` para uma data não futura e `validade` para uma
     data posterior)
   - `fornecedorInsumoId = 3` e `setorSaidaId = 2` apontam para registros do seed. Para usar o
     fornecedor criado no request 13 ou o setor criado no request 08, edite os corpos dos requests
     18 e 23b e troque `{{fornecedorInsumoId}}` por `{{fornecedorId}}` e `{{setorSaidaId}}` por
     `{{setorId}}`, respectivamente (ou defina as variáveis com os valores numéricos
     correspondentes).
   - `insumoExclusaoId = 1` aponta para o insumo do seed que possui histórico; é o ideal para
     demonstrar a inativação lógica (CT16).
6. Executar `01 - POST /usuarios` para criar um usuário de demonstração e gravar `usuarioId`
   (usado nas consultas/edições de usuário). O `02 - POST /auth/login` valida as credenciais e grava
   `usuarioMovimentacaoId`, usado nas movimentações (o usuário criado em 01 é inativado pelo request
   07 no fim dos testes de usuário).
7. Deixar o `Relatorio_Testes.md` aberto como referência dos resultados esperados.

> A coleção tem **26 requisições** para as **25 operações**: a requisição `03` (`GET /usuarios/me`)
> foi removida junto com a autenticação, e a operação 23 aparece como `23a` (ENTRADA) e `23b`
> (SAÍDA). A numeração das demais requisições foi mantida para preservar as referências do roteiro.

## Roteiro sugerido

### 1. Usuários e login (2–3 min)

1. Executar `01 - POST /usuarios` e mostrar o `201` sem senha no corpo (CT01). O script da coleção
   grava o `usuarioId` criado, usado nas consultas/edições de usuário; as movimentações usam o
   `usuarioMovimentacaoId` gravado pelo login.
2. Para o CT02 (login duplicado), **não basta reenviar o request 01**: o corpo usa
   `{{$timestamp}}` e gera um login diferente a cada envio. Copie o login retornado no primeiro
   cadastro e envie manualmente o mesmo JSON duas vezes (ou reuse um login já existente) para
   mostrar o `409` com `Login já cadastrado`.
3. Executar `02 - POST /auth/login` e mostrar que a resposta traz apenas os dados do usuário
   (`id`, `nome`, `login`, `ativo`), sem token (CT03 adaptado).
4. Executar `04 - GET /usuarios` **sem** nenhum header de autenticação e mostrar o `200`, pois todas
   as rotas são públicas (CT05 adaptado).
5. Para o CT04, execute `02` com senha errada e mostre o `401`. Opcionalmente, crie um usuário pelo
   request 01, inative-o pelo request 07 (`DELETE`) e tente o login novamente com o login e a senha
   cadastrados: o retorno também é `401`.

**Fala sugerida:** “A autenticação foi removida conforme o comunicado do professor. Todas as rotas
são públicas, o login apenas valida as credenciais e a senha é armazenada com BCrypt e nunca é
devolvida. O `usuarioId` da movimentação é informado no corpo da requisição.”

### 2. Cadastros básicos (3 min)

1. `08 - POST /setores` → `201`.
2. `13 - POST /fornecedores` → `201`. O pre-request da coleção gera um CNPJ de 14 dígitos.
3. `18 - POST /insumos` → `201` com `quantidadeAtual=0` (CT07). O request usa a variável
   `fornecedorInsumoId` (padrão 3, fornecedor do seed). Para usar o fornecedor criado no request 13,
   edite o corpo do request 18 e troque `{{fornecedorInsumoId}}` por `{{fornecedorId}}` (ou defina
   `fornecedorInsumoId` com o mesmo valor numérico de `fornecedorId`).
4. `10 - GET /setores/{id}` e `15 - GET /fornecedores/{id}` → `200`, comprovando a persistência
   (CT06).
5. `19 - GET /insumos` → `200`. A coleção usa `?nome=insumo&ativo=todos`, que recupera o insumo
   criado em 18. Para demonstrar o CT08, altere o parâmetro para `?nome=garrafa&ativo=todos` e
   mostre a busca parcial, sem diferenciar maiúsculas, com ordenação alfabética.

**Fala sugerida:** “O saldo inicial é sempre zero; ele só muda por movimentação, nunca por edição do
cadastro (RN-01).”

### 3. Entrada, saída e saldo (3–4 min)

1. `23a - POST /movimentacoes (ENTRADA)` com quantidade 1000, lote e validade → `201`; mostrar
   `saldoAnterior`, `quantidade` e `saldoAtual` (CT09 e CT22). O request usa `{{insumoId}}`, que foi
   atualizado pelo request 18 para o insumo recém-criado.
2. `20 - GET /insumos/{id}` para conferir o saldo atualizado (1000).
3. `23b - POST /movimentacoes (SAÍDA)` com quantidade 300 e setor ativo → `201`; mostrar o saldo
   reduzido para 700 (CT10). Por padrão, a coleção usa `setorSaidaId=2` (Envase do seed); para usar
   o setor criado no request 08, edite o corpo do request 23b e troque `{{setorSaidaId}}` por
   `{{setorId}}` (ou defina `setorSaidaId` com o mesmo valor numérico de `setorId`).
4. `24 - GET /movimentacoes?insumoId={{insumoId}}` para mostrar o histórico ordenado por
   `dataRegistro DESC` e `id DESC`.
5. Para o CT14, acrescente os filtros à URL do request 24 usando a data do lançamento. Com os
   valores padrão da coleção (`dataMovimentacao=2026-11-05`), use:
   `&tipo=SAIDA&dataInicio=2026-11-05&dataFim=2026-11-05`. Se você alterou a data, ajuste o
   intervalo para incluir a data usada. Mostre que somente os registros do período e do tipo
   informado são retornados.
6. `25 - GET /movimentacoes/{id}` para consultar um lançamento individual. O request usa
   `movimentacaoId`, definido pela ENTRADA; para consultar a SAÍDA, troque para
   `{{movimentacaoSaidaId}}`.

**Fala sugerida:** “O histórico e o saldo são atualizados na mesma transação. A data operacional é
informada pelo cliente, mas o `dataRegistro` é gerado pelo servidor.”

### 4. Validações, rollback e concorrência (4–5 min)

1. Duplicar o request `23b` e enviar uma SAÍDA com quantidade maior que o saldo → `409` (CT11).
2. Conferir no `20 - GET /insumos/{id}` que o saldo não mudou e no `24 - GET /movimentacoes` que
   não há registro novo (CT19 — rollback integral).
3. Duplicar o request `23a` e enviar quantidade `0` e depois uma quantidade negativa → `400` nas
   duas tentativas (CT12).
4. Duplicar o request `23a` e enviar `dataMovimentacao` futura, por exemplo `2030-01-01` → `400`
   (CT21).
5. Inativar um insumo: duplicar o request `21 - PUT /insumos/{id}`, trocar `ativo` para `false` e
   enviar. Depois, duplicar o request `23a` com o mesmo insumo → `409` com `Insumo inativo` (CT13).
   Ao final, reative o insumo com um `PUT` contendo `ativo=true`.
6. **Concorrência (CT20):**
   - Crie um insumo novo pelo request `18` (saldo 0) e registre uma ENTRADA de 100 pelo request
     `23a`, alterando a quantidade de 1000 para 100.
   - Duplique o request `23b` duas vezes com quantidade `80` (altere de 300 para 80), o mesmo insumo
     e o mesmo setor ativo.
   - Envie as duas requisições simultaneamente (duas abas do Postman ou Collection Runner com duas
     iterações).
   - Resultado esperado: uma requisição `201` e a outra `409`; o `GET /insumos/{id}` deve mostrar
     saldo final `20`, sem estoque negativo.
   - Se usar um insumo com saldo muito alto, as duas saídas podem ser aceitas; por isso, faça o
     teste com saldo exatamente 100.

**Fala sugerida:** “Falhas de negócio retornam 409 e não deixam efeitos parciais; erros de formato e
validação retornam 400. A concorrência é controlada com transação e lock pessimista no insumo.”

### 5. Alertas, filtros e consultas (2 min)

1. `26 - GET /alertas/estoque` → `200`; somente insumos ativos com
   `quantidadeAtual <= estoqueMinimo` (CT15). A situação é sempre `CRITICO`; se não houver críticos,
   o retorno é `[]`.
2. `19 - GET /insumos?nome=garrafa&ativo=todos` → `200`; busca parcial, sem diferenciar maiúsculas,
   em ordem alfabética (CT08). A coleção usa `nome=insumo` por padrão; altere para `garrafa` ou para
   o termo desejado.
3. `24 - GET /movimentacoes` com filtros de insumo, tipo e período (CT14). A coleção traz apenas
   `insumoId`; acrescente `tipo`, `dataInicio` e `dataFim` manualmente na URL. Use como intervalo a
   mesma `dataMovimentacao` dos lançamentos (por padrão, `2026-11-05`).

### 6. Inativação, exclusão e reativação (3 min)

1. `22 - DELETE /insumos/{{insumoExclusaoId}}` com `insumoExclusaoId=1` (insumo do seed com
   histórico) → `204` (CT16).
2. `GET /insumos/1` → `200` com `ativo=false`.
3. `GET /movimentacoes?insumoId=1` → `200`; o histórico continua acessível (CT16).
4. `GET /insumos?ativo=todos` → `200`; o insumo inativo aparece na listagem (CT18; o mesmo
   comportamento vale para setores e fornecedores).
5. Reativar: duplique o request `21 - PUT /insumos/{id}`, ajuste a URL para `/insumos/1` e use os
   dados originais do insumo 1:

   ```json
   {
     "nome": "Garrafa PET 2L",
     "unidadeMedida": "UN",
     "estoqueMinimo": 500,
     "fornecedorId": 1,
     "ativo": true
   }
   ```

   O retorno deve ser `200` e o `GET /insumos/1` deve mostrar `ativo=true` (CT17). O request 21
   original aponta para `{{insumoId}}` (o insumo criado em 18), por isso a URL precisa ser ajustada.
6. Explicar as regras de exclusão: usuários sempre são inativados; setores, fornecedores e insumos
   são excluídos fisicamente quando não há vínculos e inativados quando o histórico precisa ser
   preservado (RN-08 e RN-09).

**Fala sugerida:** “O contrato pede exclusão definitiva apenas quando não há vínculos. Com histórico,
o registro é inativado para preservar as referências.”

### 7. Passagem rápida pelas operações restantes (2 min)

Se o tempo permitir, execute as operações de CRUD que não foram destacadas acima, para cobrir as 25
operações do contrato:

- `05 - GET /usuarios/{id}` e `06 - PUT /usuarios/{id}`: consultar e atualizar o usuário criado;
  mostrar que o `PUT` não altera a senha.
- `09 - GET /setores` e `11 - PUT /setores/{id}`: listar e atualizar o setor criado.
- `12 - DELETE /setores/{id}`: excluir o setor sem vínculos (ou inativar, se houver histórico).
- `14 - GET /fornecedores` e `16 - PUT /fornecedores/{id}`: listar e atualizar o fornecedor criado.
- `17 - DELETE /fornecedores/{id}`: excluir o fornecedor sem vínculos (ou inativar, se houver
  insumos vinculados).

Faça essa passagem **depois** das movimentações e da inativação do insumo 1, para não remover
registros usados nos testes anteriores. O `DELETE` sempre retorna `204`, seja exclusão física ou
inativação lógica.

### 8. Encerramento técnico (2–3 min)

Mostrar rapidamente:

- Estrutura `controller → service → repository` e as entidades JPA.
- `PasswordConfig` (BCrypt) e `AuthService` (validação de credenciais sem token).
- `GlobalExceptionHandler` e o formato padronizado de erro.
- `@Transactional` e o lock pessimista da movimentação: o repositório usa a consulta nativa
  `SELECT ... FOR UPDATE` em `findByIdForUpdate`, compatível com MySQL/MariaDB.
- Scripts `src/main/resources/db/schema.sql` e `data.sql`; lembrar que o schema atual recria as
  tabelas a cada inicialização.
- Coleção Postman e relatório de testes.

## Perguntas prováveis

| Pergunta | Resposta curta |
| --- | --- |
| Por que não há autenticação? | O professor dispensou o uso de JWT; a autenticação foi removida e todas as rotas são públicas. O login apenas valida credenciais. |
| Como a senha é protegida? | Hash BCrypt; o DTO de resposta nunca inclui senha ou hash. |
| Como evitar saldo negativo em saídas simultâneas? | Transação + `findByIdForUpdate` com `SELECT ... FOR UPDATE` (consulta nativa) no insumo; a segunda operação relê o saldo e falha com 409. |
| O que acontece se a saída for maior que o saldo? | 409, rollback integral, sem histórico e sem alteração de saldo. |
| Por que o saldo não muda no PUT do insumo? | RN-01: o saldo só muda por ENTRADA/SAIDA; o PUT altera apenas o cadastro. |
| Por que `dataRegistro` é diferente de `dataMovimentacao`? | A primeira é o instante do lançamento no servidor; a segunda é a data operacional informada e usada em filtros. |
| Por que a ordem do histórico é `dataRegistro DESC, id DESC`? | É a ordenação exigida pelo contrato; o `id` desempata lançamentos no mesmo instante. |
| O que é exclusão lógica? | `ativo=false`, mantendo o registro e as referências históricas. |
| Quando ocorre exclusão física? | Somente em setores, fornecedores e insumos sem vínculos; usuários sempre são inativados. |
| Como funciona a busca de insumos? | Parcial por nome, sem diferenciar maiúsculas, com ordenação alfabética. |
| Quais rotas são públicas? | Todas; não há rotas protegidas nem token. |
| Os usuários do seed autenticam? | O login valida as credenciais; use `joao.silva` / `admin123` ou cadastre um usuário novo. |
| O banco é recriado a cada inicialização? | Sim; os scripts `schema.sql` e `data.sql` são executados na subida e os dados voltam ao seed. Para produção, isso precisa ser ajustado. |
| O que está fora do escopo? | Front-end/telas, autenticação/JWT, perfis de acesso, notificações, compras/pedidos, estornos, saldo/vencimento por lote, relatórios PDF/Excel e integrações externas. |

## Checklist do enunciado

- [x] Cadastro de usuário e login validando credenciais (sem token).
- [x] Acesso público aos endpoints (autenticação removida).
- [x] Cadastros e consultas de setores, fornecedores e insumos.
- [x] Pesquisa ordenada e consulta de registros inativos.
- [x] Entrada, saída e conferência do saldo após cada operação.
- [x] Rejeição de retirada superior ao estoque e de entrada inválida.
- [x] Consulta do histórico e dos alertas de estoque.
- [x] Preservação do histórico após inativação e teste de consistência de operações.

> Além dos oito itens do checklist, o contrato exige o teste de concorrência (CT20), demonstrado na
> seção 4 e registrado no `Relatorio_Testes.md`. Os itens acima foram validados em 08/12/2026.
