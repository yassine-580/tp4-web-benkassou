package ma.emsi.benkassou.tp4.web.llm;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.router.DefaultQueryRouter;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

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
        var routeur = new DefaultQueryRouter(cours, mobilite);
        return DefaultRetrievalAugmentor.builder()
                .queryRouter(routeur)
                .build();
    }
}
