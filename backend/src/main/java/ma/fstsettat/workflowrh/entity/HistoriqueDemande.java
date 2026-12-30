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
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import ma.fstsettat.workflowrh.enums.ActionHistorique;
import ma.fstsettat.workflowrh.enums.StatutDemandeDocument;

/**
 * Trace d'audit d'un événement du workflow (FN12) sur une demande.
 * L'acteur est toujours l'utilisateur authentifié résolu depuis le contexte
 * de sécurité côté serveur — jamais fourni par le client.
 */
@Entity
@Table(name = "historique_demandes")
public class HistoriqueDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id", nullable = false)
    private DemandeDocument demande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ActionHistorique action;

    @Column(nullable = false)
    private Long acteurId;

    @Column(nullable = false, length = 150)
    private String acteurEmail;

    @Column(nullable = false, length = 201)
    private String acteurNom;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private StatutDemandeDocument ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private StatutDemandeDocument nouveauStatut;

    @Column
    private Integer etape;

    @Column(length = 250)
    private String commentaire;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public HistoriqueDemande() {
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DemandeDocument getDemande() {
        return demande;
    }

    public void setDemande(DemandeDocument demande) {
        this.demande = demande;
    }

    public ActionHistorique getAction() {
        return action;
    }

    public void setAction(ActionHistorique action) {
        this.action = action;
    }

    public Long getActeurId() {
        return acteurId;
    }

    public void setActeurId(Long acteurId) {
        this.acteurId = acteurId;
    }

    public String getActeurEmail() {
        return acteurEmail;
    }

    public void setActeurEmail(String acteurEmail) {
        this.acteurEmail = acteurEmail;
    }

    public String getActeurNom() {
        return acteurNom;
    }

    public void setActeurNom(String acteurNom) {
        this.acteurNom = acteurNom;
    }

    public StatutDemandeDocument getAncienStatut() {
        return ancienStatut;
    }

    public void setAncienStatut(StatutDemandeDocument ancienStatut) {
        this.ancienStatut = ancienStatut;
    }

    public StatutDemandeDocument getNouveauStatut() {
        return nouveauStatut;
    }

    public void setNouveauStatut(StatutDemandeDocument nouveauStatut) {
        this.nouveauStatut = nouveauStatut;
    }

    public Integer getEtape() {
        return etape;
    }

    public void setEtape(Integer etape) {
        this.etape = etape;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}