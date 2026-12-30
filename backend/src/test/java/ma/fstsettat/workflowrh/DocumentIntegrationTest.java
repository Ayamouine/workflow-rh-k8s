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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.DemandeDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * Gestion réelle des documents : upload multipart sécurisé + téléchargement.
 * Le dépôt respecte le workflow FN12 (statut VALIDEE + rôle autorisé du circuit).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class DocumentIntegrationTest {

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
        String email = "doc" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Doc");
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
        dto.setObjet("Objet document");
        dto.setDescription("Description document");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody().getId();
    }

    /** Fait avancer une demande ATTESTATION_TRAVAIL jusqu'au statut VALIDEE (CHEF puis RH). */
    private Long amenerAVALIDEE(String employeeToken, String chefToken, String rhToken) {
        Long id = createDemande(employeeToken);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chefToken)), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chefToken)), DemandeDocumentResponseDTO.class);
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rhToken)), DemandeDocumentResponseDTO.class);
        ResponseEntity<DemandeDocumentResponseDTO> valide = restTemplate.exchange(url("/api/demandes-documents/" + id + "/valider"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(rhToken)), DemandeDocumentResponseDTO.class);
        assertThat(valide.getBody().getStatut()).isEqualTo("VALIDEE");
        return id;
    }

    private int uploadStatus(Long id, String token, byte[] content, String filename, String contentType) {
        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return filename;
            }
        });
        HttpHeaders h = headers(token);
        h.setContentType(MediaType.MULTIPART_FORM_DATA);
        ResponseEntity<String> resp = restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/document"),
                new HttpEntity<>(body, h),
                String.class);
        return resp.getStatusCodeValue();
    }

    /** Upload réussi + métadonnées correctes + téléchargement par le propriétaire. */
    @Test
    void uploadAutorise_metadonneesEnregistrees_etProprietairePeutTelecharger() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = amenerAVALIDEE(emp.token, chef.token, rh.token);

        byte[] pdf = new byte[]{37, 80, 68, 70, 45, 49, 46, 52, 10, 1, 2, 3}; // "%PDF-1.4\n"
        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(pdf) {
            @Override
            public String getFilename() {
                return "attestation-2026.pdf";
            }
        });
        HttpHeaders h = headers(rh.token);
        h.setContentType(MediaType.MULTIPART_FORM_DATA);

        ResponseEntity<DemandeDocumentResponseDTO> upload = restTemplate.postForEntity(
                url("/api/demandes-documents/" + id + "/document"),
                new HttpEntity<>(body, h),
                DemandeDocumentResponseDTO.class);

        assertThat(upload.getStatusCode().value()).isEqualTo(200);
        assertThat(upload.getBody().getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");
        assertThat(upload.getBody().getNomFichierDocument()).isEqualTo("attestation-2026.pdf");
        assertThat(upload.getBody().getTailleDocument()).isEqualTo((long) pdf.length);
        assertThat(upload.getBody().getDateDepotDocument()).isNotNull();

        // Téléchargement par le propriétaire
        ResponseEntity<byte[]> download = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), byte[].class);
        assertThat(download.getStatusCode().value()).isEqualTo(200);
        assertThat(download.getBody()).isEqualTo(pdf);
        MediaType ct = download.getHeaders().getContentType();
        assertThat(ct).isNotNull();
        assertThat(ct.getSubtype()).isEqualToIgnoringCase("pdf");
    }

    /** Cas interdits : mauvais rôle → 403 ; mauvais statut → 400 ; 404 ; type/vide/volume → 400. */
    @Test
    void uploadRefus_quandNonAutorise() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        byte[] pdf = new byte[]{37, 80, 68, 70};

        // Mauvais rôle (CHEF n'est ni RH ni DIRECTION) -> 403
        Long enAttente = createDemande(emp.token);
        assertThat(uploadStatus(enAttente, chef.token, pdf, "doc.pdf", "application/pdf")).isEqualTo(403);

        // Mauvais statut (demande pas encore VALIDEE) -> 400
        assertThat(uploadStatus(enAttente, rh.token, pdf, "doc.pdf", "application/pdf")).isEqualTo(400);

        // Demande inexistante -> 404
        assertThat(uploadStatus(999999L, rh.token, pdf, "doc.pdf", "application/pdf")).isEqualTo(404);

        // Type interdit (txt) -> 400
        Long validee = amenerAVALIDEE(emp.token, chef.token, rh.token);
        assertThat(uploadStatus(validee, rh.token, "contenu".getBytes(), "note.txt", "text/plain")).isEqualTo(400);

        // Fichier vide -> 400
        assertThat(uploadStatus(validee, rh.token, new byte[0], "vide.pdf", "application/pdf")).isEqualTo(400);

        // Fichier trop volumineux (3 Mo > 2 Mo max) -> 400
        assertThat(uploadStatus(validee, rh.token, new byte[3 * 1024 * 1024], "gros.pdf", "application/pdf")).isEqualTo(400);

        // Aucun fichier fourni dans le multipart -> 400 (MissingServletRequestPartException)
        HttpHeaders sansFile = headers(rh.token);
        sansFile.setContentType(MediaType.MULTIPART_FORM_DATA);
        ResponseEntity<String> respSansFichier = restTemplate.postForEntity(
                url("/api/demandes-documents/" + validee + "/document"),
                new HttpEntity<>(new LinkedMultiValueMap<String, Object>(), sansFile),
                String.class);
        assertThat(respSansFichier.getStatusCodeValue()).isEqualTo(400);
    }

    /** Téléchargement : contrôle des accès, document absent, autre demande. */
    @Test
    void download_controleDesAcces() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = amenerAVALIDEE(emp.token, chef.token, rh.token);
        byte[] pdf = new byte[]{37, 80, 68, 70, 45, 1, 2, 3, 4}; // "%PDF-" + contenu

        // Aucun document déposé -> 404 pour le propriétaire
        ResponseEntity<byte[]> absent = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), byte[].class);
        assertThat(absent.getStatusCode().value()).isEqualTo(404);

        // Dépôt du document par RH
        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(pdf) {
            @Override
            public String getFilename() {
                return "attestation.pdf";
            }
        });
        HttpHeaders uh = headers(rh.token);
        uh.setContentType(MediaType.MULTIPART_FORM_DATA);
        restTemplate.postForEntity(url("/api/demandes-documents/" + id + "/document"),
                new HttpEntity<>(body, uh), DemandeDocumentResponseDTO.class);

        // Propriétaire autorisé -> 200
        assertThat(restTemplate.exchange(url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), byte[].class).getStatusCode().value()).isEqualTo(200);

        // RH autorisé -> 200
        assertThat(restTemplate.exchange(url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(rh.token)), byte[].class).getStatusCode().value()).isEqualTo(200);

        // CHEF (non propriétaire, non RH/DIRECTION) -> 403
        assertThat(restTemplate.exchange(url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(chef.token)), byte[].class).getStatusCode().value()).isEqualTo(403);

        // Autre employé (non propriétaire) -> 403
        assertThat(restTemplate.exchange(url("/api/demandes-documents/" + id + "/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp2.token)), byte[].class).getStatusCode().value()).isEqualTo(403);

        // Demande inexistante -> 404
        assertThat(restTemplate.exchange(url("/api/demandes-documents/999999/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(rh.token)), byte[].class).getStatusCode().value()).isEqualTo(404);

        // Sécurité : un employé ne doit pas pouvoir récupérer le document d'une AUTRE demande.
        Long id2 = amenerAVALIDEE(emp2.token, chef.token, rh.token);
        restTemplate.postForEntity(url("/api/demandes-documents/" + id2 + "/document"),
                new HttpEntity<>(body, uh), DemandeDocumentResponseDTO.class);
        ResponseEntity<byte[]> autreDemande = restTemplate.exchange(
                url("/api/demandes-documents/" + id2 + "/document"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), byte[].class);
        assertThat(autreDemande.getStatusCode().value()).isEqualTo(403);
    }
}