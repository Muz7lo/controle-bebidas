# FornecedorResponseDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/FornecedorResponseDTO.java`
- **Tipo:** DTO de saída (dados que o sistema **devolve** ao usuário)

## Explicação geral

Este é o **formato de resposta** para consultas de fornecedores. Ele contém tudo o que o usuário
precisa saber sobre uma empresa fornecedora: identificador, nome, CNPJ, telefone e situação.

É praticamente igual à classe `Fornecedor` do banco, mas existe separado por uma questão de
**controle**: a API decide exatamente o que expõe, e mudanças internas no banco não alteram
automaticamente o contrato com quem consome a API.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `FornecedorResponseDTO`. |
| 5 | `id`: o número de identificação do fornecedor. |
| 6 | `nome`: o nome da empresa. |
| 7 | `cnpj`: o CNPJ (guardado apenas com números). |
| 8 | `telefone`: o telefone de contato. |
| 9 | `ativo`: se o fornecedor está ativo ou desativado. |
| 11–12 | **Construtor vazio**: permite criar o objeto e preencher os campos aos poucos. |
| 14–16 | `getId()`: devolve o identificador. |
| 18–20 | `setId(...)`: grava o identificador. |
| 22–24 | `getNome()`: devolve o nome. |
| 26–28 | `setNome(...)`: grava o nome. |
| 30–32 | `getCnpj()`: devolve o CNPJ. |
| 34–36 | `setCnpj(...)`: grava o CNPJ. |
| 38–40 | `getTelefone()`: devolve o telefone. |
| 42–44 | `setTelefone(...)`: grava o telefone. |
| 46–48 | `getAtivo()`: devolve a situação. |
| 50–52 | `setAtivo(...)`: grava a situação. |
| 53 | Fecha a classe. |

### Exemplo de resposta

```json
{
  "id": 3,
  "nome": "Distribuidora Bebidas Sul Ltda",
  "cnpj": "12345678000190",
  "telefone": "(11) 3456-7890",
  "ativo": true
}
```

### Por que o CNPJ vem sem pontuação?

Porque a pontuação é apenas uma **forma de exibir**. Guardar só os números evita inconsistências
(com ponto, sem ponto, com barra...) e facilita comparações e buscas. Quem exibe pode formatar o
texto como quiser.
