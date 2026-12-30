-- =====================================================================
-- Migration MySQL uniquement : normalisation de la colonne « Établissement ».
-- ---------------------------------------------------------------------
-- Découverte : la table « user_profile » contenait une colonne nommée
-- « Établissement » (U+00C9, avec accent) héritée d'un ancien modèle.
-- L'entité JPA attend désormais « etablissement » (canonique, ASCII).
-- Ce script renomme la colonne « Établissement » en « etablissement »
-- (données préservées) si et seulement si elle existe encore et que la
-- colonne canonique n'existe pas déjà. Idempotent : peut être relancé.
--
-- Restriction : exécuté uniquement sur MySQL (référencé dans
-- application.properties via spring.sql.init.schema-locations). H2 (tests)
-- construit la table fraîchement avec l'entité, donc ce script n'y est pas
-- exécuté (voir application-test.properties).
-- =====================================================================

-- Détection binaire du nom de colonne (indépendante de la collation MySQL,
-- sensible aux accents/casse) : 0xC389 = « É » (latin-1 UTF-8).
SET @legacy_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user_profile'
      AND HEX(column_name) = 'C3897461626C697373656D656E74'
);

SET @canon_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user_profile'
      AND HEX(column_name) = '657461626C697373656D656E74'
);

SET @rename_sql := IF(
    @legacy_exists > 0 AND @canon_exists = 0,
    'ALTER TABLE user_profile CHANGE COLUMN `Établissement` etablissement VARCHAR(255) NULL',
    'DO 0'
);

PREPARE rename_stmt FROM @rename_sql;
EXECUTE rename_stmt;
DEALLOCATE PREPARE rename_stmt;