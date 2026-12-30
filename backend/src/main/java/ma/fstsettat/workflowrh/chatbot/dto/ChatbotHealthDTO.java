package ma.fstsettat.workflowrh.chatbot.dto;

/** FN24 - État du service IA RH (pour le monitoring et le frontend). */
public class ChatbotHealthDTO {

    private String status;
    private boolean vectorstoreLoaded;
    private boolean llmAvailable;
    private String embeddingProvider;

    public ChatbotHealthDTO() {
    }

    public ChatbotHealthDTO(String status, boolean vectorstoreLoaded, boolean llmAvailable,
                            String embeddingProvider) {
        this.status = status;
        this.vectorstoreLoaded = vectorstoreLoaded;
        this.llmAvailable = llmAvailable;
        this.embeddingProvider = embeddingProvider;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isVectorstoreLoaded() {
        return vectorstoreLoaded;
    }

    public void setVectorstoreLoaded(boolean vectorstoreLoaded) {
        this.vectorstoreLoaded = vectorstoreLoaded;
    }

    public boolean isLlmAvailable() {
        return llmAvailable;
    }

    public void setLlmAvailable(boolean llmAvailable) {
        this.llmAvailable = llmAvailable;
    }

    public String getEmbeddingProvider() {
        return embeddingProvider;
    }

    public void setEmbeddingProvider(String embeddingProvider) {
        this.embeddingProvider = embeddingProvider;
    }
}
