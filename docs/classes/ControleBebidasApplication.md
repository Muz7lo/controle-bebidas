# ControleBebidasApplication

- **Pacote:** `br.com.senai.controle_bebidas`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/ControleBebidasApplication.java`
- **Tipo:** classe principal (ponto de partida do sistema)

## Explicação geral

Esta é a **classe que liga o sistema**. Todo programa Java começa a executar por um método
chamado `main`, e é aqui que ele está.

Quando alguém digita o comando para iniciar a API, o Java chama este `main`. Ele pede ao Spring
Boot (o framework usado no projeto) para:

1. ler as configurações;
2. encontrar todas as classes do sistema (controllers, services, repositórios...);
3. conectar ao banco de dados;
4. subir o servidor web na porta 8080.

A partir daí, a API fica disponível para receber pedidos em `http://localhost:8080/api`.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote principal do projeto. |
| 6 | `@SpringBootApplication` é a anotação que "liga" o Spring Boot. Ela reúne três configurações: marca esta como classe de configuração, habilita a descoberta automática de componentes e ativa as configurações automáticas do framework. |
| 7 | Declara a classe `ControleBebidasApplication`, que contém o ponto de partida. |
| 9 | `public static void main(String[] args)` é o método que o Java executa primeiro quando o programa inicia. `String[] args` permite passar parâmetros pela linha de comando (aqui não são usados). |
| 10 | `SpringApplication.run(...)` inicia a aplicação: cria o servidor web, conecta ao banco e prepara todas as classes. |
| 11 | Fecha o método `main`. |
| 13 | Fecha a classe. |

### O que significa "API REST"?

É um serviço que responde a pedidos feitos por outros programas (como um site ou um aplicativo)
usando a internet. Cada pedido tem um endereço (ex.: `GET /api/insumos`) e uma resposta em
formato JSON — um texto organizado em pares de "nome: valor", fácil de ser lido por máquinas.
