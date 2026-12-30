package ma.fstsettat.workflowrh.controller;

import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void createUser_asAdmin_shouldReturnCreatedOrOk() throws Exception {
        String body = "{\"firstName\":\"Ab\",\"lastName\":\"Bc\",\"email\":\"x@x.com\",\"password\":\"P@ssw0rd\",\"roleId\":11}";
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(roles = {"EMPLOYE"})
    void createUser_asEmploye_shouldReturnForbidden() throws Exception {
        String body = "{\"firstName\":\"Ab\",\"lastName\":\"Bc\",\"email\":\"x@x.com\",\"password\":\"P@ssw0rd\",\"roleId\":11}";
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isForbidden());
    }
}
