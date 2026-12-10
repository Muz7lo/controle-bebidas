# Controle de Bebidas — API REST

API REST em Java/Spring Boot para controle de estoque de insumos de uma indústria de bebidas.

## Executar

```bash
./mvnw spring-boot:run
```

No Windows:

```bat
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080/api`.

Por padrão conecta ao MySQL/MariaDB do XAMPP em `localhost:3306/industria_bebidas` (usuário `root`,
sem senha). O banco é criado pelo `CREATE DATABASE` do script `schema.sql`. Para outra instalação,
altere `spring.datasource.url`, `spring.datasource.username` e `spring.datasource.password` em
`src/main/resources/application.properties`.

O schema e os dados de demonstração ficam em `src/main/resources/db/` e são aplicados na
inicialização. **Atenção:** o `schema.sql` atual recria as tabelas com `DROP TABLE` a cada
inicialização, portanto os dados voltam ao estado do seed quando a API reinicia.

Para rodar os testes sem MySQL, copie `entregaveis/exemplos/application-test.properties` para
`src/test/resources/application.properties` e execute `mvnw.cmd test`.

Os usuários do seed (`joao.silva`, `maria.santos`, etc.) usam a senha `admin123` nesta versão de
demonstração/desenvolvimento. Para o login, use `joao.silva` / `admin123` (usuário do seed) ou
cadastre um usuário novo pela API.

## Login e autenticação

Esta versão **não exige autenticação**: todos os endpoints são públicos e não há token JWT.

`POST /api/auth/login` continua disponível apenas para validar login/senha e devolver os dados do
usuário (`200`), ou `401` para credenciais inválidas. O endpoint `GET /api/usuarios/me` foi removido
junto com a autenticação.

Como não há usuário autenticado, o `POST /api/movimentacoes` recebe o campo obrigatório `usuarioId`
no corpo da requisição. O usuário precisa existir e estar ativo.

Exemplos:

```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nome":"João Exemplo","login":"joao.exemplo","senha":"Senha123"}'

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"joao.silva","senha":"admin123"}'

curl -X POST http://localhost:8080/api/movimentacoes \
  -H "Content-Type: application/json" \
  -d '{"insumoId":1,"tipo":"ENTRADA","quantidade":100,"usuarioId":1,"dataMovimentacao":"2026-12-08"}'
```

## Endpoints

| Método | Rota |
| --- | --- |
| POST | `/api/usuarios` |
| POST | `/api/auth/login` |
| GET | `/api/usuarios` |
| GET | `/api/usuarios/{id}` |
| PUT | `/api/usuarios/{id}` |
| DELETE | `/api/usuarios/{id}` |
| POST | `/api/setores` |
| GET | `/api/setores` |
| GET | `/api/setores/{id}` |
| PUT | `/api/setores/{id}` |
| DELETE | `/api/setores/{id}` |
| POST | `/api/fornecedores` |
| GET | `/api/fornecedores` |
| GET | `/api/fornecedores/{id}` |
| PUT | `/api/fornecedores/{id}` |
| DELETE | `/api/fornecedores/{id}` |
| POST | `/api/insumos` |
| GET | `/api/insumos` |
| GET | `/api/insumos/{id}` |
| PUT | `/api/insumos/{id}` |
| DELETE | `/api/insumos/{id}` |
| POST | `/api/movimentacoes` |
| GET | `/api/movimentacoes` |
| GET | `/api/movimentacoes/{id}` |
| GET | `/api/alertas/estoque` |

Listagens de cadastros aceitam `?ativo=true|false|todos`. Insumos também aceitam `?nome=`.
Movimentações aceitam `insumoId`, `setorId`, `usuarioId`, `tipo`, `dataInicio` e `dataFim`.
