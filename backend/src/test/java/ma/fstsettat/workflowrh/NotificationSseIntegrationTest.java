package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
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
import ma.fstsettat.workflowrh.dto.notification.NotificationResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.RoleRepository;

/**
 * FN15 - Notifications en temps réel : flux SSE poussé par utilisateur,
 * marquage unitaire lu/non lu, sécurité du flux et des accès.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class NotificationSseIntegrationTest {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    private record Actor(String email, String token) {}

    private record FluxSse(CompletableFuture<String> futur, InputStream corps) {}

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
        String email = "sse" + COUNTER.incrementAndGet() + "-" + role.name().toLowerCase() + "@localhost";
        Role r = roleRepository.findByName(role).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(role.name());
        dto.setLastName("Sse");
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
        dto.setObjet("Objet sse");
        dto.setDescription("Description");
        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/demandes-documents"), new HttpEntity<>(dto, headers(token)), Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful())
                .as("Création de demande : %s -> %s", resp.getStatusCode(), resp.getBody())
                .isTrue();
        return ((Number) resp.getBody().get("id")).longValue();
    }

    private List<NotificationResponseDTO> notifications(String token) {
        ResponseEntity<NotificationResponseDTO[]> resp = restTemplate.exchange(
                url("/api/notifications/me"), HttpMethod.GET, new HttpEntity<Void>(headers(token)),
                NotificationResponseDTO[].class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return List.of(resp.getBody());
    }

    /**
     * Ouvre le flux SSE de l'utilisateur et lit en arrière-plan jusqu'à voir
     * l'événement de type attendu (ou fermeture du flux).
     */
    private FluxSse ouvrirFlux(String token) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url("/api/notifications/stream")))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type").orElse("")).isEqualTo("text/event-stream");

        CompletableFuture<String> futur = new CompletableFuture<>();
        Runnable lecture = () -> {
            StringBuilder contenu = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(response.body(), StandardCharsets.UTF_8))) {
                String ligne;
                while ((ligne = reader.readLine()) != null) {
                    contenu.append(ligne).append('\n');
                    String attendu = extraireTypeAttendu(contenu);
                    if (attendu != null) {
                        futur.complete(contenu.toString());
                        return;
                    }
                }
            } catch (IOException e) {
                if (!futur.isDone()) {
                    futur.complete(contenu.toString());
                }
                return;
            }
            if (!futur.isDone()) {
                futur.complete(contenu.toString());
            }
        };
        Thread lecteur = new Thread(lecture);
        lecteur.setDaemon(true);
        lecteur.start();
        return new FluxSse(futur, response.body());
    }

    /**
     * Détecte dans le flux le type de notification attendu par les tests :
     * le dernier « data » d'un événement {@code notification} porte le DTO JSON.
     */
    private static String extraireTypeAttendu(StringBuilder contenu) {
        String[] lignes = contenu.toString().split("\n");
        String dernierData = null;
        for (String ligne : lignes) {
            if (ligne.startsWith("data:")) {
                dernierData = ligne.substring("data:".length());
            }
        }
        // Utilisation trame par trame : on ne complète que sur un type connu des tests.
        String recherche = null;
        if (dernierData != null && dernierData.contains("\"type\"")) {
            int debut = dernierData.indexOf("\"type\":\"");
            if (debut >= 0) {
                recherche = dernierData.substring(debut + "\"type\":\"".length());
                int fin = recherche.indexOf('"');
                if (fin >= 0) {
                    recherche = recherche.substring(0, fin);
                }
            }
        }
        return recherche;
    }

    private static void fermerSilencieusement(InputStream input) {
        try {
            input.close();
        } catch (IOException ignored) {
            // déjà fermé
        }
    }

    /**
     * FN15 - Une nouvelle demande pousse immédiatement une notification
     * NOUVELLE_DEMANDE sur le flux SSE du rôle de la 1re étape du circuit.
     */
    @Test
    void nouvelleDemande_pusheeEnTempsReelAuChefDeService() throws Exception {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        FluxSse flux = ouvrirFlux(chef.token);
        try {
            createDemande(emp.token);
            String contenu = flux.futur().get(15, TimeUnit.SECONDS);
            assertThat(contenu).contains("event:notification");
            assertThat(contenu).contains("\"type\":\"NOUVELLE_DEMANDE\"");
        } finally {
            fermerSilencieusement(flux.corps());
        }
    }

    /**
     * FN15 - Le flux exige l'authentification (401 sinon) et chaque utilisateur
     * ne reçoit que ses propres notifications : une demande de l'employé ne
     * déclenche aucune NOUVELLE_DEMANDE sur le flux de l'employé lui-même.
     */
    @Test
    void flux_authentifie_et_nonDiffuseAuxNonDestinataires() throws Exception {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor emp2 = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        // Flux sans jeton -> 401.
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<InputStream> sansJeton = client.send(
                HttpRequest.newBuilder(URI.create(url("/api/notifications/stream"))).GET().build(),
                HttpResponse.BodyHandlers.ofInputStream());
        assertThat(sansJeton.statusCode()).isEqualTo(401);
        fermerSilencieusement(sansJeton.body());

        // Flux ouvert pour l'employé : sa propre demande ne lève pas NOUVELLE_DEMANDE
        // pour lui (le destinataire est le rôle de l'étape, pas le demandeur).
        FluxSse fluxEmploye = ouvrirFlux(emp.token);
        try {
            createDemande(emp.token);
            assertThatThrownBy(() -> fluxEmploye.futur().get(5, TimeUnit.SECONDS))
                    .isInstanceOf(TimeoutException.class);
        } finally {
            fermerSilencieusement(fluxEmploye.corps());
        }

        // Le chef, destinataire réel, reçoit bien l'événement.
        FluxSse fluxChef = ouvrirFlux(chef.token);
        try {
            createDemande(emp2.token);
            assertThat(fluxChef.futur().get(15, TimeUnit.SECONDS)).contains("NOUVELLE_DEMANDE");
        } finally {
            fermerSilencieusement(fluxChef.corps());
        }
    }

    /** FN15 - Marquage unitaire lu : réservé au destinataire, 404 si inconnue. */
    @Test
    void marquerLue_uneSeuleNotification() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Actor emp = createActor(adminToken, RoleName.EMPLOYE);
        Actor chef = createActor(adminToken, RoleName.CHEF_SERVICE);

        createDemande(emp.token);
        List<NotificationResponseDTO> liste = notifications(chef.token);
        assertThat(liste).isNotEmpty();
        NotificationResponseDTO nouvelle = liste.stream()
                .filter(n -> "NOUVELLE_DEMANDE".equals(n.getType()))
                .findFirst()
                .orElseThrow();
        assertThat(nouvelle.isLu()).isFalse();

        // Un autre utilisateur ne peut pas la marquer (403).
        ResponseEntity<Void> refus = restTemplate.exchange(
                url("/api/notifications/" + nouvelle.getId() + "/lu"),
                HttpMethod.PATCH, new HttpEntity<Void>(headers(emp.token)), Void.class);
        assertThat(refus.getStatusCode().value()).isEqualTo(403);

        // Le destinataire la marque (204), puis elle apparaît lue.
        ResponseEntity<Void> ok = restTemplate.exchange(
                url("/api/notifications/" + nouvelle.getId() + "/lu"),
                HttpMethod.PATCH, new HttpEntity<Void>(headers(chef.token)), Void.class);
        assertThat(ok.getStatusCode().value()).isEqualTo(204);

        NotificationResponseDTO apres = notifications(chef.token).stream()
                .filter(n -> n.getId().equals(nouvelle.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(apres.isLu()).isTrue();

        // Notification inexistante -> 404.
        ResponseEntity<Void> introuvable = restTemplate.exchange(
                url("/api/notifications/999999/lu"),
                HttpMethod.PATCH, new HttpEntity<Void>(headers(chef.token)), Void.class);
        assertThat(introuvable.getStatusCode().value()).isEqualTo(404);
    }
}