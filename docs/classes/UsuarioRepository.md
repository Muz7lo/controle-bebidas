# UsuarioRepository

- **Pacote:** `br.com.senai.controle_bebidas.repository`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/repository/UsuarioRepository.java`
- **Tipo:** repositório (camada de acesso ao banco de dados)

## Explicação geral

O `UsuarioRepository` é a **porta de acesso à tabela `usuarios`**. Ele é usado principalmente em
dois momentos:

1. **No login**: para procurar o usuário pelo nome de acesso e conferir a senha;
2. **No cadastro/edição**: para listar usuários, verificar logins repetidos e ativar/desativar
   contas.

Herdando de `JpaRepository`, já vem com salvar, buscar por id, listar todos e apagar. Os métodos
abaixo são consultas específicas, geradas automaticamente pelo Spring a partir do nome.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a interface pertence ao pacote `repository`. |
| 9 | Declara a interface `UsuarioRepository` herdando de `JpaRepository<Usuario, Long>`: operações prontas para `Usuario`, identificado por `Long`. |
| 11 | `findByLogin`: procura um usuário pelo login. Devolve um `Optional<Usuario>`, um "pacote" que pode conter o usuário ou estar vazio se não existir. É usado no momento do login. |
| 13 | `existsByLogin`: responde `true`/`false` se aquele login já está cadastrado. Serve para bloquear logins duplicados e para o `DataLoader` não recriar o admin. |
| 15 | `findByAtivoOrderByIdAsc`: lista usuários filtrando por situação (ativos ou bloqueados), em ordem de cadastro. |
| 17 | `findAllByOrderByIdAsc`: lista **todos** os usuários em ordem de cadastro. |
| 18 | Fecha a interface. |

### Por que `Optional` em vez de devolver o usuário direto?

Porque o usuário pode **não existir**. Devolver `null` em Java é perigoso: se alguém esquecer de
verificar, o programa quebra. O `Optional` obriga quem chama a tratar os dois casos: "achei" ou
"não achei". É como um envelope lacrado que só pode ser aberto depois de confirmar que tem
conteúdo.
