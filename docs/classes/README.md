# Explicação das Classes — Controle de Bebidas

Esta pasta contém **um arquivo `.md` para cada classe Java** do projeto, escrito em linguagem
simples para quem não tem conhecimento de programação.

Cada documento tem duas seções:

1. **Explicação geral** — o que a classe é, para que serve e como se encaixa no sistema.
2. **Explicação linha por linha** — o que cada linha do código faz (as linhas de `import` foram
   omitidas de propósito).

> Observação: a pasta `entregaveis/codigo fonte/` contém uma **cópia idêntica** do código de
> `src/` (mesmos 56 arquivos, conteúdo igual). Portanto esta documentação vale para as duas
> cópias.

## Por onde começar

Se você quer entender o sistema como um todo, leia nesta ordem:

| Ordem | Arquivo | Por quê |
|---|---|---|
| 1 | [ControleBebidasApplication](ControleBebidasApplication.md) | É onde o sistema liga. |
| 2 | [Insumo](Insumo.md), [Fornecedor](Fornecedor.md), [Setor](Setor.md), [Usuario](Usuario.md), [Movimentacao](Movimentacao.md) | São as "fichas" dos dados: estoque, empresas, setores, pessoas e histórico. |
| 3 | [MovimentacaoService](MovimentacaoService.md) | É o coração: calcula o saldo do estoque. |
| 4 | [InsumoController](InsumoController.md) | Mostra como a internet conversa com o sistema. |
| 5 | [SecurityConfig](SecurityConfig.md) e [JwtService](JwtService.md) | Explicam quem pode acessar o quê. |

## Todas as classes por pasta

### Raiz

| Classe | O que é |
|---|---|
| [ControleBebidasApplication](ControleBebidasApplication.md) | Classe principal que inicia a API. |

### `model` — os dados

| Classe | O que é |
|---|---|
| [Insumo](Insumo.md) | Item de estoque (açúcar, garrafa, concentrado...). |
| [Fornecedor](Fornecedor.md) | Empresa que vende os insumos. |
| [Setor](Setor.md) | Setor da fábrica que recebe o material. |
| [Usuario](Usuario.md) | Pessoa que acessa o sistema. |
| [Movimentacao](Movimentacao.md) | Registro de uma entrada ou saída de estoque. |
| [Alerta](Alerta.md) | Aviso temporário de estoque baixo. |

### `enums` — listas de opções

| Classe | O que é |
|---|---|
| [TipoMovimentacao](TipoMovimentacao.md) | Entrada ou saída. |
| [UnidadeMedida](UnidadeMedida.md) | Unidade, quilo ou litro. |
| [SituacaoAlerta](SituacaoAlerta.md) | Gravidade do alerta. |

### `dtos` — os formulários e respostas da API

**Insumos**

| Classe | O que é |
|---|---|
| [InsumoRequestDTO](InsumoRequestDTO.md) | Formulário de cadastro de insumo. |
| [InsumoAtualizacaoDTO](InsumoAtualizacaoDTO.md) | Formulário de edição de insumo. |
| [InsumoResponseDTO](InsumoResponseDTO.md) | Formato de resposta de insumo. |

**Fornecedores**

| Classe | O que é |
|---|---|
| [FornecedorRequestDTO](FornecedorRequestDTO.md) | Formulário de cadastro de fornecedor. |
| [FornecedorAtualizacaoDTO](FornecedorAtualizacaoDTO.md) | Formulário de edição de fornecedor. |
| [FornecedorResponseDTO](FornecedorResponseDTO.md) | Formato de resposta de fornecedor. |

**Setores**

| Classe | O que é |
|---|---|
| [SetorRequestDTO](SetorRequestDTO.md) | Formulário de cadastro de setor. |
| [SetorAtualizacaoDTO](SetorAtualizacaoDTO.md) | Formulário de edição de setor. |
| [SetorResponseDTO](SetorResponseDTO.md) | Formato de resposta de setor. |

**Movimentações**

| Classe | O que é |
|---|---|
| [MovimentacaoRequestDTO](MovimentacaoRequestDTO.md) | Formulário de lançamento de entrada/saída. |
| [MovimentacaoResponseDTO](MovimentacaoResponseDTO.md) | Formato de resposta de movimentação. |
| [MovimentacaoFiltroDTO](MovimentacaoFiltroDTO.md) | Filtros da consulta de movimentações. |

**Usuários e login**

| Classe | O que é |
|---|---|
| [UsuarioCadastroDTO](UsuarioCadastroDTO.md) | Formulário de cadastro de usuário. |
| [UsuarioAtualizacaoDTO](UsuarioAtualizacaoDTO.md) | Formulário de edição de usuário. |
| [UsuarioResponseDTO](UsuarioResponseDTO.md) | Formato de resposta de usuário. |
| [LoginRequestDTO](LoginRequestDTO.md) | Formulário de login. |
| [TokenResponseDTO](TokenResponseDTO.md) | Resposta do login, com o token de acesso. |

**Alertas**

| Classe | O que é |
|---|---|
| [AlertaResponseDTO](AlertaResponseDTO.md) | Formato de resposta de alerta. |

### `repository` — acesso ao banco de dados

| Classe | O que é |
|---|---|
| [InsumoRepository](InsumoRepository.md) | Consultas da tabela de insumos. |
| [FornecedorRepository](FornecedorRepository.md) | Consultas da tabela de fornecedores. |
| [SetorRepository](SetorRepository.md) | Consultas da tabela de setores. |
| [UsuarioRepository](UsuarioRepository.md) | Consultas da tabela de usuários. |
| [MovimentacaoRepository](MovimentacaoRepository.md) | Consultas da tabela de movimentações. |

### `service` — as regras de negócio

| Classe | O que é |
|---|---|
| [InsumoService](InsumoService.md) | Regras de cadastro, edição e exclusão de insumos. |
| [FornecedorService](FornecedorService.md) | Regras dos fornecedores. |
| [SetorService](SetorService.md) | Regras dos setores. |
| [UsuarioService](UsuarioService.md) | Regras dos usuários e criptografia de senha. |
| [MovimentacaoService](MovimentacaoService.md) | Regras de entrada/saída e cálculo de saldo. |
| [AlertaService](AlertaService.md) | Regra de geração dos alertas de estoque. |
| [AuthService](AuthService.md) | Regra de autenticação (login). |

### `controller` — as portas de entrada da API

| Classe | O que é |
|---|---|
| [InsumoController](InsumoController.md) | Endereços `/api/insumos`. |
| [FornecedorController](FornecedorController.md) | Endereços `/api/fornecedores`. |
| [SetorController](SetorController.md) | Endereços `/api/setores`. |
| [UsuarioController](UsuarioController.md) | Endereços `/api/usuarios`. |
| [MovimentacaoController](MovimentacaoController.md) | Endereços `/api/movimentacoes`. |
| [AlertaController](AlertaController.md) | Endereços `/api/alertas`. |
| [AuthController](AuthController.md) | Endereço `/api/auth/login`. |

### `security` — quem pode acessar o quê

| Classe | O que é |
|---|---|
| [SecurityConfig](SecurityConfig.md) | Define rotas públicas e rotas protegidas. |
| [JwtService](JwtService.md) | Cria e lê os tokens de acesso. |
| [JwtAuthenticationFilter](JwtAuthenticationFilter.md) | Confere o token em cada pedido. |
| [RestAuthenticationEntryPoint](RestAuthenticationEntryPoint.md) | Resposta padrão para quem não está autenticado. |

### `exception` — tratamento de erros

| Classe | O que é |
|---|---|
| [ApiException](ApiException.md) | Erro de negócio com código HTTP. |
| [ErroResponse](ErroResponse.md) | Formato padrão das respostas de erro. |
| [GlobalExceptionHandler](GlobalExceptionHandler.md) | Centraliza o tratamento de todos os erros. |

### `util` — ferramentas de apoio

| Classe | O que é |
|---|---|
| [Validacao](Validacao.md) | Conferências reaproveitáveis (obrigatório, CNPJ, quantidade). |
| [DataLoader](DataLoader.md) | Cria o usuário administrador na primeira execução. |

### Testes

| Classe | O que é |
|---|---|
| [ControleBebidasApplicationTests](ControleBebidasApplicationTests.md) | Verifica se a aplicação consegue iniciar. |

## Glossário rápido

| Termo | Em palavras simples |
|---|---|
| **API** | Serviço que responde a pedidos de outros programas pela internet. |
| **JSON** | Formato de texto com pares "nome: valor", usado para trocar dados. |
| **Entity (entidade)** | Classe que representa uma tabela do banco de dados. |
| **DTO** | "Caixa" usada só para transportar dados entre o cliente e o servidor. |
| **Repository** | Camada que conversa com o banco de dados. |
| **Service** | Camada que contém as regras do negócio. |
| **Controller** | Camada que recebe os pedidos da internet. |
| **Token JWT** | Crachá digital que prova quem o usuário é. |
| **Criptografia** | Transformar um texto em código embaralhado, difícil de reverter. |
| **Transação** | Conjunto de operações que acontecem por inteiro ou não acontecem. |
| **HTTP 200 / 201 / 204** | Deu certo / criei algo / deu certo sem conteúdo. |
| **HTTP 400 / 401 / 404 / 409** | Pedido inválido / não autenticado / não encontrado / conflito. |
| **HTTP 500** | Erro interno no servidor. |
