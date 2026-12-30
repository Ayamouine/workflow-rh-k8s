package ma.fstsettat.workflowrh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import ma.fstsettat.workflowrh.chatbot.client.ChatbotAiClient;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotResponseDTO;
import ma.fstsettat.workflowrh.chatbot.exception.ChatbotAiUnavailableException;
import ma.fstsettat.workflowrh.chatbot.service.impl.ChatbotServiceImpl;
import org.junit.jupiter.api.Test;

/** FN24 - Tests unitaires du service chatbot (délégation au client IA). */
class ChatbotServiceImplTest {

    private final ChatbotAiClient client = mock(ChatbotAiClient.class);
    private final ChatbotServiceImpl service = new ChatbotServiceImpl(client);

    @Test
    void poserQuestion_delegatesAndTrims() {
        ChatbotResponseDTO expected =
                new ChatbotResponseDTO("ok", Collections.emptyList(), true, 0.5, "llm");
        when(client.ask("test question")).thenReturn(expected);

        ChatbotResponseDTO actual = service.poserQuestion("  test question  ");

        assertEquals(expected, actual);
        verify(client).ask("test question");
    }

    @Test
    void poserQuestion_propagatesUnavailable() {
        when(client.ask("x")).thenThrow(new ChatbotAiUnavailableException("down"));

        assertThrows(ChatbotAiUnavailableException.class, () -> service.poserQuestion("x"));
    }

    @Test
    void verifierEtat_delegatesToClient() {
        var instance = new ma.fstsettat.workflowrh.chatbot.dto.ChatbotHealthDTO(
                "UP", true, false, "local");
        when(client.health()).thenReturn(instance);

        assertEquals(instance, service.verifierEtat());
    }
}