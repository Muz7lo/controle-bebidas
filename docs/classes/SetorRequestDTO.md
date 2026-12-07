# SetorRequestDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/SetorRequestDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **criar** um setor)

## Explicação geral

Este DTO é o **formulário de cadastro de um setor** da fábrica. Ele carrega só duas informações:

- **nome** — obrigatório, o nome do setor (ex.: "Envase");
- **descricao** — opcional, uma explicação do que o setor faz.

O `id` fica de fora porque o banco gera. O `ativo` também fica de fora porque todo setor novo já
é criado como ativo.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `SetorRequestDTO`. |
| 5 | Cria o campo `nome` (texto): o nome do setor. |
| 6 | Cria o campo `descricao` (texto): a explicação sobre o setor (opcional). |
| 8–9 | **Construtor vazio**: permite criar o objeto em branco para o JSON ser preenchido nele. |
| 11–13 | `getNome()`: devolve o nome informado. |
| 15–17 | `setNome(...)`: grava o nome informado. |
| 19–21 | `getDescricao()`: devolve a descrição informada. |
| 23–25 | `setDescricao(...)`: grava a descrição informada. |
| 26 | Fecha a classe. |

### Exemplo de JSON aceito

```json
{
  "nome": "Envase",
  "descricao": "Setor responsável pelo enchimento das garrafas"
}
```

### Por que o nome do setor é conferido na criação?

O serviço verifica se já existe um setor **ativo** com o mesmo nome. Isso evita listas
duplicadas como "Envase" e "envase" aparecendo ao mesmo tempo nos relatórios.
