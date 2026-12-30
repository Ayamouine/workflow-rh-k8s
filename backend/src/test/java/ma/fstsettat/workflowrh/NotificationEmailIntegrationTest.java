package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.RejeterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.service.EmailSender;

/**
 * FN17 - E-mails de notification : chaque notification créée (FN12/FN15)
 * déclenche un e-mail au même destinataire. Le SMTP est simulé (mock du port
 * {@link EmailSender}) : aucun serveur de messagerie externe n'est sollicité.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class NotificationEmailIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    /** Port d'envoi mocké : on intercepte les appels au lieu de joindre un SMTP réel. */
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
        String email = "mail" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Mail");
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
        dto.setObjet("Objet email");
        dto.setDescription("Description");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody().getId();
    }

    private List<String[]> emailsVers(String destinataire) {
        return emailsEnvoyes.stream()
                .filter(e -> e[0].equals(destinataire))
                .toList();
    }

    /** Demande créée -> un e-mail « Nouvelle demande à traiter » au rôle de la 1re étape. */
    @Test
    void demandeCreee_envoieEmailAuRoleAttendu() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        createDemande(emp.token);

        List<String[]> mailsChef = emailsVers(chef.email);
        assertThat(mailsChef).isNotEmpty();
        assertThat(mailsChef).anyMatch(e ->
                e[1].equals("Nouvelle demande à traiter") && e[2].contains("Nouvelle demande n°"));

        // L'employé n'est pas destinataire de ce type d'événement.
        assertThat(emailsVers(emp.email)).isEmpty();
    }

    /** Validation d'étape + validation finale + rejet -> les e-mails suivent les notifications. */
    @Test
    void validationEtRejet_envoientDesEmails() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = createDemande(emp.token);

        // Le chef prend en charge puis valide : l'étape suivante (RH) est prévenue par e-mail.
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        assertThat(emailsVers(rh.email)).anyMatch(e -> e[1].equals("Demande validée"));

        // Le RH prend en charge puis valide en dernière étape : le demandeur est prévenu.
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);
        assertThat(emailsVers(emp.email)).anyMatch(e -> e[1].equals("Demande validée"));

        // Nouvelle demande rejetée : e-mail de rejet au demandeur avec le motif.
        Long id2 = createDemande(emp.token);
        restTemplate.exchange(url("/api/demandes-documents/" + id2 + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        RejeterDemandeDocumentDTO rejet = new RejeterDemandeDocumentDTO();
        rejet.setMotifRejet("Piece manquante");
        restTemplate.exchange(url("/api/demandes-documents/" + id2 + "/rejeter"),
                HttpMethod.PATCH, new HttpEntity<>(rejet, headers(chef.token)), DemandeDocumentResponseDTO.class);
        assertThat(emailsVers(emp.email)).anyMatch(e ->
                e[1].equals("Demande rejetée") && e[2].contains("rejetee (Piece manquante)"));
    }

    /** Dépôt du document final -> e-mail « Document disponible » au demandeur. */
    @Test
    void documentDisponible_envoieEmailAuDemandeur() {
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
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);

        byte[] pdf = new byte[]{37, 80, 68, 70, 45, 1, 2, 3}; // "%PDF-"
        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(pdf) {
            @Override
            public String getFilename() {
                return "attestation.pdf";
            }
        });
        HttpHeaders h = headers(rh.token);
        h.setContentType(MediaType.MULTIPART_FORM_DATA);
        ResponseEntity<DemandeDocumentResponseDTO> dispo = restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/document"), new HttpEntity<>(body, h), DemandeDocumentResponseDTO.class);
        assertThat(dispo.getStatusCode().is2xxSuccessful()).isTrue();

        assertThat(emailsVers(emp.email)).anyMatch(e ->
                e[1].equals("Document disponible") && e[2].contains("est disponible"));
    }
}