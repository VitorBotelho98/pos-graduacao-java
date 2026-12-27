package vbdev.com.ia.config;

import java.nio.file.Paths;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

// Bean CDI responsável por carregar e indexar os documentos de conhecimento na inicialização.
@ApplicationScoped
public class DocumentIngestor {

    // Injeta o banco vetorial configurado no projeto (PgVector, via quarkus-langchain4j-pgvector).
    @Inject
    EmbeddingStore<TextSegment> store;

    // Injeta o modelo de embeddings configurado no application.properties (nomic-embed-text).
    @Inject
    EmbeddingModel embeddingModel;

    // @Observes StartupEvent faz o Quarkus executar este método automaticamente assim que a aplicação sobe.
    public void onStart(@Observes StartupEvent event) {
        // Carrega o arquivo Markdown com os pacotes de viagem a partir do sistema de arquivos.
        Document document = FileSystemDocumentLoader.loadDocument(
                Paths.get("src/main/resources/rag/pacotes-viagem.md"));

        // Adiciona um metadado ao documento (útil para identificar ou filtrar documentos na busca).
        document.metadata().put("type", "packages");

        // Divide o documento em trechos (chunks) de até 200 caracteres/unidades, com sobreposição (overlap) de 20
        // para evitar perda de contexto nas fronteiras entre um trecho e o próximo.
        DocumentSplitter splitter = DocumentSplitters.recursive(200, 20);

        // Monta o pipeline de ingestão: divide o documento -> gera embeddings -> salva no EmbeddingStore.
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(splitter)
                .embeddingModel(embeddingModel)
                .embeddingStore(store)
                .build();

        // Executa a ingestão do documento no PgVector.
        ingestor.ingest(document);

    }
}
