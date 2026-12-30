package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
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
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;

import ma.fstsettat.workflowrh.config.ModeleDocumentInitializer;
import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.workflow.CircuitRegistry;

/**
 * Négoblastos - Les huit modèles officiels de la FST Settat génèrent un PDF
 * complet, rédigé en français avec l'en-tête institutionnel bilingue, la
 * signature adaptée au type et les avis réels du circuit de validation
 * (FN22/FN12) pour les documents de demande.
 *
 * Chaque PDF est aussi écrit dans {@code target/pdf-verification/} pour un
 * contrôle visuel (lecture du PDF généré).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class RedactionHuitModelesPdfIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModeleDocumentRepository modeleRepository;

    @Autowired
    private ModeleDocumentInitializer modeleDocumentInitializer;

    @Autowired
    private CircuitRegistry circuitRegistry;

    private record Actor(String token, RoleName role) {}

    private record Attente(String code, TypeDocument type, String titre,
            String signataire, boolean cachet, boolean circuit) {}

    private String adminToken;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        modeleRepository.deleteAll();
        modeleDocumentInitializer.garantirCatalogues();
        adminToken = loginAndGetToken("admin@localhost", "Admin123!");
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

    private Actor createActor(RoleName role, String prenom, String nom) {
        String email = "redac" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(prenom);
        dto.setLastName(nom);
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return new Actor(loginAndGetToken(email, "Password123!"), role);
    }

    private DemandeDocumentResponseDTO patch(String path, String token, Object body) {
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.exchange(
                url(path), HttpMethod.PATCH, new HttpEntity<>(body, headers(token)),
                DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody();
    }

    private String genererEtTelecharger(Attente attente, String prenom, String nom) throws IOException {
        // Demande posée par un employé.
        Actor demandeur = createActor(RoleName.EMPLOYE, prenom, nom);
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(attente.type());
        dto.setObjet("Rédaction officielle des huit modèles");
        dto.setDescription("Demande de test de la rédaction officielle FST Settat.");
        ResponseEntity<DemandeDocumentResponseDTO> creation = restTemplate.postForEntity(
                url("/api/demandes-documents"),
                new HttpEntity<>(dto, headers(demandeur.token())),
                DemandeDocumentResponseDTO.class);
        assertThat(creation.getStatusCode().is2xxSuccessful()).isTrue();
        long id = creation.getBody().getId();

        // Circuit complet du type (CHEF_SERVICE->RH avec/sans DIRECTION).
        Actor instructeur = null;
        for (var etape : circuitRegistry.pour(attente.type()).etapes()) {
            Actor a = createActor(etape.role(), "Acteur", "Circuit");
            patch("/api/demandes-documents/" + id + "/prendre-en-charge", a.token(), new TraiterDemandeDocumentDTO());
            patch("/api/demandes-documents/" + id + "/valider", a.token(), new TraiterDemandeDocumentDTO());
            if (etape.role() == RoleName.DIRECTION || etape.role() == RoleName.RH) {
                instructeur = a;
            }
        }
        assertThat(instructeur).isNotNull();

        // Génération par RH (rôle toujours habilité à rendre disponible).
        ResponseEntity<DemandeDocumentResponseDTO> gen = restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/generer-pdf"),
                new HttpEntity<>(null, headers(instructeur.token())),
                DemandeDocumentResponseDTO.class);
        assertThat(gen.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(gen.getBody().getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");

        ResponseEntity<byte[]> dl = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET,
                new HttpEntity<>(headers(demandeur.token())),
                byte[].class);
        assertThat(dl.getStatusCode().is2xxSuccessful()).isTrue();
        byte[] pdf = dl.getBody();
        assertThat(new String(Arrays.copyOf(pdf, Math.min(5, pdf.length)),
                StandardCharsets.US_ASCII)).isEqualTo("%PDF-");

        Files.createDirectories(Path.of("target", "pdf-verification"));
        Files.write(Path.of("target", "pdf-verification", attente.code() + ".pdf"), pdf);

        PdfReader reader = new PdfReader(pdf);
        StringBuilder texte = new StringBuilder();
        try {
            for (int i = 1; i <= reader.getNumberOfPages(); i++) {
                texte.append(new PdfTextExtractor(reader).getTextFromPage(i)).append('\n');
            }
        } finally {
            reader.close();
        }
        return texte.toString().replaceAll("\\s+", " ").trim();
    }

    private static final List<Attente> ATTENTES = List.of(
            new Attente("ATT_TRAV", TypeDocument.ATTESTATION_TRAVAIL,
                    "ATTESTATION DE TRAVAIL",
                    "Le Doyen de la Faculté des Sciences et Techniques de Settat", true, false),
            new Attente("ATT_SAL", TypeDocument.ATTESTATION_SALAIRE,
                    "ATTESTATION DE SALAIRE",
                    "Le Doyen de la Faculté des Sciences et Techniques de Settat", true, false),
            new Attente("CONGE_ANN", TypeDocument.CONGE_ANNUEL,
                    "DEMANDE DE CONGÉ ANNUEL",
                    "Signature du demandeur", false, true),
            new Attente("CONGE_EXC", TypeDocument.CONGE_EXCEPTIONNEL,
                    "DEMANDE DE CONGÉ EXCEPTIONNEL",
                    "Signature du demandeur", false, true),
            new Attente("CONGE_MAL", TypeDocument.CONGE_MALADIE,
                    "NOTIFICATION DE CONGÉ DE MALADIE",
                    "Le Doyen de la Faculté des Sciences et Techniques de Settat", true, false),
            new Attente("ORD_MISS", TypeDocument.ORDRE_MISSION,
                    "ORDRE DE MISSION",
                    "Le Doyen de la Faculté des Sciences et Techniques de Settat", true, false),
            new Attente("AUT_ABS", TypeDocument.AUTORISATION_ABSENCE,
                    "DEMANDE D'AUTORISATION D'ABSENCE",
                    "Signature du demandeur", false, true),
            new Attente("DOC_ADMIN", TypeDocument.DOCUMENT_ADMINISTRATIF,
                    "DEMANDE DE DOCUMENT ADMINISTRATIF",
                    "Signature du demandeur", false, true));

    @Test
    void huitModeles_pdfConformes_avecAvisReelsDuCircuit() throws IOException {
        for (Attente attente : ATTENTES) {
            String prenom = "Yassir" + COUNTER.incrementAndGet();
            String texte = genererEtTelecharger(attente, prenom, "BENMASSOUD");

            // En-tête institutionnel bilingue + service émetteur.
            assertThat(texte).contains("Université Hassan 1er");
            assertThat(texte).contains("Faculté des Sciences et Techniques de Settat");
            assertThat(texte).contains("SERVICE DES RESSOURCES HUMAINES");

            // Titre du document, corps rédigé en français, date de lieu.
            assertThat(texte).contains(attente.titre());
            assertThat(texte).contains(prenom);
            assertThat(texte).contains("BENMASSOUD");
            assertThat(texte).contains("Fait à Settat, le");

            // Signature conforme au type : institutionnelle+cachet ou demandeur sans cachet.
            assertThat(texte).contains(attente.signataire());
            if (attente.cachet()) {
                assertThat(texte).contains("Signature et cachet");
            } else {
                assertThat(texte).doesNotContain("Signature et cachet");
            }

            // Les modèles disposant du marqueur ===VALIDATIONS=== (CONGE_ANN,
            // CONGE_EXC, AUT_ABS, DOC_ADMIN) affichent les avis du circuit ;
            // les autres (attestations, notification, ordre de mission) non.
            if (attente.circuit()) {
                assertThat(texte).contains("Circuit de validation");
                assertThat(texte).contains("Chef de service");
                assertThat(texte).contains("Décision");
                assertThat(texte).contains("Validée");
            } else {
                assertThat(texte).doesNotContain("Circuit de validation");
                assertThat(texte).doesNotContain("Décision");
                assertThat(texte).doesNotContain("Commentaire");
            }

            // Aucune variable ni valeur nulle.
            assertThat(texte).doesNotContain("{{");
            assertThat(texte).doesNotContain("null");
        }
    }
}