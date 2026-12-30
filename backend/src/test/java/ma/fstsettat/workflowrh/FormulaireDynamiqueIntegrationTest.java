package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * Formulaires dynamiques selon le type de demande :
 * validation backend des champs spécifiques, calcul du nombre de jours,
 * génération automatique de l'objet, création multipart avec pièces
 * justificatives, et compatibilité legacy.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class FormulaireDynamiqueIntegrationTest {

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

    private Actor createEmploye() {
        String email = "dyn" + COUNTER.incrementAndGet() + "-employe@localhost";
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Role r = roleRepository.findByName(RoleName.EMPLOYE).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName("Dyn");
        dto.setLastName("Form");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return new Actor(email, loginAndGetToken(email, "Password123!"));
    }

    private ResponseEntity<DemandeDocumentResponseDTO> createJson(String token, CreateDemandeDocumentDTO dto) {
        return restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)),
                DemandeDocumentResponseDTO.class);
    }

    // ------------------------------------------------------------------
    // Congé annuel
    // ------------------------------------------------------------------

    @Test
    void congeAnnuel_dateValides_objetAutomatiqueEtJoursCalcules() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_ANNUEL);
        dto.setDateDebut(LocalDate.of(2026, 9, 20));
        dto.setDateFin(LocalDate.of(2026, 9, 25));
        dto.setObservation("Vacances");

        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        DemandeDocumentResponseDTO body = resp.getBody();
        assertThat(body.getObjet()).isEqualTo("Demande de congé annuel du 20/09/2026 au 25/09/2026");
        assertThat(body.getNombreJours()).isEqualTo(6);
        assertThat(body.getDateDebut()).isEqualTo(LocalDate.of(2026, 9, 20));
        assertThat(body.getDateFin()).isEqualTo(LocalDate.of(2026, 9, 25));
    }

    @Test
    void congeAnnuel_dateFinAvantDebut_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_ANNUEL);
        dto.setDateDebut(LocalDate.of(2026, 9, 25));
        dto.setDateFin(LocalDate.of(2026, 9, 20));
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is4xxClientError()).isTrue();
    }

    @Test
    void congeAnnuel_dateFinManquante_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_ANNUEL);
        dto.setDateDebut(LocalDate.of(2026, 9, 20));
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().value()).isEqualTo(400);
    }

    // ------------------------------------------------------------------
    // Congé exceptionnel
    // ------------------------------------------------------------------

    @Test
    void congeExceptionnel_sansMotif_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_EXCEPTIONNEL);
        dto.setDateDebut(LocalDate.of(2026, 9, 20));
        dto.setDateFin(LocalDate.of(2026, 9, 21));
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void congeExceptionnel_valide_objetAutomatique() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_EXCEPTIONNEL);
        dto.setMotifConge("Mariage");
        dto.setDateDebut(LocalDate.of(2026, 9, 20));
        dto.setDateFin(LocalDate.of(2026, 9, 22));
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getNombreJours()).isEqualTo(3);
        assertThat(resp.getBody().getObjet()).isEqualTo("Demande de congé exceptionnel du 20/09/2026 au 22/09/2026");
    }

    // ------------------------------------------------------------------
    // Congé maladie
    // ------------------------------------------------------------------

    @Test
    void congeMaladie_valide_objetAutomatique() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_MALADIE);
        dto.setDateDebut(LocalDate.of(2026, 9, 20));
        dto.setDateFin(LocalDate.of(2026, 9, 24));
        dto.setObservation("Arrêt de travail");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getObjet()).isEqualTo("Demande de congé maladie du 20/09/2026 au 24/09/2026");
    }

    @Test
    void congeMaladie_creationMultipartAvecCertificat() {
        Actor emp = createEmploye();

        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_MALADIE);
        dto.setDateDebut(LocalDate.of(2026, 9, 20));
        dto.setDateFin(LocalDate.of(2026, 9, 21));
        dto.setObservation("Certificat joint");

        LinkedMultiValueMap<String, Object> multipart = new LinkedMultiValueMap<>();
        multipart.add("donnees", dto);
        String pdf = "%PDF-1.4\n%%EOF";
        multipart.add("pieces", new ByteArrayResource(pdf.getBytes()) {
            @Override
            public String getFilename() {
                return "certificat_medical.pdf";
            }
        });

        HttpHeaders multiHeaders = headers(emp.token());
        multiHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"),
                new HttpEntity<>(multipart, multiHeaders),
                DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getNombrePieces()).isEqualTo(1);
    }

    // ------------------------------------------------------------------
    // Ordre de mission
    // ------------------------------------------------------------------

    @Test
    void ordreMission_destinationManquante_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ORDRE_MISSION);
        dto.setDateDepart(LocalDate.of(2026, 9, 20));
        dto.setDateRetour(LocalDate.of(2026, 9, 22));
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void ordreMission_valide_objetAutomatique() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ORDRE_MISSION);
        dto.setDestination("Casablanca");
        dto.setDateDepart(LocalDate.of(2026, 9, 20));
        dto.setDateRetour(LocalDate.of(2026, 9, 22));
        dto.setObjetMission("Enquête terrain");
        dto.setMoyenTransport("Voiture de service");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getObjet()).isEqualTo("Ordre de mission — Casablanca — 20/09/2026 au 22/09/2026");
        assertThat(resp.getBody().getDestination()).isEqualTo("Casablanca");
        assertThat(resp.getBody().getObjetMission()).isEqualTo("Enquête terrain");
    }

    @Test
    void ordreMission_retourAvantDepart_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ORDRE_MISSION);
        dto.setDestination("Casa");
        dto.setDateDepart(LocalDate.of(2026, 9, 25));
        dto.setDateRetour(LocalDate.of(2026, 9, 20));
        dto.setObjetMission("Mission");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is4xxClientError()).isTrue();
    }

    // ------------------------------------------------------------------
    // Autorisation d'absence
    // ------------------------------------------------------------------

    @Test
    void autorisationAbsence_heureFinAvantDebut_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.AUTORISATION_ABSENCE);
        dto.setDateAbsence(LocalDate.of(2026, 9, 21));
        dto.setHeureDebut(LocalTime.of(15, 0));
        dto.setHeureFin(LocalTime.of(14, 0));
        dto.setMotifDemande("Rendez-vous médical");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void autorisationAbsence_valide_objetAutomatique() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.AUTORISATION_ABSENCE);
        dto.setDateAbsence(LocalDate.of(2026, 9, 21));
        dto.setHeureDebut(LocalTime.of(9, 0));
        dto.setHeureFin(LocalTime.of(12, 0));
        dto.setMotifDemande("Rendez-vous administratif");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getObjet()).contains("Autorisation d'absence");
        assertThat(resp.getBody().getMotifDemande()).isEqualTo("Rendez-vous administratif");
    }

    // ------------------------------------------------------------------
    // Attestations et document administratif
    // ------------------------------------------------------------------

    @Test
    void attestationTravail_motifManquant_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ATTESTATION_TRAVAIL);
        dto.setNombreExemplaires(1);
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void attestationTravail_valide_objetAutomatique() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ATTESTATION_TRAVAIL);
        dto.setMotifDemande("Ouverture de compte bancaire");
        dto.setNombreExemplaires(2);
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getObjet()).contains("attestation de travail");
        assertThat(resp.getBody().getNombreExemplaires()).isEqualTo(2);
    }

    @Test
    void attestationSalaire_valide_objetAutomatique() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ATTESTATION_SALAIRE);
        dto.setMotifDemande("Dossier de crédit");
        dto.setNombreExemplaires(1);
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getObjet()).contains("attestation de salaire");
    }

    @Test
    void documentAdministratif_natureManquante_shouldReturn400() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.DOCUMENT_ADMINISTRATIF);
        dto.setObjet("Copie de relevé");
        dto.setNombreExemplaires(1);
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void documentAdministratif_valide() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.DOCUMENT_ADMINISTRATIF);
        dto.setNatureDocument("Copie certifiée du diplôme");
        dto.setObjet("Copie du diplôme pour dossier de candidature");
        dto.setDescription("Merci de préparer le document");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getNatureDocument()).isEqualTo("Copie certifiée du diplôme");
    }

    // ------------------------------------------------------------------
    // Compatibilité legacy
    // ------------------------------------------------------------------

    @Test
    void legacy_attestationAvecSeulObjet_resteAcceptee() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ATTESTATION_TRAVAIL);
        dto.setObjet("Demande attestation");
        dto.setDescription("Ancien client (mobile)");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody().getObjet()).isEqualTo("Demande attestation");
    }

    @Test
    void legacy_congeAnnuelAvecSeulObjet_resteAcceptee() {
        Actor emp = createEmploye();
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.CONGE_ANNUEL);
        dto.setObjet("Demande de congé annuel");
        ResponseEntity<DemandeDocumentResponseDTO> resp = createJson(emp.token(), dto);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
    }
}