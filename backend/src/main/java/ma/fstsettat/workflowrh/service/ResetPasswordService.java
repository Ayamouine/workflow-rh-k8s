package ma.fstsettat.workflowrh.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ma.fstsettat.workflowrh.entity.PasswordResetToken;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.exception.BadRequestException;
import ma.fstsettat.workflowrh.repository.PasswordResetTokenRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;

/**
 * FN02 - Réinitialisation du mot de passe.
 *
 * Sécurité :
 * <ul>
 *   <li>le jeton brut (32 octets aléatoires) n'est jamais stocké : seule son
 *       empreinte SHA-256 est persistée ;</li>
 *   <li>jeton temporaire ({@code app.reset-password.expiration-minutes}), à
 *       usage unique (supprimé après usage) et sans session utilisateur ;</li>
 *   <li>le mot de passe reste encrypté ({@link PasswordEncoder}) ;</li>
 *   <li>aucune divulgation d'existence du compte : une demande sur un e-mail
 *       inconnu répond exactement comme une demande valide, sans envoi ;
 *       un jeton inconnu, expiré ou déjà utilisé renvoie le même message.</li>
 * </ul>
 */
@Service
public class ResetPasswordService {

    private static final Logger log = LoggerFactory.getLogger(ResetPasswordService.class);

    private static final String SUJET = "Réinitialisation de votre mot de passe";

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailSender emailSender;
    private final String frontendUrl;
    private final int expirationMinutes;

    public ResetPasswordService(UserRepository userRepository,
                                PasswordResetTokenRepository tokenRepository,
                                PasswordEncoder passwordEncoder,
                                EmailSender emailSender,
                                @Value("${app.reset-password.frontend-url:http://localhost:5173}") String frontendUrl,
                                @Value("${app.reset-password.expiration-minutes:30}") int expirationMinutes) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailSender = emailSender;
        this.frontendUrl = frontendUrl;
        this.expirationMinutes = expirationMinutes;
    }

    /** Déclenche l'envoi d'un lien de réinitialisation si le compte existe (silencieux sinon). */
    public void demanderReinitialisation(String email) {
        userRepository.findByEmail(email.trim()).ifPresent(user -> {
            tokenRepository.deleteByUserId(user.getId());
            String brut = genererTokenBrut();
            PasswordResetToken token = new PasswordResetToken(
                    empreinte(brut), user, LocalDateTime.now().plusMinutes(expirationMinutes));
            tokenRepository.save(token);
            emailSender.envoyer(user.getEmail(), SUJET, corps(brut));
        });
    }

    /** Valide le jeton puis remplace le mot de passe. Le jeton est immédiatement invalidé. */
    public void reinitialiser(String brutToken, String nouveauMotDePasse) {
        PasswordResetToken reset = tokenRepository.findByToken(empreinte(brutToken.trim()))
                .orElseThrow(() -> new BadRequestException("Lien de réinitialisation invalide ou expiré."));
        if (reset.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Lien de réinitialisation invalide ou expiré.");
        }
        User user = reset.getUser();
        user.setPassword(passwordEncoder.encode(nouveauMotDePasse));
        userRepository.save(user);
        tokenRepository.delete(reset);
        log.info("FN02 - mot de passe réinitialisé pour {}", user.getEmail());
    }

    private String genererTokenBrut() {
        byte[] octets = new byte[32];
        new SecureRandom().nextBytes(octets);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
    }

    private String empreinte(String brut) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(brut.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }

    private String corps(String brutToken) {
        String lien = frontendUrl + "/reset-password?token=" + brutToken;
        return "Bonjour,\n\n"
                + "Une réinitialisation de votre mot de passe a été demandée.\n\n"
                + "Pour définir un nouveau mot de passe, ouvrez le lien suivant "
                + "(valable " + expirationMinutes + " minutes) :\n" + lien + "\n\n"
                + "Si vous n'êtes pas à l'origine de cette demande, ignorez cet e-mail.\n\n"
                + "Cordialement,\nLe service RH";
    }
}