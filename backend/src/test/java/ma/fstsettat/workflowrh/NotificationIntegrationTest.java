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
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.RejeterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.notification.NotificationResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * F2 - Notifications du workflow (demande créée, modification demandée,
 * validation, rejet, document disponible). Le destinataire est l'utilisateur
 * concerné ou le rôle attendu du circuit (FN12).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class NotificationIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    private record Actor(String email, String token) {}

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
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
        String email = "notif" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Notif");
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
        dto.setObjet("Objet notification");
        dto.setDescription("Description");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody().getId();
    }

    private List<NotificationResponseDTO> notifications(String token) {
        ResponseEntity<NotificationResponseDTO[]> resp = restTemplate.exchange(
                url("/api/notifications/me"), HttpMethod.GET, new HttpEntity<Void>(headers(token)),
                NotificationResponseDTO[].class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return List.of(resp.getBody());
    }

    private boolean aUneNotification(String token, String type) {
        return notifications(token).stream().anyMatch(n -> type.equals(n.getType()));
    }

    /** Demande créée notifie le rôle de la 1re étape ; modification demandée et rejet notifient le demandeur. */
    @Test
    void demandeCreeeModificationEtRejet_notifientLeBonActeur() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        Long id = createDemande(emp.token);

        // Le rôle attendu à la 1re étape (CHEF_SERVICE) est notifié de la nouvelle demande.
        assertThat(aUneNotification(chef.token, "NOUVELLE_DEMANDE")).isTrue();
        // Un simple employé n'a pas reçu la notification de la nouvelle demande.
        assertThat(aUneNotification(emp.token, "NOUVELLE_DEMANDE")).isFalse();

        // Pris en charge puis modification demandee -> le demandeur est notifié.
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        DemanderModificationDTO modif = new DemanderModificationDTO();
        modif.setCommentaireModification("Veuillez preciser l'objet");
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/demander-modification"),
                HttpMethod.PATCH, new HttpEntity<>(modif, headers(chef.token)), DemandeDocumentResponseDTO.class);
        assertThat(aUneNotification(emp.token, "MODIFICATION_DEMANDEE")).isTrue();

        // Le demandeur re-modifie, CHEF valide, puis RH rejette : le rejet notifie le demandeur.
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        Actor rh = createActor(adminToken, RoleName.RH);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);
        RejeterDemandeDocumentDTO rejet = new RejeterDemandeDocumentDTO();
        rejet.setMotifRejet("Motif de rejet");
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/rejeter"),
                HttpMethod.PATCH, new HttpEntity<>(rejet, headers(rh.token)), DemandeDocumentResponseDTO.class);
        assertThat(aUneNotification(emp.token, "REJETEE")).isTrue();
    }

    /** Validation (step suivante + finale) et dépôt du document notifient le bon acteur et le demandeur. */
    @Test
    void validationEtDocumentDisponible_notifientLeDemandeur() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = createDemande(emp.token);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)), DemandeDocumentResponseDTO.class);

        // Étape intermédiaire validée : le prochain rôle du circuit (RH) est notifié.
        assertThat(aUneNotification(rh.token, "VALIDEE")).isTrue();

        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);
        ResponseEntity<DemandeDocumentResponseDTO> validee = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rh.token)), DemandeDocumentResponseDTO.class);
        assertThat(validee.getBody().getStatut()).isEqualTo("VALIDEE");

        // Dernière étape validée : le demandeur reçoit la notification de validation.
        assertThat(aUneNotification(emp.token, "VALIDEE")).isTrue();

        // Dépôt du document final -> le demandeur est notifié du document disponible.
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
        assertThat(aUneNotification(emp.token, "DOCUMENT_DISPONIBLE")).isTrue();
    }

    /** Marquer les notifications comme lues fonctionne et est limité à l'utilisateur connecté. */
    @Test
    void marquerToutesLues_metAJourLaListe() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        createDemande(emp.token);

        List<NotificationResponseDTO> avant = notifications(chef.token);
        assertThat(avant).isNotEmpty();
        assertThat(avant).allMatch(n -> !n.isLu());

        ResponseEntity<Void> patch = restTemplate.exchange(
                url("/api/notifications/me/lues"), HttpMethod.PATCH, new HttpEntity<Void>(headers(chef.token)), Void.class);
        assertThat(patch.getStatusCode().is2xxSuccessful()).isTrue();

        List<NotificationResponseDTO> apres = notifications(chef.token);
        assertThat(apres).isNotEmpty();
        assertThat(apres).allMatch(NotificationResponseDTO::isLu);

        // L'employé n'a pas vu sa liste touchée (le marquage est propre à l'utilisateur).
        assertThat(notifications(emp.token)).isEmpty();
    }
}