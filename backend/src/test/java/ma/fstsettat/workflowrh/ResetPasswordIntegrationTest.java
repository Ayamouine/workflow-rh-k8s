package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import ma.fstsettat.workflowrh.dto.auth.LoginRequestDTO;
import ma.fstsettat.workflowrh.entity.PasswordResetToken;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.repository.PasswordResetTokenRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.service.EmailSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * FN02 - Réinitialisation du mot de passe : lien à usage unique, expiration,
 * mot de passe jamais en clair, absence de divulgation de l'existence d'un
 * compte. L'e-mail est mocké : aucun SMTP réel n'est contacté.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
    "jwt.secret=integration-test-secret-key-1234567890",
    "jwt.expiration-ms=3600000",
    "app.reset-password.expiration-minutes=30",
    "app.reset-password.frontend-url=http://localhost:5173",
    "app.security.rate-limit.enabled=false"
})
class ResetPasswordIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private EmailSender emailSender;

    private final List<String[]> emails = new ArrayList<>();

    @BeforeEach
    void setUp() {
        // Isolation : les tests de ce paquet partagent la BDD ; sans purge, les
        // jetons laissés par les tests « reinitialisation_complete » / « jeton_expire »
        // faussent l'assertion count()==0 du test « email_inconnu ».
        tokenRepository.deleteAll();

        Role role = roleRepository.findByName(RoleName.EMPLOYE)
            .orElseGet(() -> roleRepository.save(new Role(RoleName.EMPLOYE)));

        User user = new User();
        user.setFirstName("Resa");
        user.setLastName("Test");
        user.setEmail("reset@test.com");
        user.setPassword(passwordEncoder.encode("ancien123"));
        user.setRole(role);
        user.setActive(true);
        userRepository.save(user);

        emails.clear();
        doAnswer(invocation -> {
            Object[] args = invocation.getArguments();
            emails.add(new String[]{
                    String.valueOf(args[0]), String.valueOf(args[1]), String.valueOf(args[2])});
            return null;
        }).when(emailSender).envoyer(anyString(), anyString(), anyString());
    }

    private void requestReset(String email) throws Exception {
        mockMvc.perform(post("/api/auth/reset-password/request")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("email", email))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value(
                    "Si un compte existe pour cet e-mail, un lien de réinitialisation a été envoyé."));
    }

    private void reinitialiser(String token, String newPassword) throws Exception {
        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("token", token, "newPassword", newPassword))))
            .andExpect(status().isOk());
    }

    private void reinitialiserRefuse(String token, String newPassword) throws Exception {
        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("token", token, "newPassword", newPassword))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Lien de réinitialisation invalide ou expiré."));
    }

    private static String sha256Hex(String raw) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Récupère le jeton brut présent dans l'e-mail envoyé, ou null. */
    private String tokenDansEmail() {
        for (String[] email : emails) {
            String marker = "/reset-password?token=";
            int idx = email[2].indexOf(marker);
            if (idx >= 0) {
                return email[2].substring(idx + marker.length()).split("\\s")[0];
            }
        }
        return null;
    }

    private void login(String password) throws Exception {
        LoginRequestDTO body = new LoginRequestDTO();
        body.setEmail("reset@test.com");
        body.setPassword(password);
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isOk());
    }

    @Test
    void reinitialisation_complete_change_le_mot_de_passe_et_invalide_le_jeton() throws Exception {
        requestReset("reset@test.com");

        assertThat(emails).hasSize(1);
        assertThat(emails.get(0)[0]).isEqualTo("reset@test.com");
        assertThat(emails.get(0)[1]).isEqualTo("Réinitialisation de votre mot de passe");
        assertThat(emails.get(0)[2]).contains("http://localhost:5173/reset-password?token=");

        String brut = tokenDansEmail();
        assertThat(brut).isNotBlank();

        // En base, seul l'empreinte SHA-256 du jeton est persistée, jamais le jeton brut.
        assertThat(tokenRepository.findByToken(sha256Hex(brut))).isPresent();
        assertThat(tokenRepository.findByToken(brut)).isEmpty();

        reinitialiser(brut, "nouveau456");

        login("nouveau456");

        // Jeton supprimé après usage : toute tentative ultérieure est refusée.
        reinitialiserRefuse(brut, "encore456");
        assertThat(emails).hasSize(1);
    }

    @Test
    void jeton_expire_est_refuse_et_le_mot_de_passe_n_est_pas_change() throws Exception {
        User user = userRepository.findByEmail("reset@test.com").orElseThrow();
        tokenRepository.save(new PasswordResetToken(
                sha256Hex("token-expire"), user, LocalDateTime.now().minusHours(1)));

        reinitialiserRefuse("token-expire", "nouveau456");

        login("ancien123");
    }

    @Test
    void jeton_inconnu_est_refuse() throws Exception {
        reinitialiserRefuse("token-inexistant", "nouveau456");

        login("ancien123");
    }

    @Test
    void email_inconnu_repond_a_l_identique_sans_envoyer() throws Exception {
        requestReset("inconnu@test.com");

        assertThat(emails).isEmpty();
        assertThat(tokenRepository.count()).isZero();
    }

    @Test
    void email_invalide_est_refuse_par_validation() throws Exception {
        mockMvc.perform(post("/api/auth/reset-password/request")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"pas-un-email\"}"))
            .andExpect(status().isBadRequest());

        assertThat(emails).isEmpty();
    }

    @Test
    void mot_de_passe_trop_court_est_refuse_et_le_compte_reste_inchange() throws Exception {
        requestReset("reset@test.com");
        String brut = tokenDansEmail();

        mockMvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("token", brut, "newPassword", "123"))))
            .andExpect(status().isBadRequest());

        login("ancien123");
    }

    @Test
    void endpoints_publics_sans_authentification() throws Exception {
        requestReset("reset@test.com");

        assertThat(emails).hasSize(1);
    }
}