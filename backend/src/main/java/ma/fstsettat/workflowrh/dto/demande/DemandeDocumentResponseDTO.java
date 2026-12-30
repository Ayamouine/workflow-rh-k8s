package ma.fstsettat.workflowrh.dto.demande;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import ma.fstsettat.workflowrh.enums.TypeDocument;

public class DemandeDocumentResponseDTO {

    private Long id;
    private String typeDocument;
    private String objet;
    private String description;
    private String statut;
    private String motifRejet;
    private String commentaireTraitement;
    private String commentaireModification;
    private String documentUrl;
    private String nomFichierDocument;
    private Long tailleDocument;
    private java.time.LocalDateTime dateDepotDocument;
    private Integer etapeCourante;
    private String roleAttendu;
    private Long demandeurId;
    private String demandeurEmail;
    private String demandeurNomComplet;
    private Long traiteParId;
    private String traiteParEmail;
    private Long signeParId;
    private String signeParEmail;
    private String signeParNomComplet;
    private String signeParRole;
    private LocalDateTime signeLe;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime submittedAt;
    private LocalDateTime processedAt;

    // Metadata type-specific
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer nombreJours;
    private String motifConge;
    private LocalDate dateAbsence;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String destination;
    private LocalDate dateDepart;
    private LocalDate dateRetour;
    private String objetMission;
    private String moyenTransport;
    private Integer nombreExemplaires;
    private String motifDemande;
    private String periodeConcernee;
    private String natureDocument;
    private String observation;

    // Nombre de pièces justificatives
    private int nombrePieces;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTypeDocument() {
        return typeDocument;
    }

    public void setTypeDocument(String typeDocument) {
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

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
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

    public String getNomFichierDocument() {
        return nomFichierDocument;
    }

    public void setNomFichierDocument(String nomFichierDocument) {
        this.nomFichierDocument = nomFichierDocument;
    }

    public Long getTailleDocument() {
        return tailleDocument;
    }

    public void setTailleDocument(Long tailleDocument) {
        this.tailleDocument = tailleDocument;
    }

    public java.time.LocalDateTime getDateDepotDocument() {
        return dateDepotDocument;
    }

    public void setDateDepotDocument(java.time.LocalDateTime dateDepotDocument) {
        this.dateDepotDocument = dateDepotDocument;
    }

    public Integer getEtapeCourante() {
        return etapeCourante;
    }

    public void setEtapeCourante(Integer etapeCourante) {
        this.etapeCourante = etapeCourante;
    }

    public String getRoleAttendu() {
        return roleAttendu;
    }

    public void setRoleAttendu(String roleAttendu) {
        this.roleAttendu = roleAttendu;
    }

    public Long getDemandeurId() {
        return demandeurId;
    }

    public void setDemandeurId(Long demandeurId) {
        this.demandeurId = demandeurId;
    }

    public String getDemandeurEmail() {
        return demandeurEmail;
    }

    public void setDemandeurEmail(String demandeurEmail) {
        this.demandeurEmail = demandeurEmail;
    }

    public String getDemandeurNomComplet() {
        return demandeurNomComplet;
    }

    public void setDemandeurNomComplet(String demandeurNomComplet) {
        this.demandeurNomComplet = demandeurNomComplet;
    }

    public Long getTraiteParId() {
        return traiteParId;
    }

    public void setTraiteParId(Long traiteParId) {
        this.traiteParId = traiteParId;
    }

    public String getTraiteParEmail() {
        return traiteParEmail;
    }

    public void setTraiteParEmail(String traiteParEmail) {
        this.traiteParEmail = traiteParEmail;
    }

    public Long getSigneParId() {
        return signeParId;
    }

    public void setSigneParId(Long signeParId) {
        this.signeParId = signeParId;
    }

    public String getSigneParEmail() {
        return signeParEmail;
    }

    public void setSigneParEmail(String signeParEmail) {
        this.signeParEmail = signeParEmail;
    }

    public String getSigneParNomComplet() {
        return signeParNomComplet;
    }

    public void setSigneParNomComplet(String signeParNomComplet) {
        this.signeParNomComplet = signeParNomComplet;
    }

    public String getSigneParRole() {
        return signeParRole;
    }

    public void setSigneParRole(String signeParRole) {
        this.signeParRole = signeParRole;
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

    // Metadata getters/setters
    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Integer getNombreJours() {
        return nombreJours;
    }

    public void setNombreJours(Integer nombreJours) {
        this.nombreJours = nombreJours;
    }

    public String getMotifConge() {
        return motifConge;
    }

    public void setMotifConge(String motifConge) {
        this.motifConge = motifConge;
    }

    public LocalDate getDateAbsence() {
        return dateAbsence;
    }

    public void setDateAbsence(LocalDate dateAbsence) {
        this.dateAbsence = dateAbsence;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(LocalDate dateDepart) {
        this.dateDepart = dateDepart;
    }

    public LocalDate getDateRetour() {
        return dateRetour;
    }

    public void setDateRetour(LocalDate dateRetour) {
        this.dateRetour = dateRetour;
    }

    public String getObjetMission() {
        return objetMission;
    }

    public void setObjetMission(String objetMission) {
        this.objetMission = objetMission;
    }

    public String getMoyenTransport() {
        return moyenTransport;
    }

    public void setMoyenTransport(String moyenTransport) {
        this.moyenTransport = moyenTransport;
    }

    public Integer getNombreExemplaires() {
        return nombreExemplaires;
    }

    public void setNombreExemplaires(Integer nombreExemplaires) {
        this.nombreExemplaires = nombreExemplaires;
    }

    public String getMotifDemande() {
        return motifDemande;
    }

    public void setMotifDemande(String motifDemande) {
        this.motifDemande = motifDemande;
    }

    public String getPeriodeConcernee() {
        return periodeConcernee;
    }

    public void setPeriodeConcernee(String periodeConcernee) {
        this.periodeConcernee = periodeConcernee;
    }

    public String getNatureDocument() {
        return natureDocument;
    }

    public void setNatureDocument(String natureDocument) {
        this.natureDocument = natureDocument;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public int getNombrePieces() {
        return nombrePieces;
    }

    public void setNombrePieces(int nombrePieces) {
        this.nombrePieces = nombrePieces;
    }
}
