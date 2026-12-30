package ma.fstsettat.workflowrh.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "demande_metadata")
public class DemandeMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id", nullable = false, unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private DemandeDocument demande;

    // Congé annuel / Congé exceptionnel / Congé maladie
    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "nombre_jours")
    private Integer nombreJours;

    // Congé exceptionnel
    @Column(name = "motif_conge", length = 200)
    private String motifConge;

    // Autorisation d'absence
    @Column(name = "date_absence")
    private LocalDate dateAbsence;

    @Column(name = "heure_debut")
    private LocalTime heureDebut;

    @Column(name = "heure_fin")
    private LocalTime heureFin;

    // Ordre de mission
    @Column(name = "destination", length = 200)
    private String destination;

    @Column(name = "date_depart")
    private LocalDate dateDepart;

    @Column(name = "date_retour")
    private LocalDate dateRetour;

    @Column(name = "objet_mission", length = 300)
    private String objetMission;

    @Column(name = "moyen_transport", length = 100)
    private String moyenTransport;

    // Attestation travail / salaire
    @Column(name = "nombre_exemplaires")
    private Integer nombreExemplaires;

    @Column(name = "motif_demande", length = 300)
    private String motifDemande;

    @Column(name = "periode_concernee", length = 200)
    private String periodeConcernee;

    // Document administratif
    @Column(name = "nature_document", length = 200)
    private String natureDocument;

    // Observation commune
    @Column(name = "observation", length = 1000)
    private String observation;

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
