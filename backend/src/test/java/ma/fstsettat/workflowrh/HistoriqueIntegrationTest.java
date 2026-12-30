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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.DocumentDisponibleDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.UpdateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.historique.HistoriqueDemandeResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * F4 - Historique / audit de chaque demande.
 * Chaque transition du workflow produit une trace (action, acteur authentifié,
 * statuts avant/après). Accès : propriétaire ou rôles privilégiés.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class HistoriqueIntegrationTest {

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
        String email = "hist" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Hist");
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
        dto.setObjet("Historique n°" + COUNTER.incrementAndGet());
        dto.setDescription("Description");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return resp.getBody().getId();
    }

    private ResponseEntity<DemandeDocumentResponseDTO> patch(String path, String token, Object body) {
        return restTemplate.exchange(url(path), HttpMethod.PATCH, new HttpEntity<>(body, headers(token)),
                DemandeDocumentResponseDTO.class);
    }

    private List<HistoriqueDemandeResponseDTO> historique(String token, Long demandeId) {
        ResponseEntity<HistoriqueDemandeResponseDTO[]> resp = restTemplate.exchange(
                url("/api/demandes-documents/" + demandeId + "/historique"), HttpMethod.GET,
                new HttpEntity<Void>(headers(token)), HistoriqueDemandeResponseDTO[].class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        return List.of(resp.getBody());
    }

    /** Chaque transition enregistre une trace ordonnée avec le bon acteur et les statuts avant/après. */
    @Test
    void chaqueTransition_traceLHistorique() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        // 1. Création.
        Long demandeId = createDemande(emp.token());

        // 2. Prise en charge par le chef.
        TraiterDemandeDocumentDTO pec = new TraiterDemandeDocumentDTO();
        pec.setCommentaire("Prise en charge");
        assertThat(patch("/api/demandes-documents/" + demandeId + "/prendre-en-charge",
                chef.token(), pec).getStatusCode()).isEqualTo(HttpStatus.OK);

        // 3. Demande de modification par le chef.
        DemanderModificationDTO modif = new DemanderModificationDTO();
        modif.setCommentaireModification("Objet imprécis");
        assertThat(patch("/api/demandes-documents/" + demandeId + "/demander-modification",
                chef.token(), modif).getStatusCode()).isEqualTo(HttpStatus.OK);

        // 4. Mise à jour du contenu par le déposant (retour en attente).
        UpdateDemandeDocumentDTO maj = new UpdateDemandeDocumentDTO();
        maj.setObjet("Historique objet corrigé");
        ResponseEntity<DemandeDocumentResponseDTO> majResp = restTemplate.exchange(
                url("/api/demandes-documents/" + demandeId), HttpMethod.PUT,
                new HttpEntity<>(maj, headers(emp.token())), DemandeDocumentResponseDTO.class);
        assertThat(majResp.getStatusCode()).isEqualTo(HttpStatus.OK);

        // 5. Nouvelle prise en charge et validation étape 1 (chef -> rh).
        assertThat(patch("/api/demandes-documents/" + demandeId + "/prendre-en-charge",
                chef.token(), pec).getStatusCode()).isEqualTo(HttpStatus.OK);
        TraiterDemandeDocumentDTO valid = new TraiterDemandeDocumentDTO();
        valid.setCommentaire("Validé");
        assertThat(patch("/api/demandes-documents/" + demandeId + "/valider",
                chef.token(), valid).getStatusCode()).isEqualTo(HttpStatus.OK);

        // 6. Validation finale par RH puis dépôt du document.
        assertThat(patch("/api/demandes-documents/" + demandeId + "/valider",
                rh.token(), valid).getStatusCode()).isEqualTo(HttpStatus.OK);
        DocumentDisponibleDTO doc = new DocumentDisponibleDTO();
        doc.setDocumentUrl("http://files/attestation.pdf");
        assertThat(patch("/api/demandes-documents/" + demandeId + "/document-disponible",
                rh.token(), doc).getStatusCode()).isEqualTo(HttpStatus.OK);

        List<HistoriqueDemandeResponseDTO> events = historique(emp.token(), demandeId);
        assertThat(events).hasSize(8);

        assertThat(events.get(0).getAction()).isEqualTo("CREATION");
        assertThat(events.get(0).getActeurEmail()).isEqualTo(emp.email());
        assertThat(events.get(0).getAncienStatut()).isNull();
        assertThat(events.get(0).getNouveauStatut()).isEqualTo("EN_ATTENTE");

        assertThat(events.get(1).getAction()).isEqualTo("PRISE_EN_CHARGE");
        assertThat(events.get(1).getActeurEmail()).isEqualTo(chef.email());
        assertThat(events.get(1).getAncienStatut()).isEqualTo("EN_ATTENTE");
        assertThat(events.get(1).getNouveauStatut()).isEqualTo("EN_COURS_TRAITEMENT");

        assertThat(events.get(2).getAction()).isEqualTo("DEMANDE_MODIFICATION");
        assertThat(events.get(2).getActeurEmail()).isEqualTo(chef.email());
        assertThat(events.get(2).getCommentaire()).isEqualTo("Objet imprécis");
        assertThat(events.get(2).getNouveauStatut()).isEqualTo("MODIFICATION_DEMANDEE");

        assertThat(events.get(3).getAction()).isEqualTo("MODIFICATION_DEMANDE");
        assertThat(events.get(3).getActeurEmail()).isEqualTo(emp.email());
        assertThat(events.get(3).getAncienStatut()).isEqualTo("MODIFICATION_DEMANDEE");
        assertThat(events.get(3).getNouveauStatut()).isEqualTo("EN_ATTENTE");

        assertThat(events.get(4).getAction()).isEqualTo("PRISE_EN_CHARGE");
        assertThat(events.get(4).getActeurEmail()).isEqualTo(chef.email());

        // Validation intermédiaire : statut remis en attente à l'étape suivante (index 1).
        assertThat(events.get(5).getAction()).isEqualTo("VALIDATION");
        assertThat(events.get(5).getActeurEmail()).isEqualTo(chef.email());
        assertThat(events.get(5).getNouveauStatut()).isEqualTo("EN_ATTENTE");
        assertThat(events.get(5).getEtape()).isEqualTo(1);

        assertThat(events.get(6).getAction()).isEqualTo("VALIDATION");
        assertThat(events.get(6).getActeurEmail()).isEqualTo(rh.email());
        assertThat(events.get(6).getNouveauStatut()).isEqualTo("VALIDEE");

        assertThat(events.get(7).getAction()).isEqualTo("DEPOT_DOCUMENT");
        assertThat(events.get(7).getActeurEmail()).isEqualTo(rh.email());
        assertThat(events.get(7).getAncienStatut()).isEqualTo("VALIDEE");
        assertThat(events.get(7).getNouveauStatut()).isEqualTo("DOCUMENT_DISPONIBLE");
        assertThat(events.get(7).getCommentaire()).isEqualTo("http://files/attestation.pdf");
    }

    /** L'annulation du déposant est tracée. */
    @Test
    void annulation_estTracee() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);

        Long demandeId = createDemande(emp.token());
        ResponseEntity<Void> resp = restTemplate.exchange(
                url("/api/demandes-documents/" + demandeId + "/annuler"), HttpMethod.PATCH,
                new HttpEntity<Void>(headers(emp.token())), Void.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        List<HistoriqueDemandeResponseDTO> events = historique(emp.token(), demandeId);
        assertThat(events).hasSize(2);
        assertThat(events.get(0).getAction()).isEqualTo("CREATION");
        assertThat(events.get(1).getAction()).isEqualTo("ANNULATION");
        assertThat(events.get(1).getAncienStatut()).isEqualTo("EN_ATTENTE");
        assertThat(events.get(1).getNouveauStatut()).isEqualTo("ANNULEE");
    }

    /** Accès : le propriétaire lit l'historique, un autre EMPLOYE est refusé, un rôle privilégié passe. */
    @Test
    void accesHistorique_proprietaireOuRolePrivilegie() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor voisin = createActor(adminToken, RoleName.EMPLOYE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long demandeId = createDemande(emp.token());

        // Propriétaire : OK.
        assertThat(historique(emp.token(), demandeId)).hasSize(1);

        // Autre employé : 403.
        ResponseEntity<?> refus = restTemplate.exchange(
                url("/api/demandes-documents/" + demandeId + "/historique"), HttpMethod.GET,
                new HttpEntity<Void>(headers(voisin.token())), Object.class);
        assertThat(refus.getStatusCode().value()).isEqualTo(403);

        // RH : OK (accès métier au circuit).
        assertThat(historique(rh.token(), demandeId)).hasSize(1);

        // Demande inexistante : 404.
        ResponseEntity<?> introuvable = restTemplate.exchange(
                url("/api/demandes-documents/999999/historique"), HttpMethod.GET,
                new HttpEntity<Void>(headers(emp.token())), Object.class);
        assertThat(introuvable.getStatusCode().value()).isEqualTo(404);
    }
}