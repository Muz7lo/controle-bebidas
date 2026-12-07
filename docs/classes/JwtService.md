# JwtService

- **Pacote:** `br.com.senai.controle_bebidas.security`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/security/JwtService.java`
- **Tipo:** serviço de segurança (cria e lê tokens JWT)

## Explicação geral

O `JwtService` é o **emissor e o leitor de crachás** do sistema. Ele faz duas coisas:

1. **Gerar** um token JWT quando o usuário faz login com sucesso;
2. **Ler** um token recebido e descobrir a qual usuário ele pertence.

**JWT** (*JSON Web Token*) é um código longo em texto, dividido em três partes separadas por
pontos. Ele carrega informações (como o número e o login do usuário) e uma **assinatura digital**
feita com uma chave secreta. Se alguém tentar alterar o conteúdo, a assinatura deixa de bater e o
token é recusado.

É como um **ingresso com selo de autenticidade**: qualquer pessoa consegue ler o que está escrito,
mas ninguém consegue falsificar o selo sem ter a chave.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `security`. |
| 15 | `@Service` avisa ao Spring que esta classe contém uma regra de serviço e deve ser gerenciada por ele (podendo ser injetada em outras classes). |
| 16 | Começa a classe `JwtService`. |
| 18 | `@Value("${jwt.secret}")` pega o valor da propriedade `jwt.secret` do arquivo de configuração e o coloca no campo abaixo. É a chave secreta usada para assinar os tokens. |
| 19 | Cria o campo `secret` (texto) que guarda essa chave. |
| 21 | `@Value("${jwt.expiration:3600}")` pega a propriedade `jwt.expiration`; o `:3600` significa "se não estiver configurada, use 3600" (segundos). |
| 22 | Cria o campo `expiration` (número inteiro longo) com o tempo de validade do token. |
| 24 | Começa o método `gerarToken`, que recebe um usuário e devolve o token em texto. |
| 25 | Guarda em `agora` o instante atual. |
| 26 | `Jwts.builder()` começa a montar o token, encadeando as instruções abaixo (cada linha adiciona algo). |
| 27 | `.subject(...)` define o "assunto" do token: aqui, o **id do usuário** convertido para texto. É o dado que identifica de quem é o crachá. |
| 28 | `.claim("login", ...)` acrescenta uma informação extra ao token: o login do usuário. |
| 29 | `.issuedAt(...)` registra o momento em que o token foi emitido. |
| 30 | `.expiration(...)` define quando o token vence: o instante atual **mais** o tempo de validade. |
| 31 | `.signWith(chave())` assina o token com a chave secreta, garantindo que ninguém possa falsificá-lo. |
| 32 | `.compact()` monta o texto final do token (as três partes separadas por pontos). |
| 33 | Fecha o método. |
| 35 | Começa o método `extrairUsuarioId`, que recebe o token e devolve o id do usuário. |
| 36–40 | `Jwts.parser()` começa a leitura: `verifyWith(chave())` confere a assinatura com a mesma chave secreta, `build()` finaliza o leitor, `parseSignedClaims(token)` decodifica o token e `getPayload()` entrega as informações de dentro dele. O resultado vai para `claims`. |
| 41 | Pega o "assunto" do token (o id do usuário), converte para número e devolve. |
| 42 | Fecha o método. |
| 44–46 | `getExpiration()`: devolve o tempo de validade configurado, para ser informado na resposta do login. |
| 48 | Começa o método **privado** `chave()`, que transforma o texto secreto em uma chave criptográfica utilizável. |
| 49 | `Keys.hmacShaKeyFor(...)` cria essa chave a partir dos bytes do texto secreto, no padrão UTF-8. |
| 50 | Fecha o método. |
| 51 | Fecha a classe. |

### O que acontece se alguém adulterar o token?

O `parseSignedClaims` (linha 39) recalcula a assinatura e compara com a que veio no token. Se
alguém mudar o id do usuário para "1" (administrador, por exemplo), a assinatura não baterá e o
método lançará uma exceção. O `JwtAuthenticationFilter` captura esse erro e trata o pedido como
não autenticado.

### Sobre a chave secreta

A chave **não** deve ficar escrita no código-fonte. Aqui ela vem do arquivo de configuração
(`application.properties`). Em produção, o ideal é mantê-la em variável de ambiente ou em um
cofre de segredos, e usar uma chave longa e aleatória.
