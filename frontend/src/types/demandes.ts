import type { RoleName } from './auth'

export type TypeDocument =
  | 'ATTESTATION_TRAVAIL'
  | 'ATTESTATION_SALAIRE'
  | 'CONGE_ANNUEL'
  | 'CONGE_EXCEPTIONNEL'
  | 'CONGE_MALADIE'
  | 'ORDRE_MISSION'
  | 'AUTORISATION_ABSENCE'
  | 'DOCUMENT_ADMINISTRATIF'

export type StatutDemandeDocument = 'EN_ATTENTE' | 'EN_COURS_TRAITEMENT' | 'MODIFICATION_DEMANDEE' | 'VALIDEE' | 'REJETEE' | 'DOCUMENT_DISPONIBLE' | 'ANNULEE'

export interface CreateDemandeDocumentDTO {
  typeDocument: TypeDocument
  objet?: string
  description?: string
  dateDebut?: string
  dateFin?: string
  motifConge?: string
  dateAbsence?: string
  heureDebut?: string
  heureFin?: string
  destination?: string
  dateDepart?: string
  dateRetour?: string
  objetMission?: string
  moyenTransport?: string
  nombreExemplaires?: number
  motifDemande?: string
  periodeConcernee?: string
  natureDocument?: string
  observation?: string
}

export interface UpdateDemandeDocumentDTO {
  objet: string
  description?: string
  motifConge?: string
  dateAbsence?: string
  heureDebut?: string
  heureFin?: string
  destination?: string
  objetMission?: string
  moyenTransport?: string
  nombreExemplaires?: number
  motifDemande?: string
  periodeConcernee?: string
  natureDocument?: string
  observation?: string
}

export interface TraiterDemandeDocumentDTO {
  commentaire?: string
}

export interface DemanderModificationDTO {
  commentaireModification: string
}

export interface RejeterDemandeDocumentDTO {
  motifRejet: string
}

export interface DocumentDisponibleDTO {
  documentUrl: string
}

export interface DemandeDocumentResponseDTO {
  id: number
  typeDocument: TypeDocument
  objet: string
  description?: string | null
  statut: StatutDemandeDocument
  motifRejet?: string | null
  commentaireTraitement?: string | null
  commentaireModification?: string | null
  documentUrl?: string | null
  nomFichierDocument?: string | null
  tailleDocument?: number | null
  dateDepotDocument?: string | null
  demandeurId: number
  demandeurEmail: string
  demandeurNomComplet: string
  traiteParId?: number | null
  traiteParEmail?: string | null
  signeParId?: number | null
  signeParEmail?: string | null
  signeParNomComplet?: string | null
  signeParRole?: RoleName | null
  signeLe?: string | null
  etapeCourante?: number
  roleAttendu?: RoleName | null
  createdAt: string
  updatedAt: string
  submittedAt: string
  processedAt?: string | null
  dateDebut?: string | null
  dateFin?: string | null
  nombreJours?: number | null
  motifConge?: string | null
  dateAbsence?: string | null
  heureDebut?: string | null
  heureFin?: string | null
  destination?: string | null
  dateDepart?: string | null
  dateRetour?: string | null
  objetMission?: string | null
  moyenTransport?: string | null
  nombreExemplaires?: number | null
  motifDemande?: string | null
  periodeConcernee?: string | null
  natureDocument?: string | null
  observation?: string | null
  nombrePieces?: number
}

export type ActionHistorique = 'CREATION' | 'MODIFICATION_DEMANDE' | 'PRISE_EN_CHARGE' | 'DEMANDE_MODIFICATION' | 'VALIDATION' | 'REJET' | 'ANNULATION' | 'DEPOT_DOCUMENT' | 'PIECE_JUSTIFICATIVE' | 'SIGNATURE'

export interface HistoriqueDemandeResponseDTO {
  id: number
  demandeId: number
  action: ActionHistorique
  acteurId: number
  acteurEmail: string
  acteurNom: string
  ancienStatut?: StatutDemandeDocument | null
  nouveauStatut?: StatutDemandeDocument | null
  etape?: number | null
  commentaire?: string | null
  createdAt: string
}

export interface PieceJustificativeResponseDTO {
  id: number
  nomOriginal: string
  typeMime: string
  tailleOctets: number
  dateDepot: string
}
