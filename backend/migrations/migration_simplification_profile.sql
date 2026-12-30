-- =====================================================================
-- Migration 2026-09-16 : simplification de la table « user_profile ».
-- Copie de référence (dossier migrations/). La version exécutée
-- automatiquement au démarrage vit dans :
--     src/main/resources/migrations/profile_simplification.sql
-- (déclarée via spring.sql.init.schema-locations, idempotente).
-- ---------------------------------------------------------------------
-- Colonnes conservées : id, user_id, telephone, cin, etablissement.
-- Colonnes supprimées  : date_arrivee, departement, grade, ppr, service.
-- =====================================================================

ALTER TABLE user_profile DROP COLUMN IF EXISTS date_arrivee;
ALTER TABLE user_profile DROP COLUMN IF EXISTS departement;
ALTER TABLE user_profile DROP COLUMN IF EXISTS grade;
ALTER TABLE user_profile DROP COLUMN IF EXISTS ppr;
ALTER TABLE user_profile DROP COLUMN IF EXISTS service;

INSERT INTO user_profile (user_id, cin, telephone, etablissement)
SELECT u.id, NULL, NULL, 'Faculté des Sciences et Techniques de Settat'
FROM users u
WHERE u.email IN (
    'youssef@gmail.com',
    'salma@gmail.com',
    'ismail@gmail.com',
    'rihab_direct@gmail.com',
    'ayamouine@gmail.com',
    'chef@gmail.com'
)
  AND NOT EXISTS (SELECT 1 FROM user_profile p WHERE p.user_id = u.id);