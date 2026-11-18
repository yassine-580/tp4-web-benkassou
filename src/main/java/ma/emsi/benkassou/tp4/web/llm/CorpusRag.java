package ma.emsi.benkassou.tp4.web.llm;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.List;

final class CorpusRag {
    private CorpusRag() {
    }

    static ContentRetriever indexer(String ressource, EmbeddingModel modele) {
        if (CorpusRag.class.getResource("/" + ressource) == null) {
            throw new IllegalStateException("PDF absent de src/main/resources : " + ressource);
        }
        Document document = ClassPathDocumentLoader.loadDocument(ressource, new ApacheTikaDocumentParser());
        List<TextSegment> segments = DocumentSplitters.recursive(500, 50).split(document);
        List<Embedding> embeddings = modele.embedAll(segments).content();

        InMemoryEmbeddingStore<TextSegment> magasin = new InMemoryEmbeddingStore<>();
        magasin.addAll(embeddings, segments);

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(magasin)
                .embeddingModel(modele)
                .maxResults(2)
                .minScore(0.5)
                .build();
    }
}
