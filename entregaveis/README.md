# Entregáveis — Controle de Bebidas (API REST)

Pasta com os documentos e artefatos exigidos no **Projeto Integrador — Módulo 2 / Indústria de Bebidas**.

O código-fonte completo está na raiz do repositório (`src/`, `pom.xml`, `mvnw` e `mvnw.cmd`); esta
pasta reúne a documentação, a coleção Postman e o espaço para as evidências.

## Conteúdo

| Arquivo | Descrição |
| --- | --- |
| `Documento_Tecnico.md` | Ferramentas, versões, banco, configurações, arquitetura e regras de negócio. |
| `Relatorio_Testes.md` | Relatório dos casos CT01–CT22 e das 26 operações, com colunas para resultado observado e evidência. |
| `Roteiro_Demonstracao.md` | Roteiro de 15–20 minutos para a apresentação prática, com perguntas prováveis. |
| `PENDENCIAS.md` | Checklist interno de divergências entre o contrato e o código atual. **Não é material de entrega ao professor.** |
| `postman/Controle-Bebidas-API.postman_collection.json` | Coleção Postman 2.1 com as 26 operações do contrato. |
| `evidencias/README.md` | Convenção de nomes dos prints que serão adicionados. |
| `exemplos/application-test.properties` | Modelo de configuração H2 para rodar os testes sem MySQL. |

## Como importar a coleção Postman

1. Abra o Postman.
2. `Import` → selecione `postman/Controle-Bebidas-API.postman_collection.json`.
3. Confirme a variável `baseUrl` (`http://localhost:8080/api`).
4. Suba a API (`mvnw.cmd spring-boot:run`) e o MySQL do XAMPP.
5. Execute a requisição **02 - POST /auth/login** para gravar o token automaticamente.
   O usuário padrão é `admin` / `admin123`, criado pelo `DataLoader`.
6. Execute as demais requisições e salve os prints em `evidencias/`.

> Os usuários do seed (`joao.silva`, `maria.santos`, etc.) estão com hash placeholder no código
> atual. Use o `admin` ou cadastre um usuário novo pela requisição 01.

## Ordem sugerida para gerar as evidências

1. `01 - POST /usuarios` e `02 - POST /auth/login` (token).
2. `08 - POST /setores`, `13 - POST /fornecedores`, `18 - POST /insumos`.
3. `23a - POST /movimentacoes (ENTRADA)` e `23b - POST /movimentacoes (SAÍDA)`.
4. `20 - GET /insumos/{id}` (conferir saldo), `24` e `25` (histórico), `26` (alertas).
5. `06`, `11`, `16` e `21` (PUT/reactivação).
6. `07`, `12`, `17` e `22` (DELETE/inativação).
7. Repita `GET` por ID após os DELETE para evidenciar `ativo=false` (inativação) ou `404` (exclusão física).

> A pasta 5 tem **dois** `POST /movimentacoes` (ENTRADA e SAÍDA) porque o contrato usa o mesmo endpoint para os dois cenários. São 27 requisições que cobrem as 26 operações.

## Variáveis principais da coleção

| Variável | Padrão | Uso |
| --- | --- | --- |
| `baseUrl` | `http://localhost:8080/api` | URL base |
| `token` | vazio | Gravado pelo login |
| `login` / `senha` | `admin` / `admin123` | Usuário do `DataLoader` |
| `usuarioId` | `1` | Sobrescrito pelo POST /usuarios |
| `setorId` | `2` | Sobrescrito pelo POST /setores |
| `fornecedorId` | `3` | Sobrescrito pelo POST /fornecedores |
| `insumoId` | `1` | Sobrescrito pelo POST /insumos |
| `insumoExclusaoId` | `1` | Usado no DELETE de insumo com histórico (seed) |
| `fornecedorInsumoId` | `3` | Fornecedor usado no POST/PUT de insumo |
| `setorSaidaId` | `2` | Setor usado na SAÍDA |
| `dataMovimentacao` | `2026-11-05` | Data operacional (não futura) |
| `validade` | `2027-05-10` | Validade opcional da entrada |

## Evidências

Os prints serão gerados no Postman e salvos em `evidencias/`. Use a convenção descrita em `evidencias/README.md` (por exemplo, `CT01-cadastro-usuario.png`). O relatório já tem os placeholders correspondentes.

## Antes de entregar

Leia `PENDENCIAS.md`. Em resumo, o código atual ainda precisa ser alinhado ao contrato em cinco
pontos principais:

1. `DELETE /{id}` em vez de `PATCH /{id}/inativar`.
2. Exclusão física de setores, fornecedores e insumos quando não houver vínculos.
3. Hashes BCrypt reais nos usuários do seed.
4. `schema.sql` não destrutivo e `data.sql` idempotente.
5. Configuração H2 em `src/test/resources/` para rodar os testes sem MySQL.

O relatório `Relatorio_Testes.md` e os prints em `evidencias/` devem ser preenchidos após a execução
da coleção Postman.
