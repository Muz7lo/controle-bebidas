# DataLoader

- **Pacote:** `br.com.senai.controle_bebidas.util`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/util/DataLoader.java`
- **Tipo:** componente de inicialização (roda uma vez quando o sistema liga)

## Explicação geral

O `DataLoader` é o responsável por **criar o usuário administrador padrão** na primeira vez que
o sistema é iniciado.

Sem ele, ninguém conseguiria entrar no sistema: o login exige um usuário cadastrado, e para
cadastrar um usuário é preciso entrar no sistema. O `DataLoader` resolve esse "ovo e a galinha"
criando automaticamente a conta:

- nome: **Administrador**
- login: **admin**
- senha: **admin123** (gravada criptografada)

Antes de criar, ele verifica se o usuário `admin` já existe. Se existir, não faz nada — assim o
sistema não recria a conta nem sobrescreve uma senha alterada depois.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `util`. |
| 9 | `@Component` avisa ao Spring: "cuide desta classe, crie uma instância dela automaticamente quando o sistema iniciar". |
| 10 | Declara a classe `DataLoader` e diz que ela **implementa** `CommandLineRunner` — uma interface que o Spring executa uma única vez, logo após a aplicação subir. |
| 12 | Cria um campo `final` para guardar o repositório de usuários (a ferramenta que salva e consulta usuários no banco). `final` significa que ele nunca será trocado depois de definido. |
| 13 | Cria um campo `final` para o `PasswordEncoder`, a ferramenta que transforma a senha em código criptografado. |
| 15–19 | **Construtor** da classe: recebe os dois itens acima e os guarda nos campos. O Spring entrega esses objetos automaticamente (isso se chama *injeção de dependência*). |
| 21 | `@Override` indica que o método abaixo está sobrescrevendo um método definido na interface `CommandLineRunner`. |
| 22 | Declara o método `run`, que o Spring chama sozinho quando a aplicação termina de iniciar. |
| 23 | Pergunta ao repositório: "já existe alguém com o login `admin`?". O `!` inverte a resposta, então o bloco abaixo só roda se **não** existir. |
| 24 | Cria um novo objeto `Usuario` vazio. |
| 25 | Define o nome como "Administrador". |
| 26 | Define o login como "admin". |
| 27 | Define a senha como `admin123`, mas antes passa pelo `passwordEncoder.encode(...)`, que a criptografa. Guardar a senha em texto puro seria uma falha de segurança. |
| 28 | Marca a conta como ativa, permitindo o login. |
| 29 | Manda o repositório **salvar** o usuário no banco de dados. |
| 30 | Fecha o `if` — se o admin já existia, nada é feito. |
| 31 | Fecha o método `run`. |
| 32 | Fecha a classe. |

### Aviso de segurança

A senha `admin123` é apenas para o primeiro acesso em ambiente de estudo/desenvolvimento. Em um
sistema real, ela deve ser trocada imediatamente após o primeiro login.
