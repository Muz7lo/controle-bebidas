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

Por padrão usa H2 em arquivo (`./data/controle-bebidas`), sem instalação extra. Para usar MySQL,
defina as variáveis de ambiente antes de iniciar:

```text
DB_URL=jdbc:mysql://localhost:3306/controle_bebidas?createDatabaseIfNotExist=true&serverTimezone=America/Bahia
DB_USER=root
DB_PASSWORD=sua_senha
```

O esquema é criado/atualizado pelo Hibernate (`ddl-auto=update`).

## Autenticação

`POST /api/usuarios` e `POST /api/auth/login` são públicos. Os demais endpoints exigem
`Authorization: Bearer <JWT>`. O token expira em 3600 segundos.

Exemplo:

```bash
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nome":"João Silva","login":"joao.silva","senha":"Senha123"}'

curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"joao.silva","senha":"Senha123"}'
```

## Endpoints

| Método | Rota |
| --- | --- |
| POST | `/api/usuarios` |
| POST | `/api/auth/login` |
| GET | `/api/usuarios/me` |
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
