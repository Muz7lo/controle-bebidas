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
3. confere se o usuário informado em `usuarioId` existe e está ativo;
4. **bloqueia o insumo** para que ninguém mais o altere ao mesmo tempo;
5. confere se o insumo e o setor estão ativos;
6. valida a quantidade de acordo com a unidade de medida;
7. aplica regras diferentes para entrada e saída (setor obrigatório na saída; lote/validade só na
   entrada; validade não anterior à data);
8. calcula o saldo antes e depois;
9. recusa saída maior que o estoque;
10. grava o novo saldo no insumo **e** registra a movimentação com todo o histórico.

Se qualquer passo falhar, a transação inteira é desfeita — o estoque não fica pela metade.

> Como a autenticação foi removida, quem registrou a movimentação vem do campo `usuarioId` enviado
> no corpo. O serviço valida esse usuário antes de gravar.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 26 | `@Service` avisa ao Spring que a classe contém regras de negócio. |
| 27 | Começa a classe `MovimentacaoService`. |
| 29 | Campo `final` com o repositório de movimentações. |
| 30 | Campo `final` com o repositório de insumos (para ler e gravar o saldo). |
| 31 | Campo `final` com o repositório de setores. |
| 32 | Campo `final` com o repositório de usuários (para validar o responsável). |
| 34–42 | **Construtor**: recebe os quatro repositórios do Spring e os guarda. |
| 44 | `@Transactional`: tudo ou nada. Se a gravação da movimentação falhar depois de o saldo ter sido alterado, o saldo volta ao valor anterior. |
| 45 | Começa o método `registrar`, que recebe o formulário (incluindo `usuarioId`). |
| 46 | Exige o número do insumo. |
| 47 | Exige o tipo (entrada ou saída). |
| 48 | Exige a quantidade. |
| 49 | Exige o usuário responsável (`usuarioId`). |
| 50 | Exige a data da movimentação. |
| 52 | Verifica se a data informada é **posterior a hoje**. |
| 53 | Se for, lança erro **400**: não se pode registrar algo que ainda não aconteceu. |
| 54 | Fecha o `if`. |
| 56–57 | Busca o usuário informado; se não existir, lança **404** ("Usuário não encontrado"). |
| 58 | Verifica se o usuário está **inativo**. |
| 59 | Se estiver, lança **409** ("Usuário inativo"). |
| 60 | Fecha o `if`. |
| 62 | Busca o insumo **com bloqueio de escrita** (`findByIdForUpdate`). Esse bloqueio impede que duas pessoas movimentem o mesmo insumo ao mesmo tempo e o saldo fique errado. |
| 63 | Se o insumo não existir, lança **404**. |
| 65 | Verifica se o insumo está **inativo**. |
| 66 | Se estiver, lança **409** ("Insumo inativo"). |
| 67 | Fecha o `if`. |
| 69 | Valida a quantidade conforme a unidade (maior que zero; `UN` inteiro; `KG`/`L` até 3 casas). |
| 71 | Prepara a variável `setor`, começando vazia (a entrada pode não ter setor). |
| 72 | Verifica se a movimentação é uma **saída**. |
| 73 | Na saída, o setor é obrigatório — é preciso saber para onde o material foi. |
| 74 | Se não foi informado, lança **400**. |
| 75 | Fecha o `if`. |
| 76 | Verifica se vieram lote ou validade numa **saída**. |
| 77 | Se sim, lança **400**: lote e validade fazem sentido na entrada (identificar o produto que chegou), não na saída. |
| 78 | Fecha o `if`. |
| 79–80 | Busca o setor informado; se não existir, lança **404**. |
| 81 | Verifica se o setor está inativo. |
| 82 | Se estiver, lança **409** ("Setor inativo"). |
| 83 | Fecha o `if`. |
| 84 | Caso contrário (é uma **entrada**)... |
| 85 | ...verifica se a validade informada é **anterior** à data da movimentação. |
| 86–87 | Se for, lança **400**: não faz sentido dar entrada em produto que já venceu antes de chegar. |
| 88 | Fecha o `if`. |
| 89 | Fecha o bloco `else`. |
| 91 | Guarda o saldo atual do insumo como `saldoAnterior`. |
| 92–94 | Calcula o `saldoAtual`: se for entrada, **soma** a quantidade; se for saída, **subtrai**. |
| 96 | Verifica se o resultado ficou **negativo**. |
| 97 | Se sim, lança **409** ("Quantidade solicitada superior ao estoque disponível"). Não se pode retirar o que não existe. |
| 98 | Fecha o `if`. |
| 100 | Atualiza a quantidade atual do insumo com o novo saldo. |
| 101 | Salva o insumo no banco. |
| 103 | Cria uma `Movimentacao` nova em branco. |
| 104 | Vincula o insumo. |
| 105 | Define o tipo (entrada ou saída). |
| 106 | Define a quantidade movimentada. |
| 107 | Define o setor (que pode ser vazio na entrada). |
| 108 | Define o usuário validado — quem registrou. |
| 109 | Define a data real do fato (informada pelo usuário). |
| 110 | Define a data/hora do lançamento como **agora** (`OffsetDateTime.now()`), gerada pelo sistema. |
| 111 | Define o lote (pode ser vazio). |
| 112 | Define a validade (pode ser vazia). |
| 113 | Guarda o saldo de antes, para auditoria. |
| 114 | Guarda o saldo de depois. |
| 116 | Salva a movimentação e devolve o DTO de resposta. |
| 117 | Fecha o método. |
| 119 | Começa o método `listar`, que recebe os filtros. |
| 120–121 | Verifica se as duas datas foram informadas **e** se a inicial é posterior à final. |
| 122–123 | Se sim, lança **400** — o período está invertido. |
| 124 | Fecha o `if`. |
| 126–132 | Chama a consulta com filtros do repositório, passando os seis parâmetros (os que vierem vazios são ignorados pela consulta). |
| 133–135 | Converte cada resultado para DTO e devolve a lista. |
| 136 | Fecha o método. |
| 138–142 | `buscarPorId`: localiza uma movimentação (404 se não existir) e a converte para DTO. |
| 144 | Começa o método **privado** `paraResponse`. |
| 145 | Cria o DTO vazio. |
| 146–157 | Copia campo por campo. Nas linhas 147, 150 e 151, copia só o **id** do insumo, do setor e do usuário. Na linha 150, trata o setor que pode ser vazio. |
| 158 | Devolve o DTO pronto. |
| 159 | Fecha o método. |
| 160 | Fecha a classe. |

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
