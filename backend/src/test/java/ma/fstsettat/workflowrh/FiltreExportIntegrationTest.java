package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * FN19 - Filtres étendus (plage de dates, demandeur) combinés à la recherche
 * existante, et export CSV des demandes filtrées (rôle-aware, UTF-8 + BOM).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class FiltreExportIntegrationTest {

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
        String email = "filtre" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Filtre");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());

        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        return new Actor(email, loginAndGetToken(email, "Password123!"));
    }

    private Long createDemande(String token, TypeDocument type, String objet) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(type);
        dto.setObjet(objet);
        dto.setDescription("Description");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody().getId();
    }

    private ResponseEntity<Map> rechercheDemandes(String token, String query) {
        return restTemplate.exchange(url("/api/demandes-documents/recherche" + query),
                HttpMethod.GET, new HttpEntity<Void>(headers(token)), Map.class);
    }

    private int nombre(ResponseEntity<Map> resp) {
        return ((Number) resp.getBody().get("totalElements")).intValue();
    }

    private ResponseEntity<byte[]> exporter(String token, String query) {
        return restTemplate.exchange(url("/api/demandes-documents/export" + query),
                HttpMethod.GET, new HttpEntity<Void>(headers(token)), byte[].class);
    }

    /** Filtre par plage de dates : bornée incluse (aujourd'hui) et exclue (passé/futur). */
    @Test
    void filtreParPlageDeDates() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor rh = createActor(adminToken, RoleName.RH);

        String prefix = "fn19-dates-" + COUNTER.incrementAndGet();
        createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL, prefix + "-1");

        LocalDate aujourdhui = LocalDate.now();
        String jour = aujourdhui.toString();

        // Aujourd'hui => la demande créée tout à l'heure est dans la plage.
        ResponseEntity<Map> dansPlage = rechercheDemandes(rh.token,
                "?recherche=" + prefix + "&dateDebut=" + jour + "&dateFin=" + jour);
        assertThat(nombre(dansPlage)).isEqualTo(1);

        // Une seule des deux bornes suffit.
        assertThat(nombre(rechercheDemandes(rh.token, "?recherche=" + prefix + "&dateDebut=" + jour))).isEqualTo(1);
        assertThat(nombre(rechercheDemandes(rh.token, "?recherche=" + prefix + "&dateFin=" + jour))).isEqualTo(1);

        // Plage entièrement passée / future => aucun résultat.
        assertThat(nombre(rechercheDemandes(rh.token, "?recherche=" + prefix + "&dateFin=2000-01-01"))).isZero();
        assertThat(nombre(rechercheDemandes(rh.token, "?recherche=" + prefix + "&dateDebut=2099-12-31"))).isZero();
    }

    /** Filtre par demandeur pour un rôle privilégié ; ignoré/combiné pour un EMPLOYE. */
    @Test
    void filtreParDemandeur() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp1 = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);
        Actor rh = createActor(adminToken, RoleName.RH);

        String prefix = "fn19-dem-" + COUNTER.incrementAndGet();
        createDemande(emp1.token, TypeDocument.ATTESTATION_TRAVAIL, prefix + "-a");
        createDemande(emp1.token, TypeDocument.ATTESTATION_SALAIRE, prefix + "-b");
        createDemande(emp2.token, TypeDocument.CONGE_ANNUEL, prefix + "-c");

        // RH cible un demandeur précis.
        assertThat(nombre(rechercheDemandes(rh.token, "?recherche=" + prefix + "&demandeurEmail=" + emp1.email())))
                .isEqualTo(2);
        // Combinaison demandeur + type.
        assertThat(nombre(rechercheDemandes(rh.token,
                "?recherche=" + prefix + "&demandeurEmail=" + emp1.email() + "&type=ATTESTATION_SALAIRE")))
                .isEqualTo(1);
        // Email inconnu : vide, pas d'erreur.
        assertThat(nombre(rechercheDemandes(rh.token,
                "?recherche=" + prefix + "&demandeurEmail=nobody@localhost"))).isZero();
    }

    /** Format de date invalide -> 400 (même sur /recherche que sur /export). */
    @Test
    void dateInvalideRetourne400() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor rh = createActor(adminToken, RoleName.RH);

        assertThat(rechercheDemandes(rh.token, "?dateDebut=toto").getStatusCode().value()).isEqualTo(400);
        assertThat(rechercheDemandes(rh.token, "?dateFin=31/12/2026").getStatusCode().value()).isEqualTo(400);
        assertThat(exporter(rh.token, "?dateDebut=toto").getStatusCode().value()).isEqualTo(400);
    }

    /** Export CSV : l'EMPLOYE n'exporte que ses propres demandes. */
    @Test
    void exportRespecteLePerimetreDeLEmploye() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp1 = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);

        String prefix = "fn19-exp-" + COUNTER.incrementAndGet();
        createDemande(emp1.token, TypeDocument.ATTESTATION_TRAVAIL, prefix + "-employe1");
        createDemande(emp2.token, TypeDocument.CONGE_ANNUEL, prefix + "-employe2");

        ResponseEntity<byte[]> csv = exporter(emp1.token, "?recherche=" + prefix);
        assertThat(csv.getStatusCode().value()).isEqualTo(200);
        assertThat(csv.getHeaders().getContentType()).isNotNull();
        assertThat(String.valueOf(csv.getHeaders().getContentType())).contains("text/csv");
        assertThat(csv.getHeaders().get("Content-Disposition").toString()).contains("demandes.csv");

        String contenu = new String(csv.getBody(), StandardCharsets.UTF_8);
        assertThat(contenu).startsWith("\uFEFF");
        assertThat(contenu).contains("Id;Type document;Objet;Statut;Demandeur");
        assertThat(contenu).contains(prefix + "-employe1");
        assertThat(contenu).doesNotContain(prefix + "-employe2");
        assertThat(contenu).doesNotContain("employe2@localhost");
    }

    /** Export CSV : filtre demandeur + contenu conforme (séparateur ';', guillemets, UTF-8). */
    @Test
    void exportFiltre_pourRolePrivilegie() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor rh = createActor(adminToken, RoleName.RH);

        String prefix = "fn19-exp2-" + COUNTER.incrementAndGet();
        createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL, prefix + "-attestation;\"volatile\"");
        createDemande(emp.token, TypeDocument.CONGE_ANNUEL, prefix + "-conge");

        ResponseEntity<byte[]> csv = exporter(rh.token, "?recherche=" + prefix + "&type=ATTESTATION_TRAVAIL");
        String contenu = new String(csv.getBody(), StandardCharsets.UTF_8);
        assertThat(contenu).startsWith("\uFEFF");
        assertThat(contenu).contains(emp.email() + "");
        assertThat(contenu).contains("attestation;\"\"volatile\"\"\"");
        assertThat(contenu).doesNotContain(prefix + "-conge");
        // Deux lignes au total : en-tête + la ligne de la demande.
        assertThat(contenu.split("\r\n")).hasSize(2);
    }

    /**
     * FN19 - Les cellules des lignes de données du CSV doivent être réellement
     * séparées par ';' (régression corrigée : les cellules étaient concaténées).
     */
    @Test
    void exportSepareChaqueCelluleParPointVirgule() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);

        String prefix = "fn19-sep-" + COUNTER.incrementAndGet();
        createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL, prefix + "-attestation");

        ResponseEntity<byte[]> csv = exporter(emp.token, "?recherche=" + prefix);
        String contenu = new String(csv.getBody(), StandardCharsets.UTF_8);
        assertThat(contenu).startsWith("\uFEFF");

        // En-tête + une ligne de données uniquement.
        String[] lignes = contenu.split("\r\n");
        assertThat(lignes).hasSize(2);

        String ligneDonnees = lignes[1];
        assertThat(ligneDonnees).contains(prefix + "-attestation");
        // 10 colonnes => 10 cellules encadrées de guillemets, séparées par ';'.
        assertThat(ligneDonnees.split("\";\"", -1)).hasSize(10);
    }
}