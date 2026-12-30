-- =====================================================================
-- Migration 2026-09-16 : simplification de la table « user_profile ».
-- ---------------------------------------------------------------------
-- Colonnes conservées : id, user_id, telephone, cin, etablissement.
-- Colonnes supprimées  : date_arrivee, departement, grade, ppr, service.
--
-- Idempotente : exécutée à chaque démarrage (spring.sql.init) et
-- ré-exécutable sans erreur grâce aux clauses IF EXISTS / NOT EXISTS.
-- Tables référencées : user_profile (créée par Hibernate, ddl-auto=update)
-- et users (existante). Ne supprime ni la table ni les utilisateurs.
-- =====================================================================

ALTER TABLE user_profile DROP COLUMN IF EXISTS date_arrivee;
ALTER TABLE user_profile DROP COLUMN IF EXISTS departement;
ALTER TABLE user_profile DROP COLUMN IF EXISTS grade;
ALTER TABLE user_profile DROP COLUMN IF EXISTS ppr;
ALTER TABLE user_profile DROP COLUMN IF EXISTS service;

-- Alimente une ligne de profil pour les comptes existants (id réels depuis
-- la table users), si aucune ligne n'existe déjà. Aucune donnée personnelle
-- n'est inventée : telephone / cin restent NULL, etablissement est commun.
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