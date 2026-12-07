# Relatório de Testes — API REST Controle de Bebidas

## 1. Identificação

| Item | Informação |
| --- | --- |
| Projeto | Projeto Integrador — Módulo 2 — Indústria de Bebidas |
| Disciplina | Programação de Aplicativos |
| Equipe | _(preencher com os nomes da equipe)_ |
| Data da execução | _(preencher)_ |
| Ambiente | API local + MySQL/MariaDB do XAMPP + Postman |

## 2. Objetivo

Registrar a execução dos casos mínimos de aceitação **CT01 a CT22** e das **26 operações** do
Contrato Técnico da API REST, com resultado esperado, resultado observado e evidência.

## 3. Ambiente e preparação

- Base URL: `http://localhost:8080/api`
- Autenticação: `POST /auth/login` com `admin` / `admin123` (usuário criado pelo `DataLoader`).
  O token retornado deve ser enviado como `Authorization: Bearer <token>`.
- Os usuários do seed (`joao.silva`, `maria.santos`, etc.) estão com hash placeholder no código
  atual e **não autenticam**; use o `admin` ou cadastre um usuário novo pela operação 01.
- As evidências são prints do Postman salvos em `entregaveis/evidencias/`.
- Preencha a coluna **Resultado observado** com o comportamento real e marque:
  `✅ atende`, `❌ falha` ou `⏳ pendente`.

> **Atenção:** no estado atual do código os controllers expõem `PATCH /{id}/inativar`, mas o
> contrato exige `DELETE /{id}`. Os casos que dependem de DELETE (operações 07, 12, 17 e 22 e o
> CT16) só serão aprovados depois do alinhamento descrito em `PENDENCIAS.md`.

## 4. Casos mínimos de aceitação (CT01–CT22)

| Caso | Entrada / situação | Resultado esperado | Resultado observado | Evidência |
| --- | --- | --- | --- | --- |
| **CT01** | `POST /usuarios` com nome, login e senha válidos | `201`; corpo sem `senha`/hash; `ativo=true` | ⏳ | `CT01-cadastro-usuario.png` |
| **CT02** | Repetir o `POST /usuarios` com o mesmo login | `409` com mensagem de login já cadastrado | ⏳ | `CT02-login-duplicado.png` |
| **CT03** | `POST /auth/login` com credenciais corretas | `200`; `token` JWT, `tipo=Bearer`, `expiraEm=3600` | ⏳ | `CT03-login-jwt.png` |
| **CT04** | Login com senha errada e login com usuário inativo | `401` em ambos | ⏳ | `CT04-login-invalido.png` |
| **CT05** | `GET /usuarios` ou outro endpoint protegido sem `Authorization` | `401` | ⏳ | `CT05-sem-token.png` |
| **CT06** | `POST /setores` e `POST /fornecedores` válidos; depois `GET` por ID | `201` nos cadastros e `200` nas consultas; registros persistidos | ⏳ | `CT06-cadastro-setor-fornecedor.png` |
| **CT07** | `POST /insumos` sem enviar `quantidadeAtual` | `201`; `quantidadeAtual=0` | ⏳ | `CT07-cadastro-insumo-saldo-zero.png` |
| **CT08** | `GET /insumos?nome=garrafa&ativo=todos` | `200`; busca parcial, sem diferenciar maiúsculas; ordem alfabética | ⏳ | `CT08-pesquisa-insumos.png` |
| **CT09** | `POST /movimentacoes` com `tipo=ENTRADA` e quantidade 1000 | `201`; `saldoAtual = saldoAnterior + 1000`; histórico criado | ⏳ | `CT09-entrada-saldo.png` |
| **CT10** | `POST /movimentacoes` com `tipo=SAIDA`, setor ativo e quantidade 300 | `201`; `saldoAtual = saldoAnterior - 300`; histórico criado | ⏳ | `CT10-saida-saldo.png` |
| **CT11** | `POST /movimentacoes` de SAIDA com quantidade maior que o saldo | `409`; saldo inalterado e nenhum histórico criado | ⏳ | `CT11-saida-insuficiente.png` |
| **CT12** | `POST /movimentacoes` com quantidade `0` e depois com quantidade negativa | `400` nas duas tentativas | ⏳ | `CT12-quantidade-invalida.png` |
| **CT13** | Inativar um insumo por PUT (`ativo=false`) e tentar movimentá-lo | `409` com mensagem de insumo inativo | ⏳ | `CT13-insumo-inativo.png` |
| **CT14** | `GET /movimentacoes?insumoId=...&tipo=SAIDA&dataInicio=2026-11-01&dataFim=2026-11-30` | `200`; somente registros que atendem aos filtros; ordem `dataRegistro DESC, id DESC` | ⏳ | `CT14-filtro-historico.png` |
| **CT15** | `GET /alertas/estoque` | `200`; somente insumos ativos com `quantidadeAtual <= estoqueMinimo`; ordem por nome; `situacao=CRITICO`; `[]` se não houver críticos | ⏳ | `CT15-alertas.png` |
| **CT16** | `DELETE /insumos/1` (insumo do seed com histórico) e depois `GET /insumos/1` e `GET /movimentacoes?insumoId=1` | `204`; `GET` retorna `ativo=false`; histórico continua acessível | ⏳ | `CT16-exclusao-com-historico.png` |
| **CT17** | `PUT` de um cadastro inativo com `ativo=true` | `200`; `ativo=true`; registro reativado | ⏳ | `CT17-reativacao.png` |
| **CT18** | `GET /setores?ativo=todos` (ou outro cadastro) após inativar um registro | `200`; a lista inclui o registro com `ativo=false` | ⏳ | `CT18-listagem-todos.png` |
| **CT19** | Provocar falha de negócio (SAIDA maior que o saldo) e conferir saldo/histórico | Rollback integral: saldo igual ao anterior e nenhum registro novo em `/movimentacoes` | ⏳ | `CT19-rollback.png` |
| **CT20** | Com saldo 100, disparar duas SAIDA de 80 simultaneamente | Uma requisição `201` e a outra `409`; saldo final 20; estoque nunca negativo | ⏳ | `CT20-concorrencia.png` |
| **CT21** | `POST /movimentacoes` com `dataMovimentacao` futura (ex.: `2030-01-01`) | `400` com mensagem de data futura | ⏳ | `CT21-data-futura.png` |
| **CT22** | `POST /movimentacoes` de ENTRADA com `lote` e `validade` válidos | `201`; os dois campos são preservados no histórico | ⏳ | `CT22-lote-validade.png` |

### Observações de execução dos casos

- **CT02:** a coleção gera um login único no request 01. Para o CT02, envie o mesmo corpo duas
  vezes (ou reuse um login já existente) e registre o `409` da segunda chamada.
- **CT11 / CT19:** antes da tentativa, anote o saldo e a quantidade de movimentações; depois do
  `409`, repita os GETs e compare. O CT19 é a evidência de que o CT11 não produziu efeitos parciais.
- **CT13:** use `PUT /insumos/{id}` com `ativo=false` para inativar; ao final, reative com
  `ativo=true` para não interferir nos demais casos.
- **CT16:** o insumo 1 do seed já possui movimentações; por isso o DELETE deve inativá-lo, e não
  apagá-lo fisicamente.
- **CT20:** execute duas instâncias do request de SAIDA ao mesmo tempo (Collection Runner com duas
  iterações ou duas abas do Postman). Registre os dois status e o saldo final.

## 5. Cobertura das 26 operações

| # | Método | Rota | Request da coleção | Status esperado | Status observado | Evidência |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | POST | `/api/usuarios` | 01 | `201` | ⏳ | `OP01-post-usuarios.png` |
| 2 | POST | `/api/auth/login` | 02 | `200` | ⏳ | `OP02-post-login.png` |
| 3 | GET | `/api/usuarios/me` | 03 | `200` | ⏳ | `OP03-get-me.png` |
| 4 | GET | `/api/usuarios` | 04 | `200` | ⏳ | `OP04-get-usuarios.png` |
| 5 | GET | `/api/usuarios/{id}` | 05 | `200` | ⏳ | `OP05-get-usuario-id.png` |
| 6 | PUT | `/api/usuarios/{id}` | 06 | `200` | ⏳ | `OP06-put-usuario.png` |
| 7 | DELETE | `/api/usuarios/{id}` | 07 | `204` | ⏳ | `OP07-delete-usuario.png` |
| 8 | POST | `/api/setores` | 08 | `201` | ⏳ | `OP08-post-setores.png` |
| 9 | GET | `/api/setores` | 09 | `200` | ⏳ | `OP09-get-setores.png` |
| 10 | GET | `/api/setores/{id}` | 10 | `200` | ⏳ | `OP10-get-setor-id.png` |
| 11 | PUT | `/api/setores/{id}` | 11 | `200` | ⏳ | `OP11-put-setor.png` |
| 12 | DELETE | `/api/setores/{id}` | 12 | `204` | ⏳ | `OP12-delete-setor.png` |
| 13 | POST | `/api/fornecedores` | 13 | `201` | ⏳ | `OP13-post-fornecedores.png` |
| 14 | GET | `/api/fornecedores` | 14 | `200` | ⏳ | `OP14-get-fornecedores.png` |
| 15 | GET | `/api/fornecedores/{id}` | 15 | `200` | ⏳ | `OP15-get-fornecedor-id.png` |
| 16 | PUT | `/api/fornecedores/{id}` | 16 | `200` | ⏳ | `OP16-put-fornecedor.png` |
| 17 | DELETE | `/api/fornecedores/{id}` | 17 | `204` | ⏳ | `OP17-delete-fornecedor.png` |
| 18 | POST | `/api/insumos` | 18 | `201` | ⏳ | `OP18-post-insumos.png` |
| 19 | GET | `/api/insumos` | 19 | `200` | ⏳ | `OP19-get-insumos.png` |
| 20 | GET | `/api/insumos/{id}` | 20 | `200` | ⏳ | `OP20-get-insumo-id.png` |
| 21 | PUT | `/api/insumos/{id}` | 21 | `200` | ⏳ | `OP21-put-insumo.png` |
| 22 | DELETE | `/api/insumos/{id}` | 22 | `204` | ⏳ | `OP22-delete-insumo.png` |
| 23 | POST | `/api/movimentacoes` | 23a (ENTRADA) e 23b (SAÍDA) | `201` | ⏳ | `OP23a-entrada.png` e `OP23b-saida.png` |
| 24 | GET | `/api/movimentacoes` | 24 | `200` | ⏳ | `OP24-get-movimentacoes.png` |
| 25 | GET | `/api/movimentacoes/{id}` | 25 | `200` | ⏳ | `OP25-get-movimentacao-id.png` |
| 26 | GET | `/api/alertas/estoque` | 26 | `200` | ⏳ | `OP26-get-alertas.png` |

> A operação 23 aparece duas vezes na coleção (23a e 23b) porque o contrato usa o mesmo endpoint
> para ENTRADA e SAÍDA. São 27 requisições que cobrem as 26 operações.

## 6. Testes negativos complementares

| Teste | Requisição / alteração | Resultado esperado | Resultado observado | Evidência |
| --- | --- | --- | --- | --- |
| Token inválido | `GET /usuarios` com token adulterado | `401` | ⏳ | `NEG-token-invalido.png` |
| Recurso inexistente | `GET /insumos/999999` | `404` | ⏳ | `NEG-404.png` |
| Parâmetro `ativo` inválido | `GET /setores?ativo=xyz` | `400` | ⏳ | `NEG-ativo-invalido.png` |
| Período invertido | `GET /movimentacoes?dataInicio=2026-12-01&dataFim=2026-11-01` | `400` | ⏳ | `NEG-periodo-invalido.png` |
| CNPJ inválido | `POST /fornecedores` com CNPJ diferente de 14 dígitos | `400` | ⏳ | `NEG-cnpj-invalido.png` |
| Fornecedor inativo | Inativar fornecedor e tentar cadastrar insumo com ele | `409` | ⏳ | `NEG-fornecedor-inativo.png` |
| Saída sem setor | `POST /movimentacoes` de SAIDA sem `setorId` | `400` | ⏳ | `NEG-saida-sem-setor.png` |
| Saída com setor inativo | Inativar setor e tentar SAIDA com ele | `409` | ⏳ | `NEG-setor-inativo.png` |
| Unidade inválida | `POST /insumos` com `unidadeMedida=CAIXA` | `400` | ⏳ | `NEG-unidade-invalida.png` |
| UN fracionada | `POST /movimentacoes` de insumo UN com quantidade `1.5` | `400` | ⏳ | `NEG-un-fracionada.png` |
| Validade anterior | ENTRADA com `validade` menor que `dataMovimentacao` | `400` | ⏳ | `NEG-validade-invalida.png` |
| Movimentação imutável | `PUT` ou `DELETE /movimentacoes/{id}` | `405` | ⏳ | `NEG-movimentacao-imutavel.png` |

## 7. Resumo

| Indicador | Total | ✅ Atende | ❌ Falha | ⏳ Pendente |
| --- | --- | --- | --- | --- |
| Casos CT01–CT22 | 22 | 0 | 0 | 22 |
| Operações do contrato | 26 | 0 | 0 | 26 |
| Testes negativos complementares | 12 | 0 | 0 | 12 |

**Conclusão:** _(preencher após a execução, informando se todos os casos passaram, quais falharam e
qual foi a correção aplicada.)_

## 8. Como preencher este relatório

1. Suba o MySQL do XAMPP e a API (`mvnw.cmd spring-boot:run`).
2. Importe `postman/Controle-Bebidas-API.postman_collection.json` no Postman.
3. Execute primeiro `01 - POST /usuarios` e `02 - POST /auth/login` para gravar as variáveis.
4. Execute as requisições na ordem sugerida em `entregaveis/README.md`.
5. Para cada caso, tire um print mostrando método, URL, status HTTP e corpo da resposta.
6. Salve o print em `entregaveis/evidencias/` com o nome indicado na tabela.
7. Substitua `⏳` por `✅` ou `❌` e descreva o resultado observado.
8. Se um caso falhar, registre a causa em `PENDENCIAS.md` ou na conclusão.

## 9. Referências

- Contrato Técnico da API REST — Indústria de Bebidas, versão 1.0 (novembro/2026).
- Enunciado do Projeto Integrador — Módulo 2 (novembro/2026).
- Coleção Postman: `entregaveis/postman/Controle-Bebidas-API.postman_collection.json`.
