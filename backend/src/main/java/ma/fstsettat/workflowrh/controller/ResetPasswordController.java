package ma.fstsettat.workflowrh.controller;

import jakarta.validation.Valid;
import java.util.Map;
import ma.fstsettat.workflowrh.dto.auth.DemanderReinitialisationDTO;
import ma.fstsettat.workflowrh.dto.auth.ReinitialiserMotDePasseDTO;
import ma.fstsettat.workflowrh.service.ResetPasswordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * FN02 - Réinitialisation du mot de passe (endpoints publics).
 * La réponse à une demande d'envoi est identique que le compte existe ou non.
 */
@RestController
@RequestMapping("/api")
public class ResetPasswordController {

    private final ResetPasswordService resetPasswordService;

    public ResetPasswordController(ResetPasswordService resetPasswordService) {
        this.resetPasswordService = resetPasswordService;
    }

    @PostMapping("/auth/reset-password/request")
    public ResponseEntity<Map<String, String>> demanderReinitialisation(
            @Valid @RequestBody DemanderReinitialisationDTO request) {
        resetPasswordService.demanderReinitialisation(request.getEmail());
        return ResponseEntity.ok(Map.of(
                "message", "Si un compte existe pour cet e-mail, un lien de réinitialisation a été envoyé."));
    }

    @PostMapping("/auth/reset-password")
    public ResponseEntity<Map<String, String>> reinitialiser(
            @Valid @RequestBody ReinitialiserMotDePasseDTO request) {
        resetPasswordService.reinitialiser(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "Mot de passe réinitialisé avec succès."));
    }
}