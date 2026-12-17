---
aliases:
  - Aula 02 - Como um LLM Pensa e o Papel do LangChain4j
  - Como um LLM Pensa e o Papel do LangChain4j
tags:
  - java
  - ia
  - llm
  - langchain4j
  - embeddings
  - rag
  - modulo_4
---

# Como um LLM "Pensa" e o Papel do LangChain4j

Para projetar, depurar e otimizar aplicações corporativas com IA, um LLM não pode ser tratado como uma caixa-preta total. Entender os mecanismos internos de entrada, memória de trabalho, representação semântica e geração de saída explica diretamente decisões de arquitetura como tamanho de *chunks* no RAG, controle de custo por requisição e limites de histórico de conversa.

---

## 1. Anatomia de uma Interação com LLM

Toda interação com um *Large Language Model* apoia-se em quatro pilares conceituais:

1. **Tokenização**: conversão do texto em unidades numéricas processáveis pelo modelo.
2. **Janela de Contexto**: limitação fundamental da "memória" ativa do modelo por requisição.
3. **Embeddings**: representação vetorial densa do significado semântico do texto.
4. **Geração Autoregressiva**: construção sequencial da resposta, token a token, condicionada ao contexto anterior.

---

## 2. Tokenização

Modelos de *machine learning* operam sobre números, não sobre texto cru. A tokenização é a etapa inicial que segmenta a linguagem humana em unidades discretas mapeadas para IDs numéricos de um vocabulário fixo.

### 2.1 Estratégias de Tokenização

| Estratégia | Funcionamento | Trade-off |
| --- | --- | --- |
| **Word-Based** | Divide o texto por espaços e pontuação | Vocabulário gigantesco; lida mal com palavras raras ou flexões (`"correr"`, `"correndo"`, `"correu"`) |
| **Character-Based** | Divide o texto caractere a caractere | Vocabulário mínimo, porém perde significado semântico local e gera sequências muito longas |
| **Subword-Based (padrão moderno)** | Mantém palavras frequentes como um único token e quebra palavras raras ou complexas em subunidades | Equilibra tamanho do vocabulário e preservação semântica. Ex.: `"imperdoável"` → `["im", "perdo", "ável"]`. Algoritmos como **Byte-Pair Encoding (BPE)** (família GPT) seguem essa abordagem |

### 2.2 Implicações Práticas para o Desenvolvedor

Para a engenharia de software, tokens são a unidade de medida real de capacidade, custo e comportamento:

1. **Limites da Janela de Contexto**: a capacidade do modelo é medida em tokens, não em palavras ou caracteres. Um mesmo texto pode consumir quantidades diferentes de tokens dependendo do idioma (textos em português tendem a gerar mais tokens do que equivalentes em inglês em tokenizadores treinados majoritariamente em inglês).
2. **Custo de API**: provedores em nuvem cobram separadamente por **tokens de entrada** (*input*) e **tokens de saída** (*output*). Enxugar *prompts* e contexto recuperado no RAG reduz diretamente o custo operacional.
3. **Comportamentos inesperados**: tarefas no nível de caractere — como contar letras ou inverter *strings* — falham com frequência porque o modelo não "enxerga" caracteres individuais, mas IDs de subpalavras. Por exemplo, `"strawberry"` pode ser tokenizada como `["straw", "berry"]`, dificultando a contagem correta de letras `'r'`.

---

## 3. Janela de Contexto: A "Memória RAM" da Requisição

A **janela de contexto** define o número máximo de tokens que o modelo consegue processar em uma única chamada, somando **prompt de entrada + resposta gerada**. Trata-se de uma restrição arquitetural do modelo, não apenas de configuração de API.

### O Custo Quadrático da Auto-Atenção

Nos modelos baseados na arquitetura *Transformer*, o mecanismo central é a **auto-atenção** (*self-attention*), no qual cada token calcula relações com todos os demais tokens presentes na janela. Isso impõe complexidade computacional e de memória quadrática em relação ao tamanho da sequência:

$$
O(n^2)
$$

**Consequência prática**: dobrar o tamanho da janela de contexto **quadruplica** a carga computacional e de memória. É por isso que janelas maiores resultam em maior latência e maior custo. Quando uma conversa ou documento excede esse limite, as informações mais antigas são descartadas (**truncadas**), fazendo o modelo "esquecer" o início do diálogo.

---

## 4. Embeddings e Similaridade de Cossenos

Um **embedding** é um vetor denso de números de ponto flutuante que codifica o significado semântico de um token ou trecho de texto em um espaço vetorial de alta dimensão. Textos com significados próximos ocupam regiões próximas nesse espaço geométrico, mesmo que usem palavras diferentes.

### A Métrica Chave: Similaridade de Cossenos (*Cosine Similarity*)

Para medir o quão próximos dois textos são semanticamente, calcula-se o cosseno do ângulo entre seus vetores de *embedding*:

- **Resultado `1`**: vetores apontam na mesma direção (ângulo de `0°`) — significado equivalente.
- **Resultado `0`**: vetores são ortogonais (ângulo de `90°`) — sem relação semântica.
- **Resultado `-1`**: vetores apontam em direções opostas (ângulo de `180°`) — significados opostos.

### Por que isso fundamenta o RAG?

Na etapa de **Retrieval** (*recuperação*) de um pipeline RAG, a aplicação não faz busca literal por palavras-chave:

1. Calcula o *embedding* da pergunta do usuário usando um `EmbeddingModel`.
2. Consulta o banco vetorial (`EmbeddingStore`) buscando os *embeddings* dos trechos de documentos armazenados com **maior similaridade de cossenos** em relação ao vetor da pergunta.
3. Injeta apenas os trechos mais relevantes no *prompt* enviado ao LLM, respeitando a janela de contexto.

---

## 5. LangChain4j: Desacoplamento de APIs de LLMs

### 5.1 O Problema do Acoplamento Direto

Cada provedor de LLM expõe sua própria API REST, com formatos de *payload*, *endpoints* e esquemas de autenticação distintos. Uma chamada direta ao modelo `gpt-oss:20b` rodando localmente no Ollama exige uma requisição HTTP `POST` para `/api/chat`:

```bash
curl http://localhost:11434/api/chat -d '{
  "model": "gpt-oss:20b",
  "messages": [
    {
      "role": "user",
      "content": "Qual a melhor época para visitar o Japão?"
    }
  ],
  "stream": false
}'
```

Se a equipe decidir testar um modelo da OpenAI ou do Google Gemini posteriormente, todo o código cliente HTTP precisaria ser reescrito para adaptar JSONs, *headers* de autenticação e *endpoints* — criando alto acoplamento e dificultando a evolução do sistema.

### 5.2 O Padrão "JDBC para IA"

O **LangChain4j** resolve esse acoplamento oferecendo uma camada de abstração unificada em Java (de forma análoga ao papel do JDBC para bancos relacionais — ver [[09 - Persistência em Java (JDBC, JPA e ORM)]]). O código de negócio interage com interfaces declarativas de alto nível, enquanto a implementação concreta (Ollama, OpenAI, etc.) é injetada em tempo de execução pelo Quarkus:

```java
// Interface declarativa: o Quarkus gera a implementação concreta em tempo de compilação.
@RegisterAiService
public interface Assistant {
    String chat(String userMessage);
}
```

```java
// O serviço de negócio depende apenas da abstração, permanecendo intacto ao trocar de provedor.
@Inject
Assistant assistant;

public String ask(String question) {
    return assistant.chat(question);
}
```

A troca entre um modelo local no Ollama e um modelo na nuvem passa a ser apenas uma mudança de configuração em `application.properties`:

```properties
# Para usar o Ollama local
quarkus.langchain4j.ollama.chat-model.model-id=gpt-oss:20b

# Para migrar para OpenAI, basta alternar as propriedades de configuração
# quarkus.langchain4j.openai.chat-model.model-name=gpt-4o
# quarkus.langchain4j.openai.api-key=sk-...
```

---

## 6. O "Toolbox" do LangChain4j

Além de desacoplar provedores, o LangChain4j fornece um conjunto de componentes padronizados para construir aplicações corporativas de IA:

- **`ChatLanguageModel`**: abstração central para interação síncrona com modelos de chat (como `gpt-oss:20b`).
  > **Nota de versão**: a partir do **LangChain4j 1.0**, `ChatLanguageModel` (e o método `generate(...)`) foi substituída por `ChatModel` (com o método `chat(...)`), e `StreamingChatLanguageModel` por `StreamingChatModel`. Ao usar versões 0.x (como a integrada ao Quarkus `3.2.10.Final`), utiliza-se `ChatLanguageModel`; em projetos com LangChain4j 1.x+, utiliza-se `ChatModel`.
- **`EmbeddingModel`**: interface responsável por converter texto em vetores numéricos (*embeddings*).
- **`EmbeddingStore`**: abstração para bancos de dados vetoriais (armazenamento e busca por similaridade).
- **`DocumentSplitter`**: utilitários para segmentar documentos extensos em pedaços menores (*chunks*) otimizados para indexação e busca no RAG.
- **`RetrievalAugmentor`**: componente que orquestra o pipeline RAG — consulta o `EmbeddingStore` e enriquece o *prompt* antes da chamada ao LLM.
- **`@Tool`**: anotação para expor métodos Java comuns como ferramentas (*function calling*) que o agente de IA pode decidir invocar.
- **`ChatMemory`**: gerencia o histórico da conversação entre requisições, preservando contexto dentro dos limites da janela do modelo.

Na [[03 - Construindo seu Primeiro AiService com Quarkus]], esses conceitos saem do plano teórico com a criação do projeto Quarkus e a integração prática ao Ollama e ao Easy RAG.

---

## Referências Oficiais

- [LangChain4j — Tutorials & Core Concepts](https://docs.langchain4j.dev/category/tutorials)
- [LangChain4j — RAG Overview](https://docs.langchain4j.dev/tutorials/rag)
- [Quarkus LangChain4j — AI Services & Model Configuration](https://docs.quarkiverse.io/quarkus-langchain4j/dev/ai-services.html)
- [Ollama API Reference — `/api/chat`](https://github.com/ollama/ollama/blob/main/docs/api.md)
