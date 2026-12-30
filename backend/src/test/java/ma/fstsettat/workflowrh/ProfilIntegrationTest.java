package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UserProfileDTO;
import ma.fstsettat.workflowrh.dto.user.UserResponseDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * Profil de l'utilisateur connecté (GET/PUT /api/profil/me).
 *
 * Reproduit le scénario réel : les informations personnelles (prénom, nom,
 * email, rôle, statut) viennent de « users », les informations complémentaires
 * (cin, telephone, etablissement) viennent de « user_profile ». Un champ
 * absent (NULL) doit rester NULL côté API (le frontend affiche « Non renseigné »),
 * aucune valeur factice n'est injectée en base.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ProfilIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private HttpHeaders headers(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    private String loginAndGetToken(String email, String password) {
        Map<String, String> creds = new HashMap<>();
        creds.put("email", email);
        creds.put("password", password);
        ResponseEntity<Map> resp = restTemplate.postForEntity(url("/api/auth/login"), creds, Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return (String) resp.getBody().get("token");
    }

    private UserResponseDTO createUserWithProfile(String adminToken, UserProfileDTO profile) {
        String email = "profil" + COUNTER.incrementAndGet() + "@localhost";
        Role role = roleRepository.findByName(RoleName.EMPLOYE).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName("Test");
        dto.setLastName("Profil");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(role.getId());
        dto.setProfile(profile);

        ResponseEntity<UserResponseDTO> resp = restTemplate.exchange(
                url("/api/users"), HttpMethod.POST, new HttpEntity<>(dto, headers(adminToken)), UserResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody();
    }

    /** Le profil renvoyé par /api/profil/me contient les données User + UserProfile. */
    @Test
    void profilMe_retourneUtilisateurEtProfile() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");

        UserProfileDTO profile = new UserProfileDTO();
        profile.setCin("AB123456");
        profile.setTelephone("0612345678");
        profile.setEtablissement("Facult\u00e9 des Sciences et Techniques de Settat");

        UserResponseDTO created = createUserWithProfile(adminToken, profile);
        assertThat(created.getProfile()).isNotNull();
        assertThat(created.getProfile().getCin()).isEqualTo("AB123456");
        assertThat(created.getProfile().getTelephone()).isEqualTo("0612345678");
        assertThat(created.getProfile().getEtablissement()).isEqualTo("Facult\u00e9 des Sciences et Techniques de Settat");

        String token = loginAndGetToken(created.getEmail(), "Password123!");
        ResponseEntity<UserResponseDTO> resp = restTemplate.exchange(
                url("/api/profil/me"), HttpMethod.GET, new HttpEntity<Void>(headers(token)), UserResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        UserResponseDTO me = resp.getBody();
        assertThat(me.getFirstName()).isEqualTo("Test");         // vient de User
        assertThat(me.getLastName()).isEqualTo("Profil");        // vient de User
        assertThat(me.getEmail()).isEqualTo(created.getEmail()); // vient de User
        assertThat(me.getRole()).isEqualTo(RoleName.EMPLOYE.name());
        assertThat(me.isActive()).isTrue();
        assertThat(me.getProfile()).isNotNull();                 // vient de user_profile
        assertThat(me.getProfile().getCin()).isEqualTo("AB123456");
        assertThat(me.getProfile().getTelephone()).isEqualTo("0612345678");
        assertThat(me.getProfile().getEtablissement()).isEqualTo("Facult\u00e9 des Sciences et Techniques de Settat");
    }

    /** Le profil est accessible par l'utilisateur connecté même sans ligne user_profile (profile = null). */
    @Test
    void profilMe_sansLineUserProfile_retourneProfileNull() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        UserResponseDTO created = createUserWithProfile(adminToken, null);
        assertThat(created.getProfile()).isNull();

        String token = loginAndGetToken(created.getEmail(), "Password123!");
        ResponseEntity<UserResponseDTO> resp = restTemplate.exchange(
                url("/api/profil/me"), HttpMethod.GET, new HttpEntity<Void>(headers(token)), UserResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getProfile()).isNull();
    }

    /** NULL (cin/telephone non renseignés) reste NULL en API : aucune valeur factice en base. */
    @Test
    void profilMe_champNull_restNull_enBaseEtEnApi() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");

        UserProfileDTO profile = new UserProfileDTO();
        profile.setCin(null);
        profile.setTelephone(null);
        profile.setEtablissement("Facult\u00e9 des Sciences et Techniques de Settat");

        UserResponseDTO created = createUserWithProfile(adminToken, profile);
        assertThat(created.getProfile().getCin()).isNull();
        assertThat(created.getProfile().getTelephone()).isNull();
        assertThat(created.getProfile().getEtablissement()).isEqualTo("Facult\u00e9 des Sciences et Techniques de Settat");

        String token = loginAndGetToken(created.getEmail(), "Password123!");
        ResponseEntity<UserResponseDTO> resp = restTemplate.exchange(
                url("/api/profil/me"), HttpMethod.GET, new HttpEntity<Void>(headers(token)), UserResponseDTO.class);
        UserResponseDTO me = resp.getBody();
        assertThat(me.getProfile().getCin()).isNull();
        assertThat(me.getProfile().getTelephone()).isNull();
        assertThat(me.getProfile().getEtablissement()).isEqualTo("Facult\u00e9 des Sciences et Techniques de Settat");
    }
}