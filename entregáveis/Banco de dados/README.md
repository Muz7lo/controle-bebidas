# Banco de dados — Indústria de Bebidas

## Arquivos

| Arquivo | Conteúdo |
| --- | --- |
| `schema.sql` | Criação do banco `industria_bebidas`, tabelas, chaves, restrições e índices |
| `data.sql` | Carga de demonstração (usuários, setores, fornecedores, insumos e movimentações) |

Os mesmos arquivos estão em `Programação/src/main/resources/db/` e são executados automaticamente
pela aplicação na inicialização (`spring.sql.init.mode=always`).

## Execução manual (MySQL/XAMPP)

```bat
mysql -u root < schema.sql
mysql -u root industria_bebidas < data.sql
```

Ou abra os arquivos no phpMyAdmin e execute nesta ordem: primeiro `schema.sql`, depois `data.sql`.

## Atenção

O `schema.sql` é **didático**: ele executa `DROP TABLE IF EXISTS` antes de criar as tabelas.
Isso garante uma carga limpa a cada inicialização da aplicação, mas **apaga os dados anteriores**.
Para uso em produção, remova os `DROP` e controle as migrações com Flyway ou Liquibase.

## Modelo

O modelo possui cinco tabelas:

- `usuarios` — autenticação e identificação do responsável pela movimentação.
- `setores` — setores solicitantes das saídas.
- `fornecedores` — fornecedor principal de cada insumo.
- `insumos` — cadastro e saldo atual dos materiais.
- `movimentacoes` — histórico imutável de entradas e saídas, com saldos anterior e posterior.

Relacionamentos:

- `fornecedores (1) ── (N) insumos`
- `insumos (1) ── (N) movimentacoes`
- `usuarios (1) ── (N) movimentacoes`
- `setores (1) ── (N) movimentacoes` (opcional; obrigatório apenas em saídas)

Detalhes completos em `../Modelagem/DER.md` e `../Modelagem/Dicionario_de_Dados.md`.

## Credenciais da carga

Todos os usuários da carga usam a senha `Senha123` (hash BCrypt armazenado em `data.sql`).
O `DataLoader` da aplicação também cria o usuário `admin` com senha `admin123`.
