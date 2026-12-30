import type { TypeDocument } from '@/types/demandes'
import { TYPE_DOCUMENT_OPTIONS } from '@/utils/referenceData'

export type ChampKind = 'date' | 'time' | 'number' | 'text' | 'textarea' | 'select'

export interface ChampConfig {
  name: string
  label: string
  kind: ChampKind
  required?: boolean
  helper?: string
  helpTitle?: string
  readOnlyInEdit?: boolean
  min?: number
  max?: number
  options?: Array<{ value: string; label: string }>
}

/**
 * Configuration des formulaires dynamiques : champspar type de demande.
 * Le libellé unique de chaque champ s'affiche dans l'étape « Détails » ainsi
 * que dans le résumé avant validation.
 */
export const CHAMPS_PAR_TYPE: Record<TypeDocument, ChampConfig[]> = {
  ATTESTATION_TRAVAIL: [
    { name: 'motifDemande', label: 'Motif de la demande', kind: 'textarea', required: true, helper: 'Ex. : ouverture de compte bancaire, dossier de crédit…' },
    { name: 'nombreExemplaires', label: "Nombre d'exemplaires", kind: 'number', required: false, min: 1, max: 10 },
  ],
  ATTESTATION_SALAIRE: [
    { name: 'motifDemande', label: 'Motif de la demande', kind: 'textarea', required: true, helper: 'Ex. : dossier de crédit, bail, visa…' },
    { name: 'nombreExemplaires', label: "Nombre d'exemplaires", kind: 'number', required: false, min: 1, max: 10 },
  ],
  CONGE_ANNUEL: [
    { name: 'dateDebut', label: 'Date de début', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'dateFin', label: 'Date de fin', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'observation', label: 'Commentaire', kind: 'textarea', required: false },
  ],
  CONGE_EXCEPTIONNEL: [
    { name: 'motifConge', label: 'Motif du congé', kind: 'select', required: true, options: [
      { value: 'Mariage', label: 'Mariage' },
      { value: 'Naissance', label: 'Naissance' },
      { value: 'Décès', label: 'Décès' },
      { value: 'Coupure d’eau / électricité', label: 'Coupure d’eau / électricité' },
      { value: 'Déménagement', label: 'Déménagement' },
      { value: 'Autre', label: 'Autre (préciser en commentaire)' },
    ] },
    { name: 'dateDebut', label: 'Date de début', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'dateFin', label: 'Date de fin', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'observation', label: 'Commentaire', kind: 'textarea', required: false },
  ],
  CONGE_MALADIE: [
    { name: 'dateDebut', label: 'Date de début', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'dateFin', label: 'Date de fin', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'observation', label: 'Commentaire', kind: 'textarea', required: false },
  ],
  ORDRE_MISSION: [
    { name: 'destination', label: 'Destination', kind: 'text', required: true },
    { name: 'objetMission', label: 'Objet de la mission', kind: 'text', required: true },
    { name: 'dateDepart', label: 'Date de départ', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'dateRetour', label: 'Date de retour', kind: 'date', required: true, readOnlyInEdit: true },
    { name: 'moyenTransport', label: 'Moyen de transport', kind: 'select', required: false, options: [
      { value: 'Voiture de service', label: 'Voiture de service' },
      { value: 'Voiture personnelle', label: 'Voiture personnelle' },
      { value: 'Train', label: 'Train' },
      { value: 'Avion', label: 'Avion' },
      { value: 'Transport en commun', label: 'Transport en commun' },
    ] },
  ],
  AUTORISATION_ABSENCE: [
    { name: 'dateAbsence', label: "Date d'absence", kind: 'date', required: true },
    { name: 'heureDebut', label: 'Heure de début', kind: 'time', required: true },
    { name: 'heureFin', label: 'Heure de fin', kind: 'time', required: true },
    { name: 'motifDemande', label: 'Motif de l’absence', kind: 'textarea', required: true },
    { name: 'periodeConcernee', label: 'Période concernée', kind: 'select', required: false, options: [
      { value: 'MATIN', label: 'Matinée' },
      { value: 'APRES_MIDI', label: 'Après-midi' },
    ] },
  ],
  DOCUMENT_ADMINISTRATIF: [
    { name: 'natureDocument', label: 'Nature du document demandé', kind: 'text', required: true, helper: 'Ex. : copie certifiée du diplôme, relevé de carrière…' },
    { name: 'objet', label: 'Motif / description de la demande', kind: 'textarea', required: true, helper: 'Pourquoi ce document est-il nécessaire ?' },
    { name: 'nombreExemplaires', label: "Nombre d'exemplaires", kind: 'number', required: false, min: 1, max: 10 },
  ],
}

/**
 * Résumé court de la demande, affiché dans l'étape de sélection du type.
 */
export const AIDE_PAR_TYPE: Record<TypeDocument, string> = Object.fromEntries(
  TYPE_DOCUMENT_OPTIONS.map((option) => [
    option.value,
    {
      ATTESTATION_TRAVAIL: 'Document justifiant votre emploi.',
      ATTESTATION_SALAIRE: 'Document justifiant votre rémunération.',
      CONGE_ANNUEL: 'Demande de congé annuel avec dates souhaitées.',
      CONGE_EXCEPTIONNEL: 'Congé pour évènement familial (mariage, naissance…).',
      CONGE_MALADIE: 'Congé pour raison de santé. Certificat médical PDF obligatoire.',
      ORDRE_MISSION: 'Déplacement professionnel avec destination et dates.',
      AUTORISATION_ABSENCE: "Sortie temporaire le jour même (heures précises).",
      DOCUMENT_ADMINISTRATIF: 'Copie d’un document administratif (diplôme, attestation…).',
    }[option.value as TypeDocument],
  ]),
) as Record<TypeDocument, string>

export const TYPE_LABELS: Record<TypeDocument, string> = Object.fromEntries(
  TYPE_DOCUMENT_OPTIONS.map((option) => [option.value, option.label]),
) as Record<TypeDocument, string>

export const formaterDate = (value?: string): string => {
  if (!value) {
    return ''
  }
  const [yyyy, mm, dd] = value.split('-')
  if (!yyyy || !mm || !dd) {
    return value
  }
  return `${dd}/${mm}/${yyyy}`
}

export const formaterHeure = (value?: string): string => {
  if (!value) {
    return ''
  }
  const [hh, mm] = value.split(':')
  return `${hh}h ${mm}`
}

/**
 * Génère l'objet automatique identique à celui calculé côté backend, pour
 * l'aperçu dans le résumé.
 */
export const genererObjetAutomatique = (
  typeDocument: TypeDocument,
  values: Record<string, string | number | undefined>,
): string => {
  const texte = (valeur: string | number | undefined) => (valeur === undefined || valeur === '' ? '' : String(valeur))
  switch (typeDocument) {
    case 'CONGE_ANNUEL':
      return `Demande de congé annuel du ${formaterDate(texte(values.dateDebut))} au ${formaterDate(texte(values.dateFin))}`
    case 'CONGE_EXCEPTIONNEL':
      return texte(values.motifConge)
        ? `Demande de congé exceptionnel (${texte(values.motifConge)}) du ${formaterDate(texte(values.dateDebut))} au ${formaterDate(texte(values.dateFin))}`
        : `Demande de congé exceptionnel du ${formaterDate(texte(values.dateDebut))} au ${formaterDate(texte(values.dateFin))}`
    case 'CONGE_MALADIE':
      return `Demande de congé maladie du ${formaterDate(texte(values.dateDebut))} au ${formaterDate(texte(values.dateFin))}`
    case 'ORDRE_MISSION':
      return texte(values.destination)
        ? `Ordre de mission — ${texte(values.destination)} — ${formaterDate(texte(values.dateDepart))} au ${formaterDate(texte(values.dateRetour))}`
        : 'Ordre de mission'
    case 'AUTORISATION_ABSENCE':
      return texte(values.dateAbsence)
        ? `Autorisation d'absence du ${formaterDate(texte(values.dateAbsence))} de ${formaterHeure(texte(values.heureDebut))} à ${formaterHeure(texte(values.heureFin))}`
        : "Autorisation d'absence"
    case 'ATTESTATION_TRAVAIL':
      return texte(values.motifDemande)
        ? `Demande d'attestation de travail — « ${texte(values.motifDemande)} »`
        : "Demande d'attestation de travail"
    case 'ATTESTATION_SALAIRE':
      return texte(values.motifDemande)
        ? `Demande d'attestation de salaire — « ${texte(values.motifDemande)} »`
        : "Demande d'attestation de salaire"
    default:
      return texte(values.objet)
  }
}

export const piecesRequises = (typeDocument: TypeDocument): boolean => typeDocument === 'CONGE_MALADIE'