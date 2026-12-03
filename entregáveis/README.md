# Entregáveis — Projeto Integrador Indústria de Bebidas

Esta pasta reúne os entregáveis solicitados no **Enunciado** e no **Contrato Técnico da API REST**.

## Organização

| Pasta / arquivo | Entregável | Origem |
| --- | --- | --- |
| `Programação/` | Código-fonte completo do projeto Spring Boot, dependências e instruções | Enunciado, item 7 |
| `Banco de dados/schema.sql` | Criação do banco e das tabelas | Contrato, item 9 |
| `Banco de dados/data.sql` | Carga de demonstração | Contrato, item 9 |
| `Modelagem/DER.md` | DER (Diagrama Entidade-Relacionamento) | Disciplina de Modelagem |
| `Modelagem/DER.mmd` / `DER.puml` | Fontes editáveis do DER (Mermaid e PlantUML) | Disciplina de Modelagem |
| `Modelagem/Dicionario_de_Dados.md` | Dicionário de dados | Disciplina de Banco de Dados |
| `Modelagem/Roteiro_Diagramas_Sequencia.md` | Roteiro + diagramas de sequência (Mermaid) dos fluxos principais | Disciplina de Modelagem |
| `Modelagem/sequencias/*.mmd` | Fontes Mermaid editáveis de cada diagrama de sequência | Disciplina de Modelagem |
| `Postman/Controle_Bebidas.postman_collection.json` | Coleção com as 26 operações (33 requisições, incluindo apoio) | Enunciado, item 7 |
| `Postman/Controle_Bebidas.postman_environment.json` | Ambiente local do Postman | Enunciado, item 7 |
| `Testes/Relatorio_Testes.md` | Relatório de testes (esperado × observado × evidência) | Enunciado, item 7 |
| `Testes/evidencias/` | Log do Maven, relatórios Surefire e resumo da execução | Enunciado, item 7 |
| `Documentacao/Documento_Tecnico.md` | Ferramentas, versões, banco, configurações e arquitetura | Enunciado, item 7 |
| `Documentacao/Guia_do_Codigo.md` | Guia de estudo do código, com o mapa de cada regra de negócio | Apoio de estudo |
| `Documentacao/Roteiro_Demonstracao.md` | Roteiro da demonstração prática e checklist | Enunciado, itens 7 e 9 |

## Resumo do que foi entregue

- API REST em **Java 17+ / Spring Boot 4.2.0**, com camadas Controller, Service e Repository.
- **26 operações** do contrato implementadas, incluindo `DELETE` de usuários, setores, fornecedores e insumos.
- Autenticação **JWT** com expiração de 3600 segundos e senhas em **BCrypt**.
- Regras de estoque transacionais, bloqueio pessimista para concorrência e histórico imutável.
- Banco **MySQL** (XAMPP) para execução padrão e **H2** para testes automatizados.
- **25 testes automatizados** aprovados (CT01 a CT22 + exclusão física/lógica + rollback real).
- Coleção **Postman** pronta para importar e executar.

## Execução rápida

```bat
cd Programação
mvnw.cmd spring-boot:run
```

API: `http://localhost:8080/api`

Testes:

```bat
mvnw.cmd test
```

Credenciais de demonstração:

| Login | Senha |
| --- | --- |
| `admin` | `admin123` |
| `joao.silva` | `Senha123` |
| `maria.santos` | `Senha123` |

Consulte `Programação/README.md` para detalhes de configuração do MySQL e `Documentacao/Documento_Tecnico.md` para a visão técnica completa.
