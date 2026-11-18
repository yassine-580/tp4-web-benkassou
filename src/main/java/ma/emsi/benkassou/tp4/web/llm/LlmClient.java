package ma.emsi.benkassou.tp4.web.llm;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import java.io.Serial;
import java.io.Serializable;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class LlmClient implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private record Echange(String question, String reponse) implements Serializable {}

    @Inject
    private DocumentationRag documentation;

    private String systemRole;
    private final List<Echange> derniersEchanges = new ArrayList<>();
    private transient Assistant assistant;
    private transient ChatMemory chatMemory;

    public synchronized void setSystemRole(String systemRole) {
        this.systemRole = systemRole;
        derniersEchanges.clear();
        if (chatMemory != null) {
            restaurerMemoire();
        }
    }

    public synchronized String chat(String question) {
        initialiser();
        try {
            String reponse = assistant.chat(question);
            derniersEchanges.add(new Echange(question, reponse));
            if (derniersEchanges.size() > 10) {
                derniersEchanges.removeFirst();
            }
            return reponse;
        } catch (RuntimeException e) {
            restaurerMemoire();
            throw e;
        }
    }

    private void initialiser() {
        if (assistant != null) {
            return;
        }
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getenv("GOOGLE_API_KEY");
        }
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY doit être visible par Payara.");
        }
        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(key)
                .modelName(System.getenv().getOrDefault("GEMINI_MODEL", "gemini-3.5-flash"))
                .timeout(Duration.ofSeconds(60))
                .build();
        this.chatMemory = MessageWindowChatMemory.withMaxMessages(20);
        this.assistant = AiServices.builder(Assistant.class)
                                   .chatModel(model)
                                   .chatMemory(chatMemory)
                                   .retrievalAugmentor(documentation.augmentor(model))
                                   .build();
        restaurerMemoire();
    }

    private void restaurerMemoire() {
        chatMemory.clear();
        if (systemRole != null && !systemRole.isBlank()) {
            chatMemory.add(SystemMessage.from(systemRole));
        }
        for (Echange echange : derniersEchanges) {
            chatMemory.add(UserMessage.from(echange.question()));
            chatMemory.add(AiMessage.from(echange.reponse()));
        }
    }
}
