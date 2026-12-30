package ma.fstsettat.workflowrh.controller;

import jakarta.validation.Valid;
import ma.fstsettat.workflowrh.dto.auth.LoginRequestDTO;
import ma.fstsettat.workflowrh.dto.auth.LoginResponseDTO;
import ma.fstsettat.workflowrh.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
