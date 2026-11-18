package ma.emsi.benkassou.tp4.web.jsf;

import ma.emsi.benkassou.tp4.web.llm.LlmClient;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.logging.Logger;

@Named("bb")
@ViewScoped
public class Bb implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOG = Logger.getLogger(Bb.class.getName());

    @Inject
    private LlmClient llmClient;

    private String roleSysteme = "Assistant";
    private boolean roleSystemeChangeable = true;
    private String question = "";
    private String reponse = "";
    private final StringBuilder conversation = new StringBuilder();

    public void envoyer() {
        if (question == null || question.isBlank()) {
            erreur("Saisissez une question.");
            return;
        }
        try {
            if (roleSystemeChangeable) {
                llmClient.setSystemRole(instruction(roleSysteme));
            }
            reponse = llmClient.chat(question.strip());
            conversation.append("Vous : ").append(question.strip()).append("\n\n")
                    .append("Assistant : ").append(reponse).append("\n\n");
            roleSystemeChangeable = false;
        } catch (IllegalStateException e) {
            LOG.warning("Configuration du chat incomplète : " + e.getClass().getSimpleName());
            erreur("Chat indisponible. Vérifiez la configuration du serveur.");
        } catch (RuntimeException e) {
            LOG.warning("Échec du chat : " + e.getClass().getSimpleName());
            erreur("La réponse est indisponible. Réessayez dans un instant.");
        }
    }

    private static String instruction(String role) {
        return switch (role) {
            case "Assistant" -> "Tu es un assistant. Réponds dans la langue de l'utilisateur.";
            case "Traducteur" -> "Tu es traducteur. Traduis chaque texte reçu en anglais. Donne seulement la traduction.";
            case "Enseignant" -> "Tu es enseignant. Explique les notions avec des exemples simples.";
            default -> role;
        };
    }

    public void nouveauChat() {
        llmClient.setSystemRole(null);
        question = "";
        reponse = "";
        conversation.setLength(0);
        roleSystemeChangeable = true;
    }

    private static void erreur(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, message, message));
    }

    public List<String> getRolesSysteme() {
        return List.of("Assistant", "Traducteur", "Enseignant");
    }

    public String getRoleSysteme() {
        return roleSysteme;
    }

    public void setRoleSysteme(String roleSysteme) {
        if (roleSystemeChangeable && roleSysteme != null && !roleSysteme.isBlank()) {
            this.roleSysteme = roleSysteme.strip();
        }
    }

    public boolean isRoleSystemeChangeable() {
        return roleSystemeChangeable;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public String getConversation() {
        return conversation.toString();
    }
}
