# Coleção Postman — Controle de Bebidas

## Arquivos

| Arquivo | Uso |
| --- | --- |
| `Controle_Bebidas.postman_collection.json` | Coleção com as 26 operações do contrato |
| `Controle_Bebidas.postman_environment.json` | Ambiente local (`baseUrl` e `token`) |

## Como importar

1. Abra o Postman.
2. **Import** → selecione os dois arquivos JSON.
3. Selecione o ambiente **Controle de Bebidas - Local**.
4. Confirme que a API está em execução (`http://localhost:8080/api`).
5. Execute a coleção na ordem das pastas (Collection Runner ou execução manual).

## Credenciais

A requisição de login usa o usuário criado pelo `DataLoader`:

```json
{ "login": "admin", "senha": "admin123" }
```

O script de teste da requisição **02 - POST /api/auth/login** salva o token JWT na variável
`{{token}}`; as demais requisições usam esse token automaticamente.

## Estrutura da coleção

| Pasta | Requisições | Operações do contrato |
| --- | --- | --- |
| 01 - Autenticação e Usuários | 7 | POST /usuarios, POST /auth/login, GET /me, GET /usuarios, GET /usuarios/{id}, PUT /usuarios/{id}, DELETE /usuarios/{id} |
| 02 - Setores | 6 | POST, GET, GET/{id}, PUT, DELETE (com apoio 12a para exclusão sem vínculos) |
| 03 - Fornecedores | 6 | POST, GET, GET/{id}, PUT, DELETE (com apoio 17a) |
| 04 - Insumos | 6 | POST, GET, GET/{id}, PUT, DELETE (com apoio 22a) |
| 05 - Movimentações | 4 | POST ENTRADA, POST SAIDA, GET com filtros, GET/{id} |
| 06 - Alertas | 1 | GET /alertas/estoque |
| 07 - Exclusão com vínculos (opcional) | 3 | DELETE de insumo, fornecedor e setor com histórico |

Total: **33 requisições**, cobrindo as **26 operações** previstas. As requisições de apoio
(`12a`, `17a`, `22a`) criam registros descartáveis para que o `DELETE` possa ser demonstrado
sem interromper o fluxo principal. A pasta 07 é opcional e demonstra a inativação lógica.

## Variáveis

As variáveis são preenchidas automaticamente pelos scripts:

- `token` — JWT retornado no login.
- `usuarioId`, `setorId`, `fornecedorId`, `insumoId`, `movimentacaoId` — IDs criados no fluxo.
- `dataOperacional` — data de ontem, calculada no pre-request da coleção.
- `loginNovo`, `nomeSetor`, `nomeFornecedor`, `cnpjNovo`, `nomeInsumo` — valores únicos gerados
  para permitir executar a coleção mais de uma vez sem conflito de duplicidade.

## Resultados esperados

| Requisição | Status esperado |
| --- | --- |
| Cadastros (`POST`) | `201` |
| Consultas (`GET`) | `200` |
| Atualizações (`PUT`) | `200` |
| Exclusões (`DELETE`) | `204` |
| Login inválido / sem token | `401` |
| Recurso inexistente | `404` |
| Duplicidade / estoque insuficiente / inativo | `409` |
| Validação de entrada | `400` |

## Solução de problemas

- **401 em todas as requisições**: execute primeiro a pasta 01, especialmente o login.
- **409 de duplicidade**: as requisições de criação geram nomes/CNPJ aleatórios; se você alterou
  os scripts, ajuste os valores.
- **404 em `/api/...`**: confirme `baseUrl` no ambiente (`http://localhost:8080`).
- **Erro de conexão**: suba a API com `mvnw.cmd spring-boot:run` e confirme o MySQL/XAMPP.
