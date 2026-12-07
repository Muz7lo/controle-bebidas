# AlertaResponseDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/AlertaResponseDTO.java`
- **Tipo:** DTO de saída (dados que o sistema **devolve** na consulta de alertas)

## Explicação geral

Este é o **formato de resposta** da lista de alertas de estoque baixo. Cada item mostra o essencial
para o usuário agir:

- qual insumo está com problema (`insumoId` e `nome`);
- quanto existe hoje (`quantidadeAtual`);
- quanto deveria existir no mínimo (`estoqueMinimo`);
- a gravidade (`situacao`, hoje sempre `CRITICO`).

O alerta é gerado **na hora da consulta**, comparando a quantidade atual com o mínimo de cada
insumo ativo. Não é um dado armazenado: se o estoque for reposto, o alerta simplesmente deixa de
aparecer na próxima consulta. Isso evita avisos desatualizados.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 7 | Começa a classe `AlertaResponseDTO`. |
| 9 | `insumoId`: o número do insumo em situação crítica. |
| 10 | `nome`: o nome do insumo, para o alerta ser legível. |
| 11 | `quantidadeAtual`: quanto existe hoje em estoque. |
| 12 | `estoqueMinimo`: o mínimo que deveria existir. |
| 13 | `situacao`: a gravidade do alerta (`CRITICO`). |
| 15–16 | **Construtor vazio**: permite criar o objeto e preencher os campos aos poucos. |
| 18–20 | `getInsumoId()`: devolve o número do insumo. |
| 22–24 | `setInsumoId(...)`: grava o número do insumo. |
| 26–28 | `getNome()`: devolve o nome do insumo. |
| 30–32 | `setNome(...)`: grava o nome do insumo. |
| 34–36 | `getQuantidadeAtual()`: devolve a quantidade atual. |
| 38–40 | `setQuantidadeAtual(...)`: grava a quantidade atual. |
| 42–44 | `getEstoqueMinimo()`: devolve o estoque mínimo. |
| 46–48 | `setEstoqueMinimo(...)`: grava o estoque mínimo. |
| 50–52 | `getSituacao()`: devolve a gravidade. |
| 54–56 | `setSituacao(...)`: grava a gravidade. |
| 57 | Fecha a classe. |

### Exemplo de resposta

```json
[
  {
    "insumoId": 12,
    "nome": "Açúcar refinado",
    "quantidadeAtual": 18.5,
    "estoqueMinimo": 50.0,
    "situacao": "CRITICO"
  }
]
```

### Por que este DTO existe, se já existe a classe Alerta?

As duas têm os mesmos campos hoje, mas cumprem papéis diferentes: `Alerta` é o objeto de trabalho
interno, e `AlertaResponseDTO` é o **contrato público** da API. Separando os dois, é possível
mudar o interno sem impactar quem consome a API — e acrescentar, no futuro, informações como
"quantidade sugerida de compra" apenas na resposta.
