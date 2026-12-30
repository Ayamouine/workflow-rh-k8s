-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: 127.0.0.1    Database: workflow_rh
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `demandes_documents`
--

DROP TABLE IF EXISTS `demandes_documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `demandes_documents` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `commentaire_modification` varchar(1000) DEFAULT NULL,
  `commentaire_traitement` varchar(1000) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `dernier_rappel` datetime(6) DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `document_url` varchar(500) DEFAULT NULL,
  `etape_courante` int(11) NOT NULL,
  `motif_rejet` varchar(1000) DEFAULT NULL,
  `objet` varchar(150) NOT NULL,
  `processed_at` datetime(6) DEFAULT NULL,
  `signe_le` datetime(6) DEFAULT NULL,
  `statut` enum('ANNULEE','DOCUMENT_DISPONIBLE','EN_ATTENTE','EN_COURS_TRAITEMENT','MODIFICATION_DEMANDEE','REJETEE','VALIDEE') NOT NULL,
  `submitted_at` datetime(6) NOT NULL,
  `type_document` enum('ATTESTATION_SALAIRE','ATTESTATION_TRAVAIL','AUTORISATION_ABSENCE','CONGE_ANNUEL','CONGE_EXCEPTIONNEL','CONGE_MALADIE','DOCUMENT_ADMINISTRATIF','ORDRE_MISSION') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `demandeur_id` bigint(20) NOT NULL,
  `signe_par_id` bigint(20) DEFAULT NULL,
  `traite_par_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKlgwr4r3qewjp47fxihkl424kw` (`demandeur_id`),
  KEY `FKaqv71abm79yd59c786hb37ai2` (`signe_par_id`),
  KEY `FK1olskx6w2unni6hgfkewmqneq` (`traite_par_id`),
  CONSTRAINT `FK1olskx6w2unni6hgfkewmqneq` FOREIGN KEY (`traite_par_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKaqv71abm79yd59c786hb37ai2` FOREIGN KEY (`signe_par_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKlgwr4r3qewjp47fxihkl424kw` FOREIGN KEY (`demandeur_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `demandes_documents`
--

LOCK TABLES `demandes_documents` WRITE;
/*!40000 ALTER TABLE `demandes_documents` DISABLE KEYS */;
INSERT INTO `demandes_documents` VALUES (1,NULL,'rh att travail final','2026-09-07 18:52:00.000000',NULL,'Creee pour audit fonctionnel',NULL,1,NULL,'Demande audit ATTESTATION_TRAVAIL','2026-09-07 18:54:01.000000','2026-09-07 18:54:31.000000','DOCUMENT_DISPONIBLE','2026-09-07 18:52:00.000000','ATTESTATION_TRAVAIL','2026-09-07 18:54:31.000000',2,5,5),(2,NULL,NULL,'2026-09-07 18:52:00.000000',NULL,'Creee pour audit fonctionnel',NULL,0,NULL,'Demande audit ATTESTATION_SALAIRE',NULL,NULL,'EN_ATTENTE','2026-09-07 18:52:00.000000','ATTESTATION_SALAIRE','2026-09-07 18:52:00.000000',2,NULL,NULL),(3,NULL,'ok rh final','2026-09-07 18:52:00.000000',NULL,'Creee pour audit fonctionnel',NULL,1,NULL,'Demande audit CONGE_ANNUEL','2026-09-07 18:52:38.000000',NULL,'VALIDEE','2026-09-07 18:52:00.000000','CONGE_ANNUEL','2026-09-07 18:52:38.000000',2,NULL,5),(4,NULL,'direction OK final','2026-09-07 18:52:00.000000',NULL,'Creee pour audit fonctionnel',NULL,2,NULL,'Demande audit CONGE_EXCEPTIONNEL','2026-09-07 18:52:55.000000',NULL,'VALIDEE','2026-09-07 18:52:00.000000','CONGE_EXCEPTIONNEL','2026-09-07 18:52:55.000000',2,NULL,6),(5,NULL,NULL,'2026-09-07 18:52:00.000000',NULL,'Creee pour audit fonctionnel',NULL,0,NULL,'Demande audit CONGE_MALADIE',NULL,NULL,'EN_ATTENTE','2026-09-07 18:52:00.000000','CONGE_MALADIE','2026-09-07 18:52:00.000000',2,NULL,NULL),(6,NULL,NULL,'2026-09-07 18:52:01.000000',NULL,'Creee pour audit fonctionnel',NULL,0,NULL,'Demande audit ORDRE_MISSION',NULL,NULL,'EN_ATTENTE','2026-09-07 18:52:01.000000','ORDRE_MISSION','2026-09-07 18:52:01.000000',2,NULL,NULL),(7,NULL,NULL,'2026-09-07 18:52:01.000000',NULL,'Creee pour audit fonctionnel',NULL,0,NULL,'Demande audit AUTORISATION_ABSENCE',NULL,NULL,'EN_ATTENTE','2026-09-07 18:52:01.000000','AUTORISATION_ABSENCE','2026-09-07 18:52:01.000000',2,NULL,NULL),(8,NULL,NULL,'2026-09-07 18:52:01.000000',NULL,'Creee pour audit fonctionnel',NULL,0,NULL,'Demande audit DOCUMENT_ADMINISTRATIF',NULL,NULL,'EN_ATTENTE','2026-09-07 18:52:01.000000','DOCUMENT_ADMINISTRATIF','2026-09-07 18:52:01.000000',2,NULL,NULL),(9,NULL,'RH final','2026-09-07 18:52:55.000000',NULL,NULL,NULL,1,NULL,'Demande workflow prise en charge','2026-09-07 18:52:55.000000',NULL,'VALIDEE','2026-09-07 18:52:55.000000','CONGE_ANNUEL','2026-09-07 18:52:55.000000',2,NULL,5),(10,NULL,NULL,'2026-09-07 18:52:56.000000',NULL,NULL,NULL,0,'Maladie non justifiee par certificat','Demande a rejeter','2026-09-07 18:52:56.000000',NULL,'REJETEE','2026-09-07 18:52:56.000000','CONGE_MALADIE','2026-09-07 18:52:56.000000',2,NULL,4),(11,NULL,NULL,'2026-09-08 17:53:41.000000',NULL,'modifie',NULL,0,NULL,'Mission a Rabat phase2 - mise a jour',NULL,NULL,'ANNULEE','2026-09-08 17:53:41.000000','ORDRE_MISSION','2026-09-08 17:53:42.000000',2,NULL,NULL),(12,NULL,NULL,'2026-09-08 17:54:28.000000',NULL,'test',NULL,0,NULL,'Verification des champs reelsmodif2026',NULL,NULL,'ANNULEE','2026-09-08 17:54:28.000000','CONGE_ANNUEL','2026-09-08 20:46:36.000000',2,NULL,NULL),(13,NULL,NULL,'2026-09-08 20:50:14.000000',NULL,'Description test mobile pfa',NULL,0,NULL,'Demande test conges etape0',NULL,NULL,'EN_ATTENTE','2026-09-08 20:50:14.000000','CONGE_ANNUEL','2026-09-08 20:50:14.000000',2,NULL,NULL),(14,NULL,NULL,'2026-09-09 13:55:51.000000',NULL,NULL,NULL,0,NULL,'Test automated Android demand - MODIFIED',NULL,NULL,'ANNULEE','2026-09-09 13:55:51.000000','CONGE_ANNUEL','2026-09-09 14:33:39.000000',2,NULL,NULL),(15,NULL,NULL,'2026-09-09 20:50:11.000000',NULL,NULL,NULL,0,NULL,'Ph8ModifAndroid',NULL,NULL,'EN_ATTENTE','2026-09-09 20:50:11.000000','CONGE_ANNUEL','2026-09-10 16:22:03.000000',2,NULL,NULL),(16,NULL,NULL,'2026-09-09 21:11:52.000000',NULL,NULL,NULL,0,NULL,'Test automated Android demand - MODIFIED',NULL,NULL,'ANNULEE','2026-09-09 21:11:52.000000','CONGE_ANNUEL','2026-09-09 21:24:49.000000',2,NULL,NULL),(17,NULL,NULL,'2026-09-10 15:43:21.000000',NULL,'ValidationPhase8',NULL,0,NULL,'TestDemandePh8',NULL,NULL,'ANNULEE','2026-09-10 15:43:21.000000','AUTORISATION_ABSENCE','2026-09-10 15:44:12.000000',2,NULL,NULL),(18,NULL,NULL,'2026-09-10 20:17:22.000000',NULL,'ffffffffffffffffjjjjjjjjjjjjjjjjjjjjjjjjjjjj',NULL,0,NULL,'fffffff',NULL,NULL,'EN_ATTENTE','2026-09-10 20:17:22.000000','CONGE_ANNUEL','2026-09-10 20:17:22.000000',35,NULL,NULL),(19,NULL,'Apr├¿s examen de la demande et au vu des validations pr├®c├®dentes, la Direction confirme son accord pour la d├®livrance du document administratif demand├®.  La demande est jug├®e conforme et peut ├¬tre finalis├®e par le service concern├®.  D├®cision : Valid├®e','2026-09-13 18:29:13.000000',NULL,'Je sollicite la d├®livrance dÔÇÖune attestation administrative justifiant ma situation professionnelle au sein de la Facult├® des Sciences et Techniques de Settat. Ce document est demand├® dans le cadre dÔÇÖune d├®marche administrative personnelle et devra mentionner mon nom, pr├®nom, fonction, service dÔÇÖaffectation ainsi que la date de d├®livrance.',NULL,2,NULL,'Demande dÔÇÖattestation administrative','2026-09-13 18:36:09.000000','2026-09-13 18:36:13.000000','DOCUMENT_DISPONIBLE','2026-09-13 18:29:13.000000','DOCUMENT_ADMINISTRATIF','2026-09-13 18:36:13.000000',35,102,102),(20,NULL,'Demande conforme, justificatif m├®dical v├®rifi├®. Validation RH favorable','2026-09-13 19:21:04.000000',NULL,'Demande de cong├® pour raison de sant├®, conform├®ment ├á la dur├®e indiqu├®e dans le justificatif m├®dical.',NULL,1,NULL,'Demande de cong├® maladie','2026-09-13 19:22:21.000000','2026-09-13 19:22:25.000000','DOCUMENT_DISPONIBLE','2026-09-13 19:21:04.000000','CONGE_MALADIE','2026-09-13 19:22:25.000000',35,5,5);
/*!40000 ALTER TABLE `demandes_documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `document_metadonnees`
--

DROP TABLE IF EXISTS `document_metadonnees`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `document_metadonnees` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_depot` datetime(6) NOT NULL,
  `nom_interne` varchar(500) NOT NULL,
  `nom_original` varchar(500) NOT NULL,
  `taille_octets` bigint(20) NOT NULL,
  `type_mime` varchar(100) NOT NULL,
  `demande_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKet63774anhslla67etl7jsy82` (`nom_interne`),
  UNIQUE KEY `UKfhskgh099dvu1w899ifvoc7oc` (`demande_id`),
  CONSTRAINT `FKilx5fxrfayfa07pbxj3ug8od5` FOREIGN KEY (`demande_id`) REFERENCES `demandes_documents` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `document_metadonnees`
--

LOCK TABLES `document_metadonnees` WRITE;
/*!40000 ALTER TABLE `document_metadonnees` DISABLE KEYS */;
INSERT INTO `document_metadonnees` VALUES (1,'2026-09-07 18:54:01.000000','a6610d04694a44488658a5c52bb5cced.pdf','att_travail-demande-1.pdf',1575,'application/pdf',1),(2,'2026-09-13 18:36:09.000000','16aaaf7d16674dc78864020abf317fdf.pdf','doc_admin-demande-19.pdf',18452,'application/pdf',19),(3,'2026-09-13 19:22:21.000000','c0e7090858374b64953c3a9f6304eb4f.pdf','conge_mal-demande-20.pdf',5077,'application/pdf',20);
/*!40000 ALTER TABLE `document_metadonnees` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `historique_demandes`
--

DROP TABLE IF EXISTS `historique_demandes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `historique_demandes` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `acteur_email` varchar(150) NOT NULL,
  `acteur_id` bigint(20) NOT NULL,
  `acteur_nom` varchar(201) NOT NULL,
  `action` enum('ANNULATION','CREATION','DEMANDE_MODIFICATION','DEPOT_DOCUMENT','MODIFICATION_DEMANDE','PIECE_JUSTIFICATIVE','PRISE_EN_CHARGE','REJET','SIGNATURE','VALIDATION') NOT NULL,
  `ancien_statut` enum('ANNULEE','DOCUMENT_DISPONIBLE','EN_ATTENTE','EN_COURS_TRAITEMENT','MODIFICATION_DEMANDEE','REJETEE','VALIDEE') DEFAULT NULL,
  `commentaire` varchar(250) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `etape` int(11) DEFAULT NULL,
  `nouveau_statut` enum('ANNULEE','DOCUMENT_DISPONIBLE','EN_ATTENTE','EN_COURS_TRAITEMENT','MODIFICATION_DEMANDEE','REJETEE','VALIDEE') DEFAULT NULL,
  `demande_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKhxcgy6ujjm3usv19y3fmn6ygr` (`demande_id`),
  CONSTRAINT `FKhxcgy6ujjm3usv19y3fmn6ygr` FOREIGN KEY (`demande_id`) REFERENCES `demandes_documents` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=95 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `historique_demandes`
--

LOCK TABLES `historique_demandes` WRITE;
/*!40000 ALTER TABLE `historique_demandes` DISABLE KEYS */;
INSERT INTO `historique_demandes` VALUES (1,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:00.000000',0,'EN_ATTENTE',1),(2,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:00.000000',0,'EN_ATTENTE',2),(3,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:00.000000',0,'EN_ATTENTE',3),(4,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:00.000000',0,'EN_ATTENTE',4),(5,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:01.000000',0,'EN_ATTENTE',5),(6,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:01.000000',0,'EN_ATTENTE',6),(7,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:01.000000',0,'EN_ATTENTE',7),(8,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:01.000000',0,'EN_ATTENTE',8),(9,'chef@localhost',4,'chef Audit','VALIDATION','EN_ATTENTE','ok chef','2026-09-07 18:52:38.000000',1,'EN_ATTENTE',3),(10,'rh@localhost',5,'rh Audit','VALIDATION','EN_ATTENTE','ok rh final','2026-09-07 18:52:38.000000',1,'VALIDEE',3),(11,'chef@localhost',4,'chef Audit','VALIDATION','EN_ATTENTE','chef OK','2026-09-07 18:52:55.000000',1,'EN_ATTENTE',4),(12,'rh@localhost',5,'rh Audit','VALIDATION','EN_ATTENTE','rh OK','2026-09-07 18:52:55.000000',2,'EN_ATTENTE',4),(13,'direction@localhost',6,'direction Audit','VALIDATION','EN_ATTENTE','direction OK final','2026-09-07 18:52:55.000000',2,'VALIDEE',4),(14,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:55.000000',0,'EN_ATTENTE',9),(15,'chef@localhost',4,'chef Audit','PRISE_EN_CHARGE','EN_ATTENTE','je m en occupe','2026-09-07 18:52:55.000000',0,'EN_COURS_TRAITEMENT',9),(16,'chef@localhost',4,'chef Audit','VALIDATION','EN_COURS_TRAITEMENT','traite','2026-09-07 18:52:55.000000',1,'EN_ATTENTE',9),(17,'rh@localhost',5,'rh Audit','PRISE_EN_CHARGE','EN_ATTENTE','RH prend en charge','2026-09-07 18:52:55.000000',1,'EN_COURS_TRAITEMENT',9),(18,'rh@localhost',5,'rh Audit','VALIDATION','EN_COURS_TRAITEMENT','RH final','2026-09-07 18:52:55.000000',1,'VALIDEE',9),(19,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-07 18:52:56.000000',0,'EN_ATTENTE',10),(20,'chef@localhost',4,'chef Audit','REJET','EN_ATTENTE','Maladie non justifiee par certificat','2026-09-07 18:52:56.000000',0,'REJETEE',10),(21,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','justif.pdf','2026-09-07 18:53:40.000000',0,'EN_ATTENTE',8),(22,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ justif.pdf ┬╗','2026-09-07 18:53:40.000000',0,'EN_ATTENTE',8),(23,'chef@localhost',4,'chef Audit','VALIDATION','EN_ATTENTE','chef att travail','2026-09-07 18:54:00.000000',1,'EN_ATTENTE',1),(24,'rh@localhost',5,'rh Audit','VALIDATION','EN_ATTENTE','rh att travail final','2026-09-07 18:54:01.000000',1,'VALIDEE',1),(25,'rh@localhost',5,'rh Audit','DEPOT_DOCUMENT','VALIDEE','att_travail-demande-1.pdf','2026-09-07 18:54:01.000000',1,'DOCUMENT_DISPONIBLE',1),(26,'rh@localhost',5,'rh Audit','SIGNATURE','DOCUMENT_DISPONIBLE','Cachet num├®rique appos├® par rh Audit (RH)','2026-09-07 18:54:31.000000',1,'DOCUMENT_DISPONIBLE',1),(27,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-08 17:53:41.000000',0,'EN_ATTENTE',11),(28,'user@localhost',2,'Test User','MODIFICATION_DEMANDE','EN_ATTENTE',NULL,'2026-09-08 17:53:41.000000',0,'EN_ATTENTE',11),(29,'user@localhost',2,'Test User','ANNULATION','EN_ATTENTE',NULL,'2026-09-08 17:53:42.000000',0,'ANNULEE',11),(30,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-08 17:54:28.000000',0,'EN_ATTENTE',12),(31,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','piece_test.pdf','2026-09-08 17:56:09.000000',0,'EN_ATTENTE',12),(32,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ piece_test.pdf ┬╗','2026-09-08 17:56:17.000000',0,'EN_ATTENTE',12),(33,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','piece_test.pdf','2026-09-08 18:01:09.000000',0,'EN_ATTENTE',12),(34,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ piece_test.pdf ┬╗','2026-09-08 20:35:44.000000',0,'EN_ATTENTE',12),(35,'user@localhost',2,'Test User','MODIFICATION_DEMANDE','EN_ATTENTE',NULL,'2026-09-08 20:37:59.000000',0,'EN_ATTENTE',12),(36,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','uploade_test.pdf','2026-09-08 20:40:34.000000',0,'EN_ATTENTE',12),(37,'user@localhost',2,'Test User','ANNULATION','EN_ATTENTE',NULL,'2026-09-08 20:46:36.000000',0,'ANNULEE',12),(38,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-08 20:50:14.000000',0,'EN_ATTENTE',13),(39,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-09 13:55:51.000000',0,'EN_ATTENTE',14),(40,'user@localhost',2,'Test User','MODIFICATION_DEMANDE','EN_ATTENTE',NULL,'2026-09-09 14:32:28.000000',0,'EN_ATTENTE',14),(41,'user@localhost',2,'Test User','ANNULATION','EN_ATTENTE',NULL,'2026-09-09 14:33:39.000000',0,'ANNULEE',14),(42,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 15:30:56.000000',0,'EN_ATTENTE',6),(43,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 15:34:53.000000',0,'EN_ATTENTE',6),(44,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 15:39:33.000000',0,'EN_ATTENTE',6),(45,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 15:44:27.000000',0,'EN_ATTENTE',6),(46,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 15:48:01.000000',0,'EN_ATTENTE',6),(47,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 15:52:51.000000',0,'EN_ATTENTE',6),(48,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 15:56:19.000000',0,'EN_ATTENTE',6),(49,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 16:02:02.000000',0,'EN_ATTENTE',6),(50,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 16:05:55.000000',0,'EN_ATTENTE',6),(51,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 16:12:44.000000',0,'EN_ATTENTE',6),(52,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 16:16:16.000000',0,'EN_ATTENTE',6),(53,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 16:23:05.000000',0,'EN_ATTENTE',6),(54,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 16:27:45.000000',0,'EN_ATTENTE',6),(55,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 16:34:00.000000',0,'EN_ATTENTE',6),(56,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 17:13:05.000000',0,'EN_ATTENTE',6),(57,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 17:25:26.000000',0,'EN_ATTENTE',6),(58,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 17:29:23.000000',0,'EN_ATTENTE',6),(59,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 17:40:37.000000',0,'EN_ATTENTE',6),(60,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 17:45:31.000000',0,'EN_ATTENTE',6),(61,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 17:48:47.000000',0,'EN_ATTENTE',6),(62,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 18:13:45.000000',0,'EN_ATTENTE',6),(63,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 18:17:09.000000',0,'EN_ATTENTE',6),(64,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 19:00:57.000000',0,'EN_ATTENTE',6),(65,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 19:15:23.000000',0,'EN_ATTENTE',6),(66,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 19:18:37.000000',0,'EN_ATTENTE',6),(67,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 19:28:30.000000',0,'EN_ATTENTE',6),(68,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 19:31:47.000000',0,'EN_ATTENTE',6),(69,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 19:40:03.000000',0,'EN_ATTENTE',6),(70,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 19:56:35.000000',0,'EN_ATTENTE',6),(71,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 20:00:00.000000',0,'EN_ATTENTE',6),(72,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-09 20:04:33.000000',0,'EN_ATTENTE',6),(73,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-09 20:08:00.000000',0,'EN_ATTENTE',6),(74,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-09 20:50:11.000000',0,'EN_ATTENTE',15),(75,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-09 21:11:52.000000',0,'EN_ATTENTE',16),(76,'user@localhost',2,'Test User','MODIFICATION_DEMANDE','EN_ATTENTE',NULL,'2026-09-09 21:23:40.000000',0,'EN_ATTENTE',16),(77,'user@localhost',2,'Test User','ANNULATION','EN_ATTENTE',NULL,'2026-09-09 21:24:49.000000',0,'ANNULEE',16),(78,'user@localhost',2,'Test User','CREATION',NULL,NULL,'2026-09-10 15:43:22.000000',0,'EN_ATTENTE',17),(79,'user@localhost',2,'Test User','ANNULATION','EN_ATTENTE',NULL,'2026-09-10 15:44:12.000000',0,'ANNULEE',17),(80,'user@localhost',2,'Test User','MODIFICATION_DEMANDE','EN_ATTENTE',NULL,'2026-09-10 16:22:03.000000',0,'EN_ATTENTE',15),(81,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','valid_test.pdf','2026-09-10 16:24:06.000000',0,'EN_ATTENTE',15),(82,'user@localhost',2,'Test User','PIECE_JUSTIFICATIVE','EN_ATTENTE','Suppression de la pi├¿ce ┬½ valid_test.pdf ┬╗','2026-09-10 16:26:01.000000',0,'EN_ATTENTE',15),(83,'youssef@gmail.com',35,'Youssef Lamaidar','CREATION',NULL,NULL,'2026-09-10 20:17:22.000000',0,'EN_ATTENTE',18),(84,'youssef@gmail.com',35,'Youssef Lamaidar','CREATION',NULL,NULL,'2026-09-13 18:29:13.000000',0,'EN_ATTENTE',19),(85,'chef@gmail.com',100,'zahra bouchane','VALIDATION','EN_ATTENTE','Demande examin├®e et jug├®e conforme. Avis favorable pour la poursuite du traitement.  **D├®cision : Valid├®e**','2026-09-13 18:31:18.000000',1,'EN_ATTENTE',19),(86,'rh@localhost',5,'rh Audit','VALIDATION','EN_ATTENTE','Apr├¿s v├®rification de la demande et des informations fournies, le service des Ressources Humaines confirme la conformit├® de la demande.  La demande peut ├¬tre poursuivie pour traitement et d├®livrance du document administratif.','2026-09-13 18:33:32.000000',2,'EN_ATTENTE',19),(87,'rihab_direct@gmail.com',102,'rihab lamaidar','VALIDATION','EN_ATTENTE','Apr├¿s examen de la demande et au vu des validations pr├®c├®dentes, la Direction confirme son accord pour la d├®livrance du document administratif demand├®.  La demande est jug├®e conforme et peut ├¬tre finalis├®e par le service concern├®.  D├®cision : Valid├®e','2026-09-13 18:35:59.000000',2,'VALIDEE',19),(88,'rihab_direct@gmail.com',102,'rihab lamaidar','DEPOT_DOCUMENT','VALIDEE','doc_admin-demande-19.pdf','2026-09-13 18:36:09.000000',2,'DOCUMENT_DISPONIBLE',19),(89,'rihab_direct@gmail.com',102,'rihab lamaidar','SIGNATURE','DOCUMENT_DISPONIBLE','Cachet num├®rique appos├® par rihab lamaidar (DIRECTION)','2026-09-13 18:36:13.000000',2,'DOCUMENT_DISPONIBLE',19),(90,'youssef@gmail.com',35,'Youssef Lamaidar','CREATION',NULL,NULL,'2026-09-13 19:21:04.000000',0,'EN_ATTENTE',20),(91,'chef@gmail.com',100,'zahra bouchane','VALIDATION','EN_ATTENTE','Avis favorable apr├¿s v├®rification de la demande et du justificatif m├®dical.','2026-09-13 19:21:39.000000',1,'EN_ATTENTE',20),(92,'rh@localhost',5,'rh Audit','VALIDATION','EN_ATTENTE','Demande conforme, justificatif m├®dical v├®rifi├®. Validation RH favorable','2026-09-13 19:22:16.000000',1,'VALIDEE',20),(93,'rh@localhost',5,'rh Audit','DEPOT_DOCUMENT','VALIDEE','conge_mal-demande-20.pdf','2026-09-13 19:22:21.000000',1,'DOCUMENT_DISPONIBLE',20),(94,'rh@localhost',5,'rh Audit','SIGNATURE','DOCUMENT_DISPONIBLE','Cachet num├®rique appos├® par rh Audit (RH)','2026-09-13 19:22:25.000000',1,'DOCUMENT_DISPONIBLE',20);
/*!40000 ALTER TABLE `historique_demandes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `modeles_documents`
--

DROP TABLE IF EXISTS `modeles_documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `modeles_documents` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `code` varchar(80) NOT NULL,
  `contenu` longtext NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `nom` varchar(150) NOT NULL,
  `type_document` enum('ATTESTATION_SALAIRE','ATTESTATION_TRAVAIL','AUTORISATION_ABSENCE','CONGE_ANNUEL','CONGE_EXCEPTIONNEL','CONGE_MALADIE','DOCUMENT_ADMINISTRATIF','ORDRE_MISSION') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKhj8fwjjvmmbqe6pe8aee0w7cm` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `modeles_documents`
--

LOCK TABLES `modeles_documents` WRITE;
/*!40000 ALTER TABLE `modeles_documents` DISABLE KEYS */;
INSERT INTO `modeles_documents` VALUES (1,'','ATT_TRAVAIL','FST Settat - Attestation de travail\nIdentite : {{demandeur_prenom}} {{demandeur_nom}}\nDemande du : {{date_demande}}\nObjet : {{objet_demande}}\nType : {{type_document}}','2026-09-07 18:54:00.000000','Attestation de travail','ATTESTATION_TRAVAIL','2026-09-07 18:54:00.000000'),(6,'','ATT_TRAV','# Attestation de travail\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| Type de document | {{type_document}} |\n| Date de la demande | {{date_demande}} |\n\nJe soussign├®(e), au nom de la Facult├® des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} exerce, en qualit├® de personnel de l\'├®tablissement, des fonctions au sein de la facult├® dans le cadre du contrat en vigueur.\n\nLa pr├®sente attestation de travail est d├®livr├®e ├á l\'int├®ress├®(e) pour valoir ce que de droit et servir en cas de besoin.\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Attestation de travail','ATTESTATION_TRAVAIL','2026-09-13 14:16:08.000000'),(7,'','ATT_SAL','# Attestation de salaire\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| Type de document | {{type_document}} |\n| Date de la demande | {{date_demande}} |\n\nJe soussign├®(e), au nom de la Facult├® des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}} per├ºoit un salaire dans le cadre des fonctions qu\'il / elle exerce au sein de l\'├®tablissement.\n\nLa pr├®sente attestation de salaire est d├®livr├®e ├á l\'int├®ress├®(e) pour tout usage conforme ├á la loi (avenant aux emprunts, r├®gularisations administratives, etc.).\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Attestation de salaire','ATTESTATION_SALAIRE','2026-09-13 14:16:08.000000'),(8,'','CONGE_ANN','# Demande de cong├® annuel\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| P├®riode souhait├®e | {{objet_demande}} |\n| Date de la demande | {{date_demande}} |\n\nMadame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Facult├® des Sciences et Techniques de Settat, sollicite l\'octroi d\'un cong├® annuel dont la p├®riode est pr├®cis├®e ci-dessus.\n\n{{description_demande}}\n\nLe pr├®sent cong├® est soumis ├á l\'approbation du responsable comp├®tent conform├®ment au circuit de validation en vigueur.\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Cong├® annuel','CONGE_ANNUEL','2026-09-13 14:16:08.000000'),(9,'','CONGE_EXC','# Demande de cong├® exceptionnel\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| Motif | {{objet_demande}} |\n| Date de la demande | {{date_demande}} |\n\nMadame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Facult├® des Sciences et Techniques de Settat, sollicite l\'octroi d\'un cong├® exceptionnel dont le motif est pr├®cis├® ci-dessus.\n\n{{description_demande}}\n\nCette demande est pr├®sent├®e pour consid├®ration par le responsable comp├®tent, conform├®ment ├á la r├®glementation en vigueur.\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Cong├® exceptionnel','CONGE_EXCEPTIONNEL','2026-09-13 14:16:08.000000'),(10,'','CONGE_MAL','# Demande de cong├® maladie\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| Motif | {{objet_demande}} |\n| Date de la demande | {{date_demande}} |\n\nMadame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Facult├® des Sciences et Techniques de Settat, sollicite un cong├® de maladie justifi├® par le document m├®dical joint ├á la pr├®sente demande.\n\n{{description_demande}}\n\nLa pr├®sente demande sera transmise au responsable comp├®tent pour approbation, conform├®ment ├á la r├®glementation en vigueur.\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Cong├® maladie','CONGE_MALADIE','2026-09-13 14:16:08.000000'),(11,'','ORD_MISS','# Ordre de mission\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| Objet de la mission | {{objet_demande}} |\n| Date de la demande | {{date_demande}} |\n\nIl est demand├® ├á toutes autorit├®s civiles et militaires ainsi qu\'aux services de l\'Universit├® Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}} dans le cadre de l\'objet pr├®cis├® ci-dessus.\n\nD├®roulement et motifs : {{description_demande}}\n\nLa pr├®sente mission est r├®gie par la r├®glementation en vigueur de l\'Universit├® Hassan 1er.\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Ordre de mission','ORDRE_MISSION','2026-09-13 14:16:08.000000'),(12,'','AUT_ABS','# Demande d\'autorisation d\'absence\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| Motif | {{objet_demande}} |\n| Date de la demande | {{date_demande}} |\n\nMadame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Facult├® des Sciences et Techniques de Settat, sollicite une autorisation d\'absence pour le motif pr├®cis├® ci-dessus.\n\n{{description_demande}}\n\nCette demande est soumise ├á l\'approbation du responsable comp├®tent conform├®ment au circuit de validation en vigueur.\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Autorisation d\'absence','AUTORISATION_ABSENCE','2026-09-13 14:16:08.000000'),(13,'','DOC_ADMIN','# Document administratif\n\n| R├®f├®rence | {{reference_demande}} |\n| Int├®ress├®(e) | {{demandeur_nom_complet}} |\n| Objet | {{objet_demande}} |\n| Date de la demande | {{date_demande}} |\n\nLe pr├®sent document administratif est ├®tabli pour le compte de Madame / Monsieur {{demandeur_nom_complet}}, dans le cadre de la facult├®.\n\nObjet de la demande : {{objet_demande}}\nD├®tail : {{description_demande}}\n\nFait ├á Settat, le {{date_demande_longue}}.\n\n---\n===SIGNATURES===\n','2026-09-13 14:16:08.000000','Document administratif','DOCUMENT_ADMINISTRATIF','2026-09-13 14:16:08.000000');
/*!40000 ALTER TABLE `modeles_documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notifications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `lu` bit(1) NOT NULL,
  `message` varchar(500) NOT NULL,
  `type` varchar(50) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK9y21adhxn0ayjhfocscqox7bh` (`user_id`),
  CONSTRAINT `FK9y21adhxn0ayjhfocscqox7bh` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (1,'2026-09-07 18:52:00.000000','\0','Nouvelle demande n┬░1 (Demande audit ATTESTATION_TRAVAIL) ├á traiter','NOUVELLE_DEMANDE',4),(2,'2026-09-07 18:52:00.000000','\0','Nouvelle demande n┬░2 (Demande audit ATTESTATION_SALAIRE) ├á traiter','NOUVELLE_DEMANDE',4),(3,'2026-09-07 18:52:00.000000','\0','Nouvelle demande n┬░3 (Demande audit CONGE_ANNUEL) ├á traiter','NOUVELLE_DEMANDE',4),(4,'2026-09-07 18:52:00.000000','\0','Nouvelle demande n┬░4 (Demande audit CONGE_EXCEPTIONNEL) ├á traiter','NOUVELLE_DEMANDE',4),(5,'2026-09-07 18:52:01.000000','\0','Nouvelle demande n┬░5 (Demande audit CONGE_MALADIE) ├á traiter','NOUVELLE_DEMANDE',4),(6,'2026-09-07 18:52:01.000000','\0','Nouvelle demande n┬░6 (Demande audit ORDRE_MISSION) ├á traiter','NOUVELLE_DEMANDE',4),(7,'2026-09-07 18:52:01.000000','\0','Nouvelle demande n┬░7 (Demande audit AUTORISATION_ABSENCE) ├á traiter','NOUVELLE_DEMANDE',4),(8,'2026-09-07 18:52:01.000000','\0','Nouvelle demande n┬░8 (Demande audit DOCUMENT_ADMINISTRATIF) ├á traiter','NOUVELLE_DEMANDE',4),(9,'2026-09-07 18:52:38.000000','','Demande n┬░3 (Demande audit CONGE_ANNUEL) en attente de votre validation','VALIDEE',5),(10,'2026-09-07 18:52:38.000000','','Votre demande n┬░3 a ete validee','VALIDEE',2),(11,'2026-09-07 18:52:55.000000','','Demande n┬░4 (Demande audit CONGE_EXCEPTIONNEL) en attente de votre validation','VALIDEE',5),(12,'2026-09-07 18:52:55.000000','\0','Demande n┬░4 (Demande audit CONGE_EXCEPTIONNEL) en attente de votre validation','VALIDEE',6),(13,'2026-09-07 18:52:55.000000','','Votre demande n┬░4 a ete validee','VALIDEE',2),(14,'2026-09-07 18:52:55.000000','\0','Nouvelle demande n┬░9 (Demande workflow prise en charge) ├á traiter','NOUVELLE_DEMANDE',4),(15,'2026-09-07 18:52:55.000000','','Demande n┬░9 (Demande workflow prise en charge) en attente de votre validation','VALIDEE',5),(16,'2026-09-07 18:52:55.000000','','Votre demande n┬░9 a ete validee','VALIDEE',2),(17,'2026-09-07 18:52:56.000000','\0','Nouvelle demande n┬░10 (Demande a rejeter) ├á traiter','NOUVELLE_DEMANDE',4),(18,'2026-09-07 18:52:56.000000','','Votre demande n┬░10 a ete rejetee (Maladie non justifiee par certificat)','REJETEE',2),(19,'2026-09-07 18:54:00.000000','','Demande n┬░1 (Demande audit ATTESTATION_TRAVAIL) en attente de votre validation','VALIDEE',5),(20,'2026-09-07 18:54:01.000000','','Votre demande n┬░1 a ete validee','VALIDEE',2),(21,'2026-09-07 18:54:01.000000','','Le document de votre demande n┬░1 est disponible','DOCUMENT_DISPONIBLE',2),(22,'2026-09-07 18:54:31.000000','','Le document de votre demande n┬░1 a ├®t├® sign├® et cachet├®, il reste disponible au t├®l├®chargement','SIGNEE',2),(23,'2026-09-08 17:53:41.000000','\0','Nouvelle demande n┬░11 (Mission a Rabat phase2) ├á traiter','NOUVELLE_DEMANDE',4),(24,'2026-09-08 17:54:28.000000','\0','Nouvelle demande n┬░12 (Verification des champs reels) ├á traiter','NOUVELLE_DEMANDE',4),(25,'2026-09-08 20:50:14.000000','\0','Nouvelle demande n┬░13 (Demande test conges etape0) ├á traiter','NOUVELLE_DEMANDE',4),(26,'2026-09-09 13:55:51.000000','\0','Nouvelle demande n┬░14 (Test automated Android demand) ├á traiter','NOUVELLE_DEMANDE',4),(27,'2026-09-09 20:50:11.000000','\0','Nouvelle demande n┬░15 (Test automated Android demand) ├á traiter','NOUVELLE_DEMANDE',4),(28,'2026-09-09 21:11:52.000000','\0','Nouvelle demande n┬░16 (Test automated Android demand) ├á traiter','NOUVELLE_DEMANDE',4),(29,'2026-09-10 15:43:22.000000','\0','Nouvelle demande n┬░17 (TestDemandePh8) ├á traiter','NOUVELLE_DEMANDE',4),(30,'2026-09-10 20:17:22.000000','\0','Nouvelle demande n┬░18 (fffffff) ├á traiter','NOUVELLE_DEMANDE',4),(31,'2026-09-13 18:29:13.000000','\0','Nouvelle demande n┬░19 (Demande dÔÇÖattestation administrative) ├á traiter','NOUVELLE_DEMANDE',4),(32,'2026-09-13 18:29:13.000000','\0','Nouvelle demande n┬░19 (Demande dÔÇÖattestation administrative) ├á traiter','NOUVELLE_DEMANDE',100),(33,'2026-09-13 18:31:18.000000','','Demande n┬░19 (Demande dÔÇÖattestation administrative) en attente de votre validation','VALIDEE',5),(34,'2026-09-13 18:31:18.000000','\0','Demande n┬░19 (Demande dÔÇÖattestation administrative) en attente de votre validation','VALIDEE',101),(39,'2026-09-13 18:33:32.000000','\0','Demande n┬░19 (Demande dÔÇÖattestation administrative) en attente de votre validation','VALIDEE',6),(41,'2026-09-13 18:35:59.000000','\0','Votre demande n┬░19 a ete validee','VALIDEE',35),(42,'2026-09-13 18:36:09.000000','\0','Le document de votre demande n┬░19 est disponible','DOCUMENT_DISPONIBLE',35),(43,'2026-09-13 18:36:13.000000','\0','Le document de votre demande n┬░19 a ├®t├® sign├® et cachet├®, il reste disponible au t├®l├®chargement','SIGNEE',35),(44,'2026-09-13 19:21:04.000000','\0','Nouvelle demande n┬░20 (Demande de cong├® maladie) ├á traiter','NOUVELLE_DEMANDE',4),(45,'2026-09-13 19:21:04.000000','\0','Nouvelle demande n┬░20 (Demande de cong├® maladie) ├á traiter','NOUVELLE_DEMANDE',100),(46,'2026-09-13 19:21:39.000000','\0','Demande n┬░20 (Demande de cong├® maladie) en attente de votre validation','VALIDEE',5),(47,'2026-09-13 19:21:39.000000','\0','Demande n┬░20 (Demande de cong├® maladie) en attente de votre validation','VALIDEE',101),(48,'2026-09-13 19:22:16.000000','\0','Votre demande n┬░20 a ete validee','VALIDEE',35),(49,'2026-09-13 19:22:21.000000','\0','Le document de votre demande n┬░20 est disponible','DOCUMENT_DISPONIBLE',35),(50,'2026-09-13 19:22:25.000000','\0','Le document de votre demande n┬░20 a ├®t├® sign├® et cachet├®, il reste disponible au t├®l├®chargement','SIGNEE',35);
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `password_reset_tokens`
--

DROP TABLE IF EXISTS `password_reset_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `password_reset_tokens` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `token` varchar(64) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK71lqwbwtklmljk3qlsugr1mig` (`token`),
  KEY `FKk3ndxg5xp6v7wd4gjyusp15gq` (`user_id`),
  CONSTRAINT `FKk3ndxg5xp6v7wd4gjyusp15gq` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `password_reset_tokens`
--

LOCK TABLES `password_reset_tokens` WRITE;
/*!40000 ALTER TABLE `password_reset_tokens` DISABLE KEYS */;
INSERT INTO `password_reset_tokens` VALUES (2,'2026-09-07 18:56:39.000000','2026-09-07 19:26:39.000000','5810847d78812a6991957413521104744f0249d1cd04823fa3a42e58598fbec5',7),(15,'2026-09-08 20:55:34.000000','2026-09-08 21:25:34.000000','d6456f4dc6d1704f4dd3c7f344943d19d687cc70575f2603a9afe22ef9b30fb6',2);
/*!40000 ALTER TABLE `password_reset_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pieces_justificatives`
--

DROP TABLE IF EXISTS `pieces_justificatives`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `pieces_justificatives` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `date_depot` datetime(6) NOT NULL,
  `nom_interne` varchar(500) NOT NULL,
  `nom_original` varchar(500) NOT NULL,
  `taille_octets` bigint(20) NOT NULL,
  `type_mime` varchar(100) NOT NULL,
  `demande_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKoviolujlx0x0p6yub0ik11om5` (`nom_interne`),
  KEY `FKn2ix0p3t2sb83kadf9ydlcry7` (`demande_id`),
  CONSTRAINT `FKn2ix0p3t2sb83kadf9ydlcry7` FOREIGN KEY (`demande_id`) REFERENCES `demandes_documents` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pieces_justificatives`
--

LOCK TABLES `pieces_justificatives` WRITE;
/*!40000 ALTER TABLE `pieces_justificatives` DISABLE KEYS */;
INSERT INTO `pieces_justificatives` VALUES (4,'2026-09-08 20:40:34.000000','91cfd7b13a8f47eda9cf96310ed8d48e.pdf','uploade_test.pdf',218,'application/pdf',12);
/*!40000 ALTER TABLE `pieces_justificatives` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `roles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` enum('ADMIN','CHEF_SERVICE','DIRECTION','EMPLOYE','RH') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKofx66keruapi6vyqpv6f2or37` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,'ADMIN'),(3,'CHEF_SERVICE'),(5,'DIRECTION'),(2,'EMPLOYE'),(4,'RH');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  KEY `FKp56c1712k691lhsyewcssf40f` (`role_id`),
  CONSTRAINT `FKp56c1712k691lhsyewcssf40f` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=103 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'','2026-09-07 18:24:55.000000','admin@localhost','admin','admin','$2a$10$PRnAfR2a259Oh18oJL55oOJQPSb0MWAj3.0c5Izw1sTrXFP0/Be2e',1),(2,'','2026-09-07 18:24:55.000000','user@localhost','Test','User','$2a$10$kDC04Kr5nx1jsN4Q/sdp9u15gZ3B06867O/JHatW9G0YX7EmucYcC',2),(3,'\0','2026-09-07 18:24:56.000000','disabled@localhost','Disabled','User','$2a$10$9L7Fy3qW6EFclEBmb3aJ5eMtHsSidRnM.EVFfOQZZGpCvfp1LSN.a',2),(4,'','2026-09-07 18:51:26.000000','chef@localhost','chef','Audit','$2a$10$VMGqRqHq8iXuws1zBO5bp.u5XbCx6EEDQZ8CPSeUi/6qVahB5ofrK',3),(5,'','2026-09-07 18:51:27.000000','rh@localhost','rh','Audit','$2a$10$ludexpNNXQ/fe/m6LlZ2lu3Gz9FB.o8o5yTqxCDDIyYI5hJuokeYC',4),(6,'','2026-09-07 18:51:27.000000','direction@localhost','direction','Audit','$2a$10$mQjelYRI7qHeQjMJRtwuQuqVHWP7vWUSU9JhUk.T3B7Mr55Txt/4S',5),(7,'\0','2026-09-07 18:51:27.000000','reset@localhost','reset','Audit','$2a$10$Aa9HeCSISsioqmprwgnFPO/XpoI42qtPrvCf/1gEwHdJrM047GOUq',2),(35,'','2026-09-10 19:19:26.000000','youssef@gmail.com','Youssef','Lamaidar','$2a$10$RubIBZ/UQq2bbssUb4WcPetMBmQxeumjRmLnLgbqmh5wy8K9QErqi',2),(100,'','2026-09-13 18:22:52.000000','chef@gmail.com','zahra','bouchane','$2a$10$gIGn43rb6uXOdZvDOqKtCOXHZqumFDcMR31UK20NF4sZA8e.iafzm',3),(101,'','2026-09-13 18:23:28.000000','ayamouine@gmail.com','aya','mouine','$2a$10$..P17sZA3DVuIjt/K1snWepeYPCOtCYYO0Muu6x/zy.8UO.VR1xkG',4),(102,'','2026-09-13 18:24:27.000000','rihab_direct@gmail.com','rihab','lamaidar','$2a$10$s5J24pFQ9tN9U3vXSBs65.zqxzFaqrUrz7kZ849rF55AOLyd5C9P2',5);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'workflow_rh'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-09-13 20:30:09
