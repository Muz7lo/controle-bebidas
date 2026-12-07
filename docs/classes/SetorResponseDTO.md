# SetorResponseDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/SetorResponseDTO.java`
- **Tipo:** DTO de saída (dados que o sistema **devolve** ao usuário)

## Explicação geral

Este é o **formato de resposta** para consultas de setores. Ele devolve tudo o que o usuário vê
sobre um setor: número, nome, descrição e situação.

Como todo DTO de resposta, ele existe para **controlar o que a API expõe**. Se amanhã o banco
ganhar um campo interno novo, a resposta continuará a mesma — nada quebra para quem consome a API.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `SetorResponseDTO`. |
| 5 | `id`: o número de identificação do setor. |
| 6 | `nome`: o nome do setor. |
| 7 | `descricao`: a explicação sobre o que o setor faz. |
| 8 | `ativo`: se o setor está ativo ou desativado. |
| 10–11 | **Construtor vazio**: permite criar o objeto e preencher os campos aos poucos. |
| 13–15 | `getId()`: devolve o identificador. |
| 17–19 | `setId(...)`: grava o identificador. |
| 21–23 | `getNome()`: devolve o nome. |
| 25–27 | `setNome(...)`: grava o nome. |
| 29–31 | `getDescricao()`: devolve a descrição. |
| 33–35 | `setDescricao(...)`: grava a descrição. |
| 37–39 | `getAtivo()`: devolve a situação. |
| 41–43 | `setAtivo(...)`: grava a situação. |
| 44 | Fecha a classe. |

### Exemplo de resposta

```json
{
  "id": 5,
  "nome": "Envase",
  "descricao": "Setor responsável pelo enchimento das garrafas",
  "ativo": true
}
```
