package ma.fstsettat.workflowrh.dto.statistique;

import java.util.Map;
import ma.fstsettat.workflowrh.enums.TypeDocument;

/**
 * Statistiques calculées côté backend (F5), adaptées au rôle appelant :
 * un EMPLOYE voit uniquement ses propres demandes.
 */
public class StatistiquesDTO {

    private long total;
    private long enAttente;
    private long enCoursTraitement;
    private long modificationDemandee;
    private long validees;
    private long rejetees;
    private long annulees;
    private long documentsDisponibles;
    private long aTraiterPourMonRole;
    private Map<TypeDocument, Long> parType;
    /** FN18 - Délai moyen de traitement (en heures) des demandes finalisées. 0 si aucune. */
    private double delaiMoyenTraitementHeures;
    /** FN18 - Taux de validation (%) sur l'ensemble des demandes finalisées. 0 si aucune. */
    private double tauxValidation;

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getEnAttente() {
        return enAttente;
    }

    public void setEnAttente(long enAttente) {
        this.enAttente = enAttente;
    }

    public long getEnCoursTraitement() {
        return enCoursTraitement;
    }

    public void setEnCoursTraitement(long enCoursTraitement) {
        this.enCoursTraitement = enCoursTraitement;
    }

    public long getModificationDemandee() {
        return modificationDemandee;
    }

    public void setModificationDemandee(long modificationDemandee) {
        this.modificationDemandee = modificationDemandee;
    }

    public long getValidees() {
        return validees;
    }

    public void setValidees(long validees) {
        this.validees = validees;
    }

    public long getRejetees() {
        return rejetees;
    }

    public void setRejetees(long rejetees) {
        this.rejetees = rejetees;
    }

    public long getAnnulees() {
        return annulees;
    }

    public void setAnnulees(long annulees) {
        this.annulees = annulees;
    }

    public long getDocumentsDisponibles() {
        return documentsDisponibles;
    }

    public void setDocumentsDisponibles(long documentsDisponibles) {
        this.documentsDisponibles = documentsDisponibles;
    }

    public long getATraiterPourMonRole() {
        return aTraiterPourMonRole;
    }

    public void setATraiterPourMonRole(long aTraiterPourMonRole) {
        this.aTraiterPourMonRole = aTraiterPourMonRole;
    }

    public Map<TypeDocument, Long> getParType() {
        return parType;
    }

    public void setParType(Map<TypeDocument, Long> parType) {
        this.parType = parType;
    }

    public double getDelaiMoyenTraitementHeures() {
        return delaiMoyenTraitementHeures;
    }

    public void setDelaiMoyenTraitementHeures(double delaiMoyenTraitementHeures) {
        this.delaiMoyenTraitementHeures = delaiMoyenTraitementHeures;
    }

    public double getTauxValidation() {
        return tauxValidation;
    }

    public void setTauxValidation(double tauxValidation) {
        this.tauxValidation = tauxValidation;
    }
}