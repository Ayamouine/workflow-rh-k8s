package ma.fstsettat.workflowrh.controller;

import jakarta.validation.Valid;
import ma.fstsettat.workflowrh.dto.user.UpdateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UserResponseDTO;
import ma.fstsettat.workflowrh.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints dédiés au profil de l'utilisateur connecté.
 * Hors du périmètre ADMIN : tout utilisateur authentifié peut consulter/modifier son propre profil.
 */
@RestController
@RequestMapping("/api")
public class ProfilController {

    private final UserService userService;
    private static final Logger logger = LoggerFactory.getLogger(ProfilController.class);

    public ProfilController(UserService userService) {
        this.userService = userService;
    }

    private String currentEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new IllegalStateException("Aucun utilisateur authentifié");
        }
        return auth.getName();
    }

    @GetMapping("/profil/me")
    public ResponseEntity<UserResponseDTO> getMyProfile() {
        logger.info("[PROFIL CTRL] caller={}", currentEmail());
        return ResponseEntity.ok(userService.getUserByEmail(currentEmail()));
    }

    @PutMapping("/profil/me")
    public ResponseEntity<UserResponseDTO> updateMyProfile(@Valid @RequestBody UpdateUserDTO dto) {
        String email = currentEmail();
        UserResponseDTO user = userService.getUserByEmail(email);
        logger.info("[PROFIL CTRL] update caller={} id={}", email, user.getId());
        return ResponseEntity.ok(userService.updateUser(user.getId(), dto));
    }
}