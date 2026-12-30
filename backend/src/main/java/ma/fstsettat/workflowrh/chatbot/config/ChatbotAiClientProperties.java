package ma.fstsettat.workflowrh.chatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * FN24 - Configuration du client Spring Boot vers le service IA FastAPI.
 * Valeurs par défaut compatibles avec le lancement local de ai-service/.
 */
@ConfigurationProperties(prefix = "app.ai")
public class ChatbotAiClientProperties {

    private String serviceUrl = "http://localhost:8000";
    private long connectTimeoutMs = 2000;
    private long readTimeoutMs = 60000;

    public String getServiceUrl() {
        return serviceUrl;
    }

    public void setServiceUrl(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }

    public long getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(long connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public long getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(long readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }
}