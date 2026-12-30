package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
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

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.DocumentDisponibleDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.historique.HistoriqueDemandeResponseDTO;
import ma.fstsettat.workflowrh.dto.modele.CreateModeleDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;

/**
 * FN23 - Signature / cachet numérique apposé sur le document final
 * (technologie OpenPDF de FN22, aucune mécanique parallèle).
 *
 * Vérifie : apposition par un rôle autorisé (RH) avec PDF final effectivement
 * cacheté (marqueur CACHET_NUMERIQUE_FN23 extrait du PDF), traçabilité dans
 * l'historique + champs signataire exposés, idempotence (jamais de double
 * signature ni double traçage), permissions (EMPLOYE et CHEF_SERVICE hors
 * circuit -> 403), état exigé (document disponible sinon 400) et présence
 * réelle d'un document stocké sinon 400.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class SignatureCachetIntegrationTest {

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
        // FN22 : déterministe quel que soit le seed du catalogue par défaut.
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
        String email = "cachet" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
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

    private void createModele(String adminToken, TypeDocument type) {
        String code = "MODELE_CACHET_" + COUNTER.incrementAndGet();
        CreateModeleDocumentDTO dto = new CreateModeleDocumentDTO();
        dto.setCode(code);
        dto.setNom("Modele " + code);
        dto.setTypeDocument(type);
        dto.setContenu("REPUBLIQUE DU MAROC\nFST SETTAT\n\nOBJET : {{objet_demande}}\n"
                + "Nous certifions que {{demandeur_prenom}} {{demandeur_nom}}\n"
                + "DOCUMENT_FINAL_FN23");
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/modeles-documents"),
                new HttpEntity<>(dto, headers),
                Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
    }

    private DemandeDocumentResponseDTO createDemande(String token, TypeDocument type, String objet) {
        CreateDemandeDocumentDTO dto = new CreateDemandeDocumentDTO();
        dto.setTypeDocument(type);
        dto.setObjet(objet);
        dto.setDescription("Demande de test FN23");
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

    private void validerCircuit(long id, Actor... roles) {
        for (Actor a : roles) {
            patch("/api/demandes-documents/" + id + "/prendre-en-charge", a.token(), new TraiterDemandeDocumentDTO());
            patch("/api/demandes-documents/" + id + "/valider", a.token(), new TraiterDemandeDocumentDTO());
        }
    }

    private ResponseEntity<DemandeDocumentResponseDTO> apposerCachet(String token, long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/cachet"),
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

    private List<HistoriqueDemandeResponseDTO> historique(String token, long id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        ResponseEntity<HistoriqueDemandeResponseDTO[]> resp = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/historique"),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                HistoriqueDemandeResponseDTO[].class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return Arrays.asList(resp.getBody());
    }

    private DemandeDocumentResponseDTO preparerDocumentDisponible() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        createModele(adminToken, TypeDocument.ATTESTATION_TRAVAIL);
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Yassir", "BENMASSOUD");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation cachet");
        validerCircuit(demande.getId(), chef, rh);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(rh.token());
        ResponseEntity<DemandeDocumentResponseDTO> gen = restTemplate.postForEntity(
                url("/api/demandes-documents/" + demande.getId() + "/generer-pdf"),
                new HttpEntity<>(null, headers),
                DemandeDocumentResponseDTO.class);
        assertThat(gen.getStatusCode().is2xxSuccessful()).isTrue();
        return gen.getBody();
    }

    /** 1. RH autorisé : apposition du cachet, document signé (infos exposées). */
    @Test
    void cachet_autorise_rh_apposeEtDocumentSigne() {
        DemandeDocumentResponseDTO demande = preparerDocumentDisponible();
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        ResponseEntity<DemandeDocumentResponseDTO> resp = apposerCachet(rh.token(), demande.getId());

        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        DemandeDocumentResponseDTO dto = resp.getBody();
        assertThat(dto.getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");
        assertThat(dto.getSigneLe()).isNotNull();
        assertThat(dto.getSigneParEmail()).isEqualTo(rh.email());
        assertThat(dto.getSigneParNomComplet()).isEqualTo("Ressources Humaines");
        assertThat(dto.getSigneParRole()).isEqualTo("RH");
    }

    /** 2. Traçabilité : action SIGNATURE dans l'historique + avertissement demandeur exposé. */
    @Test
    void cachet_enregistreTraceHistoriqueSIGNATURE() {
        DemandeDocumentResponseDTO demande = preparerDocumentDisponible();
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        apposerCachet(rh.token(), demande.getId());

        List<HistoriqueDemandeResponseDTO> hist = historique(rh.token(), demande.getId());
        assertThat(hist.stream().anyMatch(h -> "SIGNATURE".equals(h.getAction())
                && h.getCommentaire() != null && h.getCommentaire().contains("Ressources Humaines"))).isTrue();
    }

    /** 3. Idempotence : re-signer ne modifie rien (mêmes infos, une seule trace). */
    @Test
    void cachet_idempotent_pasDeSecondeSignature() {
        DemandeDocumentResponseDTO demande = preparerDocumentDisponible();
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO premiere = apposerCachet(rh.token(), demande.getId()).getBody();
        DemandeDocumentResponseDTO seconde = apposerCachet(rh.token(), demande.getId()).getBody();

        assertThat(seconde.getSigneLe()).isNotNull();
        assertThat(seconde.getSigneLe()).isEqualToIgnoringNanos(premiere.getSigneLe());
        assertThat(seconde.getSigneParEmail()).isEqualTo(premiere.getSigneParEmail());
        List<HistoriqueDemandeResponseDTO> hist = historique(rh.token(), demande.getId());
        long signatures = hist.stream().filter(h -> "SIGNATURE".equals(h.getAction())).count();
        assertThat(signatures).isEqualTo(1);
    }

    /** 4. Permission : un EMPLOYE ne peut jamais apposer le cachet (403). */
    @Test
    void cachet_nonAutorise_employe_403() {
        DemandeDocumentResponseDTO demande = preparerDocumentDisponible();
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Employe", "Travailleur");

        ResponseEntity<DemandeDocumentResponseDTO> resp = apposerCachet(demandeur.token(), demande.getId());

        assertThat(resp.getStatusCodeValue()).isEqualTo(403);
    }

    /** 5. Permission : CHEF_SERVICE hors du rôle de disponibilité du circuit -> 403. */
    @Test
    void cachet_roleHorsCircuit_chefService_403() {
        DemandeDocumentResponseDTO demande = preparerDocumentDisponible();
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");

        ResponseEntity<DemandeDocumentResponseDTO> resp = apposerCachet(chef.token(), demande.getId());

        assertThat(resp.getStatusCodeValue()).isEqualTo(403);
    }

    /** 6. État exigé : document non disponible (VALIDEE) -> 400. */
    @Test
    void cachet_demandePasDisponible_erreur() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        createModele(adminToken, TypeDocument.ATTESTATION_TRAVAIL);
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Karim", "ALAOUI");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation état");
        validerCircuit(demande.getId(), chef, rh);

        ResponseEntity<DemandeDocumentResponseDTO> resp = apposerCachet(rh.token(), demande.getId());

        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
    }

    /** 7. Aucun document final stocké (état disponible via document-disponible) -> 400. */
    @Test
    void cachet_sansDocumentStocke_erreur() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Sara", "BENNANI");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation sans fichier");
        validerCircuit(demande.getId(), chef, rh);

        DocumentDisponibleDTO dto = new DocumentDisponibleDTO();
        dto.setDocumentUrl("https://stockage.example.org/fichier.pdf");
        patch("/api/demandes-documents/" + demande.getId() + "/document-disponible", rh.token(), dto);

        ResponseEntity<DemandeDocumentResponseDTO> resp = apposerCachet(rh.token(), demande.getId());

        assertThat(resp.getStatusCodeValue()).isEqualTo(400);
    }

    /** 1bis. Le demandeur télécharge le document cacheté : marqueur présent dans le PDF. */
    @Test
    void cachet_pdfFinalContientMarqueurEtSignataire() throws IOException {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        createModele(adminToken, TypeDocument.ATTESTATION_TRAVAIL);
        Actor demandeur = createActor(adminToken, RoleName.EMPLOYE, "Yassir", "BENMASSOUD");
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE, "Chef", "Service");
        Actor rh = createActor(adminToken, RoleName.RH, "Ressources", "Humaines");

        DemandeDocumentResponseDTO demande = createDemande(
                demandeur.token(), TypeDocument.ATTESTATION_TRAVAIL, "Attestation cachet");
        validerCircuit(demande.getId(), chef, rh);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(rh.token());
        restTemplate.postForEntity(
                url("/api/demandes-documents/" + demande.getId() + "/generer-pdf"),
                new HttpEntity<>(null, headers),
                DemandeDocumentResponseDTO.class);

        apposerCachet(rh.token(), demande.getId());

        ResponseEntity<byte[]> dl = download(demandeur.token(), demande.getId());
        assertThat(dl.getStatusCode().is2xxSuccessful()).isTrue();
        byte[] body = dl.getBody();
        byte[] entete = Arrays.copyOf(body, Math.min(5, body.length));
        assertThat(new String(entete, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");

        String texte = extractTextPdf(body);
        assertThat(texte).contains("CACHET_NUMERIQUE_FN23");
        assertThat(texte).contains("Ressources Humaines");
        assertThat(texte).contains("RH");
    }
}