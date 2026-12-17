---
aliases:
  - Aula 01 - Overview e Fundamentos
  - Overview e Fundamentos de IA Corporativa
tags:
  - java
  - ia
  - quarkus
  - langchain4j
  - ollama
  - modulo_4
---

# Overview e Fundamentos de IA Corporativa

Este módulo aborda **IA Corporativa com Java e LangChain4j** sob a perspectiva do engenheiro de software backend. A premissa central é que, no ambiente corporativo, o papel do desenvolvedor Java não é treinar modelos de linguagem do zero (papel de cientistas de dados e pesquisadores de ML), mas **integrar LLMs pré-treinados aos sistemas legados e corporativos existentes** (ERPs, CRMs, bancos de dados, APIs REST) com segurança, escalabilidade e governança.

---

## 1. IA Preditiva vs. IA Generativa

No ambiente corporativo, a inteligência artificial se divide em duas vertentes com propósitos, arquiteturas e contratos de saída fundamentalmente distintos:

| Característica | IA Preditiva | IA Generativa |
| --- | --- | --- |
| **Base tecnológica** | Modelos estatísticos e Machine Learning clássico | Large Language Models (LLMs) |
| **Objetivo principal** | Analisar dados históricos para prever resultados ou classificar informações | Criar conteúdo novo e coerente em resposta a um *prompt* |
| **Tipo de saída** | Estruturada: número, categoria, probabilidade (`true`/`false`, *score*) | Não estruturada e criativa: linguagem natural, código, JSON |
| **Papel do desenvolvedor** | **Consumidor de modelo**: invoca um endpoint e processa uma resposta estruturada ("caixa-preta") | **Arquiteto cognitivo**: orquestra o fluxo de informação e o "raciocínio" do LLM |
| **Exemplo corporativo** | Score de crédito, detecção de fraude, previsão de *churn* | Agente que lê e-mails de clientes e gera respostas contextualizadas |

### Por que o papel do desenvolvedor muda na IA Generativa?

Na IA Preditiva, a integração é determinística no contrato: envia-se um vetor de *features* e recebe-se uma predição tipada. Na IA Generativa, o modelo não entrega o resultado final pronto de forma isolada — o desenvolvedor precisa projetar todo o fluxo de contexto da aplicação:

1. **Determinar se e quais informações externas são necessárias** antes da chamada ao modelo (ex.: RAG — *Retrieval-Augmented Generation*).
2. **Formatar essas informações** em estruturas e *prompts* eficazes que restrinjam alucinações.
3. **Definir e disponibilizar ferramentas (*Tools*)** que o LLM possa acionar para consultar dados vivos ou executar ações no sistema.
4. **Validar e utilizar a resposta gerada**, garantindo aderência às regras de negócio e formato esperado.

---

## 2. Foco em Integração e a Democratização da IA

Quando uma tecnologia de base se torna comoditizada e acessível, o valor de engenharia migra da **criação do modelo** para a **integração aos processos de negócio**:

- **Ollama** democratiza a execução de modelos ao permitir rodar LLMs localmente na máquina do desenvolvedor ou em infraestrutura privada.
- **LangChain4j** abstrai a complexidade de comunicação com diferentes provedores de LLMs e bancos vetoriais por meio de uma API Java unificada.

Nesse cenário, o ecossistema Java se destaca para aplicações corporativas de IA por três razões estruturais:

- **Escalabilidade e Performance**: runtimes modernos como o **Quarkus** entregam baixo consumo de memória e startup rápido em nuvem.
- **Segurança**: modelo maduro de autenticação, autorização e controle de dados sensíveis exigido em ambientes corporativos.
- **Ecossistema maduro**: décadas de bibliotecas consolidadas para conectividade, transações, mensageria e resiliência (ver [[1 - Por que Java?]]).

---

## 3. Stack Tecnológica do Módulo

A arquitetura do projeto de referência apoia-se em três pilares complementares:

### 3.1 Quarkus (Runtime da Aplicação)

Runtime Java *cloud-native* ("Supersônico e Subatômico") escolhido por unir eficiência em produção com produtividade no ciclo de desenvolvimento (*Developer Joy*):

- **Performance**: baixo consumo de memória, startup em milissegundos e menor custo operacional (TCO) em nuvem.
- **Live Coding**: alterações no código refletem instantaneamente sem reiniciar o processo JVM.
- **Dev UI**: painel interativo em modo de desenvolvimento para inspecionar extensões, configurações e serviços (incluindo os endpoints e modelos do LangChain4j).
- **Dev Services**: provisiona automaticamente serviços de apoio em containers (via Testcontainers), como bancos de dados vetoriais, sem configuração manual prévia.

### 3.2 LangChain4j (Orquestração de IA)

Framework Java que atua como camada de orquestração entre a aplicação e os LLMs:

- **API Unificada**: abstrai a comunicação com dezenas de modelos e bancos vetoriais, evitando *vendor lock-in* — trocar um modelo local no Ollama por um serviço em nuvem (como OpenAI) exige apenas ajuste de configuração.
- **Padrões prontos**: fornece abstrações declarativas e componentes reutilizáveis para padrões como RAG, *Chat Memory* e *Agents & Tools* (detalhados em [[02 - Como um LLM Pensa e o Papel do LangChain4j]]).

### 3.3 Ollama (Servidor Local de LLMs)

Servidor para execução local e *offline* de modelos de linguagem:

- **Privacidade**: garante que nenhum dado corporativo sensível trafegue para APIs externas de terceiros.
- **Desenvolvimento ágil**: elimina latência de rede e custos por *token* durante o ciclo de desenvolvimento e experimentação.

---

## 4. Projeto de Referência e Arquitetura Evolutiva

O projeto prático desenvolvido ao longo do módulo é um **Agente de Suporte para Agência de Viagem** (`travel-agency-ai`), que evolui de um chatbot baseado em documentos estáticos para um agente autônomo capaz de executar ações reais (verificar status de reserva, realizar cancelamento, etc.).

### 4.1 Arquitetura Inicial (Easy RAG local)

No estágio inicial (implementado em [[03 - Construindo seu Primeiro AiService com Quarkus]]), o fluxo de dados segue a sequência:

1. O usuário envia uma pergunta (via endpoint REST ou WebSocket).
2. O endpoint JAX-RS no Quarkus recebe a requisição.
3. O endpoint invoca um `AiService` declarativo do LangChain4j.
4. O LangChain4j utiliza **Easy RAG** para buscar trechos relevantes em documentos de texto mantidos em memória.
5. O *prompt* do usuário é "aumentado" com o contexto recuperado e enviado ao LLM rodando no Ollama.
6. O LLM gera a resposta contextualizada, que é retornada ao usuário.

### 4.2 Plano de Evolução Arquitetural

A arquitetura evolui de forma incremental ao longo das etapas do curso:

1. **Módulo 2 — RAG Persistente**: a base de conhecimento em memória (Easy RAG) é substituída por um banco de dados vetorial persistente e escalável com **PgVector**.
2. **Módulo 3 — Agentes Inteligentes**: o sistema passa a atuar como um agente autônomo usando **Tools** (métodos Java anotados com `@Tool`) para interagir com outros sistemas, como o banco de dados de reservas.
3. **Módulo 4 — Integração Avançada (MCP)**: as *Tools* são desacopladas da aplicação principal e expostas como microsserviços independentes via **Model Context Protocol (MCP)**.

---

## 5. Preparação do Ambiente

Para acompanhar os exemplos práticos a partir da [[03 - Construindo seu Primeiro AiService com Quarkus]], o ambiente requer:

1. **OpenJDK**: versão **24 ou superior**.
2. **Apache Maven**: gerenciador de build e dependências (ver [[6.2 - Maven]]).
3. **Docker ou Podman**: runtime de containers utilizado pelos *Dev Services* do Quarkus.
4. **Ollama**: instalado a partir de [ollama.com](https://ollama.com).
5. **Modelo local `gpt-oss:20b`**: baixado via CLI do Ollama antes da execução da aplicação:

```bash
ollama pull gpt-oss:20b
```

---

## Referências Oficiais

- [Quarkus — Documentação Oficial](https://quarkus.io/guides/)
- [Quarkus LangChain4j — Documentação da Extensão](https://docs.quarkiverse.io/quarkus-langchain4j/dev/index.html)
- [LangChain4j — Documentação Oficial](https://docs.langchain4j.dev/)
- [Ollama — Documentação e Biblioteca de Modelos](https://ollama.com/library)
