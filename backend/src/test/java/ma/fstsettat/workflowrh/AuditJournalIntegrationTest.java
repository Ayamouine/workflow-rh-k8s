package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.historique.HistoriqueDemandeResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.DocumentMetadonneeRepository;
import ma.fstsettat.workflowrh.repository.HistoriqueDemandeRepository;
import ma.fstsettat.workflowrh.repository.NotificationRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * FN21 - Journal d'audit global : réservé à l'ADMIN, liste tous les événements
 * du workflow (toutes demandes, du plus récent au plus ancien). Tout autre
 * rôle reçoit 403.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class AuditJournalIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private HistoriqueDemandeRepository historiqueRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private DocumentMetadonneeRepository documentMetadonneeRepository;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        // Base déterministe (BDD H2 partagée entre classes de tests).
        historiqueRepository.deleteAll();
        notificationRepository.deleteAll();
        documentMetadonneeRepository.deleteAll();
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

    private String createEmploye(String adminToken) {
        String email = "audit" + COUNTER.incrementAndGet() + "-employe@localhost";
        Role role = roleRepository.findByName(RoleName.EMPLOYE).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName("Audit");
        dto.setLastName("Employe");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(role.getId());
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return email;
    }

    private Long createDemande(String token) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ATTESTATION_TRAVAIL);
        dto.setObjet("Audit n°" + COUNTER.incrementAndGet());
        dto.setDescription("Description");
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return ((Number) resp.getBody().get("id")).longValue();
    }

    @Test
    void admin_voitLeJournalGlobal_AvecLesDemandesCrees() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        String employeEmail = createEmploye(adminToken);
        String employeToken = loginAndGetToken(employeEmail, "Password123!");
        createDemande(employeToken);
        createDemande(employeToken);

        ResponseEntity<List<HistoriqueDemandeResponseDTO>> resp = restTemplate.exchange(
                url("/api/audit"), HttpMethod.GET, new HttpEntity<>(headers(adminToken)),
                new ParameterizedTypeReference<List<HistoriqueDemandeResponseDTO>>() {});

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<HistoriqueDemandeResponseDTO> journal = resp.getBody();
        assertThat(journal).isNotEmpty();
        // Deux demandes créées => au moins 2 événements de type CREATION.
        long creations = journal.stream().filter(h -> "CREATION".equals(h.getAction())).count();
        assertThat(creations).isGreaterThanOrEqualTo(2);
        assertThat(journal.get(0).getActeurEmail()).isNotBlank();
        assertThat(journal.get(0).getDemandeId()).isNotNull();
    }

    @Test
    void employe_estRefuse_surLeJournalGlobal() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        String employeEmail = createEmploye(adminToken);
        String employeToken = loginAndGetToken(employeEmail, "Password123!");

        ResponseEntity<String> resp = restTemplate.exchange(
                url("/api/audit"), HttpMethod.GET, new HttpEntity<>(headers(employeToken)), String.class);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void roleRH_estRefuse_surLeJournalGlobal() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        String rhEmail = "audit" + COUNTER.incrementAndGet() + "-rh@localhost";
        Role role = roleRepository.findByName(RoleName.RH).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName("Audit");
        dto.setLastName("RH");
        dto.setEmail(rhEmail);
        dto.setPassword("Password123!");
        dto.setRoleId(role.getId());
        restTemplate.postForEntity(url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        String rhToken = loginAndGetToken(rhEmail, "Password123!");

        ResponseEntity<String> resp = restTemplate.exchange(
                url("/api/audit"), HttpMethod.GET, new HttpEntity<>(headers(rhToken)), String.class);

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }
}
