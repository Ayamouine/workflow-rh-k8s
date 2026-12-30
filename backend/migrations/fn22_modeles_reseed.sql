-- ============================================================================
-- FN22 - MISE A NIVEAU DE LA BIBLIOTHEQUE DES MODELES DE DOCUMENT (WORKFLOW RH)
-- ============================================================================
-- Base cible : workflow_rh (MySQL / MariaDB - XAMPP local : localhost:3306)
--
-- Objectif
-- --------
-- Porter une base EXISTANTE au meme niveau que la derniere version officielle
-- du catalogue FN22 implementee dans ModeleDocumentInitializer.java :
--   1. insere la zone ===VALIDATIONS=== dans les 6 gabarits "circuit-aware"
--      (CONGE_ANN, CONGE_EXC, CONGE_MAL, ORD_MISS, AUT_ABS, DOC_ADMIN) ;
--   2. neutralise (sans supprimer) l'ancien doublon legacy "ATT_TRAVAIL"
--      (ancien code deprecie seede par une maquette anterieure) ;
--   3. les 8 modeles officiels conservent leurs IDs, relations et permissions.
--
-- Precautions
-- -----------
-- * UPDATE cibles (jamais de DELETE) : l'historique, les demandes et les
--   relations eventuelles ne sont jamais alteres.
-- * Idempotence : les WHERE ne matchent que l'etat "avant migration" ;
--   rejouer le script ne produit aucun effet (pas de doublon).
-- * Contenus personnalises (FN10) : aucun gabarit partant d'un contenu
--   reellement personnalise n'est ecrase ; la zone ===VALIDATIONS=== n'est
--   inseree que la ou la structure officielle "---\n===SIGNATURES===" est
--   encore presente.
--
-- Historique des sauvegardes : voir migrations/backups/
--   sauvegarde_avant_migration_fn22_*.sql  (dump complet de workflow_rh)
--   modele_documents_avant_*.sql           (dump de la table modeles_documents)
-- ============================================================================

USE workflow_rh;

-- ----------------------------------------------------------------------------
-- 1) Zone ===VALIDATIONS=== dans les 6 gabarits circuit-aware
-- ----------------------------------------------------------------------------
UPDATE modeles_documents
SET contenu = REPLACE(contenu, '---\n===SIGNATURES===', '===VALIDATIONS===\n---\n===SIGNATURES==='),
    active  = 1,
    updated_at = NOW()
WHERE code IN ('CONGE_ANN', 'CONGE_EXC', 'CONGE_MAL', 'ORD_MISS', 'AUT_ABS', 'DOC_ADMIN')
  AND active = 1
  AND contenu NOT LIKE '%===VALIDATIONS===%'      -- deja a niveau -> sans effet
  AND contenu LIKE '%---\n===SIGNATURES===%';     -- structure officielle attendue

-- ----------------------------------------------------------------------------
-- 2) Neutralisation (jamais suppression) de l'ancien doublon legacy ATT_TRAVAIL
-- ----------------------------------------------------------------------------
UPDATE modeles_documents
SET active = 0,
    updated_at = NOW()
WHERE code = 'ATT_TRAVAIL'
  AND active = 1;

-- ----------------------------------------------------------------------------
-- 3) Verifications (a relancer apres migration)
-- ----------------------------------------------------------------------------
-- -- Un seul modele actif par type :
-- SELECT type_document, COUNT(*) AS modeles_actifs
-- FROM modeles_documents WHERE active = 1 GROUP BY type_document HAVING COUNT(*) > 1;
--
-- -- Le doublon legacy est desactive :
-- SELECT id, code, active FROM modeles_documents WHERE code = 'ATT_TRAVAIL';
--
-- -- Les 8 modeles officiels, a niveau :
-- SELECT id, code, nom, type_document, active,
--        (contenu LIKE '%===VALIDATIONS===%') AS zone_validations
-- FROM modeles_documents ORDER BY id;