# AlertaController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/AlertaController.java`
- **Tipo:** controller (recebe os pedidos de consulta de alertas)

## Explicação geral

O `AlertaController` é a **recepção** dos pedidos de alertas de estoque. Ele expõe um único
endereço:

| Método | Endereço | O que faz |
|---|---|---|
| `GET` | `/api/alertas/estoque` | Lista os insumos com estoque abaixo do mínimo. |

Não existem `POST`, `PUT` ou `DELETE` aqui — e isso é proposital. O alerta **não é criado,
editado ou apagado** por ninguém: ele é **calculado** na hora da consulta, comparando a
quantidade atual com o estoque mínimo de cada insumo ativo. Repor o estoque faz o alerta
desaparecer sozinho.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 12 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 13 | `@RequestMapping("/api/alertas")` define o endereço base. |
| 14 | Começa a classe `AlertaController`. |
| 16 | Cria o campo `final` com o serviço de alertas. |
| 18–20 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 22 | `@GetMapping("/estoque")` liga o método ao **GET** em `/api/alertas/estoque`. |
| 23 | Declara o método `listarEstoque`, que devolve uma **lista** de `AlertaResponseDTO`. |
| 24 | Chama o serviço, que busca no banco os insumos críticos, e responde com **200 OK**. |
| 25 | Fecha o método. |
| 26 | Fecha a classe. |

### Exemplo de resposta

```json
[
  {
    "insumoId": 12,
    "nome": "Açúcar refinado",
    "quantidadeAtual": 18.5,
    "estoqueMinimo": 50.0,
    "situacao": "CRITICO"
  },
  {
    "insumoId": 20,
    "nome": "Concentrado de guaraná",
    "quantidadeAtual": 0.0,
    "estoqueMinimo": 25.0,
    "situacao": "CRITICO"
  }
]
```

Se não houver nenhum insumo em situação crítica, a resposta é uma lista vazia: `[]`.

### Por que calcular em vez de guardar?

Imagina guardar um alerta no banco quando o estoque cai abaixo do mínimo. Agora o estoque é
reposto... e é preciso lembrar de apagar o alerta. Se alguém esquecer, o aviso fica lá mentindo.
Calculando na hora, o sistema está **sempre** correto: se a quantidade está baixa agora, aparece;
se não está, não aparece. Menos código e menos chance de erro.
