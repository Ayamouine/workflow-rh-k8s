package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.DemandeDocument;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.DemandeDocumentRepository;
import ma.fstsettat.workflowrh.repository.NotificationRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.service.EmailSender;
import ma.fstsettat.workflowrh.service.RappelService;

/**
 * FN16 - Rappels automatiques : demande restée active au-delà du seuil, absence
 * de rappel pour une demande récente/sans action requise, destinataires corrects
 * (rôle de l'étape, agent assigné, demandeur), absence de doublons, rappel
 * diffusé en notification + e-mail. L'e-mail est mocké : aucun SMTP réel.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class RappelIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DemandeDocumentRepository demandeRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private RappelService rappelService;

    @MockBean
    private EmailSender emailSender;

    private final List<String[]> emailsEnvoyes = new ArrayList<>();

    private record Actor(String email, String token) {}

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        emailsEnvoyes.clear();
        doAnswer(invocation -> {
            Object[] args = invocation.getArguments();
            emailsEnvoyes.add(new String[]{
                    String.valueOf(args[0]), String.valueOf(args[1]), String.valueOf(args[2])});
            return null;
        }).when(emailSender).envoyer(anyString(), anyString(), anyString());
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

    private Actor createActor(String adminToken, RoleName role) {
        String email = "rap" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Rap");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());

        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        return new Actor(email, loginAndGetToken(email, "Password123!"));
    }

    private Long createDemande(String token) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ATTESTATION_TRAVAIL);
        dto.setObjet("Objet rappel");
        dto.setDescription("Description");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody().getId();
    }

    private void vieillirDemande(Long id, LocalDateTime processedAt) {
        DemandeDocument demande = demandeRepository.findById(id).orElseThrow();
        demande.setProcessedAt(processedAt);
        demandeRepository.save(demande);
    }

    private void vieillirDernierRappel(Long id, LocalDateTime dernierRappel) {
        DemandeDocument demande = demandeRepository.findById(id).orElseThrow();
        demande.setDernierRappel(dernierRappel);
        demandeRepository.save(demande);
    }

    private long rappelsPour(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return notificationRepository.countByUserIdAndType(user.getId(), "RAPPEL");
    }

    private long emailsRappelsVers(String destinataire, Long demandeId) {
        return emailsEnvoyes.stream()
                .filter(e -> e[0].equals(destinataire))
                .filter(e -> e[2].contains("Rappel : demande n°" + demandeId))
                .count();
    }

    /** Demande ancienne toujours EN_ATTENTE -> rappel au rôle de l'étape, sans doublon. */
    @Test
    void demandeAncienneEnAttente_rappelPourLeRoleSansDoublon() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        Long id = createDemande(emp.token);
        vieillirDemande(id, LocalDateTime.now().minusHours(3));

        assertThat(rappelService.traiterRappels()).isGreaterThanOrEqualTo(1);

        // Destinataire correct : le rôle attendu à l'étape 0 (CHEF_SERVICE).
        assertThat(rappelsPour(chef.email)).isEqualTo(1);
        assertThat(rappelsPour(emp.email)).isZero();

        // Notifications générées + e-mail correspondant (RAPPEL sur la demande n°id).
        assertThat(emailsRappelsVers(chef.email, id)).isEqualTo(1);

        // Deuxième passe : pas de doublon (dernier rappel trop récent).
        assertThat(rappelService.traiterRappels()).isZero();
        assertThat(rappelsPour(chef.email)).isEqualTo(1);
        assertThat(emailsRappelsVers(chef.email, id)).isEqualTo(1);
    }

    /** Demande récente (sous le seuil) : aucun rappel. */
    @Test
    void demandeRecente_pasDeRappel() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        createDemande(emp.token);

        assertThat(rappelService.traiterRappels()).isZero();
        assertThat(rappelsPour(chef.email)).isZero();
        assertThat(emailsRappelsVers(chef.email, -1L)).isZero();
    }

    /** Demande terminée (VALIDEE) : jamais de rappel, même très ancienne. */
    @Test
    void demandeValidee_pasDeRappel() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = createDemande(emp.token);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);
        ResponseEntity<DemandeDocumentResponseDTO> validee = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);
        assertThat(validee.getBody().getStatut()).isEqualTo("VALIDEE");

        vieillirDemande(id, LocalDateTime.now().minusHours(3));

        assertThat(rappelService.traiterRappels()).isZero();
        assertThat(rappelsPour(emp.email)).isZero();
    }

    /** Modification demandée : le rappel cible le demandeur. */
    @Test
    void modificationDemandee_rappelAuDemandeur() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        Long id = createDemande(emp.token);
        DemanderModificationDTO modif = new DemanderModificationDTO();
        modif.setCommentaireModification("Veuillez preciser");
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/demander-modification"),
                HttpMethod.PATCH, new HttpEntity<>(modif, headers(chef.token)), DemandeDocumentResponseDTO.class);
        vieillirDemande(id, LocalDateTime.now().minusHours(3));

        assertThat(rappelService.traiterRappels()).isGreaterThanOrEqualTo(1);
        assertThat(rappelsPour(emp.email)).isEqualTo(1);
        assertThat(emailsRappelsVers(emp.email, id)).isEqualTo(1);
    }

    /** Demande en cours de traitement : le rappel cible l'agent assigné. */
    @Test
    void enCoursTraitement_rappelALAgentAssigne() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        Long id = createDemande(emp.token);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        vieillirDemande(id, LocalDateTime.now().minusHours(3));

        assertThat(rappelService.traiterRappels()).isGreaterThanOrEqualTo(1);
        assertThat(rappelsPour(chef.email)).isEqualTo(1);
        assertThat(emailsRappelsVers(chef.email, id)).isEqualTo(1);
    }

    /** La relance n'est possible qu'après la période de relance (pas de rappels successifs rapprochés). */
    @Test
    void relance_obeitALaPeriodeConfiguree() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        Long id = createDemande(emp.token);
        vieillirDemande(id, LocalDateTime.now().minusHours(3));
        vieillirDernierRappel(id, LocalDateTime.now().minusHours(1)); // relance < 2 h : bloque

        assertThat(rappelService.traiterRappels()).isZero();
        assertThat(rappelsPour(chef.email)).isZero();

        vieillirDernierRappel(id, LocalDateTime.now().minusHours(3)); // relance >= 2 h : autorisée

        assertThat(rappelService.traiterRappels()).isGreaterThanOrEqualTo(1);
        assertThat(rappelsPour(chef.email)).isEqualTo(1);
    }
}