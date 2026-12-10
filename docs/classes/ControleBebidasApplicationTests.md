# ControleBebidasApplicationTests

- **Pacote:** `br.com.senai.controle_bebidas`
- **Arquivo:** `src/test/java/br/com/senai/controle_bebidas/ControleBebidasApplicationTests.java`
- **Tipo:** teste automatizado (verificação de que a aplicação sobe)

## Explicação geral

Esta é uma **classe de teste**, e não faz parte do sistema em funcionamento. Ela existe para
responder a uma pergunta simples: **"o sistema consegue iniciar sem erros?"**

Quando o comando de testes é executado, o JUnit (a ferramenta de testes) carrega toda a aplicação
Spring — configurações, conexões, componentes — e verifica se nada quebra nesse processo. Se tudo
subir corretamente, o teste passa. Se houver, por exemplo, um erro de configuração ou uma
dependência mal declarada, o teste falha e avisa antes de o problema chegar ao usuário.

É o teste mais básico possível, mas útil: ele pega erros "de encanamento" cedo.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote principal do projeto. |
| 6 | `@SpringBootTest` avisa ao JUnit: "antes de rodar os testes, suba a aplicação Spring inteira". Isso garante que o teste valide a configuração real do sistema. |
| 7 | Declara a classe de teste. Repare que ela **não é `public`** (o padrão moderno do JUnit permite isso) e o nome termina em `Tests`, seguindo a convenção. |
| 9 | `@Test` marca o método abaixo como um **caso de teste** — algo que será executado e julgado como sucesso ou falha. |
| 10 | Declara o método `contextLoads` ("o contexto carrega"). **Ele não tem nenhum código dentro.** |
| 11 | Fecha o método. |
| 13 | Fecha a classe. |

### Como um teste vazio pode testar alguma coisa?

O teste está na **preparação**, não no corpo. A anotação `@SpringBootTest` (linha 6) é executada
**antes** do método. Se a aplicação não conseguir iniciar — um bean faltando, uma propriedade
incorreta, um erro de mapeamento de banco —, a preparação falha e o teste é marcado como erro
antes mesmo de entrar no método.

Ou seja: o método vazio significa "se você chegou até aqui, é porque a aplicação subiu". É como
dizer "não tenho nada a verificar agora que o motor já ligou".

### O que este teste **não** faz

| Não testa | Por quê |
|---|---|
| Regras de negócio (saldo, validações) | Isso exigiria testes específicos por serviço. |
| Endpoints da API | Precisaria de testes de integração chamando as rotas. |
| Segurança e login | Precisaria de testes de credenciais; a autenticação por JWT foi removida. |

Ele é o ponto de partida. Em um projeto maduro, cada serviço teria seus próprios testes cobrindo
os casos importantes — especialmente o cálculo de saldo, que é o ponto mais crítico do sistema.
