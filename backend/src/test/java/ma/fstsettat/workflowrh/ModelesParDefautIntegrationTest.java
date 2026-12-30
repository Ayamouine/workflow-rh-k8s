package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.HashMap;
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
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;

import ma.fstsettat.workflowrh.config.ModeleDocumentInitializer;
import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.modele.ModeleDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.ModeleDocument;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * FN22 - Catalogue par défaut des modèles de document.
 *
 * Vérifie que le bootstrap crée (ou récrée) les huit modèles officiels de la
 * FST Settat, qu'ils sont actifs, exposés par la bibliothèque FN10 et que la
 * génération PDF d'une demande fonctionne dès le départ, sans qu'aucun modèle
 * ne soit créé manuellement (seed {@link ModeleDocumentInitializer}).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ModelesParDefautIntegrationTest {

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

    private String adminToken;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        // Base déterministe : on repart d'un catalogue vide puis on (re)seede.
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

    private String createActor(RoleName role, String prenom, String nom) {
        String email = "defaut" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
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
        return loginAndGetToken(email, "Password123!");
    }

    /** 1. Les huit modèles officiels sont présents, actifs, avec codes et types conformes. */
    @Test
    void catalogueParDefaut_contientHuitModelesOfficiels() {
        Map<String, TypeDocument> attends = new HashMap<>();
        attends.put("ATT_TRAV", TypeDocument.ATTESTATION_TRAVAIL);
        attends.put("ATT_SAL", TypeDocument.ATTESTATION_SALAIRE);
        attends.put("CONGE_ANN", TypeDocument.CONGE_ANNUEL);
        attends.put("CONGE_EXC", TypeDocument.CONGE_EXCEPTIONNEL);
        attends.put("CONGE_MAL", TypeDocument.CONGE_MALADIE);
        attends.put("ORD_MISS", TypeDocument.ORDRE_MISSION);
        attends.put("AUT_ABS", TypeDocument.AUTORISATION_ABSENCE);
        attends.put("DOC_ADMIN", TypeDocument.DOCUMENT_ADMINISTRATIF);

        Map<String, TypeDocument> presents = new HashMap<>();
        for (ModeleDocument m : modeleRepository.findAll()) {
            presents.put(m.getCode(), m.getTypeDocument());
            assertThat(m.isActive()).isTrue();
            assertThat(m.getContenu()).isNotBlank();
        }

        assertThat(presents).containsAllEntriesOf(attends);
        assertThat(presents).hasSize(8);
    }

    /** 2. Le catalogue est exposé par la bibliothèque FN10 dès le démarrage. */
    @Test
    void catalogueParDefaut_exposeParLaBibliotheque() {
        ResponseEntity<java.util.List<ModeleDocumentResponseDTO>> resp = restTemplate.exchange(
                url("/api/modeles-documents"),
                HttpMethod.GET,
                new HttpEntity<>(headers(adminToken)),
                new ParameterizedTypeReference<java.util.List<ModeleDocumentResponseDTO>>() {
                });

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody()).hasSize(8);
        assertThat(resp.getBody().stream().allMatch(m -> m.isActive())).isTrue();
        assertThat(resp.getBody().stream().filter(m -> m.getCode().equals("ATT_TRAV")).findFirst())
                .isPresent()
                .get()
                .satisfies(m -> {
                    assertThat(m.getNom()).isEqualTo("Attestation de travail");
                    assertThat(m.getContenu()).contains("# Attestation de travail");
                });
    }

    /** 3. Soit déterministe : rejouer le seed est idempotent (toujours 8, pas de doublons). */
    @Test
    void catalogueParDefaut_seedIdempotent() {
        modeleDocumentInitializer.garantirCatalogues();
        assertThat(modeleRepository.count()).isEqualTo(8);
    }

    /** 4. Génération PDF d'une demande dès le départ, avec le modèle seedé. */
    @Test
    void catalogueParDefaut_generationPdfAvecModeleSeede() throws IOException {
        String tokenDemandeur = createActor(RoleName.EMPLOYE, "Yassir", "BENMASSOUD");
        String tokenChef = createActor(RoleName.CHEF_SERVICE, "Chef", "Service");
        String tokenRh = createActor(RoleName.RH, "Ressources", "Humaines");

        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(TypeDocument.ATTESTATION_TRAVAIL);
        dto.setObjet("Attestation pour logement");
        dto.setDescription("Demande de test FN22 - catalogue par défaut");
        ResponseEntity<DemandeDocumentResponseDTO> creation = restTemplate.postForEntity(
                url("/api/demandes-documents"),
                new HttpEntity<>(dto, headers(tokenDemandeur)),
                DemandeDocumentResponseDTO.class);
        assertThat(creation.getStatusCode().is2xxSuccessful()).isTrue();
        long id = creation.getBody().getId();

        patch("/api/demandes-documents/" + id + "/prendre-en-charge", tokenChef);
        patch("/api/demandes-documents/" + id + "/valider", tokenChef);
        patch("/api/demandes-documents/" + id + "/prendre-en-charge", tokenRh);
        patch("/api/demandes-documents/" + id + "/valider", tokenRh);

        ResponseEntity<DemandeDocumentResponseDTO> gen = restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/generer-pdf"),
                new HttpEntity<>(null, headers(tokenRh)),
                DemandeDocumentResponseDTO.class);
        assertThat(gen.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(gen.getBody().getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");

        ResponseEntity<byte[]> dl = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET,
                new HttpEntity<>(headers(tokenDemandeur)),
                byte[].class);
        assertThat(dl.getStatusCode().is2xxSuccessful()).isTrue();

        byte[] pdf = dl.getBody();
        assertThat(new String(java.util.Arrays.copyOf(pdf, Math.min(5, pdf.length)),
                java.nio.charset.StandardCharsets.US_ASCII)).isEqualTo("%PDF-");

        PdfReader reader = new PdfReader(pdf);
        String texte;
        try {
            texte = new PdfTextExtractor(reader).getTextFromPage(1);
        } finally {
            reader.close();
        }

        // Identité FST institutionnelle + titre du modèle seedé + variables réelles.
        assertThat(texte).contains("Université Hassan 1er");
        assertThat(texte).contains("Faculté des Sciences et Techniques de Settat");
        assertThat(texte).contains("ATTESTATION DE TRAVAIL");
        assertThat(texte).contains("Yassir");
        assertThat(texte).contains("BENMASSOUD");
        assertThat(texte).contains("DEM-STT-");
        assertThat(texte).contains("Page 1");
    }

    private void patch(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.exchange(
                url(path), HttpMethod.PATCH,
                new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers),
                DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
    }
}