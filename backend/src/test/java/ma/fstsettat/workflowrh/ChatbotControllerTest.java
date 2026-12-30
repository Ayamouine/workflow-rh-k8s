package ma.fstsettat.workflowrh;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotHealthDTO;
import ma.fstsettat.workflowrh.chatbot.dto.ChatbotResponseDTO;
import ma.fstsettat.workflowrh.chatbot.service.ChatbotService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * FN24 - Tests du contrôleur chatbot : accès, validation et mapping des réponses.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ChatbotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChatbotService chatbotService;

    @Test
    @WithMockUser(roles = {"EMPLOYE"})
    void poserQuestion_authenticated_shouldReturn200() throws Exception {
        when(chatbotService.poserQuestion("comment faire une demande de congé")).thenReturn(
                new ChatbotResponseDTO("réponse test", Collections.emptyList(), true, 0.87, "llm"));

        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"comment faire une demande de congé\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("réponse test"))
                .andExpect(jsonPath("$.relevant").value(true))
                .andExpect(jsonPath("$.confidence").value(0.87))
                .andExpect(jsonPath("$.mode").value("llm"))
                .andExpect(jsonPath("$.sources").isArray());
    }

    @Test
    @WithMockUser(roles = {"EMPLOYE"})
    void poserQuestion_blank_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void poserQuestion_unauthenticated_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"test\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = {"EMPLOYE"})
    void healthCheck_shouldReturn200() throws Exception {
        when(chatbotService.verifierEtat()).thenReturn(
                new ChatbotHealthDTO("UP", true, false, "local"));

        mockMvc.perform(get("/api/chatbot/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.vectorstoreLoaded").value(true))
                .andExpect(jsonPath("$.llmAvailable").value(false))
                .andExpect(jsonPath("$.embeddingProvider").value("local"));
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void poserQuestion_admin_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"test\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"RH"})
    void poserQuestion_rh_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"test\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"CHEF_SERVICE"})
    void poserQuestion_chefService_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"test\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"DIRECTION"})
    void poserQuestion_direction_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"test\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = {"EMPLOYE"})
    void poserQuestion_employe_shouldReturn200() throws Exception {
        when(chatbotService.poserQuestion("congé annuel")).thenReturn(
                new ChatbotResponseDTO("réponse", Collections.emptyList(), true, 0.9, "llm"));

        mockMvc.perform(post("/api/chatbot/question")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"congé annuel\"}"))
                .andExpect(status().isOk());
    }
}