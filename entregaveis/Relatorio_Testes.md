# Relatório de Testes — API REST Controle de Bebidas

## 1. Identificação

| Item | Informação |
| --- | --- |
| Projeto | Projeto Integrador — Módulo 2 — Indústria de Bebidas |
| Disciplina | Programação de Aplicativos |
| Equipe | Eduardo Ribeiro |
| Data da execução | 08/12/2026 |
| Ambiente | API local Spring Boot 4.2.0 (Java 26.0.2.1, compilação target 17); MySQL/MariaDB do XAMPP nos prints do Postman; H2 2.5.252 em memória nos testes locais; Postman |
| Versão avaliada | entrega de 08/12/2026 |

## 2. Objetivo

Registrar a execução dos casos mínimos de aceitação **CT01 a CT22**, das **25 operações** do
Contrato Técnico da API REST e dos **testes negativos adicionais**, com resultado esperado,
resultado observado e evidência. A autenticação por JWT foi removida conforme comunicado do
professor; `GET /api/usuarios/me` deixou de existir e o login apenas valida credenciais.

Os resultados foram obtidos nos testes manuais com Postman, confrontados com o Contrato Técnico
(versão 1.0) e com o Enunciado do Projeto Integrador. As evidências em print estão em
`entregaveis/postman/Evidências/`; os casos sem print foram validados por execução local e estão
identificados na coluna de evidência.

## 3. Ambiente e preparação

- Base URL: `http://localhost:8080/api`.
- Autenticação: **removida** conforme comunicado do professor. Todas as rotas são públicas e não há
  token. `POST /auth/login` apenas valida login/senha e devolve os dados do usuário.
  Nos prints antigos, foi usado o usuário `duduu`, cadastrado no request 01, e o token JWT da versão
  anterior. Nos testes locais e na execução atual da coleção, foram usados usuários do seed
  (`joao.silva` / `admin123`) ou usuários cadastrados pela API.
- Os prints foram gerados em 08/12/2026 com o MySQL/MariaDB do XAMPP.
- Os testes sem print foram executados em 08/12/2026 com H2 em memória no modo MySQL
  (`MODE=MySQL`, `ddl-auto=create-drop`, `spring.sql.init.mode=never`), com os dados criados via API.
- A coleção Postman possui **26 requisições** para as **25 operações**: a requisição `03`
  (`GET /usuarios/me`) foi removida junto com a autenticação, e a operação 23 aparece como `23a`
  (ENTRADA) e `23b` (SAÍDA).
- O `usuarioId` das movimentações passou a ser enviado no corpo da requisição; nos prints antigos
  ele era obtido do JWT.
- Para o login, use um dos usuários do seed (`joao.silva`, `maria.santos`, etc., senha `admin123`)
  ou cadastre um usuário novo pelo request 01.
- Os scripts `schema.sql` e `data.sql` são executados na inicialização; ao reiniciar a API, os dados
  voltam ao estado do seed.
- Evidências: pasta `entregaveis/postman/Evidências/`. Os nomes dos arquivos são citados nas
  tabelas abaixo.

## 4. Casos mínimos de aceitação (CT01–CT22)

| Caso | Entrada / situação | Resultado esperado | Resultado observado | Evidência |
| --- | --- | --- | --- | --- |
| **CT01** | `POST /usuarios` com nome, login e senha válidos | `201`; corpo sem `senha`/hash; `ativo=true` | `201 Created`; `id=7`, `login=duduu`, `ativo=true`, sem `senha`/hash. | `01 — Cadastrar usuário.png` |
| **CT02** | Repetir o `POST /usuarios` com o mesmo login | `409` com mensagem de login já cadastrado | `409 Conflict`; mensagem `Login já cadastrado`. | Execução local (H2) |
| **CT03** | `POST /auth/login` com credenciais corretas | `200`; dados do usuário, sem token e sem senha | `200 OK`; retornou `id`, `nome`, `login` e `ativo`, sem `token` e sem `senha`. | Execução local (H2) |
| **CT04** | Login com senha errada e login com usuário inativo | `401` em ambos | `401 Unauthorized` nos dois cenários; mensagem `Credenciais inválidas`. | Execução local (H2) |
| **CT05** | `GET /usuarios` sem header de autenticação | `200` (rota pública, pois a autenticação foi removida) | `200 OK`; a listagem foi retornada sem credenciais. | Execução local (H2) |
| **CT06** | `POST /setores` e `POST /fornecedores` válidos; depois `GET` por ID | `201` nos cadastros e `200` nas consultas; registros persistidos | `201` no setor e no fornecedor; `200` nas consultas por ID; registros persistidos. | `08 — Cadastrar setor.png`, `10 — Consultar setor por ID.png`, `13 — Cadastrar fornecedor.png`, `15 — Consultar fornecedor por ID.png` |
| **CT07** | `POST /insumos` sem enviar `quantidadeAtual` | `201`; `quantidadeAtual=0` | `201 Created`; `quantidadeAtual=0`. | `18 — Cadastrar insumo.png` |
| **CT08** | `GET /insumos?nome=garrafa&ativo=todos` | `200`; busca parcial, sem diferenciar maiúsculas; ordem alfabética | `200 OK`; o print 19 mostra a listagem de insumos; a busca parcial por “garrafa”, sem diferenciar maiúsculas, e a ordenação por nome foram confirmadas nos testes locais (três resultados). | `19 — Listar insumos.png` (listagem) + execução local (busca) |
| **CT09** | `POST /movimentacoes` com `tipo=ENTRADA` e quantidade 1000 | `201`; `saldoAtual = saldoAnterior + 1000`; histórico criado | `201 Created`; `id=9`, `saldoAnterior=7500`, `quantidade=1000`, `saldoAtual=8500`; histórico criado. | `23 — Registrar ENTRADA.png` |
| **CT10** | `POST /movimentacoes` com `tipo=SAIDA`, setor ativo e quantidade 501 (o contrato usa 30 como exemplo) | `201`; `saldoAtual = saldoAnterior - 501`; histórico criado | `201 Created`; `id=11`, `quantidade=501`, `setorId=1`; o print 25 mostra `saldoAnterior=8501` e `saldoAtual=8000`, confirmando a subtração e a criação do histórico. | `24 — Registrar SAÍDA.png` e `25 — Consultar histórico de movimentações.png` |
| **CT11** | `POST /movimentacoes` de SAIDA com quantidade maior que o saldo | `409`; saldo inalterado e nenhum histórico criado | `409 Conflict`; saldo permaneceu `700` e o histórico permaneceu com 2 registros. | Execução local (H2) |
| **CT12** | `POST /movimentacoes` com quantidade `0` e depois com quantidade negativa | `400` nas duas tentativas | `400 Bad Request` nos dois casos; mensagem `A quantidade deve ser maior que zero`. | Execução local (H2) |
| **CT13** | Inativar um insumo por PUT (`ativo=false`) e tentar movimentá-lo | `409` com mensagem de insumo inativo | `PUT` retornou `200` com `ativo=false`; a movimentação retornou `409` com `Insumo inativo`; a reativação retornou `200` com `ativo=true`. | Execução local (H2) |
| **CT14** | `GET /movimentacoes?insumoId=...&tipo=SAIDA&dataInicio=2026-12-01&dataFim=2026-12-02` | `200`; somente registros que atendem aos filtros; ordem `dataRegistro DESC, id DESC` | `200 OK`; retornou somente as duas SAÍDAS do período (ids 4 e 3), na ordem `dataRegistro DESC, id DESC`; registros fora do período não apareceram. | `25 — Consultar histórico de movimentações.png` (ordenação) + execução local |
| **CT15** | `GET /alertas/estoque` | `200`; somente insumos ativos com `quantidadeAtual <= estoqueMinimo`; ordem por nome; `situacao=CRITICO`; `[]` se não houver críticos | `200 OK`; retornou 5 insumos ativos com quantidade igual ou inferior ao mínimo, todos com `situacao=CRITICO`; o insumo inativado não apareceu. | Execução local (H2) |
| **CT16** | `DELETE /insumos/1` (insumo do seed com histórico) e depois `GET /insumos/1` e `GET /movimentacoes?insumoId=1` | `204`; `GET` retorna `ativo=false`; histórico continua acessível | `DELETE` retornou `204`; `GET /insumos/1` retornou `ativo=false`; `GET /movimentacoes?insumoId=1` retornou `200` com as 5 movimentações preservadas. | Execução local (H2) |
| **CT17** | `PUT` de um cadastro inativo com `ativo=true` | `200`; `ativo=true`; registro reativado | `200 OK`; `ativo=true`; registro reativado. | Execução local (H2) |
| **CT18** | `GET /setores?ativo=todos` após inativar um registro | `200`; a lista inclui o registro com `ativo=false` | `200 OK`; a lista incluiu o setor com `ativo=false` ao lado dos ativos. | Execução local (H2) |
| **CT19** | Provocar falha de negócio (SAIDA maior que o saldo) e conferir saldo/histórico | Rollback integral: saldo igual ao anterior e nenhum registro novo em `/movimentacoes` | `409 Conflict`; saldo `625` antes e depois; histórico com 4 registros antes e depois; nenhum efeito parcial. | Execução local (H2) |
| **CT20** | Com saldo 100, disparar duas SAIDA de 80 simultaneamente | Uma requisição `201` e a outra `409`; saldo final 20; estoque nunca negativo | Duas requisições simultâneas: uma `201` com `saldoAtual=20` e uma `409`; saldo final `20`; estoque não ficou negativo. | Execução local (H2) |
| **CT21** | `POST /movimentacoes` com `dataMovimentacao` futura (ex.: `2030-01-01`) | `400` com mensagem de data futura | `400 Bad Request`; mensagem `A data da movimentação não pode ser futura`. | Execução local (H2) |
| **CT22** | `POST /movimentacoes` de ENTRADA com `lote` e `validade` válidos | `201`; os dois campos são preservados no histórico | `201 Created`; `id=9`, `lote=PET-001` e `validade=2027-05-10` preservados no histórico. | `23 — Registrar ENTRADA.png` |

### Observações dos casos

- **CT08/CT15:** a ordenação é delegada ao banco (`ORDER BY nome ASC`). No H2 a collation é
  sensível a caixa, então a ordem exata pode diferir do MySQL; a busca parcial e a ausência de
  distinção de maiúsculas foram confirmadas.
- **CT09/CT10:** os testes usaram 1000 (ENTRADA) e 501 (SAÍDA); o contrato usa 100 e 30 apenas como
  exemplo. A regra de soma/subtração e a criação do histórico foi confirmada.
- **CT11/CT12/CT19/CT20:** esses casos foram executados em uma sequência independente de lançamentos,
  com o saldo e o histórico medidos antes e depois de cada falha. Por isso, os valores citados não
  são cumulativos com os demais casos.
- **CT13:** o insumo foi inativado, testado e reativado para não interferir nos demais casos.
- **CT16:** foi usado o insumo 1, que já possuía movimentações; por isso o `DELETE` inativou
  logicamente em vez de apagar fisicamente.
- **CT20:** executado com duas requisições HTTP concorrentes; o resultado foi uma `201` e uma `409`,
  com saldo final 20.

## 5. Cobertura das 25 operações

| # | Método | Rota | Request da coleção | Status esperado | Status observado | Evidência |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | POST | `/api/usuarios` | 01 | `201` | `201 ✅` | `01 — Cadastrar usuário.png` |
| 2 | POST | `/api/auth/login` | 02 | `200` | `200 ✅` | Execução local (H2) |
| 3 | GET | `/api/usuarios` | 04 | `200` | `200 ✅` | `04 — Listar usuários.png` |
| 4 | GET | `/api/usuarios/{id}` | 05 | `200` | `200 ✅` | `05 — Consultar usuário por ID.png` |
| 5 | PUT | `/api/usuarios/{id}` | 06 | `200` | `200 ✅` | `06 — Atualizar usuário.png` |
| 6 | DELETE | `/api/usuarios/{id}` | 07 | `204` | `204 ✅` | Execução local (H2) |
| 7 | POST | `/api/setores` | 08 | `201` | `201 ✅` | `08 — Cadastrar setor.png` |
| 8 | GET | `/api/setores` | 09 | `200` | `200 ✅` | `09 — Listar setores.png` |
| 9 | GET | `/api/setores/{id}` | 10 | `200` | `200 ✅` | `10 — Consultar setor por ID.png` |
| 10 | PUT | `/api/setores/{id}` | 11 | `200` | `200 ✅` | `11 — Atualizar setor.png` |
| 11 | DELETE | `/api/setores/{id}` | 12 | `204` | `204 ✅` | `12 — Excluir ou inativar setor.png` |
| 12 | POST | `/api/fornecedores` | 13 | `201` | `201 ✅` | `13 — Cadastrar fornecedor.png` |
| 13 | GET | `/api/fornecedores` | 14 | `200` | `200 ✅` | `14 — Listar fornecedores.png` |
| 14 | GET | `/api/fornecedores/{id}` | 15 | `200` | `200 ✅` | `15 — Consultar fornecedor por ID.png` |
| 15 | PUT | `/api/fornecedores/{id}` | 16 | `200` | `200 ✅` | `16 — Atualizar fornecedor.png` |
| 16 | DELETE | `/api/fornecedores/{id}` | 17 | `204` | `204 ✅` | `17 — Excluir ou inativar fornecedor.png` |
| 17 | POST | `/api/insumos` | 18 | `201` | `201 ✅` | `18 — Cadastrar insumo.png` |
| 18 | GET | `/api/insumos` | 19 | `200` | `200 ✅` | `19 — Listar insumos.png` |
| 19 | GET | `/api/insumos/{id}` | 20 | `200` | `200 ✅` | `20 — Consultar insumo por ID.png` |
| 20 | PUT | `/api/insumos/{id}` | 21 | `200` | `200 ✅` | `21 — Atualizar insumo.png` |
| 21 | DELETE | `/api/insumos/{id}` | 22 | `204` | `204 ✅` | `22 — Excluir ou inativar insumo.png` |
| 22 | POST | `/api/movimentacoes` | 23a (ENTRADA) e 23b (SAÍDA) | `201` | `201 ✅` | `23 — Registrar ENTRADA.png` e `24 — Registrar SAÍDA.png` |
| 23 | GET | `/api/movimentacoes` | 24 | `200` | `200 ✅` | `25 — Consultar histórico de movimentações.png` |
| 24 | GET | `/api/movimentacoes/{id}` | 25 | `200` | `200 ✅` | `26 — Consultar histórico de movimentações por id.png` |
| 25 | GET | `/api/alertas/estoque` | 26 | `200` | `200 ✅` | Execução local (H2) |

> A requisição `03` da coleção foi removida junto com `GET /api/usuarios/me`; por isso a coluna
> “Request da coleção” salta de 02 para 04. A numeração das demais requisições foi mantida para
> preservar as referências do roteiro. A operação 22 aparece duas vezes na coleção (23a e 23b)
> porque o contrato usa o mesmo endpoint para ENTRADA e SAÍDA. São 26 requisições para 25 operações.

### Cobertura das evidências

- A pasta `entregaveis/postman/Evidências/` reúne os prints das operações executadas no Postman.
- Os prints `0.1`, `02` e `03` foram removidos por pertencerem à versão anterior com JWT
  (autenticação obrigatória, login com token e `GET /usuarios/me`); os casos correspondentes estão
  comprovados por execução local.
- As operações 25 (alertas) e os casos CT sem print foram validados por execução local e estão
  identificados na tabela.
- Os casos CT sem print foram executados localmente e registrados na coluna “Resultado observado”.

## 6. Testes negativos adicionais

| Teste | Requisição / alteração | Resultado esperado | Resultado observado | Evidência |
| --- | --- | --- | --- | --- |
| Token inválido | `GET /usuarios` com token adulterado | `200` (rota pública, pois a autenticação foi removida) | `200 OK`; o token foi ignorado. ✅ | Execução local (H2) |
| Recurso inexistente | `GET /insumos/999999` | `404` | `404 Not Found`; `Insumo não encontrado`. ✅ | Execução local (H2) |
| Parâmetro `ativo` inválido | `GET /setores?ativo=xyz` | `400` | `400 Bad Request`; `Parâmetro ativo inválido`. ✅ | Execução local (H2) |
| Período invertido | `GET /movimentacoes?dataInicio=2026-12-01&dataFim=2026-11-01` | `400` | `400 Bad Request`; `A data de início não pode ser posterior à data de fim`. ✅ | Execução local (H2) |
| CNPJ inválido | `POST /fornecedores` com CNPJ diferente de 14 dígitos | `400` | `400 Bad Request`; `O CNPJ deve conter 14 dígitos`. ✅ | Execução local (H2) |
| Fornecedor inativo | Inativar fornecedor e tentar cadastrar insumo com ele | `409` | `409 Conflict`; `Fornecedor inativo`. ✅ | Execução local (H2) |
| Saída sem setor | `POST /movimentacoes` de SAIDA sem `setorId` | `400` | `400 Bad Request`; `O campo setorId é obrigatório para saída`. ✅ | Execução local (H2) |
| Saída com setor inativo | Inativar setor e tentar SAIDA com ele | `409` | `409 Conflict`; `Setor inativo`. ✅ | Execução local (H2) |
| Unidade inválida | `POST /insumos` com `unidadeMedida=CAIXA` | `400` | `400 Bad Request`; `Requisição inválida`. ✅ | Execução local (H2) |
| UN fracionada | `POST /movimentacoes` de insumo UN com quantidade `1.5` | `400` | `400 Bad Request`; `Para a unidade UN, a quantidade deve ser inteira`. ✅ | Execução local (H2) |
| Validade anterior | ENTRADA com `validade` menor que `dataMovimentacao` | `400` | `400 Bad Request`; `A validade não pode ser anterior à data da movimentação`. ✅ | Execução local (H2) |
| Movimentação imutável | `PUT` ou `DELETE /movimentacoes/{id}` | `405` | `405 Method Not Allowed`; `Método não suportado` nos dois métodos. ✅ | Execução local (H2) |

**Correção aplicada:** o contrato não define endpoints de alteração/exclusão de movimentações
(RN-07 do enunciado); para métodos não suportados, o retorno esperado é `405 Method Not Allowed`.
Como não há mapeamento para `PUT`/`DELETE` em `/api/movimentacoes/{id}`, o Spring lança
`HttpRequestMethodNotSupportedException`. O `GlobalExceptionHandler` agora possui um handler
específico que devolve `405`:

```java
@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
public ResponseEntity<ErroResponse> tratarMetodoNaoSuportado() {
    return resposta(HttpStatus.METHOD_NOT_ALLOWED, "Método não suportado");
}
```

O mesmo tratamento foi aplicado a rota inexistente (`404`), `Content-Type` não suportado (`415`) e
`Accept` não suportado (`406`), evitando que erros do cliente caiam no `500` genérico.

## 7. Resumo

| Indicador | Total | ✅ Atende | ❌ Falha | ⏳ Pendente |
| --- | --- | --- | --- | --- |
| Casos CT01–CT22 | 22 | 22 | 0 | 0 |
| Operações do contrato | 25 | 25 | 0 | 0 |
| Testes negativos adicionais | 12 | 12 | 0 | 0 |
| **Total** | **59** | **59** | **0** | **0** |

**Conclusão:** a API atende aos 22 casos mínimos de aceitação, às 25 operações do contrato e aos 12
testes negativos adicionais, com os status HTTP e os comportamentos previstos. O retorno `405` para
métodos não suportados foi corrigido no `GlobalExceptionHandler`.

## 8. Como reproduzir os testes

1. Inicie o MySQL/MariaDB do XAMPP e a API (`mvnw.cmd spring-boot:run`).
2. Importe `entregaveis/postman/Controle-Bebidas-API.postman_collection.json` no Postman.
3. Execute primeiro `01 - POST /usuarios` (grava `usuarioId`) e `02 - POST /auth/login` (valida as
   credenciais e grava `usuarioMovimentacaoId`, usado nas movimentações).
4. Execute as requisições na ordem sugerida em `entregaveis/Roteiro_Demonstracao.md`.
5. Para cada operação, confira o status e o corpo e salve o print em
   `entregaveis/postman/Evidências/`.
6. Para executar os testes sem MySQL, use a configuração de
   `entregaveis/exemplos/application-test.properties` (H2 em memória, `ddl-auto=create-drop`,
   `spring.sql.init.mode=never`). Copie o modelo para `src/test/resources/application.properties`
   para `mvnw.cmd test` ou informe as propriedades equivalentes ao subir a API.

## 9. Referências

- Contrato Técnico da API REST — Indústria de Bebidas, versão 1.0 (novembro/2026).
- Enunciado do Projeto Integrador — Módulo 2 (novembro/2026).
- Coleção Postman: `entregaveis/postman/Controle-Bebidas-API.postman_collection.json`.
- Prints: `entregaveis/postman/Evidências/`.
- Código-fonte: `entregaveis/codigo fonte`.
