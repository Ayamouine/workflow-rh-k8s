package ma.fstsettat.workflowrh;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UpdateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UserResponseDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.service.UserService;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class SecurityIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private Environment env;

    @Autowired
    private UserService userService;

    @Autowired
    private RoleRepository roleRepository;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void adminCanGetUsers_and_employeeIsForbidden_and_invalidTokensHandled() throws Exception {
        // Admin login
        Map<String,String> adminCreds = new HashMap<>();
        adminCreds.put("email","admin@localhost");
        adminCreds.put("password","Admin123!");

        ResponseEntity<Map> adminLogin = restTemplate.postForEntity(url("/api/auth/login"), adminCreds, Map.class);
        assertThat(adminLogin.getStatusCode().is2xxSuccessful()).isTrue();
        String adminToken = (String) adminLogin.getBody().get("token");
        assertThat(adminToken).isNotBlank();

        // Employee login
        Map<String,String> empCreds = new HashMap<>();
        empCreds.put("email","user@localhost");
        empCreds.put("password","User123!");
        ResponseEntity<Map> empLogin = restTemplate.postForEntity(url("/api/auth/login"), empCreds, Map.class);
        assertThat(empLogin.getStatusCode().is2xxSuccessful()).isTrue();
        String empToken = (String) empLogin.getBody().get("token");
        assertThat(empToken).isNotBlank();

        // EMPLOYE should get 403 on GET /api/users
        HttpHeaders empHeaders = new HttpHeaders();
        empHeaders.setBearerAuth(empToken);
        HttpEntity<Void> empReq = new HttpEntity<>(empHeaders);
        // Expect 403 Forbidden for employee when accessing admin-only endpoint
        ResponseEntity<String> empResp = restTemplate.exchange(url("/api/users"), HttpMethod.GET, empReq, String.class);
        assertThat(empResp.getStatusCodeValue()).isEqualTo(403);

        // Altered token must produce 401
        HttpHeaders badHeaders = new HttpHeaders();
        String altered = adminToken.substring(0, adminToken.length()-2) + "AA";
        badHeaders.setBearerAuth(altered);
        HttpEntity<Void> badReq = new HttpEntity<>(badHeaders);
        try {
            ResponseEntity<String> badResp = restTemplate.exchange(url("/api/users"), HttpMethod.GET, badReq, String.class);
            assertThat(badResp.getStatusCodeValue()).isEqualTo(401);
        } catch (HttpClientErrorException ex) {
            assertThat(ex.getStatusCode().value()).isEqualTo(401);
        }

        // Expired token: create one signed with same secret but expired
        String secret = env.getProperty("jwt.secret");
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        String expiredToken = Jwts.builder()
                .setSubject("admin@localhost")
                .claim("role","ADMIN")
                .setIssuedAt(new Date(System.currentTimeMillis() - 3600000))
                .setExpiration(new Date(System.currentTimeMillis() - 1000))
                .signWith(Keys.hmacShaKeyFor(keyBytes))
                .compact();

        HttpHeaders expHeaders = new HttpHeaders();
        expHeaders.setBearerAuth(expiredToken);
        HttpEntity<Void> expReq = new HttpEntity<>(expHeaders);
        try {
            ResponseEntity<String> expResp = restTemplate.exchange(url("/api/users"), HttpMethod.GET, expReq, String.class);
            assertThat(expResp.getStatusCodeValue()).isEqualTo(401);
        } catch (HttpClientErrorException ex) {
            assertThat(ex.getStatusCode().value()).isEqualTo(401);
        }

        // Disabled account cannot login
        Map<String,String> disabledCreds = new HashMap<>();
        disabledCreds.put("email","disabled@localhost");
        disabledCreds.put("password","Disabled123!");
        try {
            ResponseEntity<Map> disabledResp = restTemplate.postForEntity(url("/api/auth/login"), disabledCreds, Map.class);
            assertThat(disabledResp.getStatusCodeValue()).isEqualTo(401);
        } catch (HttpClientErrorException ex) {
            assertThat(ex.getStatusCode().value()).isEqualTo(401);
        }

        // Wrong password
        Map<String,String> wrongCreds = new HashMap<>();
        wrongCreds.put("email","admin@localhost");
        wrongCreds.put("password","Nope!");
        try {
            ResponseEntity<Map> wrongResp = restTemplate.postForEntity(url("/api/auth/login"), wrongCreds, Map.class);
            assertThat(wrongResp.getStatusCodeValue()).isEqualTo(401);
        } catch (HttpClientErrorException ex) {
            assertThat(ex.getStatusCode().value()).isEqualTo(401);
        }

        // Finally admin GET /api/users -> 200
        HttpHeaders adminHeaders = new HttpHeaders();
        adminHeaders.setBearerAuth(adminToken);
        HttpEntity<Void> adminReq = new HttpEntity<>(adminHeaders);
        ResponseEntity<String> usersResp = restTemplate.exchange(url("/api/users"), HttpMethod.GET, adminReq, String.class);
        assertThat(usersResp.getStatusCode().value()).isEqualTo(200);

        // ADMIN can also load roles for the user form
        ResponseEntity<String> rolesResp = restTemplate.exchange(url("/api/roles"), HttpMethod.GET, adminReq, String.class);
        assertThat(rolesResp.getStatusCode().value()).isEqualTo(200);
    }

    private String loginAndGetToken(String email, String password) {
        Map<String, String> creds = new HashMap<>();
        creds.put("email", email);
        creds.put("password", password);

        ResponseEntity<Map> resp = restTemplate.postForEntity(url("/api/auth/login"), creds, Map.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody()).isNotNull();
        return (String) resp.getBody().get("token");
    }

    private Long createUserAsAdmin(String adminToken, String email, RoleName roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow();

        CreateUserDTO dto = new CreateUserDTO();
        dto.setFirstName("Auto");
        dto.setLastName("Test");
        dto.setEmail(email);
        dto.setPassword("Password123!");
        dto.setRoleId(role.getId());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);

        ResponseEntity<Map> resp = restTemplate.postForEntity(
                url("/api/users"),
                new HttpEntity<>(dto, headers),
                Map.class
        );
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody()).isNotNull();
        return Long.valueOf(String.valueOf(resp.getBody().get("id")));
    }

    private int exchangeStatus(String path, HttpHeaders headers) {
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        try {
            ResponseEntity<String> resp = restTemplate.exchange(path, HttpMethod.GET, entity, String.class);
            return resp.getStatusCodeValue();
        } catch (HttpClientErrorException ex) {
            return ex.getStatusCode().value();
        }
    }

    @Test
    void roleChangeInDbAfterJwtIssued_oldAdminTokenMustLoseAdminPermissions() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Long userId = createUserAsAdmin(adminToken, "role-switch@test.com", RoleName.ADMIN);
        String token = loginAndGetToken("role-switch@test.com", "Password123!");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        // With role ADMIN in the database, the token can reach the ADMIN-only endpoint.
        assertThat(exchangeStatus(url("/api/users"), headers)).isEqualTo(200);

        // The role is changed in the DATABASE after the JWT was issued.
        Role employeeRole = roleRepository.findByName(RoleName.EMPLOYE).orElseThrow();
        UpdateUserDTO update = new UpdateUserDTO();
        update.setRoleId(employeeRole.getId());
        UserResponseDTO updated = userService.updateUser(userId, update);
        assertThat(updated.getRole()).isEqualTo("EMPLOYE");

        // The same (valid, non-expired) JWT must NOT keep ADMIN permissions.
        assertThat(exchangeStatus(url("/api/users"), headers)).isEqualTo(403);
    }

    @Test
    void disabledInDbAfterJwtIssued_oldTokenMustLoseAccess() {
        String adminToken = loginAndGetToken("admin@localhost", "Admin123!");
        Long userId = createUserAsAdmin(adminToken, "disable-after-token@test.com", RoleName.EMPLOYE);
        String token = loginAndGetToken("disable-after-token@test.com", "Password123!");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        // While the account is active, the token grants access to an authenticated endpoint.
        assertThat(exchangeStatus(url("/api/demandes-documents/me"), headers)).isEqualTo(200);

        // The account is disabled in the DATABASE after the JWT was issued.
        userService.deleteUser(userId);

        // The same (valid, non-expired) JWT must now be rejected.
        assertThat(exchangeStatus(url("/api/demandes-documents/me"), headers)).isEqualTo(401);
    }
}
