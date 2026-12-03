# Roteiro para criação dos diagramas de sequência

> Documento de apoio do Projeto Integrador • Indústria de Bebidas.
> Mostra **como construir** os diagramas de sequência a partir do código real, com os
> diagramas prontos em Mermaid para cada fluxo principal.

---

## 1. O que é um diagrama de sequência

Um diagrama de sequência mostra **quem fala com quem** e **em que ordem**, ao longo do tempo.
Ele responde perguntas como:

- Qual é a primeira mensagem enviada?
- Quais camadas são acionadas?
- Em que ponto uma validação pode interromper o fluxo?
- O que volta para o cliente em caso de sucesso ou erro?

No nosso projeto, o padrão é sempre:

```text
Cliente → Filtro JWT → Controller → Service → Repository → Banco
```

E o retorno percorre o caminho inverso (setas tracejadas).

---

## 2. Elementos usados

| Elemento | Representação Mermaid | Uso no projeto |
| --- | --- | --- |
| Ator | `actor C as Cliente` | Postman, curl ou navegador |
| Participante | `participant Ctl as ...Controller` | controller REST |
| Participante | `participant S as ...Service` | regra de negócio |
| Participante | `participant R as ...Repository` | acesso a dados |
| Banco | `participant DB as Banco de Dados` | MySQL / H2 |
| Mensagem síncrona | `A->>B: texto` | chamada de método |
| Retorno | `B-->>A: texto` | resposta/retorno |
| Decisão | `alt condição ... else ... end` | `if` do código |
| Observação | `Note over A,B: texto` | transação, lock, rota pública |
| Numeração | `autonumber` | ordem das mensagens |

---

## 3. Roteiro genérico (passo a passo)

Use esta sequência para desenhar **qualquer** fluxo do projeto:

1. **Escolha o caso de uso** (login, entrada, saída, exclusão...).
2. **Liste os participantes na ordem em que são chamados.** Comece pelo ator e siga o código:
   controller → service → repository → banco.
3. **Escreva a mensagem inicial** com o método HTTP e a rota:
   `POST /api/movimentacoes`.
4. **Abra o controller** e copie a chamada ao service. Essa é a próxima seta.
5. **Abra o service** e siga a ordem real das linhas. Cada validação, consulta ou `save`
   vira uma mensagem.
6. **Marque as decisões** com `alt`/`else`/`end`:
   - campo obrigatório ausente;
   - registro não encontrado;
   - registro inativo;
   - saldo insuficiente;
   - duplicidade.
7. **Marque a transação** com `Note over Service: @Transactional` quando o método for transacional.
8. **Desenhe os retornos** com `-->>`, incluindo status HTTP (`200`, `201`, `204`, `400`,
   `401`, `404`, `409`).
9. **Numere** com `autonumber` e **revise os nomes**: eles devem ser os métodos reais do código.
10. **Valide** renderizando o diagrama (Mermaid Live, VS Code, IntelliJ, GitHub).

### Checklist de qualidade

- [ ] O ator é o primeiro participante.
- [ ] Toda seta tem um verbo claro (`cadastrar`, `findById`, `save`...).
- [ ] Os nomes batem com classes/métodos do projeto.
- [ ] As decisões (`alt`) refletem os `if` reais.
- [ ] Os retornos mostram o status HTTP.
- [ ] O diagrama não “inventa” camadas que o código não usa.
- [ ] O caminho de erro termina no cliente (via `GlobalExceptionHandler`).

---

## 4. Fluxos que valem diagrama

Sugestão de cobertura para a entrega:

| # | Diagrama | Caso do contrato | Arquivo-base |
| --- | --- | --- | --- |
| 1 | Login e emissão de JWT | CT03/CT04 | `AuthService`, `JwtService` |
| 2 | Cadastro de usuário | CT01/CT02 | `UsuarioService` |
| 3 | Criar insumo | CT07 | `InsumoService` |
| 4 | Registrar ENTRADA | CT09/CT22 | `MovimentacaoService` |
| 5 | Registrar SAÍDA | CT10/CT11 | `MovimentacaoService` |
| 6 | Exclusão física × lógica | CT16/RN-08 | `InsumoService` (e demais) |
| 7 | Consulta de alertas | CT15 | `AlertaService` |

---

## 5. Diagrama 1 — Login e emissão de JWT

**Objetivo:** mostrar a rota pública de login, a validação da senha com BCrypt e a geração do token.

**Onde conferir:** `controller/AuthController.java`, `service/AuthService.java`,
`security/JwtService.java`.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant Ctl as AuthController
    participant S as AuthService
    participant UR as UsuarioRepository
    participant PE as PasswordEncoder
    participant JWT as JwtService
    participant DB as Banco de Dados

    C->>Ctl: POST /api/auth/login {login, senha}
    Note over Ctl: Rota pública (permitAll)
    Ctl->>S: login(LoginRequestDTO)
    S->>UR: findByLogin(login)
    UR->>DB: SELECT * FROM usuarios WHERE login = ?
    DB-->>UR: usuário ou vazio
    UR-->>S: Optional<Usuario>

    alt Usuário inexistente, inativo ou senha inválida
        S-->>Ctl: ApiException 401 "Credenciais inválidas"
        Ctl-->>C: 401 {status, mensagem, timestamp}
    else Credenciais válidas
        S->>PE: matches(senha, hash)
        PE-->>S: true
        S->>JWT: gerarToken(usuario)
        JWT-->>S: token assinado (expira em 3600 s)
        S-->>Ctl: TokenResponseDTO
        Ctl-->>C: 200 {token, tipo: "Bearer", expiraEm: 3600}
    end
```

**Pontos para explicar na apresentação:**

- `AuthService` só emite token se `usuario.ativo == true`.
- A senha nunca é comparada em texto puro: `passwordEncoder.matches`.
- O token guarda o **id** do usuário (`subject`) e o **login** (claim).

---

## 6. Diagrama 2 — Cadastro de usuário

**Objetivo:** mostrar validação de campos, senha mínima, login único e hash BCrypt.

**Onde conferir:** `controller/UsuarioController.java`, `service/UsuarioService.java`,
`util/Validacao.java`.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant Ctl as UsuarioController
    participant S as UsuarioService
    participant V as Validacao
    participant UR as UsuarioRepository
    participant PE as PasswordEncoder
    participant DB as Banco de Dados

    C->>Ctl: POST /api/usuarios {nome, login, senha}
    Note over Ctl: Rota pública (permitAll)
    Ctl->>S: cadastrar(UsuarioCadastroDTO)
    S->>V: textoObrigatorio(nome, login, senha)
    V-->>S: ok ou ApiException 400

    alt Senha com menos de 8 caracteres
        S-->>Ctl: ApiException 400 "A senha deve ter no mínimo 8 caracteres"
        Ctl-->>C: 400 {status, mensagem, timestamp}
    else Login já cadastrado
        S->>UR: existsByLogin(login)
        UR->>DB: SELECT 1 FROM usuarios WHERE login = ?
        DB-->>UR: true
        UR-->>S: true
        S-->>Ctl: ApiException 409 "Login já cadastrado"
        Ctl-->>C: 409 {status, mensagem, timestamp}
    else Dados válidos
        S->>PE: encode(senha)
        PE-->>S: hash BCrypt
        S->>UR: save(usuario)
        UR->>DB: INSERT INTO usuarios (...)
        DB-->>UR: id gerado
        UR-->>S: usuario salvo
        S-->>Ctl: UsuarioResponseDTO (sem senha)
        Ctl-->>C: 201 {id, nome, login, ativo}
    end
```

**Ponto de destaque:** a resposta usa `UsuarioResponseDTO`, que **não possui** o campo `senha`.

---

## 7. Diagrama 3 — Criar insumo

**Objetivo:** mostrar a validação do fornecedor ativo e o saldo inicial zero.

**Onde conferir:** `controller/InsumoController.java`, `service/InsumoService.java`,
`repository/FornecedorRepository.java`, `repository/InsumoRepository.java`.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant F as Filtro JWT
    participant Ctl as InsumoController
    participant S as InsumoService
    participant V as Validacao
    participant FR as FornecedorRepository
    participant IR as InsumoRepository
    participant DB as Banco de Dados

    C->>F: POST /api/insumos + Bearer token
    F->>F: valida token e usuário ativo
    F->>Ctl: requisição autenticada
    Ctl->>S: criar(InsumoRequestDTO)
    S->>V: textoObrigatorio / naoNegativo / validarEstoqueMinimo
    V-->>S: ok ou ApiException 400
    S->>FR: findById(fornecedorId)
    FR->>DB: SELECT * FROM fornecedores WHERE id = ?
    DB-->>FR: fornecedor
    FR-->>S: Optional<Fornecedor>

    alt Fornecedor inexistente
        S-->>Ctl: ApiException 404 "Fornecedor não encontrado"
        Ctl-->>C: 404 {status, mensagem, timestamp}
    else Fornecedor inativo
        S-->>Ctl: ApiException 409 "Fornecedor inativo"
        Ctl-->>C: 409 {status, mensagem, timestamp}
    else Fornecedor ativo
        Note over S: quantidadeAtual = 0 e ativo = true
        S->>IR: save(insumo)
        IR->>DB: INSERT INTO insumos (...)
        DB-->>IR: id gerado
        IR-->>S: insumo salvo
        S-->>Ctl: InsumoResponseDTO
        Ctl-->>C: 201 {id, nome, quantidadeAtual: 0, ...}
    end
```

**Ponto de destaque:** o cliente **não envia** `quantidadeAtual`; o service grava
`BigDecimal.ZERO` (RN-01).

---

## 8. Diagrama 4 — Registrar ENTRADA

**Objetivo:** mostrar o caminho completo de uma entrada de estoque, com lock, cálculo de saldo e
gravação do histórico na mesma transação.

**Onde conferir:** `controller/MovimentacaoController.java`,
`service/MovimentacaoService.java`, `repository/InsumoRepository.java`,
`repository/MovimentacaoRepository.java`.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant F as Filtro JWT
    participant Ctl as MovimentacaoController
    participant S as MovimentacaoService
    participant V as Validacao
    participant IR as InsumoRepository
    participant MR as MovimentacaoRepository
    participant DB as Banco de Dados

    C->>F: POST /api/movimentacoes (tipo = ENTRADA)
    F->>F: valida token e usuário ativo
    F->>Ctl: requisição autenticada
    Ctl->>S: registrar(dto, usuarioDoToken)
    Note over S: @Transactional inicia

    S->>V: objetoObrigatorio(insumoId, tipo, quantidade, data)
    V-->>S: ok ou ApiException 400
    alt Data futura
        S-->>Ctl: ApiException 400 "A data da movimentação não pode ser futura"
        Ctl-->>C: 400 {status, mensagem, timestamp}
    else Data válida
        S->>IR: findByIdForUpdate(insumoId)
        IR->>DB: SELECT ... FOR UPDATE
        DB-->>IR: insumo bloqueado
        IR-->>S: Optional<Insumo>

        alt Insumo inativo
            S-->>Ctl: ApiException 409 "Insumo inativo"
            Ctl-->>C: 409 {status, mensagem, timestamp}
        else Insumo ativo
            S->>V: validarQuantidade(quantidade, unidade)
            V-->>S: ok ou ApiException 400
            Note over S: ENTRADA não exige setor
            S->>S: saldoAtual = saldoAnterior + quantidade
            S->>IR: save(insumo)
            IR->>DB: UPDATE insumos SET quantidade_atual = ?
            S->>MR: save(movimentacao)
            MR->>DB: INSERT INTO movimentacoes (...)
            DB-->>MR: id gerado
            MR-->>S: movimentacao salva
            Note over S: commit da transação
            S-->>Ctl: MovimentacaoResponseDTO
            Ctl-->>C: 201 {saldoAnterior, saldoAtual, dataRegistro, ...}
        end
    end
```

**Pontos para explicar:**

- `findByIdForUpdate` usa `@Lock(PESSIMISTIC_WRITE)` → `SELECT ... FOR UPDATE`.
- `dataRegistro` é gerada pelo servidor (`OffsetDateTime.now()`), não vem do cliente.
- Se o `save` da movimentação falhar, o `@Transactional` desfaz o `UPDATE` do saldo.

---

## 9. Diagrama 5 — Registrar SAÍDA

**Objetivo:** mostrar as regras específicas de saída: setor obrigatório e ativo, proibição de
lote/validade e bloqueio de saldo negativo.

**Onde conferir:** `service/MovimentacaoService.java`,
`repository/SetorRepository.java`.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant F as Filtro JWT
    participant Ctl as MovimentacaoController
    participant S as MovimentacaoService
    participant V as Validacao
    participant IR as InsumoRepository
    participant SR as SetorRepository
    participant MR as MovimentacaoRepository
    participant DB as Banco de Dados

    C->>F: POST /api/movimentacoes (tipo = SAIDA)
    F->>F: valida token e usuário ativo
    F->>Ctl: requisição autenticada
    Ctl->>S: registrar(dto, usuarioDoToken)
    Note over S: @Transactional inicia

    S->>IR: findByIdForUpdate(insumoId)
    IR->>DB: SELECT ... FOR UPDATE
    DB-->>IR: insumo bloqueado
    IR-->>S: Optional<Insumo>

    alt Insumo inativo
        S-->>Ctl: ApiException 409 "Insumo inativo"
        Ctl-->>C: 409
    else Insumo ativo
        S->>V: validarQuantidade(quantidade, unidade)
        V-->>S: ok ou ApiException 400

        alt setorId ausente
            S-->>Ctl: ApiException 400 "O campo setorId é obrigatório para saída"
            Ctl-->>C: 400
        else lote ou validade informados
            S-->>Ctl: ApiException 400 "Saída não permite lote ou validade"
            Ctl-->>C: 400
        else Dados válidos
            S->>SR: findById(setorId)
            SR->>DB: SELECT * FROM setores WHERE id = ?
            DB-->>SR: setor
            SR-->>S: Optional<Setor>

            alt Setor inexistente
                S-->>Ctl: ApiException 404 "Setor não encontrado"
                Ctl-->>C: 404
            else Setor inativo
                S-->>Ctl: ApiException 409 "Setor inativo"
                Ctl-->>C: 409
            else Setor ativo
                S->>S: saldoAtual = saldoAnterior - quantidade

                alt saldoAtual < 0
                    S-->>Ctl: ApiException 409 "Quantidade solicitada superior ao estoque disponível"
                    Ctl-->>C: 409
                else Saldo suficiente
                    S->>IR: save(insumo)
                    IR->>DB: UPDATE insumos SET quantidade_atual = ?
                    S->>MR: save(movimentacao)
                    MR->>DB: INSERT INTO movimentacoes (...)
                    DB-->>MR: id gerado
                    Note over S: commit da transação
                    S-->>Ctl: MovimentacaoResponseDTO
                    Ctl-->>C: 201 {saldoAnterior, saldoAtual, setorId, ...}
                end
            end
        end
    end
```

**Pontos para explicar:**

- O `alt` do saldo insuficiente é o **ponto exato** da RN-03.
- O lock garante que duas saídas simultâneas não leiam o mesmo saldo (CT20).
- Em caso de erro, nenhum `UPDATE`/`INSERT` é confirmado.

---

## 10. Diagrama 6 — Exclusão física × lógica

**Objetivo:** mostrar a decisão “apaga ou inativa” conforme existam vínculos.

**Onde conferir:** `service/InsumoService.java` (mesmo padrão em `SetorService` e
`FornecedorService`), `service/UsuarioService.java` (sempre lógico).

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant F as Filtro JWT
    participant Ctl as InsumoController
    participant S as InsumoService
    participant IR as InsumoRepository
    participant MR as MovimentacaoRepository
    participant DB as Banco de Dados

    C->>F: DELETE /api/insumos/{id} + Bearer token
    F->>Ctl: requisição autenticada
    Ctl->>S: excluir(id)
    S->>IR: findById(id)
    IR->>DB: SELECT * FROM insumos WHERE id = ?
    DB-->>IR: insumo
    IR-->>S: Optional<Insumo>

    alt Insumo inexistente
        S-->>Ctl: ApiException 404 "Insumo não encontrado"
        Ctl-->>C: 404
    else Insumo existe
        S->>MR: existsByInsumoId(id)
        MR->>DB: SELECT 1 FROM movimentacoes WHERE insumo_id = ?
        DB-->>MR: true/false
        MR-->>S: boolean

        alt Possui movimentações (vínculo)
            Note over S: Exclusão lógica (preserva histórico)
            S->>IR: save(insumo com ativo = false)
            IR->>DB: UPDATE insumos SET ativo = false
            S-->>Ctl: void
            Ctl-->>C: 204 No Content (inativado)
        else Sem vínculos
            Note over S: Exclusão física
            S->>IR: delete(insumo)
            IR->>DB: DELETE FROM insumos WHERE id = ?
            S-->>Ctl: void
            Ctl-->>C: 204 No Content (excluído)
        end
    end
```

**Tabela de decisão por entidade:**

| Entidade | Verificação | Com vínculo | Sem vínculo |
| --- | --- | --- | --- |
| Insumo | `existsByInsumoId` | `ativo=false` | `delete` |
| Setor | `existsBySetorId` | `ativo=false` | `delete` |
| Fornecedor | `existsByFornecedorId` | `ativo=false` | `delete` |
| Usuário | — | `ativo=false` (sempre) | — |

---

## 11. Diagrama 7 — Consulta de alertas

**Objetivo:** mostrar que o alerta é calculado, sem tabela própria.

**Onde conferir:** `controller/AlertaController.java`, `service/AlertaService.java`,
`repository/InsumoRepository.java` (método `buscarInsumosComEstoqueCritico`).

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant F as Filtro JWT
    participant Ctl as AlertaController
    participant S as AlertaService
    participant IR as InsumoRepository
    participant DB as Banco de Dados

    C->>F: GET /api/alertas/estoque + Bearer token
    F->>Ctl: requisição autenticada
    Ctl->>S: listarEstoqueCritico()
    S->>IR: buscarInsumosComEstoqueCritico()
    IR->>DB: SELECT ... WHERE quantidade_atual <= estoque_minimo AND ativo = true ORDER BY nome
    DB-->>IR: lista de insumos críticos
    IR-->>S: List<Insumo>
    S->>S: monta AlertaResponseDTO com situacao = CRITICO
    S-->>Ctl: List<AlertaResponseDTO>
    Ctl-->>C: 200 [ {insumoId, nome, quantidadeAtual, estoqueMinimo, situacao} ]
    Note over C: Se não houver críticos, retorna []
```

---

## 12. Como renderizar os diagramas

### Opção 1 — Mermaid Live Editor (mais rápido)

1. Abra <https://mermaid.live>.
2. Cole o bloco interno do diagrama (sem as cercas ```` ```mermaid ````).
3. Exporte em **PNG** ou **SVG**.
4. Salve em `entregáveis/Modelagem/` com um nome claro (`sequencia-login.png`, etc.).

### Opção 2 — VS Code

1. Instale a extensão **Markdown Preview Mermaid Support**.
2. Abra este arquivo e use o preview (`Ctrl+Shift+V`).
3. Para exportar, use a extensão **Mermaid Editor** ou o Mermaid CLI.

### Opção 3 — IntelliJ IDEA

1. Instale o plugin **Mermaid**.
2. Abra o bloco e use o preview lateral.

### Opção 4 — GitHub

O GitHub renderiza blocos ```` ```mermaid ```` automaticamente em Markdown.
Basta subir o arquivo.

### Mermaid CLI (opcional)

```bat
npm install -g @mermaid-js/mermaid-cli
mmdc -i diagrama.mmd -o diagrama.png
```

---

## 13. Roteiro de desenho manual (se for usar draw.io / PowerPoint)

Caso a entrega exija desenho manual, siga esta ordem:

1. Coloque o **Cliente** à esquerda e o **Banco** à direita.
2. Entre eles, na ordem de chamada: Filtro JWT → Controller → Service → Repository.
3. Desenhe uma **linha de vida** vertical para cada participante.
4. Comece com a seta do cliente para o controller (método + rota).
5. Siga exatamente a ordem do código no service.
6. Use retângulos `alt` para cada decisão.
7. Use setas tracejadas para retornos.
8. Escreva o status HTTP no retorno final.
9. Numere as mensagens.
10. Revise com o código aberto ao lado.

**Dica:** desenhe primeiro o caminho feliz; depois acrescente os desvios (`alt`) um por um.

---

## 14. Erros comuns ao montar o diagrama

| Erro | Correção |
| --- | --- |
| Colocar regra de negócio no controller | A regra fica no service; o controller só delega |
| Esquecer o filtro JWT nas rotas protegidas | Incluir `Filtro JWT` antes do controller (exceto login/cadastro) |
| Mostrar `save` do insumo e do histórico em transações separadas | Ambos ocorrem dentro do mesmo `@Transactional` |
| Dizer que o cliente envia `usuarioId` | Ele vem do token (`@AuthenticationPrincipal`) |
| Dizer que `dataRegistro` vem do cliente | É gerada no servidor com `OffsetDateTime.now()` |
| Desenhar `DELETE` sempre como exclusão física | Com vínculo é inativação lógica (`ativo=false`) |
| Omitir o `alt` de saldo insuficiente | É a RN-03; precisa aparecer |
| Inventar tabela de alerta | O alerta é calculado por consulta |
| Usar nomes genéricos (“sistema”, “API”) | Usar as classes reais: `MovimentacaoService`, etc. |

---

## 15. Mapa rápido: diagrama ↔ código

| Mensagem no diagrama | Arquivo / método real |
| --- | --- |
| `AuthController.login` | `controller/AuthController.java` |
| `AuthService.login` | `service/AuthService.java` |
| `JwtService.gerarToken` | `security/JwtService.java` |
| `UsuarioService.cadastrar` | `service/UsuarioService.java` |
| `InsumoService.criar` | `service/InsumoService.java` |
| `MovimentacaoService.registrar` | `service/MovimentacaoService.java` |
| `InsumoRepository.findByIdForUpdate` | `repository/InsumoRepository.java` |
| `MovimentacaoRepository.findByFiltros` | `repository/MovimentacaoRepository.java` |
| `SetorRepository.findById` | `repository/SetorRepository.java` |
| `AlertaService.listarEstoqueCritico` | `service/AlertaService.java` |
| `GlobalExceptionHandler` | `exception/GlobalExceptionHandler.java` |

---

## 16. Sugestão de entrega

Para cada diagrama, entregue:

1. O **código Mermaid** (`.md` ou `.mmd`) — permite editar e revalidar.
2. A **imagem exportada** (`.png` ou `.svg`) — facilita a leitura no relatório.
3. Uma **legenda curta** explicando o objetivo e as regras destacadas.

Os **fontes Mermaid já estão prontos** em `entregáveis/Modelagem/sequencias/` (um arquivo `.mmd`
por fluxo). Para gerar a imagem, rode o Mermaid CLI em cada arquivo ou cole o conteúdo no
Mermaid Live.

Nomenclatura sugerida:

```text
entregáveis/Modelagem/
├── Roteiro_Diagramas_Sequencia.md   (este roteiro)
├── sequencias/
│   ├── 01-login.mmd
│   ├── 02-cadastro-usuario.mmd
│   ├── 03-criar-insumo.mmd
│   ├── 04-entrada.mmd
│   ├── 05-saida.mmd
│   ├── 06-exclusao.mmd
│   └── 07-alertas.mmd
├── sequencia-login.png
├── sequencia-cadastro-usuario.png
├── sequencia-criar-insumo.png
├── sequencia-entrada.png
├── sequencia-saida.png
├── sequencia-exclusao.png
└── sequencia-alertas.png
```

Com este roteiro, os diagramas ficam fiéis ao código e cobrem os principais casos do contrato
(CT01–CT22), além das regras de transação, concorrência e exclusão.
