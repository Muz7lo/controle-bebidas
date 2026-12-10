# PasswordConfig

- **Pacote:** `br.com.senai.controle_bebidas.config`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/config/PasswordConfig.java`
- **Tipo:** classe de configuração

## Explicação geral

A `PasswordConfig` é o **manual de criptografia de senhas** da API. Ela registra um único
componente: o `PasswordEncoder` baseado em **BCrypt**.

Esse componente é usado em dois momentos:

1. no **cadastro** e na **edição** de usuário, para transformar a senha digitada em um hash antes de
   gravar no banco;
2. no **login**, para comparar a senha digitada com o hash guardado, sem nunca descriptografá-lo.

O BCrypt é lento de propósito: isso dificulta ataques de tentativa e erro. Mesmo que alguém obtenha
o hash, não consegue ler a senha original.

> Antes, essa configuração ficava dentro da `SecurityConfig`, junto com as regras de JWT. Com a
> remoção da autenticação, sobrou apenas o bean do `PasswordEncoder`, que continua sendo necessário.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `config`. |
| 8 | `@Configuration` avisa ao Spring que esta classe contém configurações do sistema. |
| 9 | Começa a classe `PasswordConfig`. |
| 11 | `@Bean` registra o método abaixo como um componente gerenciado pelo Spring. |
| 12 | Declara o método `passwordEncoder()`, que devolve um `PasswordEncoder`. |
| 13 | Cria e devolve um `BCryptPasswordEncoder`, o algoritmo usado para gerar e conferir os hashes. |
| 14 | Fecha o método. |
| 15 | Fecha a classe. |

### Por que não guardar a senha em texto puro?

Porque o banco de dados pode vazar ou ser acessado indevidamente. Com o hash BCrypt, ninguém
consegue descobrir a senha original a partir do que está gravado. O sistema só precisa **conferir**
se a senha digitada gera o mesmo hash — não precisa recuperá-la.
