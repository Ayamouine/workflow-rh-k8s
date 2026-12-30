package ma.fstsettat.workflowrh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * FN07 - Pièce justificative associée à une demande.
 * Plusieurs pièces peuvent être liées à une même demande (une par ligne).
 * Le contenu binaire est stocké sur disque via {@code FileStorageService} ;
 * seule la description du fichier est persistée en base.
 *
 * Attention : distinct du document RH final généré/déposé via FN22/FN12
 * ({@link DocumentMetadonnee}, relation OneToOne).
 */
@Entity
@Table(name = "pieces_justificatives")
public class PieceJustificative {

    private static final int MAX_NOM = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_NOM)
    private String nomOriginal;

    @Column(nullable = false, length = MAX_NOM, unique = true)
    private String nomInterne;

    @Column(nullable = false, length = 100)
    private String typeMime;

    @Column(nullable = false)
    private long tailleOctets;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateDepot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private DemandeDocument demande;

    @PrePersist
    protected void onCreate() {
        this.dateDepot = LocalDateTime.now();
    }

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

    public String getNomInterne() {
        return nomInterne;
    }

    public void setNomInterne(String nomInterne) {
        this.nomInterne = nomInterne;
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

    public DemandeDocument getDemande() {
        return demande;
    }

    public void setDemande(DemandeDocument demande) {
        this.demande = demande;
    }
}