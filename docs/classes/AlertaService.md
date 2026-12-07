# AlertaService

- **Pacote:** `br.com.senai.controle_bebidas.service`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/service/AlertaService.java`
- **Tipo:** serviço (regra de geração de alertas de estoque)

## Explicação geral

O `AlertaService` é o **vigia do estoque**. Ele não guarda alertas: ele **calcula** a lista de
insumos em situação crítica toda vez que é consultado.

O trabalho é simples e direto:

1. pede ao banco a lista de insumos **ativos** cuja quantidade atual é menor ou igual ao estoque
   mínimo;
2. converte cada insumo em um `AlertaResponseDTO`;
3. marca todos como `CRITICO`;
4. devolve a lista.

Por ser calculado na hora, o resultado está sempre atualizado: repor o estoque faz o alerta
desaparecer sozinho, sem nenhuma ação extra.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 11 | `@Service` avisa ao Spring que a classe contém regras de negócio. |
| 12 | Começa a classe `AlertaService`. |
| 14 | Campo `final` com o repositório de insumos (a fonte dos dados). |
| 16–18 | **Construtor**: recebe o repositório do Spring e o guarda (injeção de dependência). |
| 20 | Começa o método `listarEstoqueCritico`, que devolve a lista de alertas. |
| 21 | Chama a consulta `buscarInsumosComEstoqueCritico()`, que traz do banco os insumos ativos com `quantidadeAtual <= estoqueMinimo`, já ordenados por nome. |
| 22 | `.stream()` abre a lista para processamento item a item. |
| 23 | `.map(this::paraResponse)` transforma cada `Insumo` em `AlertaResponseDTO`. |
| 24 | `.toList()` junta o resultado em uma lista nova. |
| 25 | Fecha o método. |
| 27 | Começa o método **privado** `paraResponse`, que converte um insumo em alerta. |
| 28 | Cria o DTO vazio. |
| 29 | Copia o id do insumo. |
| 30 | Copia o nome do insumo. |
| 31 | Copia a quantidade atual. |
| 32 | Copia o estoque mínimo. |
| 33 | Define a situação como `CRITICO`. Como hoje só existe esse nível, é atribuído fixo — mas o campo já está pronto para receber outros valores no futuro. |
| 34 | Devolve o DTO pronto. |
| 35 | Fecha o método. |
| 36 | Fecha a classe. |

### Por que não há `@Transactional`?

Porque o método **só lê** dados e não altera nada no banco. Transações existem para garantir que
um conjunto de gravações aconteça por inteiro; em consultas puras, elas não são necessárias.

### Por que não guardar o alerta no banco?

| Se guardasse | Se calcular na hora |
|---|---|
| Precisaria criar o alerta quando o estoque baixa. | Nada a criar. |
| Precisaria apagar quando o estoque é reposto. | Nada a apagar. |
| Se alguém esquecesse de apagar, o alerta mentiria. | O resultado é sempre o estado atual. |
| Mais código, mais chances de erro. | Uma consulta simples. |

A única desvantagem é o custo de consulta a cada acesso — irrelevante para esse volume de dados.

### Regra do "menor ou igual"

O alerta aparece quando `quantidadeAtual <= estoqueMinimo`. Ou seja, se o mínimo é 50 kg e há
exatamente 50 kg, **já é considerado crítico**. A ideia é avisar antes que falte, não depois — o
estoque mínimo é o ponto em que a reposição precisa começar.
