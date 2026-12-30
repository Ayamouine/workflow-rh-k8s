package ma.fstsettat.workflowrh.chatbot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** FN24 - Requête d'interrogation du chatbot RH. */
public class ChatbotQuestionRequest {

    @NotBlank(message = "La question ne peut pas être vide")
    @Size(max = 1000, message = "La question ne doit pas dépasser 1000 caractères")
    private String question;

    public ChatbotQuestionRequest() {
    }

    public ChatbotQuestionRequest(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
