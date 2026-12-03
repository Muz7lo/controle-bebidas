# Relatório de testes — API Controle de Bebidas

## 1. Identificação

| Item | Informação |
| --- | --- |
| Projeto | Projeto Integrador • Indústria de Bebidas |
| Disciplina | Programação de Aplicativos |
| Data da execução | 03/12/2026 |
| Ambiente | Windows 10, JDK 25.0.1, Maven 3.10.1 |
| Framework | Spring Boot 4.2.0 (Spring Web, Spring Data JPA, Spring Security) |
| Banco dos testes | H2 2.5.252 em memória, perfil `test` |
| Banco da execução padrão | MySQL 5.7/8.x (XAMPP) |
| Comando | `mvnw.cmd test` |

## 2. Resumo da execução

```text
Tests run: 23, Failures: 0, Errors: 0, Skipped: 0 -- ApiContratoIntegrationTest
Tests run:  1, Failures: 0, Errors: 0, Skipped: 0 -- ControleBebidasApplicationTests
Tests run:  1, Failures: 0, Errors: 0, Skipped: 0 -- MovimentacaoRollbackIntegrationTest
Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

**Resultado geral: 25 testes aprovados, 0 falhas, 0 erros, 0 ignorados.**

Evidências:

- `evidencias/mvn_test.log` — saída completa do Maven.
- `evidencias/surefire-reports/` — relatórios `.txt` e `.xml` do Surefire.
- `evidencias/resumo_execucao.txt` — resumo extraído da execução.

## 3. Casos de aceitação do contrato (CT01 a CT22)

| Caso | Cenário | Resultado esperado | Resultado observado | Evidência (teste) |
| --- | --- | --- | --- | --- |
| CT01 | Cadastrar usuário válido | 201; senha ausente na resposta | 201; JSON com `id`, `nome`, `login`, `ativo`; sem `senha`; senha curta e campo ausente retornam 400 | `ct01CadastrarUsuarioValido` |
| CT02 | Login duplicado | 409 | 409 com mensagem `Login já cadastrado` | `ct02LoginDuplicado` |
| CT03 | Login correto | 200; JWT válido por 3600 s | 200; `token` não vazio; `tipo=Bearer`; `expiraEm=3600` | `ct03LoginCorreto` |
| CT04 | Login incorreto ou usuário inativo | 401 | 401 para senha errada e para usuário inativado via `DELETE` | `ct04LoginIncorretoOuUsuarioInativo` |
| CT05 | GET protegido sem token | 401 | 401 com `status=401` e `mensagem=Autenticação necessária` | `ct05EndpointProtegidoSemToken` |
| CT06 | Criar setor/fornecedor | 201 e persistência | 201 para ambos; duplicidade de setor/CNPJ retorna 409; CNPJ inválido retorna 400 | `ct06CriarSetorEFornecedor` |
| CT07 | Criar insumo | 201; saldo zero | 201; `quantidadeAtual=0`; `fornecedorId` correto | `ct07CriarInsumoComSaldoZero` |
| CT08 | Listar e pesquisar insumos | 200; pesquisa parcial e ordem alfabética | 200; `?nome=garrafa` retorna 1 item; lista inicia por `Acucar CT` | `ct08PesquisaParcialEOrdenacao` |
| CT09 | Entrada de 100 | Saldo +100; histórico criado | 201; `saldoAnterior=0`, `saldoAtual=100`; `usuarioId` do JWT; `dataRegistro` preenchida | `ct09EntradaAumentaSaldo` |
| CT10 | Saída de 30 | Saldo −30; histórico criado | 201; `saldoAnterior=100`, `saldoAtual=70`; `setorId` correto | `ct10SaidaDiminuiSaldo` |
| CT11 | Saída maior que o saldo | 409; sem efeitos parciais | 409 com mensagem de estoque insuficiente; saldo permanece 70 | `ct11SaidaMaiorQueSaldo` |
| CT12 | Quantidade zero/negativa | 400 | 400 para `0` e `-5`, com mensagem `A quantidade deve ser maior que zero` | `ct12QuantidadeZeroOuNegativa` |
| CT13 | Insumo inativo em movimentação | 409 | 409 com mensagem `Insumo inativo`; insumo permanece `ativo=false` | `ct13InsumoInativoEmMovimentacao` |
| CT14 | Filtrar histórico | Registros correspondentes aos filtros | 200; filtro por `insumoId`, `setorId`, `usuarioId`, `tipo` e período retorna exatamente 1 SAIDA; período inválido retorna 400 | `ct14FiltroHistorico` |
| CT15 | Alertas de estoque | Somente ativos abaixo ou no mínimo | 200; alertas em ordem alfabética; `situacao=CRITICO`; insumo inativo ausente | `ct15AlertasApenasAtivosNoMinimoOuAbaixo` |
| CT16 | Excluir insumo com histórico | 204; `ativo=false`; histórico preservado | 204; consulta por ID retorna `ativo=false`; histórico do insumo permanece com 1 registro | `ct16ExclusaoComHistoricoInativaEPreserva` |
| CT17 | Reativar cadastro por PUT | 200; `ativo=true` | 200; `ativo=true` após `PUT` com `ativo=true` | `ct17ReativacaoPorPut` |
| CT18 | Listagem `?ativo=todos` | Inclui registros inativos | `GET /api/insumos` omite inativo; `?ativo=todos` e `?ativo=false` incluem; `?ativo=invalido` retorna 400 | `ct18ListagemAtivoTodos` |
| CT19 | Falha durante registro de movimentação | Rollback integral | 409/erro sem alterar saldo nem criar histórico; teste dedicado simula falha no repositório de movimentações após alterar o saldo e confirma rollback (saldo 100, histórico inalterado) | `ct19FalhaNaoProduzEfeitosParciais` e `falhaAoGravarHistoricoDesfazAtualizacaoDeSaldo` |
| CT20 | Duas saídas concorrentes com saldo insuficiente | Não gera estoque negativo | Duas requisições simultâneas de 60 com saldo 100: uma retorna 201 e a outra 409; saldo final 40 | `ct20DuasSaidasConcorrentesNaoGeramSaldoNegativo` |
| CT21 | Data operacional futura | 400 | 400 com mensagem `A data da movimentação não pode ser futura` | `ct21DataOperacionalFutura` |
| CT22 | Entrada com lote e validade opcionais | 201; histórico preserva valores | 201; `lote=LOTE-CT` e `validade` retornados conforme enviado | `ct22EntradaComLoteEValidade` |

## 4. Casos complementares de contrato

| Cenário | Resultado esperado | Resultado observado | Evidência |
| --- | --- | --- | --- |
| Excluir setor sem vínculos | Exclusão física; 204; GET posterior 404 | 204; GET 404 | `exclusaoFisicaSemVinculosEInativacaoComVinculos` |
| Excluir fornecedor sem vínculos | Exclusão física; 204; GET posterior 404 | 204; GET 404 | `exclusaoFisicaSemVinculosEInativacaoComVinculos` |
| Excluir fornecedor com insumo vinculado | Inativação lógica; 204; `ativo=false` | 204; GET retorna `ativo=false` | `exclusaoFisicaSemVinculosEInativacaoComVinculos` |
| Excluir setor com movimentação | Inativação lógica; 204; `ativo=false` | 204; GET retorna `ativo=false` | `exclusaoFisicaSemVinculosEInativacaoComVinculos` |
| Excluir usuário | Inativação lógica; 204; consultável por admin; login 401 | 204; GET com token de admin retorna `ativo=false`; login retorna 401 | `exclusaoFisicaSemVinculosEInativacaoComVinculos` |
| Contexto da aplicação | Spring Boot sobe com todas as camadas | Contexto carregado com sucesso | `contextLoads` |

## 5. Detalhes dos testes críticos

### CT19 — rollback real

O teste `falhaAoGravarHistoricoDesfazAtualizacaoDeSaldo` usa `@MockitoSpyBean` no
`MovimentacaoRepository` para lançar `DataIntegrityViolationException` exatamente no `save` do
histórico, depois de o saldo já ter sido alterado em memória. O resultado esperado e observado:

- resposta HTTP de erro (409);
- saldo do insumo restaurado para **100**;
- nenhuma movimentação parcial criada (continua apenas a entrada inicial).

Isso comprova que o `@Transactional` do `MovimentacaoService` desfaz a atualização de saldo
quando a gravação do histórico falha.

### CT20 — concorrência

O teste dispara duas requisições `POST /api/movimentacoes` de SAIDA 60 em paralelo, com saldo 100.
O serviço usa `findByIdForUpdate` com `LockModeType.PESSIMISTIC_WRITE`, serializando o acesso ao
insumo. Resultado observado:

- uma requisição retorna `201`;
- a outra retorna `409`;
- saldo final `40`, nunca negativo.

## 6. Como reproduzir

```bat
cd Programação
mvnw.cmd test
```

Os testes não dependem de MySQL: o perfil `test` usa H2 em memória, `ddl-auto=create-drop` e
`spring.sql.init.mode=never`. Para executar a API com MySQL, use `mvnw.cmd spring-boot:run`.

## 7. Conclusão

A implementação atende aos casos mínimos de aceitação CT01 a CT22 do Contrato Técnico, às regras
de negócio RN-01 a RN-16 e às convenções de exclusão/listagem. Os testes cobrem autenticação,
autorização, validações, transações, concorrência, histórico, alertas e preservação de dados.
