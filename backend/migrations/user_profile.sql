-- Profil utilisateur - table user_profile.
-- La table est auto-créée par Hibernate (ddl-auto=update) au démarrage.
-- Ce script sert de référence manuelle/existante pour les environnements sans
-- ddl-auto=update et reste idempotent (IF NOT EXISTS).
-- Structure simplifiée : cin, telephone, etablissement (2026-09-16).
-- Pour migrer une base existante, voir « src/main/resources/migrations/profile_simplification.sql »
-- (exécutée automatiquement au démarrage) ou « migration_simplification_profile.sql ».
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS user_profile (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    telephone VARCHAR(30) NULL,
    cin VARCHAR(20) NULL,
    etablissement VARCHAR(200) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_profile_user UNIQUE (user_id),
    CONSTRAINT fk_user_profile_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;