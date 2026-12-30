package ma.fstsettat.workflowrh;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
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
import ma.fstsettat.workflowrh.dto.demande.DemanderModificationDTO;
import ma.fstsettat.workflowrh.dto.demande.DocumentDisponibleDTO;
import ma.fstsettat.workflowrh.dto.demande.TraiterDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.demande.UpdateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.repository.RoleRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class DemandeDocumentIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RoleRepository roleRepository;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private String loginAndGetToken(String email, String password) {
        Map<String, String> creds = new HashMap<>();
        creds.put("email", email);
        creds.put("password", password);
        ResponseEntity<Map> resp = restTemplate.postForEntity(url("/api/auth/login"), creds, Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        return (String) resp.getBody().get("token");
    }

    private Long createUserAsAdmin(String adminToken, String email, RoleName roleName) {
        Role r = roleRepository.findByName(roleName).orElseThrow();
        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName(roleName.name());
        dto.setLastName("Test");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(r.getId());
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<CreateUserDTO> req = new HttpEntity<>(dto, headers);
        ResponseEntity<Map> resp = restTemplate.postForEntity(url("/api/users"), req, Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        // returned body is user response DTO; extract id
        Object idObj = resp.getBody().get("id");
        return Long.valueOf(String.valueOf(idObj));
    }

    @BeforeEach
    void setup() {
        // ensure roles exist (DataInitializer already creates them)
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(new Role(rn)));
        }
    }

    @Test
    void fullWorkflowAndPermissions() {
        // login existing admin and user
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        String empToken = loginAndGetToken("user@localhost", "User123!");

        // create actor users
        Long chefId = createUserAsAdmin(adminToken, "chef@localhost", RoleName.CHEF_SERVICE);
        Long rhId = createUserAsAdmin(adminToken, "rh@localhost", RoleName.RH);
        Long dirId = createUserAsAdmin(adminToken, "dir@localhost", RoleName.DIRECTION);
        Long emp2Id = createUserAsAdmin(adminToken, "emp2@localhost", RoleName.EMPLOYE);

        String chefToken = loginAndGetToken("chef@localhost", "Password123!");
        String rhToken = loginAndGetToken("rh@localhost", "Password123!");
        String dirToken = loginAndGetToken("dir@localhost", "Password123!");
        String emp2Token = loginAndGetToken("emp2@localhost", "Password123!");

        // Employee creates a demande
        CreateDemandeDocumentDTO createDto = new CreateDemandeDocumentDTO();
        createDto.setTypeDocument(ma.fstsettat.workflowrh.enums.TypeDocument.ATTESTATION_TRAVAIL);
        createDto.setObjet("Demande attestation");
        createDto.setDescription("Merci de fournir une attestation");

        HttpHeaders empHeaders = new HttpHeaders();
        empHeaders.setBearerAuth(empToken);
        HttpEntity<CreateDemandeDocumentDTO> createReq = new HttpEntity<>(createDto, empHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> createResp = restTemplate.postForEntity(url("/api/demandes-documents"), createReq, DemandeDocumentResponseDTO.class);
        assertThat(createResp.getStatusCode().is2xxSuccessful()).isTrue();
        DemandeDocumentResponseDTO created = createResp.getBody();
        assertThat(created.getStatut()).isEqualTo("EN_ATTENTE");

        Long demandeId = created.getId();

        // EMPLOYE cannot access global list
        HttpEntity<Void> empReq = new HttpEntity<>(empHeaders);
        ResponseEntity<String> empListResp = restTemplate.exchange(url("/api/demandes-documents"), HttpMethod.GET, empReq, String.class);
        assertThat(empListResp.getStatusCodeValue()).isEqualTo(403);

        // EMPLOYE cannot take en charge (send empty body to avoid NPE)
        HttpEntity<TraiterDemandeDocumentDTO> empTakeReq = new HttpEntity<>(new TraiterDemandeDocumentDTO(), empHeaders);
        ResponseEntity<String> empTakeResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/prendre-en-charge"), HttpMethod.PATCH, empTakeReq, String.class);
        assertThat(empTakeResp.getStatusCodeValue()).isEqualTo(403);

        // CHEF takes en charge
        HttpHeaders chefHeaders = new HttpHeaders(); chefHeaders.setBearerAuth(chefToken);
        HttpEntity<TraiterDemandeDocumentDTO> chefTakeReq = new HttpEntity<>(new TraiterDemandeDocumentDTO(), chefHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> chefTakeResp2 = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/prendre-en-charge"), HttpMethod.PATCH, chefTakeReq, DemandeDocumentResponseDTO.class);
        assertThat(chefTakeResp2.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(chefTakeResp2.getBody().getStatut()).isEqualTo("EN_COURS_TRAITEMENT");

        // CHEF requests modification
        DemanderModificationDTO modDto = new DemanderModificationDTO(); modDto.setCommentaireModification("Merci de préciser");
        HttpEntity<DemanderModificationDTO> modReq = new HttpEntity<>(modDto, chefHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> modResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/demander-modification"), HttpMethod.PATCH, modReq, DemandeDocumentResponseDTO.class);
        assertThat(modResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(modResp.getBody().getStatut()).isEqualTo("MODIFICATION_DEMANDEE");

        // Owner updates -> back to EN_ATTENTE
        UpdateDemandeDocumentDTO upd = new UpdateDemandeDocumentDTO(); upd.setObjet("Demande attestation - modif"); upd.setDescription("modifiée");
        HttpEntity<UpdateDemandeDocumentDTO> updReq = new HttpEntity<>(upd, empHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> updResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId), HttpMethod.PUT, updReq, DemandeDocumentResponseDTO.class);
        assertThat(updResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(updResp.getBody().getStatut()).isEqualTo("EN_ATTENTE");

        // CHEF validates -> the request moves to the next circuit step (RH), not yet VALIDEE
        HttpEntity<TraiterDemandeDocumentDTO> chefValReq = new HttpEntity<>(new TraiterDemandeDocumentDTO(), chefHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> valResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/valider"), HttpMethod.PATCH, chefValReq, DemandeDocumentResponseDTO.class);
        assertThat(valResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(valResp.getBody().getStatut()).isEqualTo("EN_ATTENTE");
        assertThat(valResp.getBody().getRoleAttendu()).isEqualTo("RH");

        // CHEF has already used its step: cannot validate again (403) nor take in charge again (403)
        ResponseEntity<String> chefReval = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/valider"), HttpMethod.PATCH, chefValReq, String.class);
        assertThat(chefReval.getStatusCodeValue()).isEqualTo(403);
        ResponseEntity<String> chefTakeAgain = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/prendre-en-charge"), HttpMethod.PATCH, chefTakeReq, String.class);
        assertThat(chefTakeAgain.getStatusCodeValue()).isEqualTo(403);

        // RH takes en charge (its turn now)
        HttpHeaders rhHeaders = new HttpHeaders(); rhHeaders.setBearerAuth(rhToken);
        HttpEntity<TraiterDemandeDocumentDTO> rhTakeReq = new HttpEntity<>(new TraiterDemandeDocumentDTO(), rhHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> rhTakeResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/prendre-en-charge"), HttpMethod.PATCH, rhTakeReq, DemandeDocumentResponseDTO.class);
        assertThat(rhTakeResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(rhTakeResp.getBody().getStatut()).isEqualTo("EN_COURS_TRAITEMENT");

        // RH validates -> final VALIDEE (last step of the circuit)
        HttpEntity<TraiterDemandeDocumentDTO> rhValReq = new HttpEntity<>(new TraiterDemandeDocumentDTO(), rhHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> rhValResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/valider"), HttpMethod.PATCH, rhValReq, DemandeDocumentResponseDTO.class);
        assertThat(rhValResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(rhValResp.getBody().getStatut()).isEqualTo("VALIDEE");

        // CHEF cannot mark document disponible (send valid body so security denies before validation)
        DocumentDisponibleDTO chefDocDto = new DocumentDisponibleDTO(); chefDocDto.setDocumentUrl("http://files/chef.pdf");
        ResponseEntity<String> chefDocResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/document-disponible"), HttpMethod.PATCH, new HttpEntity<>(chefDocDto, chefHeaders), String.class);
        assertThat(chefDocResp.getStatusCodeValue()).isEqualTo(403);

        // RH marks document disponible
        DocumentDisponibleDTO docDto = new DocumentDisponibleDTO(); docDto.setDocumentUrl("http://files/doc.pdf");
        HttpEntity<DocumentDisponibleDTO> docReq = new HttpEntity<>(docDto, rhHeaders);
        ResponseEntity<DemandeDocumentResponseDTO> docResp = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/document-disponible"), HttpMethod.PATCH, docReq, DemandeDocumentResponseDTO.class);
        assertThat(docResp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(docResp.getBody().getStatut()).isEqualTo("DOCUMENT_DISPONIBLE");

        // Final states cannot be transitioned
        ResponseEntity<String> rejectAfterFinal = restTemplate.exchange(url("/api/demandes-documents/"+demandeId+"/rejeter"), HttpMethod.PATCH, chefTakeReq, String.class);
        assertThat(rejectAfterFinal.getStatusCodeValue()).isEqualTo(400);

        // EMPLOYE cannot see other's demande
        HttpHeaders emp2Headers = new HttpHeaders(); emp2Headers.setBearerAuth(emp2Token);
        ResponseEntity<String> emp2Get = restTemplate.exchange(url("/api/demandes-documents/"+demandeId), HttpMethod.GET, new HttpEntity<Void>(emp2Headers), String.class);
        assertThat(emp2Get.getStatusCodeValue()).isEqualTo(403);

        // Owner cannot modify other's demande
        ResponseEntity<String> emp2Update = restTemplate.exchange(url("/api/demandes-documents/"+demandeId), HttpMethod.PUT, new HttpEntity<>(upd, emp2Headers), String.class);
        assertThat(emp2Update.getStatusCodeValue()).isEqualTo(400);
    }

    @Test
    void ownerCanCancelDemandWithPatchRoute() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        String empToken = loginAndGetToken("user@localhost", "User123!");

        CreateDemandeDocumentDTO createDto = new CreateDemandeDocumentDTO();
        createDto.setTypeDocument(ma.fstsettat.workflowrh.enums.TypeDocument.CONGE_ANNUEL);
        createDto.setObjet("Demande de congé annuel");
        createDto.setDescription("Merci de préparer un congé annuel");

        HttpHeaders empHeaders = new HttpHeaders();
        empHeaders.setBearerAuth(empToken);
        ResponseEntity<DemandeDocumentResponseDTO> createResp = restTemplate.postForEntity(
                url("/api/demandes-documents"),
                new HttpEntity<>(createDto, empHeaders),
                DemandeDocumentResponseDTO.class
        );
        assertThat(createResp.getStatusCode().is2xxSuccessful()).isTrue();

        Long demandeId = createResp.getBody().getId();

        ResponseEntity<Void> cancelResp = restTemplate.exchange(
                url("/api/demandes-documents/" + demandeId + "/annuler"),
                HttpMethod.PATCH,
                new HttpEntity<>(empHeaders),
                Void.class
        );
        assertThat(cancelResp.getStatusCode().is2xxSuccessful()).isTrue();

        HttpHeaders adminHeaders = new HttpHeaders();
        adminHeaders.setBearerAuth(adminToken);
        ResponseEntity<DemandeDocumentResponseDTO> canceled = restTemplate.exchange(
                url("/api/demandes-documents/" + demandeId),
                HttpMethod.GET,
                new HttpEntity<Void>(adminHeaders),
                DemandeDocumentResponseDTO.class
        );
        assertThat(canceled.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(canceled.getBody().getStatut()).isEqualTo("ANNULEE");
    }
}
