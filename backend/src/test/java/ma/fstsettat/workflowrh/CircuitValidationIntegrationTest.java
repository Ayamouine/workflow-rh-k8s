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

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.DocumentDisponibleDTO;
import ma.fstsettat.workflowrh.dto.demande.RejeterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.UpdateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * FN12 - Circuit de validation paramétrable par type de document.
 *
 * Vérifie que les actions du workflow ne sont possibles que pour
 * le rôle attendu à l'étape courante du circuit, dans l'ordre strict,
 * et que la sécurité ne dépend pas du frontend.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class CircuitValidationIntegrationTest {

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

    private String loginAndGetToken(String email, String password) {
        Map<String, String> creds = new HashMap<>();
        creds.put("email", email);
        creds.put("password", password);
        ResponseEntity<Map> resp = restTemplate.postForEntity(url("/api/auth/login"), creds, Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return (String) resp.getBody().get("token");
    }

    private Actor createActor(String adminToken, RoleName role) {
        String email = "cv" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Circ");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"),
                new HttpEntity<>(dto, headers),
                Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        String token = loginAndGetToken(email, "Password123!");
        return new Actor(email, token);
    }

    private DemandeDocumentResponseDTO createDemande(String token, TypeDocument type) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(type);
        dto.setObjet("Objet circuit");
        dto.setDescription("Description circuit");
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"),
                new HttpEntity<>(dto, headers),
                DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody();
    }

    private int patchStatus(String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<String> resp = restTemplate.exchange(
                url(path), HttpMethod.PATCH, new HttpEntity<>(body, headers), String.class);
        return resp.getStatusCodeValue();
    }

    private int putStatus(String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<String> resp = restTemplate.exchange(
                url(path), HttpMethod.PUT, new HttpEntity<>(body, headers), String.class);
        return resp.getStatusCodeValue();
    }

    private DemandeDocumentResponseDTO patch(String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.exchange(
                url(path), HttpMethod.PATCH, new HttpEntity<>(body, headers), DemandeDocumentResponseDTO.class);
        return resp.getBody();
    }

    /** Circuit complet autorisé : ATTESTATION_TRAVAIL = CHEF_SERVICE -> RH -> DOCUMENT_DISPONIBLE. */
    @Test
    void attestationTravail_circuitComplet_chefPuisRh() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        DemandeDocumentResponseDTO demande = createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL);
        Long id = demande.getId();
        assertThat(demande.getStatut()).isEqualTo("EN_ATTENTE");
        assertThat(demande.getEtapeCourante()).isZero();
        assertThat(demande.getRoleAttendu()).isEqualTo("CHEF_SERVICE");

        // Acteur correct au bon moment : CHEF prend en charge
        DemandeDocumentResponseDTO prise = patch(
                "/api/demandes-documents/" + id + "/prendre-en-charge", chef.token, new TraiterDemandeDocumentDTO());
        assertThat(prise.getStatut()).isEqualTo("EN_COURS_TRAITEMENT");

        // CHEF demande une modification -> le demandeur peut corriger
        DemanderModificationDTO modif = new DemanderModificationDTO();
        modif.setCommentaireModification("Préciser l'objet");
        DemandeDocumentResponseDTO modifResp = patch(
                "/api/demandes-documents/" + id + "/demander-modification", chef.token, modif);
        assertThat(modifResp.getStatut()).isEqualTo("MODIFICATION_DEMANDEE");

        UpdateDemandeDocumentDTO upd = new UpdateDemandeDocumentDTO();
        upd.setObjet("Objet corrigé");
        upd.setDescription("modif");
        assertThat(putStatus("/api/demandes-documents/" + id, emp.token, upd)).isEqualTo(200);

        // Passage à l'étape suivante : CHEF valide -> EN_ATTENTE, RH attendu
        DemandeDocumentResponseDTO v1 = patch(
                "/api/demandes-documents/" + id + "/valider", chef.token, new TraiterDemandeDocumentDTO());
        assertThat(v1.getStatut()).isEqualTo("EN_ATTENTE");
        assertThat(v1.getEtapeCourante()).isEqualTo(1);
        assertThat(v1.getRoleAttendu()).isEqualTo("RH");

        // RH prend en charge puis valide -> VALIDEE (dernière étape)
        patch("/api/demandes-documents/" + id + "/prendre-en-charge", rh.token, new TraiterDemandeDocumentDTO());
        DemandeDocumentResponseDTO v2 = patch(
                "/api/demandes-documents/" + id + "/valider", rh.token, new TraiterDemandeDocumentDTO());
        assertThat(v2.getStatut()).isEqualTo("VALIDEE");
        assertThat(v2.getRoleAttendu()).isNull();

        // Document disponible
        DocumentDisponibleDTO doc = new DocumentDisponibleDTO();
        doc.setDocumentUrl("http://files/attestation.pdf");
        DemandeDocumentResponseDTO dispo = patch(
                "/api/demandes-documents/" + id + "/document-disponible", rh.token, doc);
        assertThat(dispo.getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");
    }

    /** Cas interdits sur ATTESTATION_TRAVAIL : mauvais rôle, mauvaise étape, validation/rejet trop tôt. */
    @Test
    void attestationTravail_rolesEtEtapesInterdits() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);
        Actor dir = createActor(adminToken, RoleName.DIRECTION);

        DemandeDocumentResponseDTO demande = createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL);
        Long id = demande.getId();

        RejeterDemandeDocumentDTO rejet = new RejeterDemandeDocumentDTO();
        rejet.setMotifRejet("Motif non conforme");

        // DIRECTION n'appartient pas au circuit ATTESTATION_TRAVAIL -> 403
        assertThat(patchStatus("/api/demandes-documents/" + id + "/prendre-en-charge", dir.token, new TraiterDemandeDocumentDTO())).isEqualTo(403);
        assertThat(patchStatus("/api/demandes-documents/" + id + "/valider", dir.token, new TraiterDemandeDocumentDTO())).isEqualTo(403);
        assertThat(patchStatus("/api/demandes-documents/" + id + "/rejeter", dir.token, rejet)).isEqualTo(403);

        // RH est dans le circuit mais l'étape courante est CHEF -> 403 (validation/rejet trop tôt)
        assertThat(patchStatus("/api/demandes-documents/" + id + "/prendre-en-charge", rh.token, new TraiterDemandeDocumentDTO())).isEqualTo(403);
        assertThat(patchStatus("/api/demandes-documents/" + id + "/valider", rh.token, new TraiterDemandeDocumentDTO())).isEqualTo(403);
        assertThat(patchStatus("/api/demandes-documents/" + id + "/rejeter", rh.token, rejet)).isEqualTo(403);

        // CHEF (acteur de l'étape courante) peut agir
        patch("/api/demandes-documents/" + id + "/prendre-en-charge", chef.token, new TraiterDemandeDocumentDTO());
        // La demande est désormais EN_COURS_TRAITEMENT : une prise en charge (même par un autre
        // rôle du circuit) est une transition invalide -> 400 (le statut est vérifié en premier).
        assertThat(patchStatus("/api/demandes-documents/" + id + "/prendre-en-charge", rh.token, new TraiterDemandeDocumentDTO())).isEqualTo(400);

        // CHEF valide -> étape RH
        DemandeDocumentResponseDTO v1 = patch(
                "/api/demandes-documents/" + id + "/valider", chef.token, new TraiterDemandeDocumentDTO());
        assertThat(v1.getRoleAttendu()).isEqualTo("RH");

        // CHEF est déjà passé : rejet trop tard pour lui -> 403 ; RH est attendu
        assertThat(patchStatus("/api/demandes-documents/" + id + "/rejeter", chef.token, rejet)).isEqualTo(403);
        assertThat(patchStatus("/api/demandes-documents/" + id + "/valider", chef.token, new TraiterDemandeDocumentDTO())).isEqualTo(403);

        // RH (rôle de l'étape courante) peut rejeter -> REJETEE
        DemandeDocumentResponseDTO rejected = patch(
                "/api/demandes-documents/" + id + "/rejeter", rh.token, rejet);
        assertThat(rejected.getStatut()).isEqualTo("REJETEE");
    }

    /** Le circuit dépend du type : DOCUMENT_ADMINISTRATIF = CHEF_SERVICE -> RH -> DIRECTION. */
    @Test
    void circuitTroisEtapes_rolesRespectentLeurTour() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);
        Actor dir = createActor(adminToken, RoleName.DIRECTION);

        DemandeDocumentResponseDTO demande = createDemande(emp.token, TypeDocument.DOCUMENT_ADMINISTRATIF);
        Long id = demande.getId();
        assertThat(demande.getRoleAttendu()).isEqualTo("CHEF_SERVICE");

        // CHEF est le premier rôle attendu ; RH et DIRECTION ne peuvent pas agir avant leur tour -> 403
        assertThat(patchStatus("/api/demandes-documents/" + id + "/prendre-en-charge", rh.token, new TraiterDemandeDocumentDTO())).isEqualTo(403);
        assertThat(patchStatus("/api/demandes-documents/" + id + "/prendre-en-charge", dir.token, new TraiterDemandeDocumentDTO())).isEqualTo(403);

        // CHEF prend en charge puis valide -> étape suivante RH
        patch("/api/demandes-documents/" + id + "/prendre-en-charge", chef.token, new TraiterDemandeDocumentDTO());
        DemandeDocumentResponseDTO v1 = patch(
                "/api/demandes-documents/" + id + "/valider", chef.token, new TraiterDemandeDocumentDTO());
        assertThat(v1.getStatut()).isEqualTo("EN_ATTENTE");
        assertThat(v1.getRoleAttendu()).isEqualTo("RH");

        // DIRECTION ne peut pas agir à l'étape RH -> 403
        RejeterDemandeDocumentDTO rejet = new RejeterDemandeDocumentDTO();
        rejet.setMotifRejet("Motif");
        assertThat(patchStatus("/api/demandes-documents/" + id + "/rejeter", dir.token, rejet)).isEqualTo(403);

        // RH valide -> étape suivante DIRECTION
        DemandeDocumentResponseDTO enDir = patch(
                "/api/demandes-documents/" + id + "/valider", rh.token, new TraiterDemandeDocumentDTO());
        assertThat(enDir.getRoleAttendu()).isEqualTo("DIRECTION");

        // DIRECTION valide -> VALIDEE, puis peut rendre le document disponible
        DemandeDocumentResponseDTO v2 = patch(
                "/api/demandes-documents/" + id + "/valider", dir.token, new TraiterDemandeDocumentDTO());
        assertThat(v2.getStatut()).isEqualTo("VALIDEE");

        DocumentDisponibleDTO doc = new DocumentDisponibleDTO();
        doc.setDocumentUrl("http://files/doc.pdf");
        DemandeDocumentResponseDTO dispo = patch(
                "/api/demandes-documents/" + id + "/document-disponible", dir.token, doc);
        assertThat(dispo.getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");
    }

    /** États finaux protégés et modification du demandeur restreinte selon l'avancement du circuit. */
    @Test
    void etatsFinauxProteges_et_modificationRestreinte() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        UpdateDemandeDocumentDTO upd = new UpdateDemandeDocumentDTO();
        upd.setObjet("Nouvel objet");
        upd.setDescription("nouvelle description");

        // A : demande prise en charge -> le demandeur ne peut plus la modifier
        DemandeDocumentResponseDTO a = createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL);
        patch("/api/demandes-documents/" + a.getId() + "/prendre-en-charge", chef.token, new TraiterDemandeDocumentDTO());
        assertThat(putStatus("/api/demandes-documents/" + a.getId(), emp.token, upd)).isEqualTo(400);

        // B : modification demandée -> modifiable ; une fois l'étape passée, plus modifiable
        DemandeDocumentResponseDTO b = createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL);
        patch("/api/demandes-documents/" + b.getId() + "/prendre-en-charge", chef.token, new TraiterDemandeDocumentDTO());
        DemanderModificationDTO modif = new DemanderModificationDTO();
        modif.setCommentaireModification("A corriger");
        patch("/api/demandes-documents/" + b.getId() + "/demander-modification", chef.token, modif);
        assertThat(putStatus("/api/demandes-documents/" + b.getId(), emp.token, upd)).isEqualTo(200);
        // CHEF valide -> étape suivante ; le demandeur ne peut plus modifier
        patch("/api/demandes-documents/" + b.getId() + "/valider", chef.token, new TraiterDemandeDocumentDTO());
        assertThat(putStatus("/api/demandes-documents/" + b.getId(), emp.token, upd)).isEqualTo(400);

        // C : état final (REJETEE) -> aucune action de workflow ni modification n'est possible
        DemandeDocumentResponseDTO c = createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL);
        patch("/api/demandes-documents/" + c.getId() + "/prendre-en-charge", chef.token, new TraiterDemandeDocumentDTO());
        RejeterDemandeDocumentDTO rejet = new RejeterDemandeDocumentDTO();
        rejet.setMotifRejet("Motif définitif");
        patch("/api/demandes-documents/" + c.getId() + "/rejeter", chef.token, rejet);

        assertThat(patchStatus("/api/demandes-documents/" + c.getId() + "/valider", chef.token, new TraiterDemandeDocumentDTO())).isEqualTo(400);
        assertThat(patchStatus("/api/demandes-documents/" + c.getId() + "/demander-modification", chef.token, modif)).isEqualTo(400);
        DocumentDisponibleDTO doc = new DocumentDisponibleDTO();
        doc.setDocumentUrl("http://files/x.pdf");
        assertThat(patchStatus("/api/demandes-documents/" + c.getId() + "/document-disponible", rh.token, doc)).isEqualTo(400);
        assertThat(putStatus("/api/demandes-documents/" + c.getId(), emp.token, upd)).isEqualTo(400);
    }
}