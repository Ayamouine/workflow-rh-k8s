package ma.fstsettat.workflowrh.dto.demande;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.fstsettat.workflowrh.enums.TypeDocument;

public class CreateDemandeDocumentDTO {

    @NotNull
    private TypeDocument typeDocument;

    @Size(min = 3, max = 150)
    private String objet;

    @Size(max = 1000)
    private String description;

    // Congé annuel / Congé exceptionnel / Congé maladie
    private LocalDate dateDebut;
    private LocalDate dateFin;
    @Min(1)
    private Integer nombreJours;

    // Congé exceptionnel
    @Size(max = 200)
    private String motifConge;

    // Autorisation d'absence
    private LocalDate dateAbsence;
    private LocalTime heureDebut;
    private LocalTime heureFin;

    // Ordre de mission
    @Size(max = 200)
    private String destination;
    private LocalDate dateDepart;
    private LocalDate dateRetour;
    @Size(max = 300)
    private String objetMission;
    @Size(max = 100)
    private String moyenTransport;

    // Attestation travail / salaire
    @Min(1)
    @Max(10)
    private Integer nombreExemplaires;
    @Size(max = 300)
    private String motifDemande;
    @Size(max = 200)
    private String periodeConcernee;

    // Document administratif
    @Size(max = 200)
    private String natureDocument;

    // Observation commune
    @Size(max = 1000)
    private String observation;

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
}
