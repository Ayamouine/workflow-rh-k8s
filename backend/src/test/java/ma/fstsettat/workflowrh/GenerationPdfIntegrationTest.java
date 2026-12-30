package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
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

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.modele.CreateModeleDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;

/**
 * FN22 - Génération automatique de documents PDF à partir d'un modèle (FN10).
 *
 * Vérifie : génération après validation du circuit (200), document réellement
 * PDF (magic bytes %PDF + extraction de texte), substitution des variables,
 * erreur métier quand aucun modèle actif n'existe, sécurité (403 pour EMPLOYE),
 * et téléchargement du document généré.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class GenerationPdfIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModeleDocumentRepository modeleRepository;

    private record Actor(String email, String token, String prenom, String nom) {}

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        // FN22 : déterministe quel que soit le seed du catalogue par défaut :
        // chaque test repart sans modèle, puis crée les siens via l'API.
        modeleRepository.deleteAll();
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
        String email = "pdf" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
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

    private long createModele(String adminToken, TypeDocument type, String contenu) {
        String code = "MODELE_PDF_" + COUNTER.incrementAndGet();
        CreateModeleDocumentDTO dto = new CreateModeleDocumentDTO();
        dto.setCode(code);
        dto.setNom("Modele " + code);
        dto.setTypeDocument(type);
        dto.setContenu(contenu);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/modeles-documents"),
                new HttpEntity<>(dto, headers),
                Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return ((Number) resp.getBody().get("id")).longValue();
    }

    private DemandeDocumentResponseDTO createDemande(String token, TypeDocument type, String objet) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(type);
        dto.setObjet(objet);
        dto.setDescription("Demande de test FN22");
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

    /**
     * Parcourt entièrement le circuit : pour chaque rôle attendu (dans l'ordre),
     * une prise en charge puis une validation, jusqu'à l'état VALIDEE.
     */
    private DemandeDocumentResponseDTO validerCircuit(long id, Actor... roles) {
        DemandeDocumentResponseDTO courant = null;
        for (Actor a : roles) {
            patch("/api/demandes-documents/" + id + "/prendre-en-charge", a.token(), new TraiterDemandeDocumentDTO());
            courant = patch("/api/demandes-documents/" + id + "/valider", a.token(), new TraiterDemandeDocumentDTO());
        }
        assertThat(courant.getStatut()).isEqualTo("VALIDEE");
        return courant;
    }

    private ResponseEntity<DemandeDocumentResponseDTO> genererPdf(String token, long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/generer-pdf"),
                new HttpEntity<>(null, headers),
                DemandeDocumentResponseDTO.class);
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

    private static final String GABARIT_ATTESTATION =
            "REPUBLIQUE DU MAROC\n"
                    + "FST SETTAT\n\n"
                    + "OBJET : {{objet_demande}}\n\n"
                    + "Nous certifions que le (la) stagiaire {{demandeur_prenom}} {{demandeur_nom}}\n"
                    + "exerce au sein de notre établissement.\n\n"
                    + "Date de la demande : {{date_demande}}\n"
                    + "Type de document : {{type_document}}\n\n"
                    + "PIECE_GENEREE_PAR_FN22\n"
                    + "Variable inconnue conservée : {{variable_inconnue}}";

    /** 1. Demande validée + modèle actif : génération OK, demande DOCUMENT_DISPONIBLE. */
    @Test
    void generationPdf_avecModeleActif_genereDocumentEtPasseDisponible() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        createModele(adminToken, TypeDocument.ATTESTATION_TRAVAIL, GABARIT_ATTESTATION);
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Yassir", "BENMASSOUD");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation pour logement");
        validerCircuit(demande.getId(), chef, rh);

        ResponseEntity<DemandeDocumentResponseDTO> resp = genererPdf(rh.token(), demande.getId());

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        DemandeDocumentResponseDTO dto = resp.getBody();
        assertThat(dto.getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");
        assertThat(dto.getNomFichierDocument()).endsWith(".pdf");
        assertThat(dto.getTailleDocument()).isPositive();
    }

    /** 2. Le document généré est un vrai PDF (magic bytes %PDF + Content-Type). */
    @Test
    void generationPdf_documentGenere_estUnVraiPdf() throws IOException {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        createModele(adminToken, TypeDocument.ATTESTATION_TRAVAIL, GABARIT_ATTESTATION);
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Yassir", "BENMASSOUD");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation pour logement");
        validerCircuit(demande.getId(), chef, rh);
        assertThat(genererPdf(rh.token(), demande.getId()).getStatusCode().is2xxSuccessful()).isTrue();

        ResponseEntity<byte[]> dl = download(rh.token(), demande.getId());

        assertThat(dl.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(dl.getHeaders().getContentType().toString()).startsWith("application/pdf");
        byte[] body = dl.getBody();
        byte[] entete = Arrays.copyOf(body, Math.min(5, body.length));
        assertThat(new String(entete, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        assertThat(body.length).isGreaterThan(100);
    }

    /** 3. Les variables du gabarit sont substituées par les données de la demande. */
    @Test
    void generationPdf_variablesSubstitueesDansContenu() throws IOException {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        createModele(adminToken, TypeDocument.ATTESTATION_TRAVAIL, GABARIT_ATTESTATION);
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Yassir", "BENMASSOUD");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation pour logement");
        validerCircuit(demande.getId(), chef, rh);
        genererPdf(rh.token(), demande.getId());

        String texte = extractTextPdf(download(demandeur.token(), demande.getId()).getBody());

        assertThat(texte).contains("Yassir");
        assertThat(texte).contains("BENMASSOUD");
        assertThat(texte).contains("Attestation pour logement");
        assertThat(texte).contains("PIECE_GENEREE_PAR_FN22");
        assertThat(texte).contains("Attestation de travail");
        assertThat(texte).contains("{{variable_inconnue}}");
    }

    /** 4. Aucun modèle actif pour le type : erreur métier (400), pas de document. */
    @Test
    void generationPdf_aucunModeleActif_erreurMétier() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Karim", "ALAOUI");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");
        Actor dir = createActor(adminToken, RoleName.DIRECTION, "Directeur", "General");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.DOCUMENT_ADMINISTRATIF, "Demande diverse");
        validerCircuit(demande.getId(), chef, rh, dir);

        ResponseEntity<DemandeDocumentResponseDTO> resp = genererPdf(rh.token(), demande.getId());

        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
    }

    /** 5. La génération est réservée aux rôles autorisés (RH/DIRECTION) : EMPLOYE -> 403. */
    @Test
    void generationPdf_nonAutorise_employe_403() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Yassir", "BENMASSOUD");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation pour logement");

        ResponseEntity<DemandeDocumentResponseDTO> resp = genererPdf(demandeur.token(), demande.getId());

        assertThat(resp.getStatusCodeValue()).isEqualTo(403);
    }

    /** 6. Le demandeur peut télécharger le document PDF généré. */
    @Test
    void generationPdf_leDemandeurTelechargeLeDocument() throws IOException {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        createModele(adminToken, TypeDocument.ATTESTATION_TRAVAIL, GABARIT_ATTESTATION);
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Yassir", "BENMASSOUD");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation pour logement");
        validerCircuit(demande.getId(), chef, rh);
        genererPdf(rh.token(), demande.getId());

        ResponseEntity<byte[]> dl = download(demandeur.token(), demande.getId());

        assertThat(dl.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(extractTextPdf(dl.getBody())).contains("PIECE_GENEREE_PAR_FN22");
    }
}
