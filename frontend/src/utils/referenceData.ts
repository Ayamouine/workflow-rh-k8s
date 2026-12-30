import type { RoleName } from '@/types/auth'
import type { ActionHistorique, StatutDemandeDocument, TypeDocument } from '@/types/demandes'

export const ROLE_LABELS: Record<RoleName, string> = {
  ADMIN: 'Administrateur',
  EMPLOYE: 'Employé',
  CHEF_SERVICE: 'Chef de service',
  RH: 'Ressources humaines',
  DIRECTION: 'Direction',
}

export const TYPE_DOCUMENT_OPTIONS: Array<{ value: TypeDocument; label: string }> = [
  { value: 'ATTESTATION_TRAVAIL', label: 'Attestation de travail' },
  { value: 'ATTESTATION_SALAIRE', label: 'Attestation de salaire' },
  { value: 'CONGE_ANNUEL', label: 'Congé annuel' },
  { value: 'CONGE_EXCEPTIONNEL', label: 'Congé exceptionnel' },
  { value: 'CONGE_MALADIE', label: 'Congé maladie' },
  { value: 'ORDRE_MISSION', label: 'Ordre de mission' },
  { value: 'AUTORISATION_ABSENCE', label: "Autorisation d'absence" },
  { value: 'DOCUMENT_ADMINISTRATIF', label: 'Document administratif' },
]

export const STATUT_LABELS: Record<StatutDemandeDocument, string> = {
  EN_ATTENTE: 'En attente',
  EN_COURS_TRAITEMENT: 'En cours de traitement',
  MODIFICATION_DEMANDEE: 'Modification demandée',
  VALIDEE: 'Validée',
  REJETEE: 'Rejetée',
  DOCUMENT_DISPONIBLE: 'Document disponible',
  ANNULEE: 'Annulée',
}

export const STATUT_COLOR: Record<StatutDemandeDocument, 'default' | 'warning' | 'info' | 'success' | 'error' | 'secondary'> = {
  EN_ATTENTE: 'warning',
  EN_COURS_TRAITEMENT: 'info',
  MODIFICATION_DEMANDEE: 'secondary',
  VALIDEE: 'success',
  REJETEE: 'error',
  DOCUMENT_DISPONIBLE: 'success',
  ANNULEE: 'default',
}

export const ACTION_HISTORIQUE_LABELS: Record<ActionHistorique, string> = {
  CREATION: 'Création de la demande',
  MODIFICATION_DEMANDE: 'Modification de la demande',
  PRISE_EN_CHARGE: 'Prise en charge',
  DEMANDE_MODIFICATION: 'Modification demandée',
  VALIDATION: 'Validation',
  REJET: 'Rejet',
  ANNULATION: 'Annulation',
  DEPOT_DOCUMENT: 'Dépôt du document final',
  PIECE_JUSTIFICATIVE: 'Pièce justificative',
  SIGNATURE: 'Signature / cachet numérique',
}

export const FINAL_DEMANDE_STATUSES: StatutDemandeDocument[] = ['REJETEE', 'DOCUMENT_DISPONIBLE', 'ANNULEE']

/**
 * Variables de gabarit acceptées dans le contenu d'un modèle de document
 * et substituées lors de la génération PDF.
 */
export const VARIABLES_MODELE: Array<{ token: string; label: string }> = [
  { token: '{{demandeur_prenom}}', label: 'Prénom du demandeur' },
  { token: '{{demandeur_nom}}', label: 'Nom du demandeur' },
  { token: '{{demandeur_nom_complet}}', label: 'Nom et prénom complets' },
  { token: '{{demandeur_email}}', label: 'E-mail du demandeur' },
  { token: '{{reference_demande}}', label: 'Référence de la demande (DEM-STT-…)' },
  { token: '{{date_demande}}', label: 'Date de la demande (JJ/MM/AAAA)' },
  { token: '{{date_demande_longue}}', label: 'Date de la demande en toutes lettres' },
  { token: '{{date_generation}}', label: 'Date de génération du document (JJ/MM/AAAA)' },
  { token: '{{date_generation_longue}}', label: 'Date de génération en toutes lettres' },
  { token: '{{objet_demande}}', label: 'Objet de la demande' },
  { token: '{{description_demande}}', label: 'Description de la demande' },
  { token: '{{type_document}}', label: 'Type de document' },
  { token: '{{statut_demande}}', label: 'Statut de la demande' },
  { token: '{{service_demande}}', label: 'Service émetteur du document' },
  { token: '{{signataire_fonction}}', label: 'Fonction du signataire final du circuit' },
  { token: '{{date_debut}}', label: 'Date de début (JJ/MM/AAAA)' },
  { token: '{{date_fin}}', label: 'Date de fin (JJ/MM/AAAA)' },
  { token: '{{nombre_jours}}', label: 'Nombre de jours' },
  { token: '{{motif_conge}}', label: 'Motif du congé / absence' },
  { token: '{{date_absence}}', label: 'Date d\'absence (JJ/MM/AAAA)' },
  { token: '{{heure_debut}}', label: 'Heure de début (HH:mm)' },
  { token: '{{heure_fin}}', label: 'Heure de fin (HH:mm)' },
  { token: '{{destination}}', label: 'Destination de la mission' },
  { token: '{{date_depart}}', label: 'Date de départ (JJ/MM/AAAA)' },
  { token: '{{date_retour}}', label: 'Date de retour (JJ/MM/AAAA)' },
  { token: '{{objet_mission}}', label: 'Objet de la mission' },
  { token: '{{moyen_transport}}', label: 'Moyen de transport' },
  { token: '{{nombre_exemplaires}}', label: 'Nombre d\'exemplaires' },
  { token: '{{motif_demande}}', label: 'Motif de la demande' },
  { token: '{{periode_concernee}}', label: 'Période concernée' },
  { token: '{{nature_document}}', label: 'Nature du document' },
  { token: '{{observation}}', label: 'Observation' },
  { token: '{{periode_conge}}', label: 'Période de congé (du … au …)' },
  { token: '{{duree_jours}}', label: 'Durée en jours' },
  { token: '{{duree_mission}}', label: 'Durée de la mission' },
  { token: '{{annee_concernee}}', label: 'Année concernée' },
]

export const hasRole = (role?: RoleName | null, allowed: RoleName[] = []) => Boolean(role && allowed.includes(role))

export const isFinalDemande = (status?: StatutDemandeDocument | null) =>
  Boolean(status && FINAL_DEMANDE_STATUSES.includes(status))

/**
 * Le demandeur (EMPLOYE) ne peut modifier sa demande que tant qu'elle est à
 * l'étape initiale du circuit (EN_ATTENTE, aucune prise en charge) ou lorsqu'une
 * modification lui a été demandée (MODIFICATION_DEMANDEE).
 */
export const isEditableParDemandeur = (statut: StatutDemandeDocument, etapeCourante?: number) =>
  statut === 'MODIFICATION_DEMANDEE' || (statut === 'EN_ATTENTE' && (etapeCourante ?? 0) === 0)
