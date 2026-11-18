package ma.emsi.benkassou.tp4.web.llm;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.LanguageModelQueryRouter;
import dev.langchain4j.rag.query.transformer.CompressingQueryTransformer;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

@ApplicationScoped
public class DocumentationRag {
    private ContentRetriever cours;
    private ContentRetriever mobilite;

    @PostConstruct
    void indexer() {
        var modele = new BgeSmallEnV15QuantizedEmbeddingModel();
        cours = CorpusRag.indexer("cours-rag-demo.pdf", modele);
        mobilite = CorpusRag.indexer("mobilite-exemple.pdf", modele);
    }

    public RetrievalAugmentor augmentor(ChatModel chatModel) {
        var routeur = new LanguageModelQueryRouter(chatModel, Map.of(
                cours, "Fiche IA : RAG, fine-tuning, segmentation, embeddings et LangChain4j",
                mobilite, "Réseau fictif Tram Atlas : stations, correspondances, titres de transport et horaires"
        ));
        return DefaultRetrievalAugmentor.builder()
                .queryRouter(routeur)
                .queryTransformer(new CompressingQueryTransformer(chatModel))
                .build();
    }
}
