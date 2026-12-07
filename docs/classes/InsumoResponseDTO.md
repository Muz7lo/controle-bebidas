# InsumoResponseDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/InsumoResponseDTO.java`
- **Tipo:** DTO de saída (dados que o sistema **devolve** ao usuário)

## Explicação geral

Este é o **formato de resposta** quando alguém consulta insumos. Toda vez que a API devolve um
insumo, ela não devolve o objeto `Insumo` original do banco — ela o "traduz" para este DTO.

Isso traz três vantagens:

1. **Segurança**: o cliente vê só o que interessa; nada de detalhes internos.
2. **Controle do formato**: se o banco mudar, a resposta da API continua a mesma.
3. **Simplicidade**: o fornecedor aparece apenas como **número** (`fornecedorId`), em vez de vir
   inteiro com todos os seus dados — evitando respostas enormes e "loops" de informação.

Ele inclui o `id` (necessário para o cliente editar, consultar ou excluir) e a `quantidadeAtual`
(informação que só a API sabe, calculada pelas movimentações).

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 7 | Começa a classe `InsumoResponseDTO`. |
| 9 | `id`: o número de identificação do insumo — o cliente precisa dele para se referir ao item. |
| 10 | `nome`: o nome do insumo. |
| 11 | `unidadeMedida`: a unidade em que é medido. |
| 12 | `quantidadeAtual`: quanto existe hoje em estoque. |
| 13 | `estoqueMinimo`: o limite mínimo configurado. |
| 14 | `fornecedorId`: o número do fornecedor (apenas o número, não o fornecedor inteiro). |
| 15 | `ativo`: se o insumo está ativo ou desativado. |
| 17–18 | **Construtor vazio**: permite criar o objeto e preencher os campos aos poucos. |
| 20–22 | `getId()`: devolve o identificador. |
| 24–26 | `setId(...)`: grava o identificador. |
| 28–30 | `getNome()`: devolve o nome. |
| 32–34 | `setNome(...)`: grava o nome. |
| 36–38 | `getUnidadeMedida()`: devolve a unidade de medida. |
| 40–42 | `setUnidadeMedida(...)`: grava a unidade de medida. |
| 44–46 | `getQuantidadeAtual()`: devolve a quantidade em estoque. |
| 48–50 | `setQuantidadeAtual(...)`: grava a quantidade em estoque. |
| 52–54 | `getEstoqueMinimo()`: devolve o estoque mínimo. |
| 56–58 | `setEstoqueMinimo(...)`: grava o estoque mínimo. |
| 60–62 | `getFornecedorId()`: devolve o número do fornecedor. |
| 64–66 | `setFornecedorId(...)`: grava o número do fornecedor. |
| 68–70 | `getAtivo()`: devolve a situação do insumo. |
| 72–74 | `setAtivo(...)`: grava a situação do insumo. |
| 75 | Fecha a classe. |

### Exemplo de resposta

```json
{
  "id": 12,
  "nome": "Açúcar refinado",
  "unidadeMedida": "KG",
  "quantidadeAtual": 340.5,
  "estoqueMinimo": 50.0,
  "fornecedorId": 3,
  "ativo": true
}
```

Com essa resposta, um site consegue montar uma tabela de estoque sem precisar de nenhuma
consulta adicional — e sem saber como os dados estão organizados dentro do banco.
