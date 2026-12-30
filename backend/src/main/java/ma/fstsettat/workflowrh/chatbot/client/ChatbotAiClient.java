package ma.fstsettat.workflowrh.chatbot.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import ma.fstsettat.workflowrh.chatbot.config.ChatbotAiClientProperties;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotHealthDTO;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotResponseDTO;
import ma.fstsettat.workflowrh.chatbot.exception.ChatbotAiUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

/**
 * FN24 - Client HTTP Spring vers le service IA RH (FastAPI, ai-service/).
 * Le frontend ne contacte jamais FastAPI directement : tout passe par Spring.
 * Les erreurs réseau et HTTP sont normalisées en ChatbotAiUnavailableException.
 */
@Component
public class ChatbotAiClient {

    private static final Logger log = LoggerFactory.getLogger(ChatbotAiClient.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final RestTemplate restTemplate;
    private final String baseUrl;

    @Autowired
    public ChatbotAiClient(ChatbotAiClientProperties properties) {
        this(buildTemplate(properties), properties.getServiceUrl());
    }

    // Injecté par les tests (MockRestServiceServer).
    public ChatbotAiClient(RestTemplate restTemplate, String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    private static RestTemplate buildTemplate(ChatbotAiClientProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(properties.getConnectTimeoutMs()));
        factory.setReadTimeout(Duration.ofMillis(properties.getReadTimeoutMs()));
        return new RestTemplate(factory);
    }

    /** POST /chatbot/question : interroge le pipeline RAG (réponse + sources). */
    public ChatbotResponseDTO ask(String question) {
        try {
            ChatbotResponseDTO response = restTemplate.postForObject(
                    baseUrl + "/chatbot/question", new QuestionBody(question), ChatbotResponseDTO.class);
            if (response == null) {
                throw new ChatbotAiUnavailableException("Le service IA RH a renvoyé une réponse vide.");
            }
            return response;
        } catch (ResourceAccessException exc) {
            log.warn("Service IA injoignable : {}", exc.getMessage());
            throw new ChatbotAiUnavailableException(
                    "Le service IA RH est momentanément indisponible. Réessayez dans quelques instants.",
                    exc);
        } catch (RestClientResponseException exc) {
            String detail = extractDetail(exc.getResponseBodyAsString());
            log.warn("Erreur du service IA ({}): {}", exc.getStatusCode().value(), detail);
            throw new ChatbotAiUnavailableException(
                    detail != null ? detail : "Le service IA RH a retourné une erreur interne.", exc);
        }
    }

    /** GET /chatbot/health : état du service IA (index, LLM, fournisseur d'embeddings). */
    public ChatbotHealthDTO health() {
        try {
            AiHealth reply = restTemplate.getForObject(baseUrl + "/chatbot/health", AiHealth.class);
            if (reply == null) {
                throw new ChatbotAiUnavailableException("Le service IA RH a renvoyé un état vide.");
            }
            return new ChatbotHealthDTO(
                    reply.status(), reply.vectorstoreLoaded(), reply.llmAvailable(),
                    reply.embeddingProvider());
        } catch (ResourceAccessException exc) {
            log.warn("Health check IA échoué (injoignable) : {}", exc.getMessage());
            throw new ChatbotAiUnavailableException(
                    "Le service IA RH est injoignable. Vérifiez qu'il est démarré (ai-service).",
                    exc);
        } catch (RestClientResponseException exc) {
            log.warn("Health check IA échoué ({}): {}", exc.getStatusCode().value(),
                    extractDetail(exc.getResponseBodyAsString()));
            throw new ChatbotAiUnavailableException(
                    "Le service IA RH a retourné une erreur lors du health check.", exc);
        }
    }

    private static String extractDetail(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            JsonNode node = OBJECT_MAPPER.readTree(body);
            JsonNode detailNode = node.get("detail");
            if (detailNode != null && !detailNode.isNull() && !detailNode.asText().isBlank()) {
                return detailNode.asText();
            }
        } catch (Exception exc) {
            log.debug("Body IA non interprétable en JSON : {}", exc.getMessage());
        }
        return null;
    }

    /** Corps du POST /chatbot/question (format attendu par FastAPI). */
    public record QuestionBody(String question) {
    }

    /** Réponse brute du GET /chatbot/health FastAPI (champs snake_case). */
    public record AiHealth(
            String status,
            @com.fasterxml.jackson.annotation.JsonProperty("vectorstore_loaded") boolean vectorstoreLoaded,
            @com.fasterxml.jackson.annotation.JsonProperty("llm_available") boolean llmAvailable,
            @com.fasterxml.jackson.annotation.JsonProperty("embedding_provider") String embeddingProvider) {
    }
}