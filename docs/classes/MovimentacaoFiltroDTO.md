# MovimentacaoFiltroDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/MovimentacaoFiltroDTO.java`
- **Tipo:** DTO de consulta (filtros opcionais para a busca de movimentações)

## Explicação geral

Este DTO é o **formulário de filtros** da tela de relatórios de movimentação. Ele reúne as
opções que o usuário pode escolher para **restringir** a lista de resultados:

- qual insumo;
- qual setor;
- qual usuário;
- entrada ou saída;
- período (data inicial e data final).

Todos os campos são **opcionais**. O usuário pode preencher só um, vários ou nenhum — e o
resultado se ajusta. Se nada for preenchido, aparecem todas as movimentações.

Os valores chegam pela URL, no formato de **parâmetros de consulta** (o trecho depois do `?`).
As anotações `@DateTimeFormat` garantem que as datas cheguem no formato `AAAA-MM-DD`.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 8 | Começa a classe `MovimentacaoFiltroDTO`. |
| 10 | Cria o campo `insumoId`: filtra por um insumo específico. |
| 11 | Cria o campo `setorId`: filtra por um setor específico. |
| 12 | Cria o campo `usuarioId`: filtra por quem registrou a movimentação. |
| 13 | Cria o campo `tipo`: filtra por entrada ou saída. |
| 15 | `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)` avisa o Spring que a data virá no formato padrão `AAAA-MM-DD` (ex.: `2026-12-07`) e deve ser convertida para o tipo `LocalDate`. |
| 16 | Cria o campo `dataInicio`: a data inicial do período pesquisado. |
| 18 | Mesma anotação de formato, agora para a data final. |
| 19 | Cria o campo `dataFim`: a data final do período pesquisado. |
| 21–22 | **Construtor vazio**: permite criar o objeto em branco para o Spring preencher a partir da URL. |
| 24–26 | `getInsumoId()`: devolve o filtro de insumo. |
| 28–30 | `setInsumoId(...)`: grava o filtro de insumo. |
| 32–34 | `getSetorId()`: devolve o filtro de setor. |
| 36–38 | `setSetorId(...)`: grava o filtro de setor. |
| 40–42 | `getUsuarioId()`: devolve o filtro de usuário. |
| 44–46 | `setUsuarioId(...)`: grava o filtro de usuário. |
| 48–50 | `getTipo()`: devolve o filtro de tipo. |
| 52–54 | `setTipo(...)`: grava o filtro de tipo. |
| 56–58 | `getDataInicio()`: devolve a data inicial. |
| 60–62 | `setDataInicio(...)`: grava a data inicial. |
| 64–66 | `getDataFim()`: devolve a data final. |
| 68–70 | `setDataFim(...)`: grava a data final. |
| 71 | Fecha a classe. |

### Exemplo de uso na URL

```
GET /api/movimentacoes?insumoId=12&tipo=SAIDA&dataInicio=2026-11-01&dataFim=2026-11-30
```

Esse pedido devolve todas as **saídas do insumo 12 em novembro de 2026**. Note que `setorId` e
`usuarioId` não foram informados — e é exatamente isso que faz a consulta ignorá-los.
