package ma.fstsettat.workflowrh.chatbot.exception;

/** FN24 - Le service IA RH n'est pas joignable ou a retourné une erreur. */
public class ChatbotAiUnavailableException extends RuntimeException {

    public ChatbotAiUnavailableException(String message) {
        super(message);
    }

    public ChatbotAiUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}