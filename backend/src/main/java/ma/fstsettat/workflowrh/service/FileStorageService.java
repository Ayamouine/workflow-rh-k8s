package ma.fstsettat.workflowrh.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ma.fstsettat.workflowrh.exception.BadRequestException;
import ma.fstsettat.workflowrh.exception.FileStorageException;

/**
 * Stockage des documents finaux sur disque (répertoire configurable via
 * {@code app.file-storage-dir}). Certaines ne stockent que des métadonnées.
 *
 * Noms internes : UUID + extension sûre, afin d'éviter les collisions, les
 * caractères spéciaux et les risques de traversal de répertoire.
 */
@Service
public class FileStorageService {

    private final Path storageDir;
    private final long maxSizeOctets;

    public FileStorageService(@Value("${app.file-storage-dir:./uploads}") String storageDir,
                              @Value("${app.file-storage.max-size:2097152}") long maxSizeOctets) {
        this.storageDir = Paths.get(storageDir).toAbsolutePath().normalize();
        this.maxSizeOctets = maxSizeOctets;
        try {
            Files.createDirectories(this.storageDir);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de créer le répertoire de stockage : " + this.storageDir, e);
        }
    }

    /**
     * Stocke un fichier et retourne ses métadonnées. Effectue les contrôles de
     * sécurité : fichier vide, taille max, type MIME autorisé.
     */
    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide ou absent");
        }
        if (file.getSize() > maxSizeOctets) {
            throw new BadRequestException("Le fichier dépasse la taille maximale autorisée (" + maxSizeOctets + " octets)");
        }
        String contentType = file.getContentType();
        if (contentType == null || !"application/pdf".equalsIgnoreCase(contentType)) {
            throw new BadRequestException("Type de fichier non autorisé (PDF uniquement)");
        }
        if (!estPdf(file)) {
            throw new BadRequestException("Le contenu du fichier n'est pas un PDF valide");
        }

        String original = sanitizeOriginal(file.getOriginalFilename());
        String internal = UUID.randomUUID().toString().replace("-", "") + ".pdf";
        Path target = resolveInternal(internal);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FileStorageException("Erreur lors du stockage du fichier");
        }

        return new StoredFile(internal, original, contentType, file.getSize());
    }

    /**
     * Stocke un PDF généré côté serveur (FN22) à partir de son contenu binaire.
     * Mêmes contrôles de sécurité que {@link #store(MultipartFile)}.
     */
    public StoredFile storeFromBytes(byte[] content, String nomOriginal) {
        if (content == null || content.length == 0) {
            throw new BadRequestException("Le fichier est vide ou absent");
        }
        if (content.length > maxSizeOctets) {
            throw new BadRequestException("Le fichier dépasse la taille maximale autorisée (" + maxSizeOctets + " octets)");
        }
        if (!isPdfContent(content)) {
            throw new BadRequestException("Le contenu généré n'est pas un PDF valide");
        }

        String original = sanitizeOriginal(nomOriginal);
        String internal = UUID.randomUUID().toString().replace("-", "") + ".pdf";
        Path target = resolveInternal(internal);

        try {
            Files.write(target, content);
        } catch (IOException e) {
            throw new FileStorageException("Erreur lors du stockage du fichier");
        }

        return new StoredFile(internal, original, "application/pdf", content.length);
    }

    /**
     * Vérifie le signature de fichier (magic bytes {@code %PDF-}) en amont de
     * toute copie, afin de ne pas faire confiance aveuglément au Content-Type.
     */
    private boolean estPdf(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(5);
            return isAsciiPdfHeader(header);
        } catch (IOException e) {
            throw new FileStorageException("Erreur lors de la lecture du fichier");
        }
    }

    private boolean isPdfContent(byte[] content) {
        if (content == null || content.length < 5) {
            return false;
        }
        return isAsciiPdfHeader(java.util.Arrays.copyOf(content, 5));
    }

    private boolean isAsciiPdfHeader(byte[] header) {
        if (header.length < 5) {
            return false;
        }
        return header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F' && header[4] == '-';
    }

    /**
     * Résout le chemin physique d'un nom interne, en rejetant toute tentative
     * de traversée de répertoire (.., /, \).
     */
    public Path loadPath(String nomInterne) {
        if (nomInterne == null || nomInterne.isBlank()
                || nomInterne.contains("..") || nomInterne.contains("/") || nomInterne.contains("\\")) {
            throw new BadRequestException("Nom de fichier invalide");
        }
        return resolveInternal(nomInterne);
    }

    public void delete(String nomInterne) {
        try {
            Files.deleteIfExists(loadPath(nomInterne));
        } catch (IOException ignored) {
            // Fichier déjà absent ou impossible à supprimer : on ignore.
        }
    }

    private Path resolveInternal(String nomInterne) {
        Path resolved = storageDir.resolve(nomInterne).normalize();
        if (!resolved.startsWith(storageDir)) {
            throw new BadRequestException("Chemin de fichier invalide");
        }
        return resolved;
    }

    private String sanitizeOriginal(String original) {
        if (original == null || original.isBlank()) {
            return "document.pdf";
        }
        String name = original.replace('\\', '/');
        int idx = name.lastIndexOf('/');
        if (idx >= 0) {
            name = name.substring(idx + 1);
        }
        name = name.replaceAll("[\\x00-\\x1f\\x7f]", "").trim();
        if (name.isBlank()) {
            return "document.pdf";
        }
        if (name.length() > 200) {
            name = name.substring(name.length() - 200);
        }
        return name;
    }

    public record StoredFile(String nomInterne, String nomOriginal, String typeMime, long tailleOctets) {}
}