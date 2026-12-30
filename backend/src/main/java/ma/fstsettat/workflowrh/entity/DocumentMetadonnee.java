package ma.fstsettat.workflowrh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Métadonnées du document final associé à une demande.
 * Le contenu binaire est stocké sur le disque (répertoire configurable) ;
 * seule la description du fichier est persistée en base.
 */
@Entity
@Table(name = "document_metadonnees")
public class DocumentMetadonnee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String nomOriginal;

    @Column(nullable = false, length = 500, unique = true)
    private String nomInterne;

    @Column(nullable = false, length = 100)
    private String typeMime;

    @Column(nullable = false)
    private long tailleOctets;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateDepot;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", nullable = false, unique = true)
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