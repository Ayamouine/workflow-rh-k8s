package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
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

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;

import ma.fstsettat.workflowrh.config.ModeleDocumentInitializer;
import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * La génération du document officiel affiche les avis réels du circuit.
 *
 * Lorsque le circuit (CHEF_SERVICE -> RH -> DIRECTION) est intégralement
 * parcouru, le PDF généré à partir de la rédaction officielle DOC_ADMIN
 * révèle, dans la zone {@code ===VALIDATIONS===} des gabarits, le rôle, le
 * demandeur de chaque avis, la décision (validée), la date et le commentaire
 * de chaque validation. La signature reste celle du demandeur.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class GenerationPdfValidationsIntegrationTest {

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

    private record Actor(String email, String token, String prenom, String nom) {}

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        // Catalogue officiel vierge et déterministe : le modèle DOC_ADMIN utilisé
        // est bien la rédaction officielle, quel que soit l'état laissé par une
        // autre classe de test partageant le même contexte Spring.
        modeleRepository.deleteAll();
        modeleDocumentInitializer.garantirCatalogues();
    }

    private String loginAndGetToken(String email, String password) {
        Map<String, String> creds = new HashMap<>();
        creds.put("email", email);
        creds.put("password", password);
        ResponseEntity<Map> resp = restTemplate.postForEntity(url("/api/auth/login"), creds, Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return (String) resp.getBody().get("token");
    }

    private Actor createActor(String adminToken, RoleName role, String prenom, String nom) {
        String email = "vpdf" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        ma.fstsettat.workflowrh.dto.user.CreateUserDTO dto = new ma.fstsettat.workflowrh.dto.user.CreateUserDTO();
        dto.setFirstName(prenom);
        dto.setLastName(nom);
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
        return new Actor(email, token, prenom, nom);
    }

    private DemandeDocumentResponseDTO createDemande(String token) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(ma.fstsettat.workflowrh.enums.TypeDocument.DOCUMENT_ADMINISTRATIF);
        dto.setObjet("Demande de carte d'étudiant");
        dto.setDescription("Vérification de l'affichage des avis réels du circuit de validation.");
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"),
                new HttpEntity<>(dto, headers),
                DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody();
    }

    private DemandeDocumentResponseDTO patch(String path, String token, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.exchange(
                url(path), HttpMethod.PATCH, new HttpEntity<>(body, headers), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody();
    }

    private ResponseEntity<byte[]> download(String token, long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                byte[].class);
    }

    private String extractTextPdf(byte[] content) throws IOException {
        PdfReader reader = new PdfReader(content);
        try {
            return new PdfTextExtractor(reader).getTextFromPage(1);
        } finally {
            reader.close();
        }
    }

    /** La mise en page peut replier une expression sur deux lignes à l'extraction. */
    private String aplanir(String texte) {
        return texte.replaceAll("\\s+", " ").trim();
    }

    /**
     * Circuit DOCUMENT_ADMINISTRATIF (CHEF_SERVICE -> RH -> DIRECTION) parcouru
     * intégralement avec commentaires : le PDF final affiche la table des avis
     * réels (rôle, acteur, décision, date, commentaire) et est signé par le
     * demandeur (pas par le Doyen).
     */
    @Test
    void documentAdmin_circuitComplet_avisReelsAffichesDansLePdf() throws IOException {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");

        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Salma", "EL AMRANI");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Hassan", "BERRADA");
        Actor rh = createActor(adminToken, RoleName.RH, "Nadia", "CHAOUI");
        Actor dir = createActor(adminToken, RoleName.DIRECTION, "Khalid", "ZIANE");

        DemandeDocumentResponseDTO demande = createDemande(demandeur.token());
        long id = demande.getId();

        TraiterDemandeDocumentDTO priseChef = new TraiterDemandeDocumentDTO();
        patch("/api/demandes-documents/" + id + "/prendre-en-charge", chef.token(), priseChef);

        TraiterDemandeDocumentDTO valChef = new TraiterDemandeDocumentDTO();
        valChef.setCommentaire("Avis favorable du service");
        DemandeDocumentResponseDTO apresChef = patch(
                "/api/demandes-documents/" + id + "/valider", chef.token(), valChef);
        assertThat(apresChef.getRoleAttendu()).isEqualTo("RH");

        TraiterDemandeDocumentDTO valRh = new TraiterDemandeDocumentDTO();
        valRh.setCommentaire("Vérifié par les RH");
        assertThat(patch("/api/demandes-documents/" + id + "/valider", rh.token(), valRh).getRoleAttendu())
                .isEqualTo("DIRECTION");

        TraiterDemandeDocumentDTO valDir = new TraiterDemandeDocumentDTO();
        valDir.setCommentaire("Validé en direction, conforme");
        DemandeDocumentResponseDTO valide = patch(
                "/api/demandes-documents/" + id + "/valider", dir.token(), valDir);
        assertThat(valide.getStatut()).isEqualTo("VALIDEE");

        // Génération par RH (rôle autorisé à rendre disponible), puis téléchargement.
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(rh.token());
        ResponseEntity<DemandeDocumentResponseDTO> genResp = restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/generer-pdf"),
                new HttpEntity<>(null, headers),
                DemandeDocumentResponseDTO.class);
        assertThat(genResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(genResp.getBody().getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");

        ResponseEntity<byte[]> dl = download(rh.token(), id);
        assertThat(dl.getStatusCode().is2xxSuccessful()).isTrue();
        byte[] body = dl.getBody();
        assertThat(new String(Arrays.copyOf(body, 5), StandardCharsets.US_ASCII)).isEqualTo("%PDF-");

        String texte = aplanir(extractTextPdf(body));

        // En-tête institutionnel + pied de page conservés.
        assertThat(texte).contains("Université Hassan 1er");
        assertThat(texte).contains("Faculté des Sciences et Techniques de Settat");
        assertThat(texte).contains("Page 1 /");

        // Contenu du document (titre, objet, identification, corps, signature).
        assertThat(texte).contains("DEMANDE DE DOCUMENT ADMINISTRATIF");
        assertThat(texte).contains("Demande de carte d'étudiant");
        assertThat(texte).contains("Salma EL AMRANI");
        assertThat(texte).contains("Fait à Settat, le");

        // Avis réels du circuit (FN22/FN12) : rôle, acteur, décision, date, commentaire.
        assertThat(texte).contains("Circuit de validation");
        assertThat(texte).contains("Rôle");
        assertThat(texte).contains("Chef de service");
        assertThat(texte).contains("Service des Ressources Humaines");
        assertThat(texte).contains("Direction");
        assertThat(texte).contains("Acteur");
        assertThat(texte).contains("Hassan BERRADA");
        assertThat(texte).contains("Nadia CHAOUI");
        assertThat(texte).contains("Khalid ZIANE");
        assertThat(texte).contains("Décision");
        assertThat(texte).contains("Validée");
        assertThat(texte).contains("Avis favorable du service");
        assertThat(texte).contains("Vérifié par les RH");
        assertThat(texte).contains("Validé en direction, conforme");
        assertThat(texte).containsPattern("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}");

        // Signature : document de demande signé par le demandeur, sans cachet.
        assertThat(texte).contains("Signature du demandeur");
        assertThat(texte).doesNotContain("Le Doyen");
        assertThat(texte).doesNotContain("Signature et cachet");

        // Aucune variable non substituée.
        assertThat(texte).doesNotContain("{{");

        Files.write(Path.of("target", "test-uploads", "verif-circuit-doc.pdf"), body);
    }
}