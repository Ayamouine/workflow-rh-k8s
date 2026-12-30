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
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * F3 - Recherche / filtres / pagination côté backend.
 * Pagination réelle (page/size/total), filtres par statut et type, recherche
 * texte sur objet/demandeur, périmètre respecté selon le rôle (EMPLOYE = ses demandes).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class RecherchePaginationIntegrationTest {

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
        String email = "rech" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Rech");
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

    private int pages(ResponseEntity<Map> resp) {
        return ((Number) resp.getBody().get("totalPages")).intValue();
    }

    private java.util.List<?> content(ResponseEntity<Map> resp) {
        return (java.util.List<?>) resp.getBody().get("content");
    }

    /** Pagination réelle + filtres statut/type + recherche texte, pour un rôle privilégié.
     *  Les assertions sont ciblées sur un préfixe d'objet unique (la BDD H2 est partagée
     *  entre les tests de la classe). */
    @Test
    void paginationFiltresEtRecherche_pourRolePrivilegie() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor rh = createActor(adminToken, RoleName.RH);

        String prefix = "f3-" + COUNTER.incrementAndGet();
        createDemande(emp.token, TypeDocument.ATTESTATION_TRAVAIL, prefix + "-attestation motivation stage");
        createDemande(emp.token, TypeDocument.ATTESTATION_SALAIRE, prefix + "-attestation salaire banque");
        createDemande(emp.token, TypeDocument.CONGE_ANNUEL, prefix + "-conge annuel janvier");

        // Pagination : page 0, taille 2 -> 2 éléments, 3 au total, 2 pages (sur le périmètre du préfixe).
        ResponseEntity<Map> page = rechercheDemandes(rh.token, "?recherche=" + prefix + "&page=0&size=2");
        assertThat(content(page)).hasSize(2);
        assertThat(nombre(page)).isEqualTo(3);
        assertThat(pages(page)).isEqualTo(2);

        // Filtre par type : CONGE_ANNUEL -> 1 seule.
        ResponseEntity<Map> parType = rechercheDemandes(rh.token, "?recherche=" + prefix + "&type=CONGE_ANNUEL");
        assertThat(nombre(parType)).isEqualTo(1);

        // Filtre par statut : toutes sont EN_ATTENTE.
        ResponseEntity<Map> parStatut = rechercheDemandes(rh.token, "?recherche=" + prefix + "&statut=EN_ATTENTE");
        assertThat(nombre(parStatut)).isEqualTo(3);

        // Recherche texte : le token "attestation" (contigu au préfixe) apparaît dans 2 objets.
        ResponseEntity<Map> parObjet2 = rechercheDemandes(rh.token, "?recherche=" + prefix + "-attestation");
        assertThat(nombre(parObjet2)).isEqualTo(2);

        // Aucun résultat pour une recherche inexistante et page d'index hors bornes -> liste vide.
        ResponseEntity<Map> vide = rechercheDemandes(rh.token, "?recherche=" + prefix + "introuvable123");
        assertThat(nombre(vide)).isZero();
        ResponseEntity<Map> horsBornes = rechercheDemandes(rh.token, "?recherche=" + prefix + "&page=10&size=2");
        assertThat(content(horsBornes)).isEmpty();
    }

    /** Un EMPLOYE ne voit que ses propres demandes, même après filtre. */
    @Test
    void unEmploye_neVoitQueSesDemandes() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp1 = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);

        createDemande(emp1.token, TypeDocument.ATTESTATION_TRAVAIL, "Objet employe 1");
        createDemande(emp2.token, TypeDocument.CONGE_ANNUEL, "Objet employe 2");

        ResponseEntity<Map> emp1Page = rechercheDemandes(emp1.token, "");
        assertThat(nombre(emp1Page)).isEqualTo(1);
        assertThat(nombre(rechercheDemandes(emp2.token, "?type=ATTESTATION_TRAVAIL"))).isZero();
        assertThat(nombre(rechercheDemandes(emp2.token, ""))).isEqualTo(1);
    }

    /** Recherche/pagination des utilisateurs (ADMIN uniquement). */
    @Test
    void rechercheUtilisateurs_reserveeADmin() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor rh = createActor(adminToken, RoleName.RH);
        createActor(adminToken, RoleName.CHEF_SERVICE);

        // Filtrés par rôle RH.
        ResponseEntity<Map> parRole = restTemplate.exchange(url("/api/users/recherche?role=RH"),
                HttpMethod.GET, new HttpEntity<Void>(headers(adminToken)), Map.class);
        assertThat(parRole.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(nombre(parRole)).isGreaterThanOrEqualTo(1);

        // Recherche par email (sous-chaîne du domaine de test).
        String emailPart = rh.email().substring(0, rh.email().indexOf('@'));
        ResponseEntity<Map> parEmail = restTemplate.exchange(url("/api/users/recherche?recherche=" + emailPart),
                HttpMethod.GET, new HttpEntity<Void>(headers(adminToken)), Map.class);
        assertThat(parEmail.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(nombre(parEmail)).isEqualTo(1);

        // Un rôle non ADMIN ne peut pas appeler cet endpoint.
        ResponseEntity<Map> interdit = restTemplate.exchange(url("/api/users/recherche"),
                HttpMethod.GET, new HttpEntity<Void>(headers(rh.token())), Map.class);
        assertThat(interdit.getStatusCode().value()).isEqualTo(403);
    }
}