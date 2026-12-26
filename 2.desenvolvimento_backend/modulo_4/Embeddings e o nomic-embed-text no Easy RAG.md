---
aliases:
  - nomic-embed-text
  - Modelo de embedding no Easy RAG
tags:
  - java
  - ia
  - quarkus
  - langchain4j
  - ollama
  - embeddings
  - rag
  - easy-rag
  - modulo_4
---

# Embeddings e o `nomic-embed-text` no Easy RAG

Ao adicionar o Easy RAG ao projeto `travel-agency-ai` (ver [[03 - Construindo seu Primeiro AiService com Quarkus]]), um segundo modelo apareceu no Ollama: o `nomic-embed-text`. Esta nota explica de onde ele veio, por que o RAG depende dele e quais são seus limites em português.

---

## 1. Por que o RAG usa dois modelos

Buscar e escrever são tarefas diferentes. O modelo de embedding só converte texto em vetor; o LLM só entra depois, para redigir a resposta. A teoria de vetores e similaridade está em [[02 - Como um LLM Pensa e o Papel do LangChain4j]].

| | `nomic-embed-text` | `qwen3.5` |
| --- | --- | --- |
| **Papel no RAG** | Encontrar trechos relevantes | Escrever a resposta |
| **Saída** | Vetor de 768 números | Texto |
| **Tamanho em disco** | 274 MB | 7,6 GB |
| **Abstração no LangChain4j 0.x** | `EmbeddingModel` | `ChatLanguageModel` |

Usar um modelo pequeno na busca compensa porque ele roda para cada trecho indexado e para cada pergunta.

---

## 2. Quem instalou o modelo

O modelo de embedding padrão da extensão `quarkus-langchain4j-ollama` é o `nomic-embed-text`. Se a versão da extensão tiver **Dev Services** para o Ollama, o Quarkus baixa sozinho os modelos que a aplicação usa. A ideia é não exigir preparação manual do ambiente de desenvolvimento.

O que muda entre as versões usadas no projeto (conferido nos JARs):

| Versão da extensão | Baixa o modelo sozinha? | Se o modelo não existir |
| --- | --- | --- |
| **0.11.0** (atual no `pom.xml`) | Não | O RAG falha até rodar `ollama pull` |
| **1.1.3** (usada por pouco tempo) | Sim, via `/api/pull` | O Dev Service faz o download |

No projeto, o modelo surgiu dez segundos depois de o Maven baixar a versão 1.1.3. O log do download não foi encontrado, mas a sequência indica que foi o Dev Service.

Com a 0.11.0, em outra máquina ou depois de apagar o modelo:

```bash
ollama pull nomic-embed-text
```

> Dev Services são um recurso de desenvolvimento. Em produção, os modelos precisam ser instalados no servidor Ollama como parte do deploy.

---

## 3. Onde o modelo entra no fluxo

**Na inicialização da aplicação:**

1. O Easy RAG lê os arquivos de `src/main/resources/rag`.
2. Divide o texto em trechos de até 300 tokens, com sobreposição de até 30.
3. O `nomic-embed-text` gera um vetor para cada trecho.
4. Os vetores são guardados em memória.

**A cada `POST /travel`:**

1. O `nomic-embed-text` gera o vetor da pergunta.
2. O Easy RAG recupera os trechos mais próximos.
3. O LLM recebe a pergunta com esses trechos e escreve a resposta.

A sobreposição existe para que uma informação cortada no limite de um trecho ainda apareça inteira no vizinho.

Configuração relevante na 0.11.0:

```properties
# Explícito para não depender do padrão da extensão, que pode mudar entre versões.
quarkus.langchain4j.ollama.embedding-model.model-id=nomic-embed-text:latest

quarkus.langchain4j.easy-rag.path=src/main/resources/rag

# Os valores abaixo são os padrões da 0.11.0.
quarkus.langchain4j.easy-rag.max-segment-size=300
quarkus.langchain4j.easy-rag.max-overlap-size=30

# O padrão é 5; "liste todos os pacotes" precisa recuperar os 6 pacotes.
quarkus.langchain4j.easy-rag.max-results=12
```

> **Nota de versão**: `quarkus.langchain4j.easy-rag.reuse-embeddings.enabled`, que evita recalcular os vetores a cada reinício, existe em versões mais recentes, mas não na 0.11.0.

---

## 4. Exemplo prático: medindo a similaridade

O programa abaixo usa só o JDK (17+). Com o Ollama rodando, execute `java SimilaridadeDemo.java`:

```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class SimilaridadeDemo {

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        double[] pergunta = embed("Posso desistir da viagem e receber meu dinheiro de volta?");

        var trechos = List.of(
                "Política de cancelamento: reembolso de 80% com 30 dias de antecedência.",
                "Atividades: focagem noturna de jacarés e caminhada na selva.",
                "O Quarkus gera a implementação da interface em tempo de compilação.");

        System.out.println("Dimensões do vetor: " + pergunta.length);
        for (String trecho : trechos) {
            System.out.printf("%.3f  %s%n", cosseno(pergunta, embed(trecho)), trecho);
        }
    }

    // Mesmo endpoint que a extensão 0.11.0 chama por baixo do EmbeddingModel.
    static double[] embed(String texto) throws Exception {
        // Os textos do exemplo não têm aspas; em código real, use uma biblioteca JSON.
        String corpo = """
                {"model": "nomic-embed-text", "prompt": "%s"}""".formatted(texto);
        var request = HttpRequest.newBuilder(URI.create("http://localhost:11434/api/embeddings"))
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();
        String json = HTTP.send(request, HttpResponse.BodyHandlers.ofString()).body();
        String numeros = json.substring(json.indexOf('[') + 1, json.indexOf(']'));
        return Arrays.stream(numeros.split(",")).mapToDouble(Double::parseDouble).toArray();
    }

    static double cosseno(double[] a, double[] b) {
        double produto = 0, normaA = 0, normaB = 0;
        for (int i = 0; i < a.length; i++) {
            produto += a[i] * b[i];
            normaA += a[i] * a[i];
            normaB += b[i] * b[i];
        }
        return produto / (Math.sqrt(normaA) * Math.sqrt(normaB));
    }
}
```

Saída obtida:

```text
Dimensões do vetor: 768
0,539  Política de cancelamento: reembolso de 80% com 30 dias de antecedência.
0,548  Atividades: focagem noturna de jacarés e caminhada na selva.
0,447  O Quarkus gera a implementação da interface em tempo de compilação.
```

**O trecho errado ficou em primeiro lugar.** A pergunta fala em "desistir" e "dinheiro de volta", e o modelo não a aproximou de "cancelamento" e "reembolso".

---

## 5. Limite em português

Similaridade da pergunta com o trecho de cancelamento e com o de atividades, em um teste pequeno:

| Pergunta | Cancelamento | Atividades | Acertou? |
| --- | --- | --- | --- |
| "Posso desistir da viagem e receber meu dinheiro de volta?" | 0,539 | 0,548 | Não |
| "Qual a política de cancelamento?" | 0,841 | 0,552 | Sim |
| "Can I give up on the trip and get my money back?" (trechos em inglês) | 0,562 | 0,412 | Sim |

Neste teste, o modelo acertou a paráfrase em inglês, mas em português só acertou quando a pergunta repetia as palavras do documento. São poucos exemplos, mas o resultado é coerente com o model card, que lista apenas inglês como idioma.

O que fazer a respeito:

- **Testar um modelo multilíngue**, como o `bge-m3`. Rode `ollama pull bge-m3` e altere `embedding-model.model-id`.
- **Aumentar `max-results`**, para que o trecho certo entre no contexto mesmo sem ficar em primeiro. O custo é um *prompt* maior.
- **Avaliar os prefixos de tarefa**. O model card exige `search_document:` nos documentos e `search_query:` nas perguntas, mas o exemplo acima não os envia. No teste, eles só levaram a paráfrase em português a um empate (0,515 nos dois trechos).

---

## 6. Cuidados

- **Use o mesmo modelo para documentos e perguntas.** Cada modelo tem seu próprio espaço vetorial, então vetores de modelos diferentes não são comparáveis.
- **Ao trocar de modelo, gere todos os vetores de novo.** Em memória, basta reiniciar. Em um banco vetorial, é preciso reindexar e conferir a dimensão da coluna.
- **Diante de uma resposta errada, verifique a busca primeiro.** Se o trecho certo não foi recuperado, trocar o LLM não resolve.

---

## Referências Oficiais

- [Quarkus LangChain4j — Ollama Chat Models (Dev Service)](https://github.com/quarkiverse/quarkus-langchain4j/blob/main/docs/modules/ROOT/pages/ollama-chat-model.adoc)
- [Quarkus LangChain4j — Ollama Embedding Models](https://github.com/quarkiverse/quarkus-langchain4j/blob/main/docs/modules/ROOT/pages/ollama-embedding-model.adoc)
- [Quarkus LangChain4j — Easy RAG](https://github.com/quarkiverse/quarkus-langchain4j/blob/main/docs/modules/ROOT/pages/rag-easy-rag.adoc)
- [Nomic — Model card do `nomic-embed-text-v1.5`](https://huggingface.co/nomic-ai/nomic-embed-text-v1.5)
- [Ollama — `nomic-embed-text`](https://ollama.com/library/nomic-embed-text)
