package ma.fstsettat.workflowrh.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import ma.fstsettat.workflowrh.chatbot.client.ChatbotAiClient;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotHealthDTO;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotResponseDTO;
import ma.fstsettat.workflowrh.chatbot.exception.ChatbotAiUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

/**
 * FN24 - Tests du client HTTP FastAPI : mapping JSON, chemins d'erreur contrôlés.
 */
class ChatbotAiClientTest {

    private ChatbotAiClient client;
    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        client = new ChatbotAiClient(restTemplate, "http://fake-ai:8000");
    }

    @Test
    void ask_successParsesFullResponse() {
        String body = """
                {
                  "answer": "réponse test",
                  "sources": [{"document": "conges.txt", "page": 1, "section": "Article 1", "excerpt": "texte"}],
                  "relevant": true,
                  "confidence": 0.87,
                  "mode": "fallback"
                }
                """;
        mockServer.expect(requestTo("http://fake-ai:8000/chatbot/question"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string("{\"question\":\"congé\"}"))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        ChatbotResponseDTO resp = client.ask("congé");

        assertNotNull(resp);
        assertEquals("réponse test", resp.getAnswer());
        assertEquals(1, resp.getSources().size());
        assertEquals("conges.txt", resp.getSources().get(0).getDocument());
        assertEquals(Integer.valueOf(1), resp.getSources().get(0).getPage());
        assertEquals("Article 1", resp.getSources().get(0).getSection());
        assertEquals("texte", resp.getSources().get(0).getExcerpt());
        assertTrue(resp.isRelevant());
        assertEquals(0.87, resp.getConfidence(), 0.0001);
        assertEquals("fallback", resp.getMode());
        mockServer.verify();
    }

    @Test
    void ask_serverError_throwsUnavailableWithDetail() {
        String body = """
                {"detail": "La base documentaire RH n'est pas encore indexée"}
                """;
        mockServer.expect(requestTo("http://fake-ai:8000/chatbot/question"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError().body(body));

        ChatbotAiUnavailableException exc = assertThrows(
                ChatbotAiUnavailableException.class, () -> client.ask("test"));

        assertEquals("La base documentaire RH n'est pas encore indexée", exc.getMessage());
        mockServer.verify();
    }

    @Test
    void ask_serverError_withoutDetail_usesGenericMessage() {
        mockServer.expect(requestTo("http://fake-ai:8000/chatbot/question"))
                .andRespond(withServerError());

        ChatbotAiUnavailableException exc = assertThrows(
                ChatbotAiUnavailableException.class, () -> client.ask("test"));

        assertEquals("Le service IA RH a retourné une erreur interne.", exc.getMessage());
        mockServer.verify();
    }

    @Test
    void health_successParsesSnakeCaseFields() {
        String body = """
                {"status":"UP", "vectorstore_loaded":true, "llm_available":false, "embedding_provider":"local"}
                """;
        mockServer.expect(requestTo("http://fake-ai:8000/chatbot/health"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        ChatbotHealthDTO health = client.health();

        assertEquals("UP", health.getStatus());
        assertTrue(health.isVectorstoreLoaded());
        assertFalse(health.isLlmAvailable());
        assertEquals("local", health.getEmbeddingProvider());
        mockServer.verify();
    }

    @Test
    void health_serverDown_throwsUnavailable() {
        mockServer.expect(requestTo("http://fake-ai:8000/chatbot/health"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThrows(ChatbotAiUnavailableException.class, client::health);
        mockServer.verify();
    }
}