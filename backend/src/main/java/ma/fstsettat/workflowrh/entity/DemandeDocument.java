package ma.fstsettat.workflowrh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;

@Entity
@Table(name = "demandes_documents")
public class DemandeDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TypeDocument typeDocument;

    @Column(nullable = false, length = 150)
    private String objet;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StatutDemandeDocument statut = StatutDemandeDocument.EN_ATTENTE;

    @Column(length = 1000)
    private String motifRejet;

    @Column(length = 1000)
    private String commentaireTraitement;

    @Column(length = 1000)
    private String commentaireModification;

    @Column(length = 500)
    private String documentUrl;

    @Column(nullable = false)
    private int etapeCourante = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demandeur_id", nullable = false)
    private User demandeur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "traite_par_id")
    private User traitePar;

    /** FN23 - Agent ayant apposé le cachet numérique (null = document non cacheté). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "signe_par_id")
    private User signePar;

    /** FN23 - Date d'apposition du cachet numérique (null = document non cacheté). */
    private LocalDateTime signeLe;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    private LocalDateTime processedAt;

    /** FN16 - Dernier rappel automatique envoyé pour cette demande (null = jamais). */
    private LocalDateTime dernierRappel;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.submittedAt = now;
        if (this.statut == null) {
            this.statut = StatutDemandeDocument.EN_ATTENTE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TypeDocument getTypeDocument() {
        return typeDocument;
    }

    public void setTypeDocument(TypeDocument typeDocument) {
        this.typeDocument = typeDocument;
    }

    public String getObjet() {
        return objet;
    }

    public void setObjet(String objet) {
        this.objet = objet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public StatutDemandeDocument getStatut() {
        return statut;
    }

    public void setStatut(StatutDemandeDocument statut) {
        this.statut = statut;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public void setMotifRejet(String motifRejet) {
        this.motifRejet = motifRejet;
    }

    public String getCommentaireTraitement() {
        return commentaireTraitement;
    }

    public void setCommentaireTraitement(String commentaireTraitement) {
        this.commentaireTraitement = commentaireTraitement;
    }

    public String getCommentaireModification() {
        return commentaireModification;
    }

    public void setCommentaireModification(String commentaireModification) {
        this.commentaireModification = commentaireModification;
    }

    public String getDocumentUrl() {
        return documentUrl;
    }

    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }

    public int getEtapeCourante() {
        return etapeCourante;
    }

    public void setEtapeCourante(int etapeCourante) {
        this.etapeCourante = etapeCourante;
    }

    public User getDemandeur() {
        return demandeur;
    }

    public void setDemandeur(User demandeur) {
        this.demandeur = demandeur;
    }

    public User getTraitePar() {
        return traitePar;
    }

    public void setTraitePar(User traitePar) {
        this.traitePar = traitePar;
    }

    public User getSignePar() {
        return signePar;
    }

    public void setSignePar(User signePar) {
        this.signePar = signePar;
    }

    public LocalDateTime getSigneLe() {
        return signeLe;
    }

    public void setSigneLe(LocalDateTime signeLe) {
        this.signeLe = signeLe;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public LocalDateTime getDernierRappel() {
        return dernierRappel;
    }

    public void setDernierRappel(LocalDateTime dernierRappel) {
        this.dernierRappel = dernierRappel;
    }
}
