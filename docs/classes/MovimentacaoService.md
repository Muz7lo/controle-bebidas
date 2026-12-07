# MovimentacaoService

- **Pacote:** `br.com.senai.controle_bebidas.service`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/service/MovimentacaoService.java`
- **Tipo:** serviço (concentra as regras de negócio das movimentações de estoque)

## Explicação geral

O `MovimentacaoService` é o **coração do sistema**. É ele que efetivamente **altera o estoque** —
e, por isso, é a classe mais cuidadosa do projeto.

Ao registrar uma entrada ou saída, ele:

1. confere se todos os dados obrigatórios vieram;
2. impede datas futuras;
3. **bloqueia o insumo** para que ninguém mais o altere ao mesmo tempo;
4. confere se o insumo e o setor estão ativos;
5. valida a quantidade de acordo com a unidade de medida;
6. aplica regras diferentes para entrada e saída (setor obrigatório na saída; lote/validade só na
   entrada; validade não anterior à data);
7. calcula o saldo antes e depois;
8. recusa saída maior que o estoque;
9. grava o novo saldo no insumo **e** registra a movimentação com todo o histórico.

Se qualquer passo falhar, a transação inteira é desfeita — o estoque não fica pela metade.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 25 | `@Service` avisa ao Spring que a classe contém regras de negócio. |
| 26 | Começa a classe `MovimentacaoService`. |
| 28 | Campo `final` com o repositório de movimentações. |
| 29 | Campo `final` com o repositório de insumos (para ler e gravar o saldo). |
| 30 | Campo `final` com o repositório de setores. |
| 32–38 | **Construtor**: recebe os três repositórios do Spring e os guarda. |
| 40 | `@Transactional`: tudo ou nada. Se a gravação da movimentação falhar depois de o saldo ter sido alterado, o saldo volta ao valor anterior. |
| 41 | Começa o método `registrar`, que recebe o formulário e o usuário autenticado. |
| 42 | Exige o número do insumo. |
| 43 | Exige o tipo (entrada ou saída). |
| 44 | Exige a quantidade. |
| 45 | Exige a data da movimentação. |
| 47 | Verifica se a data informada é **posterior a hoje**. |
| 48 | Se for, lança erro **400**: não se pode registrar algo que ainda não aconteceu. |
| 49 | Fecha o `if`. |
| 51 | Busca o insumo **com bloqueio de escrita** (`findByIdForUpdate`). Esse bloqueio impede que duas pessoas movimentem o mesmo insumo ao mesmo tempo e o saldo fique errado. |
| 52 | Se o insumo não existir, lança **404**. |
| 54 | Verifica se o insumo está **inativo**. |
| 55 | Se estiver, lança **409** ("Insumo inativo"). |
| 56 | Fecha o `if`. |
| 58 | Valida a quantidade conforme a unidade (maior que zero; `UN` inteiro; `KG`/`L` até 3 casas). |
| 60 | Prepara a variável `setor`, começando vazia (a entrada pode não ter setor). |
| 61 | Verifica se a movimentação é uma **saída**. |
| 62 | Na saída, o setor é obrigatório — é preciso saber para onde o material foi. |
| 63 | Se não foi informado, lança **400**. |
| 64 | Fecha o `if`. |
| 65 | Verifica se vieram lote ou validade numa **saída**. |
| 66 | Se sim, lança **400**: lote e validade fazem sentido na entrada (identificar o produto que chegou), não na saída. |
| 67 | Fecha o `if`. |
| 68–69 | Busca o setor informado; se não existir, lança **404**. |
| 70 | Verifica se o setor está inativo. |
| 71 | Se estiver, lança **409** ("Setor inativo"). |
| 72 | Fecha o `if`. |
| 73 | Caso contrário (é uma **entrada**)... |
| 74 | ...verifica se a validade informada é **anterior** à data da movimentação. |
| 75–76 | Se for, lança **400**: não faz sentido dar entrada em produto que já venceu antes de chegar. |
| 77 | Fecha o `if`. |
| 78 | Fecha o bloco `else`. |
| 80 | Guarda o saldo atual do insumo como `saldoAnterior`. |
| 81–83 | Calcula o `saldoAtual`: se for entrada, **soma** a quantidade; se for saída, **subtrai**. |
| 85 | Verifica se o resultado ficou **negativo**. |
| 86 | Se sim, lança **409** ("Quantidade solicitada superior ao estoque disponível"). Não se pode retirar o que não existe. |
| 87 | Fecha o `if`. |
| 89 | Atualiza a quantidade atual do insumo com o novo saldo. |
| 90 | Salva o insumo no banco. |
| 92 | Cria uma `Movimentacao` nova em branco. |
| 93 | Vincula o insumo. |
| 94 | Define o tipo (entrada ou saída). |
| 95 | Define a quantidade movimentada. |
| 96 | Define o setor (que pode ser vazio na entrada). |
| 97 | Define o usuário autenticado — quem registrou. |
| 98 | Define a data real do fato (informada pelo usuário). |
| 99 | Define a data/hora do lançamento como **agora** (`OffsetDateTime.now()`), gerada pelo sistema. |
| 100 | Define o lote (pode ser vazio). |
| 101 | Define a validade (pode ser vazia). |
| 102 | Guarda o saldo de antes, para auditoria. |
| 103 | Guarda o saldo de depois. |
| 105 | Salva a movimentação e devolve o DTO de resposta. |
| 106 | Fecha o método. |
| 108 | Começa o método `listar`, que recebe os filtros. |
| 109–110 | Verifica se as duas datas foram informadas **e** se a inicial é posterior à final. |
| 111–112 | Se sim, lança **400** — o período está invertido. |
| 113 | Fecha o `if`. |
| 115–121 | Chama a consulta com filtros do repositório, passando os seis parâmetros (os que vierem vazios são ignorados pela consulta). |
| 122–124 | Converte cada resultado para DTO e devolve a lista. |
| 125 | Fecha o método. |
| 127–131 | `buscarPorId`: localiza uma movimentação (404 se não existir) e a converte para DTO. |
| 133 | Começa o método **privado** `paraResponse`. |
| 134 | Cria o DTO vazio. |
| 135–146 | Copia campo por campo. Nas linhas 136 e 140, copia só o **id** do insumo e do usuário. Na linha 139, trata o setor que pode ser vazio (`== null ? null : ...`). |
| 147 | Devolve o DTO pronto. |
| 148 | Fecha o método. |
| 149 | Fecha a classe. |

### Por que o bloqueio (`findByIdForUpdate`) é essencial?

Imagine que o estoque tem **100 kg** e duas pessoas registram, ao mesmo tempo, uma saída de
**80 kg** cada. Sem bloqueio:

1. As duas leem o saldo 100.
2. As duas calculam 100 − 80 = 20.
3. As duas gravam 20.

Resultado: saíram 160 kg, mas o sistema mostra 20 — deveria mostrar **−60**, o que é impossível.
Com o bloqueio, a segunda operação **espera** a primeira terminar, lê o saldo já atualizado (20) e
é corretamente recusada.

### Regras diferentes para entrada e saída

| Regra | Entrada | Saída |
|---|---|---|
| Setor | Opcional | **Obrigatório** (para onde foi?) |
| Lote | Permitido | **Proibido** (o produto está saindo, não sendo identificado) |
| Validade | Permitida (não anterior à data) | **Proibida** |
| Efeito no saldo | Soma | Subtrai (e não pode ficar negativo) |
