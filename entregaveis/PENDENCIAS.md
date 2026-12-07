# Pendências internas — alinhamento ao contrato

> **Documento interno.** Não faz parte da entrega ao professor. Serve para controlar as diferenças
> entre o código atual e o Contrato Técnico da API REST antes da demonstração.

## Resumo

| # | Pendência | Severidade | Impacto |
| --- | --- | --- | --- |
| 1 | `DELETE` do contrato implementado como `PATCH /{id}/inativar` | Alta | Operações 07, 12, 17 e 22 e CT16 falham |
| 2 | Setores, fornecedores e insumos sempre são inativados, nunca excluídos fisicamente | Alta | Contrato exige exclusão definitiva quando não há vínculos |
| 3 | Usuários do seed com hashes placeholder | Média | Usuários do seed não autenticam; só `admin` / `admin123` funciona |
| 4 | `schema.sql` recria as tabelas com `DROP TABLE` a cada inicialização | Média | Apaga dados/histórico a cada restart e impede seed realmente idempotente |
| 5 | `POST /auth/login` sem `login`/`senha` retorna `401` | Baixa | Contrato prevê `400` para campo obrigatório |
| 6 | Rotas inexistentes/métodos não suportados caem no handler genérico | Baixa | Podem retornar `500` em vez de `404`/`405` |
| 7 | `mvnw test` depende do MySQL local | Baixa | Teste de contexto falha sem banco ligado; H2 já está no `pom.xml` |

## Detalhamento

### 1. DELETE versus PATCH

**Contrato:** `DELETE /api/usuarios/{id}`, `DELETE /api/setores/{id}`,
`DELETE /api/fornecedores/{id}` e `DELETE /api/insumos/{id}`, todos com `204` sem corpo.

**Código atual:**

- `src/main/java/br/com/senai/controle_bebidas/controller/UsuarioController.java:51`
- `src/main/java/br/com/senai/controle_bebidas/controller/SetorController.java:52`
- `src/main/java/br/com/senai/controle_bebidas/controller/FornecedorController.java:52`
- `src/main/java/br/com/senai/controle_bebidas/controller/InsumoController.java:54`

Todos usam `@PatchMapping("/{id}/inativar")`.

**Correção sugerida:** trocar por `@DeleteMapping("/{id}")`, remover o mapeamento PATCH e manter os
métodos de service. A coleção Postman já está escrita conforme o contrato (`DELETE`).

### 2. Exclusão física quando não há vínculos

**Contrato:** `DELETE /usuarios/{id}` é sempre inativação lógica. Para setores, fornecedores e
insumos, o registro deve ser **excluído definitivamente** quando não houver vínculos; caso contrário,
deve ser inativado.

**Código atual:** os três services sempre executam `setAtivo(false)`:

- `FornecedorService.java:76`
- `SetorService.java:71`
- `InsumoService.java:106`

**Correção sugerida:**

- `FornecedorService.excluir`: se `insumoRepository.existsByFornecedorId(id)` → inativar; senão
  `fornecedorRepository.delete(fornecedor)`.
- `SetorService.excluir`: se `movimentacaoRepository.existsBySetorId(id)` → inativar; senão
  `setorRepository.delete(setor)`.
- `InsumoService.excluir`: se `movimentacaoRepository.existsByInsumoId(id)` → inativar; senão
  `insumoRepository.delete(insumo)`.
- `UsuarioService.inativar`: permanece sempre lógico.

### 3. Hashes dos usuários do seed

**Situação:** `src/main/resources/db/data.sql` grava `HASH_BCRYPT_PENDENTE_1`,
`HASH_BCRYPT_PENDENTE_2`, `HASH_BCRYPT_PENDENTE_3`, `HASH_BCRYPT_PENDENTE_4` e
`HASH_BCRYPT_PENDENTE_6` na coluna `senha`. Como o login usa `BCryptPasswordEncoder.matches`, esses
usuários não conseguem autenticar.

**Contrato:** a senha deve ser armazenada com hash seguro. O seed não é exigido pelo contrato, mas
prejudica a demonstração e os testes manuais.

**Correção sugerida:** substituir os placeholders por hashes BCrypt reais (por exemplo, da senha
`Senha123`) e incluir `UPDATE` de reparo para bancos que já receberam os placeholders. O usuário
`admin` / `admin123` criado pelo `DataLoader` continua funcionando.

### 4. `schema.sql` destrutivo

**Situação:** `src/main/resources/db/schema.sql` executa `DROP TABLE IF EXISTS` em
`movimentacoes`, `insumos`, `fornecedores`, `setores` e `usuarios` antes de recriar tudo. Como
`spring.sql.init.mode=always`, cada inicialização apaga o banco.

**Impacto:** perda de histórico e de cadastros; contraria RN-08 (preservação de referências) e a
ideia de seed idempotente. Também faz o banco “voltar ao estado inicial” a cada restart.

**Correção sugerida:** usar `CREATE TABLE IF NOT EXISTS` e remover os `DROP TABLE`. No `data.sql`,
usar inserts idempotentes por chave natural (login, CNPJ, nome etc.) ou `INSERT ... WHERE NOT EXISTS`,
sem depender de IDs fixos.

### 5. Validação de campos no login

**Situação:** `AuthService.login` transforma `login`/`senha` nulos em string vazia e retorna `401`
(“Credenciais inválidas”). O contrato usa `400` para campo obrigatório.

**Correção sugerida:** validar `login` e `senha` antes da consulta e lançar
`ApiException(HttpStatus.BAD_REQUEST, "O campo ... é obrigatório")`. Alternativa: anotar o DTO com
`@NotBlank` e validar com `@Valid`.

### 6. Rotas e métodos não encontrados

**Situação:** o `GlobalExceptionHandler` não trata `NoResourceFoundException` nem
`HttpRequestMethodNotSupportedException`; esses casos podem cair no handler genérico e retornar
`500`.

**Correção sugerida:** adicionar handlers para `404` (“Recurso não encontrado”) e `405`
(“Método não permitido”). Isso também melhora a evidência de que `PUT/DELETE` em
`/movimentacoes/{id}` não é permitido (RN-07).

### 7. Teste automatizado sem MySQL

**Situação:** o `pom.xml` declara H2 no escopo de teste, mas não existe
`src/test/resources/application.properties`. O teste de contexto usa a configuração principal e
tenta conectar no MySQL.

**Correção sugerida:** copiar o modelo `entregaveis/exemplos/application-test.properties` para
`src/test/resources/application.properties` e rodar `mvnw.cmd test`. O modelo usa H2 em memória,
`ddl-auto=create-drop` e desativa os scripts SQL de produção.

## Checklist antes da entrega

- [ ] Endpoints `DELETE` implementados e testados (operações 07, 12, 17 e 22).
- [ ] Exclusão física condicional em setores, fornecedores e insumos.
- [ ] Hashes BCrypt reais no seed e login dos usuários de demonstração validado.
- [ ] `schema.sql` não destrutivo e `data.sql` idempotente.
- [ ] Validação `400` para campos obrigatórios no login.
- [ ] Handlers de `404` e `405` adicionados.
- [ ] `mvnw.cmd test` passando sem MySQL.
- [ ] Coleção Postman executada e prints salvos em `entregaveis/evidencias/`.
- [ ] `Relatorio_Testes.md` preenchido com os resultados observados.
- [ ] Documento técnico revisado com as versões e configurações finais.
