package ma.fstsettat.workflowrh.chatbot.service.impl;

import ma.fstsettat.workflowrh.chatbot.client.ChatbotAiClient;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotHealthDTO;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotResponseDTO;
import ma.fstsettat.workflowrh.chatbot.service.ChatbotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** FN24 - Implémentation du service chatbot RH (délégation au client IA). */
@Service
public class ChatbotServiceImpl implements ChatbotService {

    private static final Logger log = LoggerFactory.getLogger(ChatbotServiceImpl.class);

    private final ChatbotAiClient chatbotAiClient;

    public ChatbotServiceImpl(ChatbotAiClient chatbotAiClient) {
        this.chatbotAiClient = chatbotAiClient;
    }

    @Override
    public ChatbotResponseDTO poserQuestion(String question) {
        String trimmed = question.strip();
        log.info("Question chatbot reçue : {}", trimmed);
        return chatbotAiClient.ask(trimmed);
    }

    @Override
    public ChatbotHealthDTO verifierEtat() {
        return chatbotAiClient.health();
    }
}