package ma.fstsettat.workflowrh.controller;

import jakarta.validation.Valid;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotHealthDTO;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotQuestionRequest;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotResponseDTO;
import ma.fstsettat.workflowrh.chatbot.service.ChatbotService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * FN24 - Assistant/Chatbot RH intelligent (RAG).
 * Accessible UNIQUEMENT au rôle EMPLOYE. Toute requête doit être authentifiée
 * (JWT). Le frontend appelle uniquement ce contrôleur : celui-ci propage la
 * question au service IA FastAPI via le client.
 *
 * La restriction est appliquée ici (backend) en plus de la restriction au
 * niveau URL : un ADMIN/CHEF_SERVICE/RH/DIRECTION qui tente d'appeler ces
 * endpoints reçoit un 403 Forbidden.
 */
@RestController
@RequestMapping("/api/chatbot")
@PreAuthorize("hasRole('EMPLOYE')")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/question")
    public ResponseEntity<ChatbotResponseDTO> poserQuestion(@Valid @RequestBody ChatbotQuestionRequest request) {
        return ResponseEntity.ok(chatbotService.poserQuestion(request.getQuestion()));
    }

    @GetMapping("/health")
    public ResponseEntity<ChatbotHealthDTO> healthCheck() {
        return ResponseEntity.ok(chatbotService.verifierEtat());
    }
}