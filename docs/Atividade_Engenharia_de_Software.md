# Atividade de Engenharia de Software

## Análise do processo de desenvolvimento do Projeto Integrador — API Controle de Bebidas

**Curso:** Técnico em Desenvolvimento de Sistemas — SENAI
**Disciplina:** Programação de Aplicativos — Projeto Integrador (Módulo 2)
**Projeto analisado:** Controle de Bebidas — API REST para a Indústria de Bebidas
**Equipe:** __________________________________________________
**Data:** 01/12/2026

> **Nota sobre o método.** Esta análise foi produzida a partir dos artefatos do repositório: o enunciado e o Contrato Técnico da API, o código-fonte, os arquivos de configuração, o histórico do Git (8 commits, 2 autores, 30/11 e 01/12/2026), o log de execução e o relatório de testes. As conclusões sobre o *processo* são inferências baseadas nessas evidências, não em entrevistas ou atas de reunião. Caso a equipe tenha adotado práticas que não deixaram rastro no repositório, elas podem ser acrescentadas a este documento.

---

## 1. Introdução

O Projeto Integrador do Módulo 2 propôs a construção do back-end de um sistema de controle de estoque para uma indústria de bebidas. A empresa contratante já possuía o front-end; à equipe coube implementar a API REST, as regras de negócio e a integração com o banco de dados, seguindo um contrato técnico com 26 operações e 16 regras de negócio obrigatórias (RN-01 a RN-16).

O resultado foi uma aplicação Java/Spring Boot organizada em camadas, com autenticação JWT, persistência via Spring Data JPA, tratamento centralizado de erros e controle transacional de saldos. Mesmo sem a adoção formal de Scrum, RUP ou Cascata, a equipe aplicou, de forma intuitiva, diversas práticas de Engenharia de Software: separação de responsabilidades, definição de contratos de entrada e saída, uso de controle de versão, validação de regras de negócio, tratamento padronizado de exceções e preocupação com concorrência.

Este documento identifica o que foi praticado, relaciona essas práticas aos conceitos estudados, aponta não conformidades e dívida técnica e propõe melhorias concretas para as próximas versões.

---

## 2. Objetivo e método da análise

### 2.1 Objetivo

Analisar o desenvolvimento do Projeto Integrador, identificando processos, modelos, princípios e práticas de Engenharia de Software presentes no projeto — ainda que aplicados inconscientemente — e propor melhorias para futuras versões.

### 2.2 Procedimentos utilizados

1. **Análise documental:** leitura do enunciado e do Contrato Técnico da API, com extração das 26 operações, das 16 regras de negócio e dos entregáveis exigidos.
2. **Inspeção de código:** leitura das classes de controller, service, repository, DTO, segurança, exceções e utilitários, além de `pom.xml`, `application.properties`, `schema.sql` e `data.sql`.
3. **Análise do histórico de versão:** inspeção dos 8 commits, autores, datas, arquivos alterados, mensagens e resolução de conflito de merge.
4. **Verificação de evidências de teste:** consulta ao relatório do Surefire e ao log de execução (`mvn_run.log`).
5. **Confronto com o contrato:** comparação entre o que foi especificado e o que foi efetivamente implementado, incluindo verbos HTTP, rotas, códigos de status e regras de negócio.
6. **Classificação de maturidade:** cada prática foi classificada como **aderente**, **parcial** ou **ausente**, sempre com a evidência correspondente.

### 2.3 Limitações

A análise não teve acesso a atas de reunião, quadros de tarefas, conversas da equipe ou à coleção Postman. Portanto, o grau de formalidade do processo foi inferido pelo rastro deixado no repositório. Além disso, o projeto foi desenvolvido em um intervalo muito curto (cerca de dois dias), o que limita a generalização das conclusões.

---

## 3. O projeto analisado

### 3.1 Problema e escopo

A indústria registrava matérias-primas e embalagens em planilhas e papel, gerando divergências de estoque, desperdícios e dificuldades de reposição. A solução proposta é uma API REST para:

- autenticar usuários e proteger as rotas;
- manter cadastros de usuários, setores, fornecedores e insumos;
- registrar entradas e saídas de estoque em um único endpoint;
- calcular saldos e preservar o histórico das movimentações;
- listar insumos com estoque crítico.

O escopo exclui explicitamente telas, HTML, CSS, JavaScript e aplicação desktop. O front-end é tratado como um consumidor externo que depende fielmente do contrato.

### 3.2 Tecnologias e arquitetura

| Área | Tecnologia observada no projeto |
| --- | --- |
| Linguagem | Java 17 |
| Framework | Spring Boot 4.2.0 |
| Build | Maven (com Maven Wrapper) |
| Camada HTTP | Spring Web MVC, JSON, REST |
| Persistência | Spring Data JPA / Hibernate |
| Banco | MySQL (XAMPP) em execução; H2 apenas como dependência de teste |
| Segurança | Spring Security, JWT (JJWT 0.12.6), BCrypt |
| Validação | Validação manual centralizada em `Validacao` e tratamento global de erros |
| Produtividade | Lombok (declarado no `pom.xml`, mas sem uso nas classes analisadas) |
| Testes | JUnit 5 / Spring Boot Test (apenas teste de contexto) |

A arquitetura segue o padrão em camadas exigido pelo contrato:

```text
Cliente (front-end / Postman)
        │  HTTP + JSON + Authorization: Bearer <JWT>
        ▼
JwtAuthenticationFilter → SecurityConfig
        ▼
Controllers (7) ── DTOs ──► Services (7) ──► Repositories (5) ──► MySQL
        │                        │
        └──► GlobalExceptionHandler ◄── ApiException
```

Além das camadas obrigatórias, o projeto possui pacotes específicos para `dtos`, `enums`, `exception`, `security` e `util`. Essa organização vai além do mínimo solicitado e melhora a legibilidade.

### 3.3 Dimensionamento do código

| Elemento | Quantidade | Observação |
| --- | --- | --- |
| Controllers | 7 | Usuário, Auth, Setor, Fornecedor, Insumo, Movimentação, Alerta |
| Services | 7 | Um por controller, com regras de negócio |
| Repositories | 5 | Interfaces Spring Data JPA |
| Entidades JPA | 5 | Usuário, Setor, Fornecedor, Insumo, Movimentação |
| DTOs | 18 | Separação entre requisição, atualização e resposta |
| Enums | 3 | `TipoMovimentacao`, `UnidadeMedida`, `SituacaoAlerta` |
| Classes de segurança | 4 | `SecurityConfig`, `JwtService`, `JwtAuthenticationFilter`, `RestAuthenticationEntryPoint` |
| Classes de exceção | 3 | `ApiException`, `ErroResponse`, `GlobalExceptionHandler` |
| Testes automatizados | 1 | `contextLoads()` |

O contrato prevê 26 operações. O projeto implementa 26 rotas, mas **quatro delas usam verbo e caminho diferentes do contratado** (detalhado na seção 8).

---

## 4. O processo de desenvolvimento efetivamente praticado

### 4.1 Linha do tempo reconstruída pelo Git

| Commit | Data/hora | Autor | Conteúdo | O que revela sobre o processo |
| --- | --- | --- | --- | --- |
| `33e09d5` | 30/11 08:38 | Muz7lo | Commit inicial: 66 arquivos, 3.710 linhas | Grande parte do sistema foi integrada de uma só vez: abordagem *big bang*, típica de "codificar e depois organizar" |
| `c1451bc` | 30/11 09:06 | Aluno Lauro | Integra `schema.sql` e seed ao banco | Preocupação com ambiente e dados de demonstração após o código já existir |
| `eca639d` | 30/11 09:14 | Aluno Lauro | Configura MySQL do XAMPP | Ajuste reativo de infraestrutura |
| `05e7bfa` | 01/12 08:26 | Muz7lo | Torna o seed idempotente | Correção de defeito identificado em execução |
| `da1e798` | 01/12 09:06 | Aluno Lauro | Corrige seed, H2 em teste, inativação lógica | Refatoração e correção motivadas por falhas |
| `c0e096b` | 01/12 09:08 | Aluno Lauro | Resolve conflito de merge | Havia trabalho paralelo sendo integrado sem branches formais |
| `01fd27b` | 01/12 09:15 | Aluno Lauro | Substitui DELETE por PATCH de inativação | Mudança de contrato de última hora, sem atualização da documentação |
| `191058e` | 01/12 10:34 | Aluno Lauro | Refatora seed: `DROP TABLE` + `CREATE TABLE` | Tentativa de resolver a idempotência que passou a apagar todos os dados a cada inicialização |

Quatro características chamam atenção:

- **Concentração temporal:** todo o ciclo ocorreu em pouco mais de 24 horas corridas (com um intervalo noturno), e os commits do segundo dia foram feitos em intervalos curtos.
- **Concentração de escopo:** o commit inicial já continha 66 arquivos e 3.710 linhas, indicando que o projeto foi majoritariamente construído antes do primeiro registro no Git.
- **Ciclo reativo:** os commits seguintes são correções de seed, configuração e contrato, não incrementos planejados de funcionalidade.
- **Retrabalho sem teste de regressão:** a última alteração de seed trocou a estratégia de idempotência por `DROP TABLE` e passou a apagar cadastros, histórico e saldos a cada inicialização, sem que um teste impedisse a regressão.

### 4.2 Modelo de processo predominante

O processo observado não corresponde a um modelo clássico puro. Ele se aproxima de um **processo iterativo e incremental informal, com forte componente de "codificar e corrigir" (*code-and-fix*)**, orientado por um contrato formal.

Características que sustentam essa classificação:

- **Iterativo e incremental:** houve entregas curtas e sucessivas, cada uma adicionando ou corrigindo algo (integração com banco, seed, inativação lógica, ajuste de rotas).
- **Orientado a contrato:** o Contrato Técnico funcionou como *baseline* de requisitos e de aceitação, mesmo sem uma especificação interna própria.
- **Code-and-fix:** a arquitetura e as funcionalidades principais nasceram prontas no commit inicial; os defeitos foram descobertos por execução e corrigidos pontualmente, sem planejamento de testes.
- **Ausência de cerimônias:** não há evidência de sprints, reuniões diárias, revisões, retrospectivas, quadros Kanban ou papéis definidos.
- **Ausência de portões de qualidade:** não há Pull Requests, revisão de código formal, pipeline de integração contínua ou critérios de pronto documentados.

### 4.3 Engenharia de requisitos

O Contrato Técnico cumpriu o papel de **documento de requisitos** (próximo de uma SRS — *Software Requirements Specification*). Ele define:

- formato geral (base URL, `Content-Type`, datas, timestamps, arrays vazios);
- convenções de exclusão, reativação e ordenação;
- formato JSON de cada objeto;
- 26 operações com requisição, resposta e critérios de aceitação;
- 16 regras de negócio obrigatórias (RN-01 a RN-16).

A equipe tratou os requisitos de forma **correta no conteúdo, mas informal na rastreabilidade**. As regras foram implementadas no código, porém não existe matriz ligando cada RN ao trecho que a implementa e ao teste que a verifica. Essa ligação foi reconstruída neste documento (seção 5.1), o que evidencia que a informação existia, mas não estava explicitada.

Também não houve **gestão formal de mudanças**. O commit `01fd27b` alterou o verbo e a rota de exclusão de quatro recursos (`DELETE /{id}` para `PATCH /{id}/inativar`) sem registrar justificativa, sem atualizar o README e sem avaliar o impacto no front-end. Em um contrato de integração, essa decisão deveria passar por análise de impacto e aprovação.

### 4.4 Projeto de software e arquitetura

A arquitetura foi definida antes do commit inicial e manteve-se estável. Os principais elementos:

- **Padrão em camadas:** Controller → Service → Repository, com entidades JPA isoladas por DTOs.
- **Separação de responsabilidades:** controllers cuidam do protocolo HTTP; services concentram regras; repositories isolam a persistência.
- **DTOs dedicados:** `RequestDTO`, `AtualizacaoDTO` e `ResponseDTO` evitam expor entidades e permitem que a atualização não aceite senha, por exemplo.
- **Injeção de dependência por construtor:** favorece testabilidade e imutabilidade das dependências.
- **Tratamento centralizado de exceções:** `@RestControllerAdvice` converte `ApiException` e erros de infraestrutura em respostas padronizadas (`status`, `mensagem`, `timestamp`).
- **Segurança em filtro:** `JwtAuthenticationFilter` intercepta o token antes da autenticação padrão; a aplicação é *stateless*.
- **Transações e bloqueio:** operações de escrita usam `@Transactional`; a leitura do insumo para movimentação usa `PESSIMISTIC_WRITE`, protegendo o saldo contra concorrência.

Há decisões conscientes de qualidade que merecem destaque: `spring.jpa.open-in-view=false`, uso de `BigDecimal` para quantidades, `OffsetDateTime` para o registro real, `BCryptPasswordEncoder` para senhas e ordenação explícita nas consultas.

### 4.5 Implementação

A implementação demonstra domínio do ecossistema Spring e preocupação com regras de negócio:

- `Validacao` centraliza obrigatoriedade, formato de CNPJ, filtro `ativo`, quantidades não negativas, casas decimais por unidade e regra de inteiro para `UN`.
- `MovimentacaoService` valida data futura, setor obrigatório em saída, proibição de lote/validade em saída, existência e situação ativa de insumo e setor, saldo suficiente e cálculo de saldo anterior/atual.
- `InsumoService` impede alteração de unidade de medida após existir movimentação e impede troca para fornecedor inativo.
- `AlertaService` consulta no banco os insumos ativos com `quantidadeAtual <= estoqueMinimo`.
- `AuthService` rejeita credenciais inválidas e usuário inativo com HTTP 401.
- `UsuarioService` armazena apenas o hash da senha, valida tamanho mínimo e unicidade de login, e não permite alteração de senha via PUT.

### 4.6 Verificação e validação

Aqui está a maior lacuna do projeto. O contrato exige:

- coleção Postman (ou equivalente) com as 26 operações;
- relatório curto de testes com resultado esperado, observado e evidência;
- testes mínimos positivos e negativos.

O repositório contém **apenas um teste automatizado** (`contextLoads`), que verifica se o contexto Spring sobe. Não há:

- testes unitários de services ou de regras de negócio;
- testes de integração dos endpoints com `MockMvc`;
- testes de concorrência para a RN-03;
- testes negativos (saldo insuficiente, data futura, setor inativo, duplicidade etc.);
- coleção Postman versionada;
- relatório de testes.

Além disso, o teste existente **depende do MySQL local**: não há `src/test/resources/application.properties`, perfil de teste ou configuração H2 ativa. O H2 está no `pom.xml` com escopo `test`, mas o `application.properties` principal aponta para MySQL. O teste passa na máquina do desenvolvedor porque o XAMPP está em execução; em outro ambiente ou em uma pipeline, ele falha. Isso caracteriza um teste **não isolado e não reproduzível**.

### 4.7 Configuração, ambiente e gestão de mudanças

- **Git:** utilizado desde o início, com mensagens descritivas e resolução explícita de conflito. Ponto positivo.
- **Branching:** apenas `main`, sem branches por funcionalidade e sem Pull Requests. O conflito de merge sugere edições concorrentes no mesmo ramo.
- **Versionamento de entrega:** não há tags, releases ou changelog.
- **Configuração:** `application.properties` contém credenciais locais (MySQL `root` sem senha), segredo JWT padrão e porta fixa. Não há perfis (`dev`, `test`, `prod`).
- **Documentação:** o README está desatualizado em pontos críticos, detalhados na seção 8.
- **Artefatos:** `mvn_run.log` foi versionado; `target/` e `data/` estão corretamente ignorados.

### 4.8 Síntese do processo

| Dimensão | Prática observada | Conceito de Engenharia de Software | Maturidade |
| --- | --- | --- | --- |
| Requisitos | Contrato técnico usado como fonte de verdade | Engenharia de requisitos, *baseline* | Aderente |
| Rastreabilidade | Regras implementadas, sem matriz RN → código → teste | Rastreabilidade de requisitos | Parcial |
| Planejamento | Commits curtos e objetivos, sem backlog formal | Planejamento iterativo | Parcial |
| Processo | Ciclos curtos, correções reativas | Iterativo/incremental + code-and-fix | Parcial |
| Arquitetura | Camadas, DTOs, injeção de dependência | Projeto de software, modularidade | Aderente |
| Implementação | Padrões Spring, validações centralizadas | Padrões de projeto, convenções | Aderente |
| Verificação | Um teste de contexto, testes manuais não registrados | V&V, testes automatizados | Ausente |
| Configuração | Git, porém sem branches, tags ou CI | Gestão de configuração | Parcial |
| Mudanças | Alteração de contrato sem análise de impacto | Gestão de mudanças | Ausente |
| Documentação | README e comentários, com divergências | Documentação técnica | Parcial |

---

## 5. Práticas, princípios e padrões identificados

### 5.1 Matriz de rastreabilidade das regras de negócio

| Regra | Como foi atendida no projeto | Status |
| --- | --- | --- |
| RN-01 — saldo inicia em zero e só muda por movimentação | `InsumoService.criar` define `quantidadeAtual = 0`; `MovimentacaoService` é o único ponto que altera o saldo | **Parcial** — o `schema.sql` recria as tabelas e o `data.sql` repõe saldos a cada inicialização |
| RN-02 — entradas somam, saídas subtraem, quantidade positiva e unidade respeitada | Cálculo com `BigDecimal` e `Validacao.validarQuantidade` | Aderente |
| RN-03 — não permitir saldo negativo, inclusive em concorrência | `findByIdForUpdate` com `PESSIMISTIC_WRITE` dentro de `@Transactional` | Aderente (sem teste automatizado) |
| RN-04 — histórico e saldo na mesma transação | `@Transactional` em `MovimentacaoService.registrar` | Aderente na API; **violada pelo schema/seed** |
| RN-05 — usuário, data operacional, data/hora real e saldos | Campos preenchidos em `MovimentacaoService` e persistidos na entidade | Aderente |
| RN-06 — saída exige setor ativo; entrada aceita lote/validade | Validações explícitas no service | Aderente |
| RN-07 — movimentações imutáveis | Não existem endpoints de PUT/DELETE para movimentações | Aderente |
| RN-08 — preservar referências e inativar quando necessário | Inativação lógica em usuários, setores, fornecedores e insumos | **Parcial** — o contrato prevê exclusão definitiva quando não há vínculos |
| RN-09 — inativos consultáveis por ID; listagem padrão só ativos | `buscarPorId` sem filtro de ativo; `filtroAtivo` com `true/false/todos` | Aderente |
| RN-10 — reativação via atributo `ativo` no PUT | `setAtivo(dto.getAtivo())` nos services de cadastro | Aderente |
| RN-11 — um fornecedor principal por insumo | Relação `@ManyToOne` obrigatória e validação de fornecedor ativo | Aderente |
| RN-12 — alerta quando `quantidadeAtual <= estoqueMinimo`, só ativos | Consulta JPQL `buscarInsumosComEstoqueCritico` | Aderente |
| RN-13 — data operacional não futura | Verificação `isAfter(LocalDate.now())` | Aderente |
| RN-14 — cadastro e login públicos; demais rotas com JWT | `SecurityConfig` com `permitAll` apenas nos dois POSTs | Aderente |
| RN-15 — mesmas permissões e senha nunca retornada | Todos recebem `ROLE_USER`; `UsuarioResponseDTO` não tem senha | Aderente |
| RN-16 — busca parcial, sem diferenciar caixa, ordem alfabética | Filtro em memória com `toLowerCase().contains()` e ordenação no repository | Aderente (com ressalva de desempenho) |

### 5.2 Princípios e padrões aplicados

| Prática / princípio | Evidência no projeto | Avaliação |
| --- | --- | --- |
| Separação de interesses (*separation of concerns*) | Pacotes e camadas distintos; controller não acessa repository | Boa aplicação |
| Modularidade e coesão | Um service por domínio; `Validacao` concentra validações comuns | Boa aplicação |
| Baixo acoplamento | Comunicação por interfaces de repository e DTOs | Boa aplicação |
| Encapsulamento | Entidades com atributos privados; exposição controlada por DTO | Boa aplicação |
| DRY (*Don't Repeat Yourself*) | `Validacao` reutilizada por todos os services; mapeamento `paraResponse` | Boa aplicação |
| KISS (*Keep It Simple*) | Solução direta, sem abstrações desnecessárias | Adequada ao escopo |
| *Fail fast* | Validações no início dos métodos, antes de alterar estado | Boa aplicação |
| *Defense in depth* | Validação na aplicação + `CHECK` e `FOREIGN KEY` no banco | Boa aplicação |
| Integridade transacional | `@Transactional` nas escritas | Boa aplicação |
| Controle de concorrência | Bloqueio pessimista na leitura do insumo | Destaque positivo |
| Injeção de dependência | Construtores em controllers e services | Boa aplicação |
| Padrão Repository | Interfaces `JpaRepository` | Aderente |
| Padrão Service Layer | Regras fora dos controllers | Aderente |
| Padrão DTO | 18 classes de transferência | Aderente |
| *Front Controller* / tratamento global | `@RestControllerAdvice` | Aderente |
| *Stateless authentication* | `SessionCreationPolicy.STATELESS` + JWT | Aderente |
| Inativação lógica (*soft delete*) | `ativo = false` em vez de exclusão física | Aderente, mas divergente do contrato em parte dos casos |
| Idempotência de seed | `DROP TABLE` + `CREATE TABLE` e `WHERE NOT EXISTS` | Intenção de reinicialização limpa, mas execução destrutiva |
| Convenção sobre configuração | Spring Boot, nomes padronizados | Aderente |
| YAGNI | Não foram criados recursos fora do contrato | Aderente |
| Aberto/fechado e inversão de dependência (SOLID) | Parcialmente: interfaces de repository, mas services acoplados a implementações concretas de entidades | Aplicação parcial |
| Responsabilidade única (SOLID) | Services com mais de uma responsabilidade (ex.: `MovimentacaoService` valida, calcula e mapeia) | Aplicação parcial |

---

## 6. Relação com os modelos clássicos de Engenharia de Software

| Modelo | Características | Presença no projeto | Classificação |
| --- | --- | --- | --- |
| **Cascata** | Fases sequenciais: requisitos, projeto, implementação, testes, implantação | Houve requisitos (contrato) antes do código, mas não há evidência de fases formais, aprovações ou testes sistemáticos | **Parcial / não adotado** |
| **Incremental** | Entregas funcionais em partes, cada uma agregando valor | Commits sucessivos agregaram integração, seed, inativação e correções | **Aderente** |
| **Iterativo** | Repetição de ciclos com refinamento | Ciclos curtos de correção e reexecução em dois dias | **Aderente** |
| **Prototipação** | Protótipos para validar requisitos | Não há protótipo; o contrato já era a especificação | **Não adotado** |
| **RUP** | Fases (iniciação, elaboração, construção, transição) e disciplinas | Disciplinas de requisitos, projeto, implementação e testes aparecem, mas sem artefatos formais nem fases | **Parcial** |
| **Scrum** | Backlog, sprints, papéis, cerimônias, incremento | Não há backlog, papéis, sprint, review ou retrospectiva registrados | **Não adotado** |
| **XP** | Histórias, TDD, pair programming, integração contínua, design simples | Design simples e commits frequentes; sem TDD, pair programming ou CI | **Parcial** |
| **Kanban** | Fluxo visual, limites de WIP, entregas contínuas | Entregas contínuas e commits pequenos no segundo dia; sem quadro ou limites | **Parcial** |
| **DevOps** | Automação de build, teste e deploy, observabilidade | Build Maven e log de execução; sem pipeline, container ou monitoramento | **Ausente** |

**Conclusão da seção:** o projeto não seguiu um modelo formal, mas apresenta elementos de **iterativo/incremental** combinados com **code-and-fix**. O contrato funcionou como especificação e o Git como mecanismo de controle de versão, o que evitou o caos completo, mas não substituiu planejamento, testes e gestão de mudanças.

---

## 7. Pontos fortes identificados

1. **Arquitetura em camadas bem definida**, com controllers enxutos e regras concentradas nos services.
2. **Uso consistente de DTOs**, incluindo DTOs específicos de atualização que impedem a alteração de senha e a exposição de dados sensíveis.
3. **Tratamento padronizado de erros**, com `GlobalExceptionHandler` e corpo de erro uniforme, atendendo à exigência de respostas previsíveis.
4. **Preocupação correta com concorrência**: o bloqueio pessimista em `findByIdForUpdate` é uma solução adequada para impedir saldo negativo em retiradas simultâneas (RN-03).
5. **Transacionalidade das movimentações**, garantindo que saldo e histórico sejam gravados juntos (RN-04).
6. **Segurança coerente com o contrato**: BCrypt, JWT com expiração de 3600 s, aplicação stateless, rotas públicas restritas e rejeição de usuário inativo.
7. **Preservação do histórico** por meio de inativação lógica, evitando a exclusão de registros referenciados.
8. **Validações de domínio centralizadas e reutilizáveis**, com mensagens claras e códigos HTTP adequados (400, 401, 404, 409).
9. **Consultas e ordenações aderentes ao contrato**, incluindo filtros de movimentação e alerta calculado no banco.
10. **Uso de Git desde o início**, com mensagens descritivas e resolução registrada de conflito.
11. **Documentação inicial de execução e endpoints** no README, embora desatualizada em partes.
12. **Decisões de higiene técnica**: `open-in-view=false`, `BigDecimal` para quantidades, `OffsetDateTime` para timestamps e `target/` ignorado.

---

## 8. Não conformidades, riscos e dívida técnica

### 8.1 Quadro geral

| ID | Achado | Evidência | Impacto | Gravidade |
| --- | --- | --- | --- | --- |
| NC-01 | Exclusão implementada como `PATCH /{id}/inativar`, mas o contrato exige `DELETE /{id}` | Commit `01fd27b`; `UsuarioController`, `SetorController`, `FornecedorController`, `InsumoController` | Front-end contratado recebe 405; quebra de integração em 4 recursos | **Alta** |
| NC-02 | Exclusão definitiva quando não há vínculos não foi implementada; todos os casos são inativação lógica | `SetorService.excluir`, `FornecedorService.excluir`, `InsumoService.excluir` sempre fazem `setAtivo(false)` | Comportamento diferente do contrato; acúmulo de registros; CNPJ bloqueado permanentemente | **Média** |
| NC-03 | `schema.sql` executa `DROP TABLE` de todas as tabelas e `data.sql` repõe os dados a cada inicialização (`spring.sql.init.mode=always`) | `schema.sql`, linhas 8–12; `data.sql`, linhas 9–14 e 48–118 | Reiniciar a aplicação apaga cadastros, histórico e saldos reais: perda total de dados (RN-01, RN-04, RN-05) | **Crítica** |
| NC-04 | Usuários do seed têm senhas placeholder (`HASH_BCRYPT_PENDENTE_n`) | `data.sql`, linhas 9–14 | Usuários de demonstração não conseguem autenticar; apenas o admin criado pelo `DataLoader` funciona | **Alta** |
| NC-05 | README desatualizado: afirma H2 padrão e `ddl-auto=update`; o projeto usa MySQL e `ddl-auto=none` | `README.md` vs. `application.properties`; H2 está com escopo `test` | Instruções de execução não reproduzem o ambiente; entrega documental comprometida | **Alta** |
| NC-06 | Credenciais e segredo versionados: MySQL `root` sem senha, segredo JWT padrão, admin `admin123` | `application.properties`; `DataLoader` | Risco de segurança e mau hábito de configuração; inviável em produção | **Alta** |
| NC-07 | Apenas um teste automatizado (`contextLoads`), dependente de MySQL local | `ControleBebidasApplicationTests`; ausência de `src/test/resources` | Regras de negócio não verificadas; teste não roda em outro ambiente ou CI | **Alta** |
| NC-08 | Coleção Postman e relatório de testes não estão no repositório | Estrutura do projeto | Entregáveis formais ausentes; demonstração depende de execução manual | **Alta** |
| NC-09 | `MovimentacaoService` e demais services acumulam validação, cálculo, orquestração e mapeamento | Classes de service | Baixa coesão e dificuldade de teste unitário | **Média** |
| NC-10 | DTOs sem anotações de Bean Validation; controllers sem `@Valid` | `InsumoRequestDTO` e demais DTOs | Validação manual funciona, mas é inconsistente e não gera erros por campo | **Média** |
| NC-11 | Sem paginação; busca de insumos carrega todos os registros e filtra em memória | `InsumoService.listar` | Degradação com volume; contrato não exige, mas limita evolução | **Baixa** |
| NC-12 | Sem perfis de configuração, migrations ou pipeline de CI | `application.properties`; ausência de `.github/workflows` e Flyway/Liquibase | Ambientes não isolados; evolução do schema frágil | **Média** |
| NC-13 | `mvn_run.log` versionado e `HELP.md` padrão do Initializr | Arquivos na raiz | Ruído no repositório; possível exposição de informações de ambiente | **Baixa** |
| NC-14 | `@Column(length = 50)` em campo `LocalDate validade` | `Movimentacao.java` | Anotação semanticamente incorreta; sem efeito prático, mas confunde | **Baixa** |
| NC-15 | `catch (Exception ignored)` no filtro JWT e `Exception` genérica no handler sem log | `JwtAuthenticationFilter`; `GlobalExceptionHandler` | Falhas silenciosas e difícil diagnóstico | **Média** |
| NC-16 | Sem versionamento de API (`/api/v1`) nem documentação OpenAPI | Controllers; ausência de Swagger | Evolução quebra consumidores; integração depende do README | **Baixa** |

### 8.2 Análise dos achados mais críticos

**NC-03 — schema e seed apagam os dados a cada inicialização.** O `schema.sql` começa com `DROP TABLE IF EXISTS` para `movimentacoes`, `insumos`, `fornecedores`, `setores` e `usuarios`; em seguida, o `data.sql` recria os registros de demonstração e executa `UPDATE insumos SET quantidade_atual = ...` de forma incondicional. Como `spring.sql.init.mode=always`, **toda reinicialização da aplicação destrói cadastros, histórico e saldos reais** e volta ao estado inicial. O problema é mais grave do que uma simples inconsistência: é perda de dados. Viola diretamente as RN-01, RN-04, RN-05 e RN-07 (o histórico não é preservado). É o defeito de maior impacto do projeto, porque atinge o dado central do domínio e inviabiliza o uso real da API.

**NC-01 — mudança de contrato sem controle.** A troca de `DELETE` por `PATCH` pode ter sido feita para reforçar a inativação lógica, o que é uma decisão de projeto defensável. O problema não é a decisão em si, mas a forma: sem registro de justificativa, sem atualização do README (que ainda lista `DELETE`) e sem confirmação do consumidor. Em um contrato de API, o verbo e a rota fazem parte da interface pública; alterá-los é uma mudança incompatível (*breaking change*).

**NC-05 e NC-06 — documentação e configuração divergentes.** O README promete H2 em arquivo e `ddl-auto=update`, mas o projeto usa MySQL, `ddl-auto=none` e scripts SQL. O H2 está no escopo `test`, portanto não está disponível em tempo de execução. Além disso, as variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD` documentadas não são lidas pelo `application.properties`. Quem clonar o repositório não conseguirá executar a API seguindo as instruções.

**NC-07 e NC-08 — verificação insuficiente.** O único teste verifica a inicialização do contexto e depende de um MySQL local em execução. Não há teste das 16 regras de negócio, nem das 26 operações, nem da concorrência. O contrato atribui 25% da nota a regras de negócio, validações e concorrência, e 5% a testes, documentação e demonstração. Sem evidências automatizadas ou registradas, esses pontos ficam frágeis.

---

## 9. Propostas de melhoria

### 9.1 Processo de desenvolvimento

**Proposta:** adotar um processo híbrido enxuto, combinando **Kanban** para visualização do fluxo e **práticas de XP** para qualidade, com ciclos semanais.

- **Backlog derivado do contrato:** transformar as 26 operações e as 16 RNs em itens verificáveis, com critérios de aceitação explícitos.
- **Kanban com limites de WIP:** colunas "A fazer", "Em desenvolvimento", "Em teste", "Concluído"; no máximo duas tarefas por pessoa em desenvolvimento.
- **Definition of Ready (DoR):** item só entra em desenvolvimento com contrato, regra de negócio e critério de aceitação definidos.
- **Definition of Done (DoD):** código revisado, teste automatizado passando, documentação atualizada e evidência registrada.
- **Revisão e retrospectiva curtas:** 30 minutos ao fim de cada ciclo, com registro de lições aprendidas.
- **Commits pequenos e temáticos**, com padrão claro (ex.: `feat:`, `fix:`, `test:`, `docs:`, `chore:`).
- **Branches por funcionalidade e Pull Requests** com pelo menos uma revisão, mesmo em equipes pequenas.

### 9.2 Engenharia de requisitos e rastreabilidade

- Criar uma **matriz de rastreabilidade** mantida no repositório: `RN → endpoint → classe/método → teste → status`.
- Registrar **critérios de aceitação** por operação, copiados do contrato e verificados antes do commit.
- Instituir um **formulário simples de mudança** (o que muda, por quê, impacto no consumidor, aprovação). A alteração de `DELETE` para `PATCH`, por exemplo, exigiria essa análise.
- Manter um **glossário** curto (insumo, movimentação, saldo, lote, setor) para evitar interpretações divergentes.
- Usar **histórias de usuário** para dar contexto às regras: "Como almoxarife, quero registrar uma saída para que o saldo reflita a retirada real".

### 9.3 Arquitetura e código

- Manter a arquitetura em camadas, que está adequada ao contrato.
- Extrair a lógica de movimentação para um **serviço de domínio** com métodos menores (`validarEntrada`, `validarSaida`, `calcularSaldo`), melhorando coesão e testabilidade.
- Adotar **Bean Validation** (`@NotBlank`, `@NotNull`, `@Positive`, `@Size`) nos DTOs e `@Valid` nos controllers, complementando (não substituindo) as regras de negócio.
- Introduzir **paginação** nas listagens e mover o filtro de nome para a consulta JPQL, evitando carregar a tabela inteira.
- Adotar **MapStruct** ou mapeadores dedicados para reduzir repetição nos métodos `paraResponse`.
- Versionar a API (`/api/v1`) e publicar **OpenAPI/Swagger**.
- Trocar `schema.sql` + `data.sql` por **Flyway** ou **Liquibase**, com seeds separados por perfil (nunca em produção).
- Remover o `DataLoader` com senha fixa e criar o administrador por variável de ambiente ou comando administrativo.

### 9.4 Testes e qualidade

Adotar a **pirâmide de testes**:

| Nível | Ferramentas | O que testar |
| --- | --- | --- |
| Unitário | JUnit 5 + Mockito | Regras de `Validacao`, cálculo de saldo, validações de saída/entrada, serviços com repositórios mockados |
| Integração | `@SpringBootTest` + `MockMvc` + H2 ou Testcontainers | As 26 operações, códigos HTTP, JSON de resposta, segurança e tratamento de erros |
| Contrato | Postman/Newman ou REST Assured | Fidelidade ao contrato: verbos, rotas, campos e status |
| Concorrência | JUnit + `ExecutorService` + Testcontainers (MySQL) | Duas saídas simultâneas não podem deixar saldo negativo |
| Cobertura | JaCoCo | Meta inicial de 70% nas camadas service e controller |

Ações imediatas:

1. Criar `src/test/resources/application-test.properties` com H2 em modo MySQL e `ddl-auto=create-drop`.
2. Escrever testes unitários para as 16 RNs, começando por RN-01 a RN-06.
3. Escrever testes de integração para os fluxos críticos: cadastro, login, entrada, saída, saldo insuficiente, alerta e inativação.
4. Versionar a coleção Postman e o relatório de testes.
5. Executar tudo em pipeline (GitHub Actions) a cada push.

### 9.5 Segurança

- Remover credenciais do repositório e usar **variáveis de ambiente** ou `.env` não versionado.
- Exigir segredo JWT forte, sem valor padrão utilizável, e falhar a inicialização se ele não estiver definido.
- Criar o usuário administrador com senha definida no primeiro uso, nunca `admin123`.
- Adicionar **rate limiting** no login, cabeçalhos de segurança e configuração explícita de CORS.
- Registrar tentativas de login inválidas e eventos administrativos.
- Em evolução futura, considerar **perfis de acesso** (almoxarife, gestor), ainda que o contrato atual defina permissões iguais.

### 9.6 DevOps e documentação

- **Docker Compose** com MySQL e a API, eliminando dependência do XAMPP local.
- **Pipeline de CI** com `mvn verify`, testes, análise estática e publicação do artefato.
- **Perfis** `dev`, `test` e `prod`, com configurações distintas e nenhum segredo versionado.
- **README sincronizado com o código**, contendo pré-requisitos, variáveis, execução, testes e exemplos reais.
- **ADRs** (*Architecture Decision Records*) curtos para decisões como inativação lógica, bloqueio pessimista e escolha do banco.
- **Relatório de testes** padronizado, com data, ambiente, entrada, resultado esperado, resultado observado e evidência.
- Remover do repositório artefatos como `mvn_run.log` e `HELP.md` padrão.

### 9.7 Priorização

| Melhoria | Prioridade | Esforço | Resultado esperado |
| --- | --- | --- | --- |
| Corrigir `schema.sql`/`data.sql` (não recriar tabelas nem sobrescrever saldos) | Imediata | Baixo | Preservação dos dados após reinício |
| Restaurar `DELETE` conforme contrato ou formalizar mudança | Imediata | Baixo | Integração correta com o front-end |
| Atualizar README e configuração | Imediata | Baixo | Execução reproduzível |
| Remover segredos e senha padrão | Imediata | Baixo | Segurança básica |
| Testes unitários das RNs críticas | Alta | Médio | Confiança nas regras de negócio |
| Testes de integração com H2/Testcontainers | Alta | Médio | Verificação das 26 operações |
| Coleção Postman + relatório de testes | Alta | Baixo | Entregáveis completos |
| Bean Validation nos DTOs | Média | Baixo | Erros consistentes por campo |
| Paginação e filtros no banco | Média | Médio | Escalabilidade |
| Flyway/Liquibase e perfis | Média | Médio | Evolução segura do schema |
| Docker Compose + CI | Média | Médio | Padronização e automação |
| OpenAPI e versionamento `/api/v1` | Baixa | Médio | Documentação viva e evolução |

### 9.8 Roadmap sugerido (três ciclos)

| Ciclo | Foco | Entregáveis |
| --- | --- | --- |
| **Ciclo 1 — Estabilização** | Corrigir o que compromete o contrato e os dados | `schema.sql`/`data.sql` corrigidos; `DELETE` restaurado ou mudança aprovada; README sincronizado; segredos removidos; coleção Postman versionada |
| **Ciclo 2 — Qualidade** | Criar rede de segurança | Testes unitários das RN-01 a RN-16; testes de integração com H2; teste de concorrência; relatório de testes; JaCoCo |
| **Ciclo 3 — Evolução** | Profissionalizar a entrega | Flyway, perfis, Docker Compose, CI, OpenAPI, paginação e versionamento da API |

---

## 10. Reflexão final

### 10.1 O que a prática revelou sobre a teoria

O projeto mostra que **boas práticas de projeto podem surgir antes do domínio formal dos modelos de processo**. A equipe aplicou separação de camadas, DTOs, injeção de dependência, tratamento centralizado de erros e controle transacional sem necessariamente nomear esses conceitos. Isso confirma que a Engenharia de Software não é apenas um conjunto de etapas burocráticas: muitos de seus princípios são respostas naturais a problemas concretos.

Ao mesmo tempo, a análise evidencia que **práticas isoladas não substituem um processo**. A arquitetura estava boa, mas o schema apagava todos os dados a cada inicialização; a segurança estava bem implementada, mas as credenciais estavam versionadas; o contrato era claro, mas foi alterado sem controle; as regras estavam corretas, mas não havia testes que as comprovassem. Ou seja, o projeto teve **qualidade local alta e qualidade global frágil**.

### 10.2 O que faríamos diferente

1. **Planejar antes de codificar**, transformando o contrato em backlog verificável e em critérios de aceitação.
2. **Registrar a rastreabilidade** desde o início, ligando cada RN ao código e ao teste.
3. **Testar enquanto se desenvolve**, começando pelas regras de maior risco (saldo, concorrência, transação).
4. **Separar configuração de código**, com perfis e variáveis de ambiente.
5. **Tratar o contrato como interface pública**, exigindo análise de impacto para qualquer mudança.
6. **Fazer commits menores e revisões**, evitando o commit inicial com 66 arquivos.
7. **Documentar decisões**, não apenas o funcionamento.

### 10.3 Conclusão

O Projeto Integrador cumpriu seu papel didático: entregou uma API funcional, com arquitetura adequada e várias regras de negócio corretamente implementadas. A análise de Engenharia de Software revela, porém, que o sucesso funcional não é suficiente. Um sistema pronto para evoluir exige processo definido, requisitos rastreáveis, testes automatizados, configuração segura e documentação confiável.

As melhorias propostas são viáveis e priorizadas: as ações imediatas resolvem riscos críticos com pouco esforço; as de médio prazo criam uma base de qualidade; as de longo prazo profissionalizam a entrega. A principal lição é que **Engenharia de Software é o que transforma um código que funciona em um produto que se mantém**.

---

## 11. Referências

- SOMMERVILLE, Ian. *Engenharia de Software*. 10. ed. São Paulo: Pearson, 2019.
- PRESSMAN, Roger S.; MAXIM, Bruce R. *Engenharia de Software: uma abordagem profissional*. 8. ed. Porto Alegre: AMGH, 2016.
- PROJECT MANAGEMENT INSTITUTE. *Um Guia do Conhecimento em Gerenciamento de Projetos (PMBOK)*. 7. ed. Newtown Square: PMI, 2021.
- SCHWABER, Ken; SUTHERLAND, Jeff. *O Guia do Scrum*. 2020.
- BECK, Kent. *Extreme Programming Explained: Embrace Change*. 2. ed. Boston: Addison-Wesley, 2004.
- FOWLER, Martin. *Patterns of Enterprise Application Architecture*. Boston: Addison-Wesley, 2002.
- SPRING. *Spring Boot Reference Documentation* e *Spring Security Reference*. Disponível em: https://spring.io/projects.
- OWASP. *OWASP Top 10*. Disponível em: https://owasp.org/www-project-top-ten/.
- SENAI. *Enunciado do Projeto Integrador — Indústria de Bebidas*. Versão 1.0, nov. 2026.
- SENAI. *Contrato Técnico da API REST — Indústria de Bebidas*. Versão 1.0, nov. 2026.

---

## Anexo A — Índice de evidências

| Evidência | Localização | Uso na análise |
| --- | --- | --- |
| Especificação do projeto | `Enunciado_Projeto_Integrador_Industria_Bebidas.docx.pdf` | Escopo, tecnologias, entregáveis e critérios |
| Contrato da API | `Contrato_Tecnico_API_Industria_Bebidas.docx.pdf` | 26 operações, formatos, RNs e convenções |
| Dependências e versões | `pom.xml` | Stack, versões e escopo do H2 |
| Configuração | `src/main/resources/application.properties` | Banco, JPA, JWT e inicialização |
| Esquema e seed | `src/main/resources/db/schema.sql`, `data.sql` | Modelagem, restrições e NC-03/NC-04 |
| Arquitetura | `src/main/java/.../controller`, `service`, `repository`, `dtos` | Camadas, DTOs e padrões |
| Segurança | `security/SecurityConfig.java`, `JwtService.java`, `JwtAuthenticationFilter.java` | JWT, BCrypt, rotas públicas e stateless |
| Regras de negócio | `service/MovimentacaoService.java`, `InsumoService.java`, `AlertaService.java` | RN-01 a RN-16 |
| Tratamento de erros | `exception/GlobalExceptionHandler.java`, `ApiException.java`, `ErroResponse.java` | Padronização de respostas |
| Validações | `util/Validacao.java` | Regras de quantidade, CNPJ e filtros |
| Concorrência | `repository/InsumoRepository.java` (`findByIdForUpdate`) | RN-03 |
| Teste existente | `src/test/java/.../ControleBebidasApplicationTests.java` | Cobertura de testes |
| Resultado do teste | `target/surefire-reports/...txt` | 1 teste, 0 falhas |
| Histórico | `git log`, `git show --stat` | Processo, autores, commits e conflito |
| Documentação | `README.md` | Divergências de configuração e rotas |

---

## Anexo B — Roteiro mínimo de testes

| ID | Cenário | Requisito | Resultado esperado |
| --- | --- | --- | --- |
| T01 | Cadastrar usuário válido | Contrato — POST /usuarios | 201, JSON sem senha |
| T02 | Cadastrar login duplicado | Unicidade de login | 409 |
| T03 | Login válido | Contrato — POST /auth/login | 200, token e `expiraEm=3600` |
| T04 | Login com senha incorreta ou usuário inativo | Segurança | 401 |
| T05 | Acessar rota protegida sem token | RN-14 | 401 |
| T06 | Consultar `/usuarios/me` | Identidade via JWT | 200, usuário do token |
| T07 | Criar setor com nome duplicado ativo | Contrato — setores | 409 |
| T08 | Criar fornecedor com CNPJ inválido | Validação | 400 |
| T09 | Criar insumo | RN-01 | 201, `quantidadeAtual=0` |
| T10 | Registrar entrada | RN-02 | Saldo anterior + quantidade |
| T11 | Registrar saída válida | RN-02, RN-05 | Saldo anterior − quantidade; histórico com usuário e data |
| T12 | Saída maior que o saldo | RN-03 | 409, saldo inalterado |
| T13 | Duas saídas simultâneas acima do saldo | RN-03 | Uma sucede, outra recebe 409; saldo nunca negativo |
| T14 | Movimentação com data futura | RN-13 | 400 |
| T15 | Saída sem setor | RN-06 | 400 |
| T16 | Saída com lote ou validade | RN-06 | 400 |
| T17 | Movimentar insumo inativo | RN-08 | 409 |
| T18 | Consultar alertas com saldo igual ao mínimo | RN-12 | Insumo aparece como `CRITICO` |
| T19 | Inativar insumo com histórico | RN-07, RN-08 | 204; histórico preservado; consulta por ID retorna `ativo=false` |
| T20 | Listar cadastros sem filtro | RN-09 | Apenas ativos |
| T21 | Listar com `ativo=todos` | RN-09 | Ativos e inativos |
| T22 | Reativar via PUT com `ativo=true` | RN-10 | 200, `ativo=true` |
| T23 | Quantidade fracionária em unidade `UN` | RN-02 | 400 |
| T24 | Reiniciar a aplicação após movimentações | RN-01, RN-04, RN-07 | Cadastros, histórico e saldos permanecem (hoje falha — NC-03) |
| T25 | Consultar ID inexistente | Contrato | 404 |
| T26 | Enviar enum inválido | Validação | 400 |

---

## Anexo C — Modelo de registro de teste

| Campo | Conteúdo |
| --- | --- |
| Identificador | T__ |
| Data e hora | |
| Ambiente | Sistema operacional, Java, banco, versão da API |
| Requisito / RN | |
| Pré-condições | |
| Entrada | Método, URL, headers, corpo JSON |
| Resultado esperado | Status e corpo |
| Resultado observado | Status e corpo |
| Evidência | Print, log ou saída do Postman/Newman |
| Situação | Aprovado / Reprovado |
| Observações | |
