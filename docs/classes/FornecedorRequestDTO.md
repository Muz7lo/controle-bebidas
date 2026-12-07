# FornecedorRequestDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/FornecedorRequestDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **criar** um fornecedor)

## Explicação geral

Este DTO é o **formulário de cadastro de um novo fornecedor**. Ele carrega apenas as três
informações que quem usa a API precisa digitar: **nome**, **CNPJ** e **telefone**.

Ficam de fora, de propósito:

- o `id` — o banco cria sozinho;
- o `ativo` — todo fornecedor novo nasce ativo.

O telefone é opcional. O CNPJ é obrigatório e precisa ter 14 dígitos (a validação acontece na
camada de serviço, usando a classe `Validacao`).

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `FornecedorRequestDTO`. |
| 5 | Cria o campo `nome` (texto): o nome da empresa fornecedora. |
| 6 | Cria o campo `cnpj` (texto): o CNPJ da empresa. |
| 7 | Cria o campo `telefone` (texto): o telefone de contato (opcional). |
| 9–10 | **Construtor vazio**: permite criar o objeto em branco para o JSON ser preenchido nele. |
| 12–14 | `getNome()`: devolve o nome informado. |
| 16–18 | `setNome(...)`: grava o nome informado. |
| 20–22 | `getCnpj()`: devolve o CNPJ informado. |
| 24–26 | `setCnpj(...)`: grava o CNPJ informado. |
| 28–30 | `getTelefone()`: devolve o telefone informado. |
| 32–34 | `setTelefone(...)`: grava o telefone informado. |
| 35 | Fecha a classe. |

### Exemplo de JSON aceito

```json
{
  "nome": "Distribuidora Bebidas Sul Ltda",
  "cnpj": "12.345.678/0001-90",
  "telefone": "(11) 3456-7890"
}
```

Na validação, o CNPJ é limpo e vira `12345678000190` — só os 14 números são guardados.
