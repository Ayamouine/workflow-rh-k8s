package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import ma.fstsettat.workflowrh.dto.modele.CreateModeleDocumentDTO;
import ma.fstsettat.workflowrh.dto.modele.ModeleDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.modele.UpdateModeleDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.ModeleDocument;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * FN10 - Bibliothèque des modèles de document.
 * Cycles de vie : créer / lister / modifier / activer / désactiver, contrôle
 * d'accès (ADMIN, RH autorisés ; EMPLOYE refusé) et unicité du code.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ModeleDocumentIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModeleDocumentRepository modeleRepository;

    private String adminToken;

    private record Actor(String email, String token) {}

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @BeforeEach
    void setup() {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
        // Base déterministe : on repart d'une BDD modèles vide.
        modeleRepository.deleteAll();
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

    private Actor createActor(RoleName role) {
        String email = "modele" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Modele");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());

        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"), new HttpEntity<>(dto, headers(adminToken)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();

        return new Actor(email, loginAndGetToken(email, "Password123!"));
    }

    private CreateModeleDocumentDTO sample(String code, TypeDocument type) {
        CreateModeleDocumentDTO dto = new CreateModeleDocumentDTO();
        dto.setCode("MOD_" + code);
        dto.setNom("Modèle attestation " + code);
        dto.setTypeDocument(type);
        dto.setContenu("ATTESTATION\n{{demandeur_prenom}} {{demandeur_nom}}\n{{date_demande}}");
        return dto;
    }

    private ModeleDocumentResponseDTO creer(String token, String code, TypeDocument type) {
        ResponseEntity<ModeleDocumentResponseDTO> resp = restTemplate.postForEntity(
                url("/api/modeles-documents"),
                new HttpEntity<>(sample(code, type), headers(token)),
                ModeleDocumentResponseDTO.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        return resp.getBody();
    }

    @Test
    void adminPeutCreerListerActiverEtDesactiver() {
        ModeleDocumentResponseDTO cree = creer(adminToken, "ATTESTATION_TRAVAIL", TypeDocument.ATTESTATION_TRAVAIL);
        assertThat(cree.getId()).isNotNull();
        assertThat(cree.isActive()).isTrue();
        assertThat(cree.getTypeDocument()).isEqualTo(TypeDocument.ATTESTATION_TRAVAIL);

        creer(adminToken, "CONGE_RU", TypeDocument.CONGE_ANNUEL);

        ResponseEntity<List> liste = restTemplate.exchange(url("/api/modeles-documents"),
                HttpMethod.GET, new HttpEntity<>(headers(adminToken)), List.class);
        assertThat(liste.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(liste.getBody()).hasSize(2);

        ResponseEntity<ModeleDocumentResponseDTO> desactive = restTemplate.exchange(
                url("/api/modeles-documents/" + cree.getId() + "/activation"),
                HttpMethod.PATCH, new HttpEntity<>(false, headers(adminToken)), ModeleDocumentResponseDTO.class);
        assertThat(desactive.getBody().isActive()).isFalse();

        ResponseEntity<ModeleDocumentResponseDTO> reactive = restTemplate.exchange(
                url("/api/modeles-documents/" + cree.getId() + "/activation"),
                HttpMethod.PATCH, new HttpEntity<>(true, headers(adminToken)), ModeleDocumentResponseDTO.class);
        assertThat(reactive.getBody().isActive()).isTrue();
    }

    @Test
    void rhPeutModifierUnModele() {
        ModeleDocumentResponseDTO cree = creer(adminToken, "CERTIFICAT_SALAIRE", TypeDocument.ATTESTATION_SALAIRE);
        Actor rh = createActor(RoleName.RH);

        UpdateModeleDocumentDTO update = new UpdateModeleDocumentDTO();
        update.setNom("Certificat de salaire - version 2");
        update.setContenu("CERTIFICAT DE SALAIRE\nversion 2\n{{demandeur_prenom}} {{demandeur_nom}}");

        ResponseEntity<ModeleDocumentResponseDTO> resp = restTemplate.exchange(
                url("/api/modeles-documents/" + cree.getId()),
                HttpMethod.PUT, new HttpEntity<>(update, headers(rh.token())), ModeleDocumentResponseDTO.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody().getNom()).isEqualTo("Certificat de salaire - version 2");
        assertThat(resp.getBody().getContenu()).contains("version 2");
    }

    @Test
    void employeNePeutPasCreer() {
        Actor employe = createActor(RoleName.EMPLOYE);
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/modeles-documents"),
                new HttpEntity<>(sample("INTERDIT", TypeDocument.ATTESTATION_TRAVAIL), headers(employe.token())),
                Map.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(modeleRepository.count()).isZero();
    }

    @Test
    void codeDupliqueRefuse() {
        creer(adminToken, "DUPLICATA", TypeDocument.ATTESTATION_TRAVAIL);
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/modeles-documents"),
                new HttpEntity<>(sample("DUPLICATA", TypeDocument.ATTESTATION_SALAIRE), headers(adminToken)),
                Map.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void nonIdentifieRefuse() {
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/modeles-documents"),
                new HttpEntity<>(sample("ANONYME", TypeDocument.ATTESTATION_TRAVAIL)),
                Map.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void modeleActifResoluPourTypePourGenerationPdf() {
        ModeleDocumentResponseDTO cree = creer(adminToken, "GENERATION_PDF", TypeDocument.ATTESTATION_TRAVAIL);
        ModeleDocument enBaseAvant = modeleRepository.findById(cree.getId()).orElseThrow();
        assertThat(enBaseAvant.isActive()).isTrue();
        assertThat(enBaseAvant.getContenu()).contains("{{demandeur_prenom}}");

        Optional<ModeleDocument> actifs = modeleRepository.findFirstByTypeDocumentAndActiveTrueOrderByIdAsc(TypeDocument.ATTESTATION_TRAVAIL);
        assertThat(actifs).isPresent();

        // Après désactivation, plus de modèle actif pour ce type : FN22 lèvera une erreur claire.
        restTemplate.exchange(
                url("/api/modeles-documents/" + cree.getId() + "/activation"),
                HttpMethod.PATCH, new HttpEntity<>(false, headers(adminToken)), ModeleDocumentResponseDTO.class);
        Optional<ModeleDocument> actifsApres = modeleRepository.findFirstByTypeDocumentAndActiveTrueOrderByIdAsc(TypeDocument.ATTESTATION_TRAVAIL);
        assertThat(actifsApres).isEmpty();
    }
}