package ma.fstsettat.workflowrh.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import ma.fstsettat.workflowrh.dto.notification.NotificationResponseDTO;

/**
 * FN15 - Diffusion des notifications en temps réel en Server-Sent Events (SSE).
 *
 * Un {@link SseEmitter} est ouvert par utilisateur connecté sur
 * {@code GET /api/notifications/stream}. Dès qu'une notification est créée pour
 * cet utilisateur, elle est poussée immédiatement (événement {@code notification}).
 * Aucune file, aucun broker : simple registre en mémoire, adapté au monolithe.
 */
@Service
public class NotificationSseService {

    /** Durée de vie d'une connexion SSE (5 min avant envoi d'un timeout/libération). */
    private static final long DUREE_CONNEXION_MS = 300_000L;

    private final Map<String, CopyOnWriteArrayList<SseEmitter>> emetteursParEmail =
            new ConcurrentHashMap<>();

    /**
     * Abonne l'utilisateur : retourne un émetteur immédiatement branché sur le flux.
     * Un événement {@code connected} est envoyé pour confirmer la prise de flux.
     */
    public SseEmitter suscrire(String email) {
        SseEmitter emitter = new SseEmitter(DUREE_CONNEXION_MS);
        emetteursParEmail.computeIfAbsent(email, k -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> retirer(email, emitter));
        emitter.onTimeout(() -> retirer(email, emitter));
        emitter.onError(e -> retirer(email, emitter));

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data("{\"connected\":true}"));
        } catch (IOException | IllegalStateException e) {
            retirer(email, emitter);
        }
        return emitter;
    }

    /** Pousse une notification vers tous les flux ouverts de l'utilisateur. */
    public void publier(String email, NotificationResponseDTO notification) {
        List<SseEmitter> emetteurs = emetteursParEmail.get(email);
        if (emetteurs == null || emetteurs.isEmpty()) {
            return;
        }
        for (SseEmitter emitter : emetteurs) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .id(String.valueOf(notification.getId()))
                        .data(notification));
            } catch (IOException | IllegalStateException e) {
                retirer(email, emitter);
            }
        }
    }

    private void retirer(String email, SseEmitter emitter) {
        List<SseEmitter> emetteurs = emetteursParEmail.get(email);
        if (emetteurs != null) {
            emetteurs.remove(emitter);
            if (emetteurs.isEmpty()) {
                emetteursParEmail.remove(email);
            }
        }
        try {
            emitter.complete();
        } catch (Exception ignore) {
            // émetteur déjà terminé par le conteneur ou en erreur
        }
    }
}