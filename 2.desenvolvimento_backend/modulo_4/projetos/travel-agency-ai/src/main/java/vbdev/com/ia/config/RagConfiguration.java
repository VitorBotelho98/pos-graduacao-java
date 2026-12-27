package vbdev.com.ia.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

// Classe de configuração CDI com escopo de aplicação (instância única durante todo o ciclo de vida do app).
@ApplicationScoped
public class RagConfiguration {

    // @Produces expõe o RetrievalAugmentor como um bean CDI; o @RegisterAiService (PackageExpert)
    // detecta automaticamente esse bean e passa a usá-lo para enriquecer os prompts com contexto do RAG.
    @Produces
    public RetrievalAugmentor retrievalAugmentor(EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModel) {
        // DefaultRetrievalAugmentor orquestra o fluxo de busca (retrieval) e injeção de contexto no prompt.
        return DefaultRetrievalAugmentor.builder()
                // Configura o recuperador baseado em banco vetorial (PgVector injetado como EmbeddingStore).
                .contentRetriever(EmbeddingStoreContentRetriever.builder()
                        // Modelo usado para converter a pergunta do usuário em vetor (deve ser o mesmo da ingestão).
                        .embeddingModel(embeddingModel)
                        // Repositório vetorial onde os trechos dos documentos foram gravados.
                        .embeddingStore(embeddingStore)
                        // Quantidade máxima de trechos (chunks) mais similares retornados para o LLM.
                        .maxResults(10)
                        .build())
                .build();
    }
}
