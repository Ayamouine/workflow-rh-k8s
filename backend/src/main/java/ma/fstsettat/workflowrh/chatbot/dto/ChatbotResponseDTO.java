package ma.fstsettat.workflowrh.chatbot.dto;

import java.util.List;

/** FN24 - Réponse du chatbot RH avec sources documentaires. */
public class ChatbotResponseDTO {

    private String answer;
    private List<ChatbotSourceDTO> sources;
    private boolean relevant;
    private double confidence;
    private String mode;

    public ChatbotResponseDTO() {
    }

    public ChatbotResponseDTO(String answer, List<ChatbotSourceDTO> sources, boolean relevant,
                              double confidence, String mode) {
        this.answer = answer;
        this.sources = sources;
        this.relevant = relevant;
        this.confidence = confidence;
        this.mode = mode;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<ChatbotSourceDTO> getSources() {
        return sources;
    }

    public void setSources(List<ChatbotSourceDTO> sources) {
        this.sources = sources;
    }

    public boolean isRelevant() {
        return relevant;
    }

    public void setRelevant(boolean relevant) {
        this.relevant = relevant;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }
}
