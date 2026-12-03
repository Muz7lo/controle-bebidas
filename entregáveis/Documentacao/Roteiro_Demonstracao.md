# Roteiro de demonstração prática

Objetivo: apresentar a API funcionando e explicar as decisões técnicas e as principais regras de
negócio. Tempo sugerido: 10 a 15 minutos.

## Preparação

1. Inicie o MySQL do XAMPP.
2. Na pasta `Programação/`, execute:

   ```bat
   mvnw.cmd spring-boot:run
   ```

3. Abra o Postman e importe:
   - `Postman/Controle_Bebidas.postman_collection.json`
   - `Postman/Controle_Bebidas.postman_environment.json`
4. Selecione o ambiente **Controle de Bebidas - Local**.
5. Alternativa: execute `mvnw.cmd test` para mostrar a suíte automatizada.

## Roteiro

### 1. Cadastro de usuário e login (checklist 1)

- Execute **01 - POST /api/usuarios**.
  - Esperado: `201`, corpo com `id`, `nome`, `login`, `ativo`; **sem senha**.
- Execute **02 - POST /api/auth/login** com `admin` / `admin123`.
  - Esperado: `200`, `{ "token": "...", "tipo": "Bearer", "expiraEm": 3600 }`.
  - O script salva o token em `{{token}}`.
- Fale sobre: BCrypt, JWT assinado, expiração de 1 hora, rotas públicas.

### 2. Bloqueio sem autenticação (checklist 2)

- No Postman, desative temporariamente o token ou use um cliente HTTP sem header:

  ```bash
  curl -i http://localhost:8080/api/usuarios
  ```

- Esperado: `401` com `{ "status": 401, "mensagem": "Autenticação necessária", ... }`.
- Fale sobre: `SecurityConfig`, filtro JWT, `STATELESS`.

### 3. Cadastros de setores, fornecedores e insumos (checklist 3)

- Execute as pastas **02 - Setores**, **03 - Fornecedores** e **04 - Insumos**.
- Esperado:
  - setor e fornecedor: `201`;
  - insumo: `201` com `quantidadeAtual = 0`.
- Fale sobre: fornecedor principal obrigatório e ativo; saldo inicial zero; `UN`/`KG`/`L`.

### 4. Pesquisa ordenada e registros inativos (checklist 4)

- Execute **19 - GET /api/insumos?nome=garrafa**.
  - Esperado: `200`, busca parcial sem diferenciar maiúsculas.
- Execute **18b - DELETE /api/insumos/{id}** em um insumo descartável e depois:
  - `GET /api/insumos` → não mostra o inativo;
  - `GET /api/insumos?ativo=todos` → mostra o inativo;
  - `GET /api/insumos?ativo=false` → mostra somente inativos.
- Fale sobre: exclusão física sem vínculos × inativação lógica com vínculos.

### 5. Entrada, saída e conferência de saldo (checklist 5)

- Execute **23 - POST /api/movimentacoes (ENTRADA)** com 1000 unidades.
  - Esperado: `201`, `saldoAnterior = 0`, `saldoAtual = 1000`, `usuarioId` do JWT.
- Execute **24 - POST /api/movimentacoes (SAIDA)** com 300 unidades.
  - Esperado: `201`, `saldoAnterior = 1000`, `saldoAtual = 700`.
- Consulte **20 - GET /api/insumos/{id}**.
  - Esperado: `quantidadeAtual = 700`.
- Fale sobre: saldo e histórico na mesma transação; `dataRegistro` do servidor; lote informativo.

### 6. Rejeição de retirada superior ao estoque e entrada inválida (checklist 6)

- Envie uma SAIDA de 5000 com saldo 700.
  - Esperado: `409` com mensagem `Quantidade solicitada superior ao estoque disponível`.
  - Confirme que o saldo continua 700 e que nenhum histórico foi criado.
- Envie uma ENTRADA com quantidade `0` ou `-5`.
  - Esperado: `400` com mensagem `A quantidade deve ser maior que zero`.
- Envie uma movimentação com `dataMovimentacao` futura.
  - Esperado: `400` com mensagem `A data da movimentação não pode ser futura`.
- Fale sobre: validações, RN-03, RN-13 e ausência de efeitos parciais.

### 7. Histórico e alertas (checklist 7)

- Execute **25 - GET /api/movimentacoes?insumoId=...&tipo=SAIDA**.
  - Esperado: `200`, ordenado por `dataRegistro` decrescente e `id` decrescente.
- Execute **27 - GET /api/alertas/estoque**.
  - Esperado: `200`, somente insumos ativos com `quantidadeAtual <= estoqueMinimo`,
    `situacao = "CRITICO"`, ordenados por nome.
- Fale sobre: consulta calculada, sem tabela de alertas; filtros por período, insumo, setor,
  usuário e tipo.

### 8. Preservação do histórico e consistência (checklist 8)

- Execute **28 - DELETE /api/insumos/{id}** em um insumo com movimentações.
  - Esperado: `204`; `GET /api/insumos/{id}` retorna `ativo = false`.
- Consulte o histórico do insumo.
  - Esperado: movimentações preservadas.
- Mostre o teste automatizado de concorrência (`ct20...`) e o de rollback
  (`falhaAoGravarHistoricoDesfazAtualizacaoDeSaldo`).
- Fale sobre: `PESSIMISTIC_WRITE`, `@Transactional`, imutabilidade e preservação de referências.

## Encerramento

- Retome os critérios de avaliação: fidelidade ao contrato, regras/validações/concorrência,
  arquitetura em camadas, integração JPA, JWT/erros e testes/documentação.
- Mostre o relatório `Testes/Relatorio_Testes.md` e o `Documentacao/Documento_Tecnico.md`.
- Destaque que a suíte tem 25 testes aprovados, incluindo os 22 casos mínimos do contrato.
