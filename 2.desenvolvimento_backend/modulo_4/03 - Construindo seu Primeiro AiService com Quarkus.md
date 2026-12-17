---
aliases:
  - Aula 03 - Construindo seu Primeiro AI Service
  - Construindo seu Primeiro AiService com Quarkus
tags:
  - java
  - quarkus
  - langchain4j
  - ollama
  - rag
  - easy-rag
  - jax-rs
  - modulo_4
---

# Construindo seu Primeiro AiService com Quarkus

Nesta etapa prática, os conceitos de [[01 - Overview e Fundamentos de IA Corporativa]] e [[02 - Como um LLM Pensa e o Papel do LangChain4j]] são materializados no projeto **Agente de Suporte para Agência de Viagem** (`travel-agency-ai`), conectando o Quarkus a um LLM local via Ollama e evoluindo de respostas genéricas para respostas contextualizadas com **Easy RAG**.

---

## 1. Criando o Projeto Quarkus

O esqueleto do projeto é gerado via Maven com o plugin oficial do Quarkus, garantindo a estrutura padrão e as dependências necessárias desde o início:

```bash
mvn "io.quarkus.platform:quarkus-maven-plugin:3.2.10.Final:create" \
  -DprojectGroupId="dev.ia" \
  -DprojectArtifactId="travel-agency-ai" \
  -Dextensions="quarkus-rest,quarkus-langchain4j-ollama"
```

### Papel das extensões selecionadas

- **`quarkus-rest`**: fornece a implementação de Jakarta REST (JAX-RS) no Quarkus para exposição de endpoints HTTP (ver [[10 - XML em Java (JAXB, JAX-RS e JAX-WS)]]).
- **`quarkus-langchain4j-ollama`**: integra o LangChain4j ao ecossistema CDI/build-time do Quarkus e disponibiliza o cliente de comunicação com o servidor Ollama.

---

## 2. Configurando a Conexão com o Ollama

Em `src/main/resources/application.properties`, configuram-se o endereço do servidor Ollama local, o modelo utilizado e o tempo limite de resposta:

```properties
# URL base do servidor Ollama rodando localmente.
quarkus.langchain4j.ollama.base-url=http://localhost:11434/

# ID do modelo que o LangChain4j invocará no Ollama (baixado previamente com `ollama pull gpt-oss:20b`).
quarkus.langchain4j.ollama.chat-model.model-id=gpt-oss:20b

# Timeout da chamada: inferência local em modelos de 20B pode levar vários segundos,
# então o padrão curto de clientes HTTP precisa ser ampliado para evitar falhas prematuras.
quarkus.langchain4j.ollama.timeout=60s
```

> **Nota de versão**: na versão utilizada pelo projeto de referência (`3.2.10.Final` / extensões correspondentes), a propriedade do modelo é `quarkus.langchain4j.ollama.chat-model.model-id` e o timeout fica em `quarkus.langchain4j.ollama.timeout`. Em versões mais recentes do `quarkus-langchain4j-ollama`, a propriedade equivalente é `quarkus.langchain4j.ollama.chat-model.model-name` (e `quarkus.langchain4j.timeout` como fallback global).

---

## 3. Implementando o Primeiro `AiService`

Com LangChain4j no Quarkus, a comunicação com o LLM é declarada por meio de uma interface Java. O Quarkus gera a implementação concreta **em tempo de compilação** (evitando reflexão pesada em runtime) e a registra como um bean gerenciado por CDI.

Crie `src/main/java/dev/ia/TravelAgentAssistant.java`:

```java
package dev.ia;

import io.quarkiverse.langchain4j.RegisterAiService;

// Instrui o Quarkus a gerar em build-time uma implementação concreta desta interface
// conectada ao ChatLanguageModel configurado em application.properties.
@RegisterAiService
public interface TravelAgentAssistant {

    /**
     * Envia a mensagem do usuário ao LLM configurado e retorna a resposta textual.
     *
     * @param userMessage Mensagem ou pergunta do usuário.
     * @return Resposta gerada pelo modelo de linguagem.
     */
    String chat(String userMessage);
}
```

---

## 4. Expondo o Serviço via Endpoint REST

Em seguida, cria-se um recurso JAX-RS que injeta `TravelAgentAssistant` via `@Inject` sem conhecer nenhum detalhe de HTTP, JSON ou provedor de LLM:

Crie `src/main/java/dev/ia/TravelAgentResource.java`:

```java
package dev.ia;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/travel")
public class TravelAgentResource {

    // O Quarkus injeta o proxy gerado para a interface @RegisterAiService.
    @Inject
    TravelAgentAssistant assistant;

    @POST
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public String ask(String question) {
        return assistant.chat(question);
    }
}
```

---

## 5. Executando e Testando o Fluxo Base

1. Inicie a aplicação em modo de desenvolvimento (com *Live Coding* habilitado):

```bash
mvn quarkus:dev
```

2. Em outro terminal, envie uma requisição `POST` para o endpoint `/travel`:

```bash
curl -X POST -H "Content-Type: text/plain" \
  -d "Estou planejando uma viagem para o Japao. Qual a melhor epoca do ano para visitar e por que? Responda em portugues." \
  http://localhost:8080/travel
```

3. **Resultado observado**: o modelo `gpt-oss:20b` responde corretamente com base no conhecimento geral adquirido em seu pré-treinamento — porém a resposta é **genérica**, pois o modelo não conhece pacotes, preços ou políticas internas da agência de viagem.

---

## 6. Resolvendo Respostas Genéricas com Easy RAG

Para que o agente responda com base em dados privados do negócio sem precisar re-treinar o modelo, aplica-se **Retrieval-Augmented Generation (RAG)**. A extensão **Easy RAG** do Quarkus automatiza a ingestão, segmentação, geração de *embeddings* em memória e conexão com o `AiService` existente.

### Passo a passo da implementação

1. Adicione a extensão `quarkus-langchain4j-easy-rag` ao projeto:

```bash
mvn quarkus:add-extension -Dextensions="quarkus-langchain4j-easy-rag"
```

2. Crie o diretório `src/main/resources/rag` e adicione o arquivo `src/main/resources/rag/pacotes-viagem.md` com a base de conhecimento da agência:

```markdown
### Pacote Aventura Amazônia
* Duração: 7 dias e 6 noites.
* Atividades: Focagem noturna de jacarés, caminhada na selva, visita a comunidades ribeirinhas.
* Política de cancelamento: Reembolso de 80% com 30 dias de antecedência.
* Preço: R$ 4.500,00 por pessoa.

### Pacote Tesouros do Egito
* Duração: 10 dias e 9 noites.
* Atividades: Visita às pirâmides de Gizé, cruzeiro no Nilo, tour pelo Museu do Cairo.
* Política de cancelamento: Reembolso de 50% com 30 dias de antecedência.
* Preço: R$ 12.800,00 por pessoa.
```

3. Configure o caminho da base de documentos em `src/main/resources/application.properties`:

```properties
# Diretório lido na inicialização pelo Easy RAG para indexar os documentos em memória.
quarkus.langchain4j.easy-rag.path=src/main/resources/rag
```

> **Por que Easy RAG funciona como ponto de partida e quando substituí-lo?**
> Por padrão, o Easy RAG lê os arquivos do diretório especificado no startup e mantém os *embeddings* em memória. Isso elimina infraestrutura externa nos primeiros passos, mas não escala para grandes volumes nem persiste índices entre reinicializações (a menos que seja habilitada a reutilização em arquivo via `quarkus.langchain4j.easy-rag.reuse-embeddings.enabled=true`). Em produção, substitui-se por um banco vetorial dedicado, como PgVector.

4. Faça uma pergunta que só pode ser respondida com base nos documentos privados:

```bash
curl -X POST -H "Content-Type: text/plain" \
  -d "Qual a politica de cancelamento para o pacote Aventura Amazonia? Responda em portugues." \
  http://localhost:8080/travel
```

5. **Resultado esperado**: o Easy RAG recupera o trecho referente ao *Pacote Aventura Amazônia*, injeta esse contexto no *prompt* enviado ao `gpt-oss:20b` e retorna a política exata da agência (*reembolso de 80% com 30 dias de antecedência*).

---

## 7. Resumo e Próximos Passos

Ao final destas três primeiras aulas, o fluxo completo de ponta a ponta está operacional:

1. Projeto Quarkus criado com suporte a REST e LangChain4j + Ollama.
2. LLM `gpt-oss:20b` conectado 100% localmente, garantindo privacidade e custo zero por token.
3. Serviço de IA implementado de forma declarativa com `@RegisterAiService`.
4. Endpoint HTTP `/travel` exposto via JAX-RS.
5. Pipeline básico de RAG ativado com **Easy RAG** e uma linha de configuração.

**Próxima evolução**: substituir o Easy RAG em memória por uma solução de RAG robusta e persistente utilizando banco de dados vetorial (**PgVector**).

---

## Referências Oficiais

- [Quarkus LangChain4j — Ollama Guide](https://docs.quarkiverse.io/quarkus-langchain4j/dev/guide-ollama.html)
- [Quarkus LangChain4j — Easy RAG](https://docs.quarkiverse.io/quarkus-langchain4j/dev/rag-easy-rag.html)
- [Quarkus — Getting Started with Jakarta REST (`quarkus-rest`)](https://quarkus.io/guides/rest)
