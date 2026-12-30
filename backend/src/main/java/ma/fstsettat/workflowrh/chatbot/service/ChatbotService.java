package ma.fstsettat.workflowrh.chatbot.service;

import ma.fstsettat.workflowrh.chatbot.dto.ChatbotHealthDTO;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotResponseDTO;

/**
 * FN24 - Service métier chatbot RH : validation + orchestration du client IA.
 */
public interface ChatbotService {

    /**
     * Envoie la question au service IA et retourne la réponse sourcée.
     * Lève ChatbotAiUnavailableException si le service IA est hors service.
     */
    ChatbotResponseDTO poserQuestion(String question);

    /** Retourne l'état du service IA RH. */
    ChatbotHealthDTO verifierEtat();
}