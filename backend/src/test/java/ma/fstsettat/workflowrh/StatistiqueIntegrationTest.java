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
import ma.fstsettat.workflowrh.dto.demande.RejeterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.statistique.StatistiquesDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.DemandeDocumentRepository;
import ma.fstsettat.workflowrh.repository.DocumentMetadonneeRepository;
import ma.fstsettat.workflowrh.repository.HistoriqueDemandeRepository;
import ma.fstsettat.workflowrh.repository.NotificationRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * F5 - Statistiques du dashboard calculées côté backend.
 * Périmètre selon le rôle (EMPLOYE = ses demandes), agrégats globaux et
 * « à traiter pour mon rôle » pour les rôles du circuit.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class StatistiqueIntegrationTest {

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

    @Autowired
    private DemandeDocumentRepository demandeRepository;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    private record Actor(String email, String token) {}

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        // Les agrégats doivent être déterministes : on repart d'une base vide.
        // (La BDD H2 est partagée entre les classes de tests.)
        historiqueRepository.deleteAll();
        notificationRepository.deleteAll();
        documentMetadonneeRepository.deleteAll();
        demandeRepository.deleteAll();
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
        String email = "stats" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Stats");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());

        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        return new Actor(email, loginAndGetToken(email, "Password123!"));
    }

    private Long createDemande(String token, TypeDocument type) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(type);
        dto.setObjet("Statistiques n°" + COUNTER.incrementAndGet());
        dto.setDescription("Description");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody().getId();
    }

    private StatistiquesDTO statistiques(String token) {
        ResponseEntity<StatistiquesDTO> resp = restTemplate.exchange(
                url("/api/statistiques"), HttpMethod.GET, new HttpEntity<Void>(headers(token)), StatistiquesDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody();
    }

    /** Un EMPLOYE ne voit que ses propres demandes (ensemble, par statut, par type). */
    @Test
    void employe_neVoitQueSesStatistiques() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp1 = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);

        createDemande(emp1.token(), TypeDocument.ATTESTATION_TRAVAIL);
        createDemande(emp1.token(), TypeDocument.ATTESTATION_TRAVAIL);
        createDemande(emp1.token(), TypeDocument.CONGE_ANNUEL);
        createDemande(emp2.token(), TypeDocument.ORDRE_MISSION);

        StatistiquesDTO stats1 = statistiques(emp1.token());
        assertThat(stats1.getTotal()).isEqualTo(3);
        assertThat(stats1.getEnAttente()).isEqualTo(3);
        assertThat(stats1.getParType()).containsEntry(TypeDocument.ATTESTATION_TRAVAIL, 2L);
        assertThat(stats1.getParType()).containsEntry(TypeDocument.CONGE_ANNUEL, 1L);
        assertThat(stats1.getParType()).doesNotContainKey(TypeDocument.ORDRE_MISSION);
        assertThat(stats1.getATraiterPourMonRole()).isZero();

        StatistiquesDTO stats2 = statistiques(emp2.token());
        assertThat(stats2.getTotal()).isEqualTo(1);
        assertThat(stats2.getEnAttente()).isEqualTo(1);
    }

    /** Rôle privilégié : agrégats globaux + demandes en attente de son rôle dans le circuit. */
    @Test
    void rolePrivilegie_voitLesAgregatsGlobauxEtSaFile() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);
        Actor dir = createActor(adminToken, RoleName.DIRECTION);

        createDemande(emp.token(), TypeDocument.ATTESTATION_TRAVAIL);
        createDemande(emp.token(), TypeDocument.ATTESTATION_TRAVAIL);
        Long conge = createDemande(emp.token(), TypeDocument.CONGE_ANNUEL);

        // ATTESTATION_TRAVAIL et CONGE_ANNUEL : étape 0 = CHEF_SERVICE.
        assertThat(statistiques(chef.token()).getATraiterPourMonRole()).isEqualTo(3);
        assertThat(statistiques(rh.token()).getATraiterPourMonRole()).isZero();

        // Le chef prend en charge et valide le congé -> étape suivante RH (EN_ATTENTE).
        TraiterDemandeDocumentDTO traiter = new TraiterDemandeDocumentDTO();
        restTemplate.exchange(
                url("/api/demandes-documents/" + conge + "/prendre-en-charge"), HttpMethod.PATCH,
                new HttpEntity<>(traiter, headers(chef.token())), DemandeDocumentResponseDTO.class);
        ResponseEntity<DemandeDocumentResponseDTO> valide = restTemplate.exchange(
                url("/api/demandes-documents/" + conge + "/valider"), HttpMethod.PATCH,
                new HttpEntity<>(traiter, headers(chef.token())), DemandeDocumentResponseDTO.class);
        assertThat(valide.getBody().getRoleAttendu()).isEqualTo("RH");
        assertThat(statistiques(chef.token()).getATraiterPourMonRole()).isEqualTo(2);
        assertThat(statistiques(rh.token()).getATraiterPourMonRole()).isEqualTo(1);

        // Rejet à l'étape RH par un rôle hors tour (DIRECTION) -> 403.
        RejeterDemandeDocumentDTO rejet = new RejeterDemandeDocumentDTO();
        rejet.setMotifRejet("Piece manquante");
        ResponseEntity<DemandeDocumentResponseDTO> rejetHorsTour = restTemplate.exchange(
                url("/api/demandes-documents/" + conge + "/rejeter"), HttpMethod.PATCH,
                new HttpEntity<>(rejet, headers(dir.token())), DemandeDocumentResponseDTO.class);
        assertThat(rejetHorsTour.getStatusCode().is2xxSuccessful()).isFalse();

        Long attestation = createDemande(emp.token(), TypeDocument.ATTESTATION_TRAVAIL);
        ResponseEntity<DemandeDocumentResponseDTO> rejeteOk = restTemplate.exchange(
                url("/api/demandes-documents/" + attestation + "/rejeter"), HttpMethod.PATCH,
                new HttpEntity<>(rejet, headers(chef.token())), DemandeDocumentResponseDTO.class);
        assertThat(rejeteOk.getStatusCode().is2xxSuccessful()).isTrue();

        StatistiquesDTO rhStats = statistiques(rh.token());
        assertThat(rhStats.getTotal()).isEqualTo(4);
        assertThat(rhStats.getRejetees()).isEqualTo(1);
        assertThat(rhStats.getEnAttente()).isEqualTo(3);
        assertThat(rhStats.getATraiterPourMonRole()).isEqualTo(1); // congé toujours en attente de RH

        // L'EMPLOYE concerné voit aussi son rejet.
        StatistiquesDTO empStats = statistiques(emp.token());
        assertThat(empStats.getRejetees()).isEqualTo(1);
        assertThat(empStats.getEnAttente()).isEqualTo(3);
    }

    /**
     * FN18 - Indicateurs de délai et de taux : une demande validée génère un
     * délai moyen > 0 et un taux de validation de 100% (une seule finalisée).
     */
    @Test
    void fn18_delaiMoyenEtTauxSurDemandeValidee() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = createDemande(emp.token(), TypeDocument.ATTESTATION_TRAVAIL);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"), HttpMethod.PATCH,
                new HttpEntity<>(new ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO(), headers(chef.token())), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"), HttpMethod.PATCH,
                new HttpEntity<>(new ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO(), headers(chef.token())), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"), HttpMethod.PATCH,
                new HttpEntity<>(new ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO(), headers(rh.token())), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"), HttpMethod.PATCH,
                new HttpEntity<>(new ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO(), headers(rh.token())), DemandeDocumentResponseDTO.class);

        StatistiquesDTO glob = statistiques(rh.token());
        assertThat(glob.getTotal()).isEqualTo(1);
        assertThat(glob.getValidees()).isEqualTo(1);
        assertThat(glob.getTauxValidation()).isEqualTo(100.0);
        assertThat(glob.getDelaiMoyenTraitementHeures()).isGreaterThanOrEqualTo(0);
    }

    /** FN18 - Sans demande finalisée, délai moyen et taux sont nuls. */
    @Test
    void fn18_aucuneDemandeFinalisee_delaiEtTauxNuls() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor rh = createActor(adminToken, RoleName.RH);

        createDemande(emp.token(), TypeDocument.ATTESTATION_TRAVAIL); // reste EN_ATTENTE

        StatistiquesDTO glob = statistiques(rh.token());
        assertThat(glob.getTotal()).isEqualTo(1);
        assertThat(glob.getTauxValidation()).isZero();
        assertThat(glob.getDelaiMoyenTraitementHeures()).isZero();
    }

    /**
     * FN18 - Le délai moyen reflète réellement (processedAt - submittedAt).
     * On force une durée de 2 jours via une requête native (submittedAt est
     * non modifiable via l'API d'UPDATE JPA).
     */
    @Test
    void fn18_delaiMoyenCalculeDepuisDates() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = createDemande(emp.token(), TypeDocument.ATTESTATION_TRAVAIL);
        @SuppressWarnings("deprecation")
        int misAJour = jdbcTemplate.update(
                "UPDATE demandes_documents SET submitted_at = ?, processed_at = ?, statut = ? WHERE id = ?",
                java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().minusDays(2)),
                java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()),
                "VALIDEE", id);
        assertThat(misAJour).isEqualTo(1);

        StatistiquesDTO glob = statistiques(rh.token());
        assertThat(glob.getValidees()).isEqualTo(1);
        assertThat(glob.getTauxValidation()).isEqualTo(100.0);
        assertThat(glob.getDelaiMoyenTraitementHeures()).isEqualTo(48.0);
    }
}