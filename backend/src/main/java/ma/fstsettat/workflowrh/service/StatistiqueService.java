package ma.fstsettat.workflowrh.service;

import ma.fstsettat.workflowrh.dto.statistique.StatistiquesDTO;

/**
 * Statistiques du dashboard (F5), calculées côté backend.
 */
public interface StatistiqueService {

    /**
     * Calcule les statistiques pour l'utilisateur connecté : un EMPLOYE ne
     * voit que ses demandes, les rôles privilégiés voient les agrégats globaux
     * ainsi que les demandes en attente de leur rôle dans le circuit.
     */
    StatistiquesDTO calculer(String requesterEmail);
}