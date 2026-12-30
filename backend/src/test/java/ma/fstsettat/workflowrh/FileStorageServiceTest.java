package ma.fstsettat.workflowrh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import ma.fstsettat.workflowrh.exception.BadRequestException;
import ma.fstsettat.workflowrh.service.FileStorageService;

/**
 * Sécurité du stockage : impossibilité de traverser les répertoires
 * avec ../ ou des séparateurs de chemin, et authentification du contenu
 * via la signature PDF (magic bytes).
 */
public class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void loadPath_refuseLaTraverseeDeRepertoire() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 1024);

        assertThatThrownBy(() -> service.loadPath("../secret.txt")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.loadPath("../../etc/passwd")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.loadPath("sous-dossier/fichier.pdf")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.loadPath("sous-dossier\\fichier.pdf")).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> service.loadPath("a/../../secret.txt")).isInstanceOf(BadRequestException.class);
    }

    @Test
    void loadPath_accepteUnNomInterneValide() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 1024);
        assertThat(service.loadPath("abc123.pdf").getFileName().toString()).isEqualTo("abc123.pdf");
    }

    @Test
    void store_accepteUnVraiPdf() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 1024);
        byte[] pdf = new byte[]{'%', 'P', 'D', 'F', '-', 1, 2, 3};
        MockMultipartFile file = new MockMultipartFile("file", "attestation.pdf", "application/pdf", pdf);
        FileStorageService.StoredFile stored = service.store(file);
        assertThat(stored.nomOriginal()).isEqualTo("attestation.pdf");
        assertThat(stored.typeMime()).isEqualTo("application/pdf");
        assertThat(stored.tailleOctets()).isEqualTo(pdf.length);
    }

    @Test
    void store_refuseUnFichierSansSignaturePdf() {
        FileStorageService service = new FileStorageService(tempDir.toString(), 1024);
        byte[] corps = new byte[]{1, 2, 3, 4, 5, 6};
        MockMultipartFile file = new MockMultipartFile("file", "fake.pdf", "application/pdf", corps);
        assertThatThrownBy(() -> service.store(file)).isInstanceOf(BadRequestException.class);
    }
}