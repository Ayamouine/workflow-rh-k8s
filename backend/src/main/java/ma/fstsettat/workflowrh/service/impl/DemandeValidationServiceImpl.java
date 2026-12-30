package ma.fstsettat.workflowrh.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;

import ma.fstsettat.workflowrh.dto.demande.CreateDemandeDocumentDTO;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.exception.BadRequestException;
import ma.fstsettat.workflowrh.service.DemandeValidationService;

/**
 * Implémentation de la validation des formulaires dynamiques selon le type.
 * Calcul automatique du nombre de jours et génération de l'objet
 * lorsque celui-ci est déterminable sans ambiguïté.
 *
 * Compatibilité : un appel « legacy » (uniquement type + objet + description,
 * sans aucun champ spécifique au type) conserve le comportement historique —
 * cela préserve les anciens clients (ex. application mobile) et les tests
 * existants. Dès qu'un champ spécifique au type est renseigné, la validation
 * stricte du formulaire dynamique s'applique.
 */
@Service
public class DemandeValidationServiceImpl implements DemandeValidationService {

    private static final java.text.SimpleDateFormat FORMAT_DATE = new java.text.SimpleDateFormat("dd/MM/yyyy");

    @Override
    public void validerEtNormaliser(CreateDemandeDocumentDTO dto) {
        if (dto == null || dto.getTypeDocument() == null) {
            throw new BadRequestException("Le type de demande est obligatoire");
        }

        if (!contientChampsSpecifiques(dto)) {
            if (dto.getObjet() == null || dto.getObjet().isBlank()) {
                throw new BadRequestException("L'objet de la demande est obligatoire");
            }
            return;
        }

        switch (dto.getTypeDocument()) {
            case CONGE_ANNUEL -> validerConges(dto);
            case CONGE_EXCEPTIONNEL -> validerConges(dto);
            case CONGE_MALADIE -> validerConges(dto);
            case ORDRE_MISSION -> validerOrdreMission(dto);
            case AUTORISATION_ABSENCE -> validerAutorisationAbsence(dto);
            case ATTESTATION_TRAVAIL -> validerAttestationTravail(dto);
            case ATTESTATION_SALAIRE -> validerAttestationSalaire(dto);
            case DOCUMENT_ADMINISTRATIF -> validerDocumentAdministratif(dto);
            default -> throw new BadRequestException("Type de demande inconnu : " + dto.getTypeDocument());
        }
    }

    private boolean contientChampsSpecifiques(CreateDemandeDocumentDTO dto) {
        return dto.getDateDebut() != null
                || dto.getDateFin() != null
                || estRenseigne(dto.getMotifConge())
                || dto.getDateAbsence() != null
                || dto.getHeureDebut() != null
                || dto.getHeureFin() != null
                || estRenseigne(dto.getDestination())
                || dto.getDateDepart() != null
                || dto.getDateRetour() != null
                || estRenseigne(dto.getObjetMission())
                || estRenseigne(dto.getMoyenTransport())
                || dto.getNombreExemplaires() != null
                || estRenseigne(dto.getMotifDemande())
                || estRenseigne(dto.getPeriodeConcernee())
                || estRenseigne(dto.getNatureDocument())
                || estRenseigne(dto.getObservation());
    }

    private boolean estRenseigne(String valeur) {
        return valeur != null && !valeur.isBlank();
    }

    private void validerConges(CreateDemandeDocumentDTO dto) {
        if (dto.getDateDebut() == null) {
            throw new BadRequestException("La date de début du congé est obligatoire");
        }
        if (dto.getDateFin() == null) {
            throw new BadRequestException("La date de fin du congé est obligatoire");
        }
        if (dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new BadRequestException("La date de fin doit être postérieure ou égale à la date de début");
        }
        long jours = ChronoUnit.DAYS.between(dto.getDateDebut(), dto.getDateFin()) + 1;
        if (jours < 1) {
            throw new BadRequestException("Le congé doit durer au moins un jour");
        }
        dto.setNombreJours((int) jours);

        if (dto.getTypeDocument() == TypeDocument.CONGE_EXCEPTIONNEL) {
            if (dto.getMotifConge() == null || dto.getMotifConge().isBlank()) {
                throw new BadRequestException("Le motif du congé exceptionnel est obligatoire");
            }
            dto.setMotifConge(dto.getMotifConge().trim());
        }

        String libelle = libelleType(dto.getTypeDocument());
        dto.setObjet("Demande de " + libelle + " du " + formaterDate(dto.getDateDebut())
                + " au " + formaterDate(dto.getDateFin()));
    }

    private void validerOrdreMission(CreateDemandeDocumentDTO dto) {
        if (dto.getDestination() == null || dto.getDestination().isBlank()) {
            throw new BadRequestException("La destination de la mission est obligatoire");
        }
        if (dto.getDateDepart() == null) {
            throw new BadRequestException("La date de départ est obligatoire");
        }
        if (dto.getDateRetour() == null) {
            throw new BadRequestException("La date de retour est obligatoire");
        }
        if (dto.getDateRetour().isBefore(dto.getDateDepart())) {
            throw new BadRequestException("La date de retour doit être postérieure ou égale à la date de départ");
        }
        if (dto.getObjetMission() == null || dto.getObjetMission().isBlank()) {
            throw new BadRequestException("L'objet de la mission est obligatoire");
        }
        dto.setDestination(dto.getDestination().trim());
        dto.setObjetMission(dto.getObjetMission().trim());
        if (dto.getMoyenTransport() != null) {
            dto.setMoyenTransport(dto.getMoyenTransport().trim());
        }
        dto.setObjet("Ordre de mission — " + dto.getDestination() + " — "
                + formaterDate(dto.getDateDepart()) + " au " + formaterDate(dto.getDateRetour()));
    }

    private void validerAutorisationAbsence(CreateDemandeDocumentDTO dto) {
        if (dto.getDateAbsence() == null) {
            throw new BadRequestException("La date d'absence est obligatoire");
        }
        if (dto.getHeureDebut() == null) {
            throw new BadRequestException("L'heure de début est obligatoire");
        }
        if (dto.getHeureFin() == null) {
            throw new BadRequestException("L'heure de fin est obligatoire");
        }
        if (!dto.getHeureFin().isAfter(dto.getHeureDebut())) {
            throw new BadRequestException("L'heure de fin doit être postérieure à l'heure de début");
        }
        if (dto.getMotifDemande() == null || dto.getMotifDemande().isBlank()) {
            throw new BadRequestException("Le motif de l'absence est obligatoire");
        }
        dto.setMotifDemande(dto.getMotifDemande().trim());
        dto.setObjet("Autorisation d'absence du " + formaterDate(dto.getDateAbsence())
                + " de " + formaterHeure(dto.getHeureDebut()) + " à " + formaterHeure(dto.getHeureFin()));
    }

    private void validerAttestationTravail(CreateDemandeDocumentDTO dto) {
        if (dto.getMotifDemande() == null || dto.getMotifDemande().isBlank()) {
            throw new BadRequestException("Le motif de la demande est obligatoire");
        }
        if (dto.getNombreExemplaires() == null || dto.getNombreExemplaires() < 1) {
            dto.setNombreExemplaires(1);
        }
        dto.setMotifDemande(dto.getMotifDemande().trim());
        dto.setObjet("Demande d'attestation de travail — « " + dto.getMotifDemande() + " »");
    }

    private void validerAttestationSalaire(CreateDemandeDocumentDTO dto) {
        if (dto.getMotifDemande() == null || dto.getMotifDemande().isBlank()) {
            throw new BadRequestException("Le motif de la demande est obligatoire");
        }
        if (dto.getNombreExemplaires() == null || dto.getNombreExemplaires() < 1) {
            dto.setNombreExemplaires(1);
        }
        dto.setMotifDemande(dto.getMotifDemande().trim());
        dto.setObjet("Demande d'attestation de salaire — « " + dto.getMotifDemande() + " »");
    }

    private void validerDocumentAdministratif(CreateDemandeDocumentDTO dto) {
        if (dto.getNatureDocument() == null || dto.getNatureDocument().isBlank()) {
            throw new BadRequestException("La nature du document demandé est obligatoire");
        }
        if (dto.getObjet() == null || dto.getObjet().isBlank()) {
            throw new BadRequestException("L'objet de la demande est obligatoire");
        }
        dto.setNatureDocument(dto.getNatureDocument().trim());
        dto.setObjet(dto.getObjet().trim());
    }

    private String formaterDate(LocalDate date) {
        return FORMAT_DATE.format(java.sql.Date.valueOf(date));
    }

    private String formaterHeure(LocalTime heure) {
        return heure.format(java.time.format.DateTimeFormatter.ofPattern("HH'h' mm"));
    }

    private String libelleType(TypeDocument type) {
        return switch (type) {
            case CONGE_ANNUEL -> "congé annuel";
            case CONGE_EXCEPTIONNEL -> "congé exceptionnel";
            case CONGE_MALADIE -> "congé maladie";
            default -> type.name().toLowerCase();
        };
    }
}