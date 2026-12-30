package ma.fstsettat.workflowrh.dto.piece;

import java.time.LocalDateTime;

/**
 * FN07 - Pièce justificative (vue API).
 */
public class PieceJustificativeResponseDTO {

    private Long id;
    private String nomOriginal;
    private String typeMime;
    private long tailleOctets;
    private LocalDateTime dateDepot;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomOriginal() {
        return nomOriginal;
    }

    public void setNomOriginal(String nomOriginal) {
        this.nomOriginal = nomOriginal;
    }

    public String getTypeMime() {
        return typeMime;
    }

    public void setTypeMime(String typeMime) {
        this.typeMime = typeMime;
    }

    public long getTailleOctets() {
        return tailleOctets;
    }

    public void setTailleOctets(long tailleOctets) {
        this.tailleOctets = tailleOctets;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public void setDateDepot(LocalDateTime dateDepot) {
        this.dateDepot = dateDepot;
    }
}