package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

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
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.piece.PieceJustificativeResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * FN07 - Pièces justificatives liées à une demande : ajout par le demandeur
 * tant que la demande est modifiable, consultation/téléchargement par rôles,
 * suppression par le propriétaire, stockage sécurisé réutilisé (PDF/magic bytes).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class PieceJustificativeIntegrationTest {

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
        String email = "piece" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Piece");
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
        dto.setObjet("Objet piece");
        dto.setDescription("Description piece");
        ResponseEntity<DemandeDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), DemandeDocumentResponseDTO.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return resp.getBody().getId();
    }

    private byte[] pdfContent(String suffixe) {
        byte[] header = new byte[]{37, 80, 68, 70, 45, 49, 46, 52, 10}; // "%PDF-1.4\n"
        byte[] body = (suffixe + "########").getBytes();
        byte[] out = new byte[header.length + body.length];
        System.arraycopy(header, 0, out, 0, header.length);
        System.arraycopy(body, 0, out, header.length, body.length);
        return out;
    }

    private ResponseEntity<PieceJustificativeResponseDTO> uploadPiece(Long demandeId, String token,
            byte[] content, String filename, String contentType) {
        LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return filename;
            }
        });
        HttpHeaders h = headers(token);
        h.setContentType(MediaType.MULTIPART_FORM_DATA);
        return restTemplate.postForEntity(
                url("/api/demandes-documents/" + demandeId + "/pieces-justificatives"),
                new HttpEntity<>(body, h),
                PieceJustificativeResponseDTO.class);
    }

    private int downloadStatus(Long demandeId, Long pieceId, String token) {
        return restTemplate.exchange(
                url("/api/demandes-documents/" + demandeId + "/pieces-justificatives/" + pieceId),
                HttpMethod.GET, new HttpEntity<Void>(headers(token)), byte[].class).getStatusCodeValue();
    }

    /** Le demandeur dépose une pièce (201) et la retrouve dans la liste ; les rôles la consultent. */
    @Test
    void demandeurDeposeUnePiece_etLaRetrouveDansLaListe() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Long id = createDemande(emp.token);

        ResponseEntity<PieceJustificativeResponseDTO> upload =
                uploadPiece(id, emp.token, pdfContent("BULLETIN-2026"), "bulletin-2026.pdf", "application/pdf");
        assertThat(upload.getStatusCode().value()).isEqualTo(201);
        assertThat(upload.getBody().getId()).isNotNull();
        assertThat(upload.getBody().getNomOriginal()).isEqualTo("bulletin-2026.pdf");
        assertThat(upload.getBody().getTypeMime()).isEqualTo("application/pdf");
        assertThat(upload.getBody().getTailleOctets()).isGreaterThan(0);
        assertThat(upload.getBody().getDateDepot()).isNotNull();

        ResponseEntity<List> listeEmp = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/pieces-justificatives"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), List.class);
        assertThat(listeEmp.getStatusCode().value()).isEqualTo(200);
        assertThat(listeEmp.getBody()).hasSize(1);

        ResponseEntity<List> listeChef = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/pieces-justificatives"),
                HttpMethod.GET, new HttpEntity<Void>(headers(chef.token)), List.class);
        assertThat(listeChef.getStatusCode().value()).isEqualTo(200);
        assertThat(listeChef.getBody()).hasSize(1);
    }

    /** Téléchargement : propriétaire et rôles du circuit autorisés, tiers refusés. */
    @Test
    void telechargement_parProprietaire_etRôles_sinon403() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);
        Actor direction = createActor(adminToken, RoleName.DIRECTION);

        Long id = createDemande(emp.token);
        byte[] pdf = pdfContent("ALPHA");
        Long pieceId = uploadPiece(id, emp.token, pdf, "justificatif.pdf", "application/pdf").getBody().getId();

        ResponseEntity<byte[]> parProprietaire = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/pieces-justificatives/" + pieceId),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), byte[].class);
        assertThat(parProprietaire.getStatusCode().value()).isEqualTo(200);
        assertThat(parProprietaire.getBody()).isEqualTo(pdf);
        MediaType ct = parProprietaire.getHeaders().getContentType();
        assertThat(ct).isNotNull();
        assertThat(ct.getSubtype()).isEqualToIgnoringCase("pdf");

        assertThat(downloadStatus(id, pieceId, chef.token)).isEqualTo(200);
        assertThat(downloadStatus(id, pieceId, rh.token)).isEqualTo(200);
        assertThat(downloadStatus(id, pieceId, direction.token)).isEqualTo(200);

        // Autre employé -> 403
        assertThat(downloadStatus(id, pieceId, emp2.token)).isEqualTo(403);

        // Pièce inexistante -> 404
        assertThat(downloadStatus(id, 999999L, emp.token)).isEqualTo(404);

        // Sécurité : ne pas exposer une pièce d'une AUTRE demande (même ID de pièce).
        Long id2 = createDemande(emp2.token);
        assertThat(restTemplate.exchange(
                url("/api/demandes-documents/" + id2 + "/pieces-justificatives/" + pieceId),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp2.token)), byte[].class).getStatusCodeValue())
                .isEqualTo(404);
    }

    /** Au maximum 5 pièces par demande : la 6e est refusée. */
    @Test
    void limiteDeCinqPiecesParDemande() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Long id = createDemande(emp.token);

        for (int i = 1; i <= 5; i++) {
            ResponseEntity<PieceJustificativeResponseDTO> r =
                    uploadPiece(id, emp.token, pdfContent("P" + i), "piece-" + i + ".pdf", "application/pdf");
            assertThat(r.getStatusCode().value()).isEqualTo(201);
        }

        ResponseEntity<PieceJustificativeResponseDTO> sixieme =
                uploadPiece(id, emp.token, pdfContent("P6"), "piece-6.pdf", "application/pdf");
        assertThat(sixieme.getStatusCode().value()).isEqualTo(400);

        ResponseEntity<List> liste = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/pieces-justificatives"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), List.class);
        assertThat(liste.getBody()).hasSize(5);
    }

    /** Cas refusés : non-propriétaire, demande non modifiable, type non-PDF, vide, demande inconnue. */
    @Test
    void depotRefuse_quandNonAutorise() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Actor rh = createActor(adminToken, RoleName.RH);

        Long id = createDemande(emp.token);

        // Un RH ne peut pas déposer à la place du demandeur -> 403
        assertThat(uploadPiece(id, rh.token, pdfContent("X"), "x.pdf", "application/pdf")
                .getStatusCode().value()).isEqualTo(403);

        // Demande devenue non modifiable (prise en charge) -> 400
        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)),
                DemandeDocumentResponseDTO.class);
        assertThat(uploadPiece(id, emp.token, pdfContent("Y"), "y.pdf", "application/pdf")
                .getStatusCode().value()).isEqualTo(400);

        // Type interdit (txt) -> 400
        Long id2 = createDemande(emp.token);
        assertThat(uploadPiece(id2, emp.token, "contenu".getBytes(), "note.txt", "text/plain")
                .getStatusCode().value()).isEqualTo(400);

        // Fichier non-PDF malgré le type déclaré -> 400
        assertThat(uploadPiece(id2, emp.token, "contenu".getBytes(), "faux.pdf", "application/pdf")
                .getStatusCode().value()).isEqualTo(400);

        // Fichier vide -> 400
        assertThat(uploadPiece(id2, emp.token, new byte[0], "vide.pdf", "application/pdf")
                .getStatusCode().value()).isEqualTo(400);

        // Demande inexistante -> 404
        assertThat(uploadPiece(999999L, emp.token, pdfContent("Z"), "z.pdf", "application/pdf")
                .getStatusCode().value()).isEqualTo(404);
    }

    /** Suppression par le propriétaire (204) ; tiers refusé (403) ; fichier retiré du stockage. */
    @Test
    void suppression_parProprietaire_apresRetraitDuStockage() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);
        Long id = createDemande(emp.token);

        Long pieceId = uploadPiece(id, emp.token, pdfContent("SUP"), "a-supprimer.pdf", "application/pdf").getBody().getId();

        // Tiers (autre employé) -> 403
        assertThat(restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/pieces-justificatives/" + pieceId),
                HttpMethod.DELETE, new HttpEntity<Void>(headers(emp2.token)), Void.class).getStatusCodeValue())
                .isEqualTo(403);

        // Suppression par le propriétaire -> 204
        assertThat(restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/pieces-justificatives/" + pieceId),
                HttpMethod.DELETE, new HttpEntity<Void>(headers(emp.token)), Void.class).getStatusCodeValue())
                .isEqualTo(204);

        // Pièce retirée de la liste et du stockage -> 404 au téléchargement
        ResponseEntity<List> liste = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/pieces-justificatives"),
                HttpMethod.GET, new HttpEntity<Void>(headers(emp.token)), List.class);
        assertThat(liste.getBody()).isEmpty();
        assertThat(downloadStatus(id, pieceId, emp.token)).isEqualTo(404);
    }

    /** Une demande en MODIFICATION_DEMANDEE reste modifiable : dépôt autorisé. */
    @Test
    void depotAutorise_quandModificationDemandee() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);
        Long id = createDemande(emp.token);

        restTemplate.exchange(url("/api/demandes-documents/" + id + "/prendre-en-charge"),
                HttpMethod.PATCH, new HttpEntity<>(new TraiterDemandeDocumentDTO(), headers(chef.token)),
                DemandeDocumentResponseDTO.class);
        DemanderModificationDTO dto = new DemanderModificationDTO();
        dto.setCommentaireModification("Veuillez joindre votre bulletin");
        ResponseEntity<DemandeDocumentResponseDTO> modif = restTemplate.exchange(
                url("/api/demandes-documents/" + id + "/demander-modification"),
                HttpMethod.PATCH, new HttpEntity<>(dto, headers(chef.token)),
                DemandeDocumentResponseDTO.class);
        assertThat(modif.getBody().getStatut()).isEqualTo("MODIFICATION_DEMANDEE");

        ResponseEntity<PieceJustificativeResponseDTO> upload =
                uploadPiece(id, emp.token, pdfContent("JUSTIF"), "bulletin.pdf", "application/pdf");
        assertThat(upload.getStatusCode().value()).isEqualTo(201);
    }
}