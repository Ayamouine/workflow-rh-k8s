package ma.fstsettat.workflowrh.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import ma.fstsettat.workflowrh.entity.ModeleDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;

/**
 * FN22 - Bootstrap de la bibliothèque des modèles de document.
 *
 * <p>Au démarrage, les huit modèles officiels de la FST Settat sont créés s'ils
 * n'existent pas. Un contenu « placeholder » legacy (ancienne maquette FN22,
 * détecté par le marqueur {@code Identite :}) ou un seed officiel antérieur
 * (rédaction FN22 antérieure à la présente version) est remplacé par la
 * rédaction officielle correspondante : la BDD converge ainsi vers la dernière
 * version du catalogue sans jamais écraser un contenu personnalisé (FN10).</p>
 *
 * <p>Sur MySQL/MariaDB, la colonne {@code contenu} est défensivement forcée en
 * {@code LONGTEXT} avant tout insert : l'entité ({@code @Lob}) peut être
 * recréée en type trop court par {@code ddl-auto=update}, ce qui déclenchait
 * « Data too long for column 'contenu' » et cassait la génération FN22.</p>
 *
 * <p>Les contenus personnalisés créés par les utilisateurs (bibliothèque FN10)
 * ne sont jamais écrasés ni recréés : le seed est strictement idempotent.</p>
 *
 * <p>Chaque gabarit utilise la mini-syntaxe du moteur PDF FN22 :</p>
 * <ul>
 *   <li>{@code # TITRE} → titre du document</li>
 *   <li>{@code ## Section} → sous-titre</li>
 *   <li>{@code | label | valeur |} → ligne du tableau d'identification</li>
 *   <li>{@code ---} → filet horizontal</li>
 *   <li>{@code ===VALIDATIONS===} → table des avis réels du circuit de
 *   validation (FN22/FN12) : rôle, acteur, décision, date, commentaire si
 *   disponible. Rien n'est rendu si aucune validation n'est enregistrée.</li>
 *   <li>{@code ===SIGNATURES===} → zone de signature</li>
 * </ul>
 */
@Configuration
public class ModeleDocumentInitializer {

    private static final Logger log = LoggerFactory.getLogger(ModeleDocumentInitializer.class);

    /** Marqueur des contenus legacy produits par l'ancienne maquette FN22. */
    private static final String MARQUEUR_LEGACY = "Identite :";

    /** Ligne du marqueur des gabarits : table des avis réels du circuit (FN22). */
    private static final String VALIDATIONS_MARKER_LIGNE = "===VALIDATIONS===\n";

    private final ModeleDocumentRepository repository;
    private final DataSource dataSource;

    public ModeleDocumentInitializer(ModeleDocumentRepository repository, DataSource dataSource) {
        this.repository = repository;
        this.dataSource = dataSource;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init(ApplicationReadyEvent ev) {
        garantirCatalogues();
    }

    /**
     * (Ré)crée les modèles par défaut manquants, met à niveau les anciens
     * seeds (rédactions officielles antérieures) et neutralise l'ancien doublon
     * « ATT_TRAVAIL ». Idempotent et sûr à rejouer ; utilisé aussi par les
     * tests d'intégration.
     */
    public void garantirCatalogues() {
        assurerColonneContenu();
        GABARITS.forEach(this::garantir);
        desactiverDoublonLegacy();
    }

    /**
     * FN22 - Neutralise l'ancien doublon « ATT_TRAVAIL » (ancienne version du
     * code officiel, seedée par une maquette antérieure, avec un contenu
     * « placeholder »). Désactivé, jamais supprimé : l'enregistrement et ses
     * relations éventuelles sont conservés, et la résolution du modèle actif
     * (FN10) ne le sélectionne plus.
     */
    private void desactiverDoublonLegacy() {
        repository.findByCode("ATT_TRAVAIL")
                .filter(ModeleDocument::isActive)
                .ifPresent(ancien -> {
                    ancien.setActive(false);
                    repository.save(ancien);
                    log.info("FN22 - Ancien doublon dédoublonné (désactivé) : code ATT_TRAVAIL (id {})", ancien.getId());
                });
    }

    /** Force {@code contenu} en LONGTEXT sur MySQL/MariaDB (ignoré ailleurs). */
    private void assurerColonneContenu() {
        try (Connection c = dataSource.getConnection()) {
            DatabaseMetaData meta = c.getMetaData();
            String produit = meta.getDatabaseProductName();
            if (produit != null
                    && (produit.toLowerCase().contains("mysql") || produit.toLowerCase().contains("mariadb"))) {
                try (Statement st = c.createStatement()) {
                    st.executeUpdate("ALTER TABLE modeles_documents MODIFY COLUMN contenu LONGTEXT NOT NULL");
                    log.info("FN22 - Colonne modeles_documents.contenu vérifiée/en LONGTEXT (MySQL/MariaDB)");
                }
            }
        } catch (Exception e) {
            log.warn("FN22 - Colonne contenu non ajustée (environnement non MySQL ou table absente) : {}",
                    e.getMessage());
        }
    }

    private void garantir(GabaritDefaut g) {
        Optional<ModeleDocument> existant = repository.findByCode(g.code());
        if (existant.isEmpty()) {
            ModeleDocument modele = new ModeleDocument();
            modele.setCode(g.code());
            modele.setNom(g.nom());
            modele.setTypeDocument(g.type());
            modele.setContenu(g.contenu());
            modele.setActive(true);
            repository.save(modele);
            log.info("FN22 - Modèle de document par défaut créé : {} ({})", g.code(), g.nom());
        } else {
            ModeleDocument modele = existant.get();
            boolean contenuLegacy = modele.getContenu() != null
                    && modele.getContenu().contains(MARQUEUR_LEGACY);
            // Rédaction officielle antérieure : contenu valide mais pas la toute
            // dernière version (par ex. la rédaction FN22 précédente). Comparaison
            // normalisée (nouvelle ligne terminale indifférente).
            boolean contenuSeedAncien = !contenuLegacy && modele.getContenu() != null
                    && estContenuOfficielAnterieur(g.code(), modele.getContenu());
            if (contenuLegacy || contenuSeedAncien) {
                modele.setNom(g.nom());
                modele.setTypeDocument(g.type());
                modele.setContenu(g.contenu());
                modele.setActive(true);
                repository.save(modele);
                log.info("FN22 - Modèle de document {} mis à niveau vers la rédaction officielle : {}",
                        contenuLegacy ? "placeholder legacy" : "rédaction antérieure", g.code());
            }
        }
    }

    /** Évalue si un contenu en base correspond à une rédaction officielle antérieure. */
    private static boolean estContenuOfficielAnterieur(String code, String contenu) {
        List<String> formes = CONTENUS_ANTERIEURS.get(code);
        if (formes == null) {
            return false;
        }
        String normalise = contenu.stripTrailing();
        return formes.stream().anyMatch(f -> f.equals(normalise));
    }

    /** Comparaison insensible à la nouvelle ligne terminale (gabarits Java vs base). */
    private static String normalise(String s) {
        return s == null ? "" : s.stripTrailing();
    }

    /**
     * Formes « anciennes » reconnues pour un code : la rédaction FN22 précédente
     * dans ses trois variantes historiques — marqueur absent, marqueur entre le
     * séparateur {@code ---} et {@code ===SIGNATURES===}, et marqueur avant le
     * séparateur {@code ---} (les premiers seeds plaçaient le marqueur avant).
     */
    private static List<String> formesAnterieures(String redactionPrecedente) {
        String sansMarqueur = redactionPrecedente.replace(VALIDATIONS_MARKER_LIGNE, "");
        String radical = redactionPrecedente.replace("---\n" + VALIDATIONS_MARKER_LIGNE, "---\n");
        String avecMarqueur = radical.contains(VALIDATIONS_MARKER_LIGNE)
                ? radical
                : radical.replace("---\n===SIGNATURES===", VALIDATIONS_MARKER_LIGNE + "---\n===SIGNATURES===");
        List<String> formes = new java.util.ArrayList<>();
        for (String f : new String[] {
                normalise(redactionPrecedente), normalise(sansMarqueur), normalise(avecMarqueur) }) {
            if (!formes.contains(f)) {
                formes.add(f);
            }
        }
        return formes;
    }

    // ---------------------------------------------------------------------
    // Rédactions officielles ANTÉRIEURES (FN22 précédente) — uniquement pour
    // détecter et mettre à niveau les contenus déjà en base.
    // ---------------------------------------------------------------------

    private static final String V1_ATT_TRAV = """
            # Attestation de travail

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Type de document | {{type_document}} |
            | Date de la demande | {{date_demande}} |

            Je soussigné(e), au nom de la Faculté des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} exerce, en qualité de personnel de l'établissement, des fonctions au sein de la faculté dans le cadre du contrat en vigueur.

            La présente attestation de travail est délivrée à l'intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V1_ATT_SAL = """
            # Attestation de salaire

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Type de document | {{type_document}} |
            | Date de la demande | {{date_demande}} |

            Je soussigné(e), au nom de la Faculté des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}} perçoit un salaire dans le cadre des fonctions qu'il / elle exerce au sein de l'établissement.

            La présente attestation de salaire est délivrée à l'intéressé(e) pour tout usage conforme à la loi (avenant aux emprunts, régularisations administratives, etc.).

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V1_CONGE_ANN = """
            # Demande de congé annuel

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Période souhaitée | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l'octroi d'un congé annuel dont la période est précisée ci-dessus.

            {{description_demande}}

            Le présent congé est soumis à l'approbation du responsable compétent conformément au circuit de validation en vigueur.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===VALIDATIONS===
            ===SIGNATURES===
            """;

    private static final String V1_CONGE_EXC = """
            # Demande de congé exceptionnel

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Motif | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l'octroi d'un congé exceptionnel dont le motif est précisé ci-dessus.

            {{description_demande}}

            Cette demande est présentée pour considération par le responsable compétent, conformément à la réglementation en vigueur.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===VALIDATIONS===
            ===SIGNATURES===
            """;

    private static final String V1_CONGE_MAL = """
            # Demande de congé maladie

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Motif | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite un congé de maladie justifié par le document médical joint à la présente demande.

            {{description_demande}}

            La présente demande sera transmise au responsable compétent pour approbation, conformément à la réglementation en vigueur.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===VALIDATIONS===
            ===SIGNATURES===
            """;

    private static final String V1_ORD_MISS = """
            # Ordre de mission

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Objet de la mission | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Il est demandé à toutes autorités civiles et militaires ainsi qu'aux services de l'Université Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}} dans le cadre de l'objet précisé ci-dessus.

            Déroulement et motifs : {{description_demande}}

            La présente mission est régie par la réglementation en vigueur de l'Université Hassan 1er.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V1_AUT_ABS = """
            # Demande d'autorisation d'absence

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Motif | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d'absence pour le motif précisé ci-dessus.

            {{description_demande}}

            Cette demande est soumise à l'approbation du responsable compétent conformément au circuit de validation en vigueur.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===VALIDATIONS===
            ===SIGNATURES===
            """;

    private static final String V1_DOC_ADMIN = """
            # Document administratif

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Objet | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Le présent document administratif est établi pour le compte de Madame / Monsieur {{demandeur_nom_complet}}, dans le cadre de la faculté.

            Objet de la demande : {{objet_demande}}
            Détail : {{description_demande}}

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===VALIDATIONS===
            ===SIGNATURES===
            """;

    // ---------------------------------------------------------------------
    // Rédaction officielle FN22 ANTÉRIEURE (version pré-installée réellement
    // en base pour la plupart des BDD existantes) : détectée puis mise à
    // niveau vers la nouvelle rédaction officielle FST Settat.
    // ---------------------------------------------------------------------

    private static final String V2_ATT_TRAV = """
            # Attestation de travail

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Date de la demande | {{date_demande}} |

            Je soussigné(e), agissant au nom de la Faculté des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} est membre du personnel de l'établissement et exerce ses fonctions au sein de la faculté, dans le cadre du contrat en vigueur.

            La présente attestation est délivrée à l'intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V2_ATT_SAL = """
            # Attestation de salaire

            | Référence | {{reference_demande}} |
            | Intéressé(e) | {{demandeur_nom_complet}} |
            | Date de la demande | {{date_demande}} |

            Je soussigné(e), agissant au nom de la Faculté des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}}, en sa qualité de membre du personnel de l'établissement, perçoit un salaire dans le cadre du contrat en vigueur.

            La présente attestation est délivrée à l'intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V2_CONGE_ANN = """
            # Demande de congé annuel

            À
            Monsieur le Doyen
            de la Faculté des Sciences et Techniques de Settat

            | Référence | {{reference_demande}} |
            | Nom et prénom | {{demandeur_nom_complet}} |
            | Période souhaitée | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l'octroi d'un congé annuel pour la période précisée ci-dessus.

            {{description_demande}}

            Le présent congé est sollicité dans le cadre de la réglementation en vigueur.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V2_CONGE_EXC = """
            # Demande de congé exceptionnel

            À
            Monsieur le Doyen
            de la Faculté des Sciences et Techniques de Settat

            | Référence | {{reference_demande}} |
            | Nom et prénom | {{demandeur_nom_complet}} |
            | Objet de la demande | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l'octroi d'un congé exceptionnel dont l'objet est exposé ci-après.

            {{description_demande}}

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V2_CONGE_MAL = """
            # Demande de congé de maladie

            À
            Monsieur le Doyen
            de la Faculté des Sciences et Techniques de Settat

            | Référence | {{reference_demande}} |
            | Nom et prénom | {{demandeur_nom_complet}} |
            | Objet de la demande | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite un congé de maladie justifié par le document médical joint à la présente demande.

            {{description_demande}}

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V2_ORD_MISS = """
            # Ordre de mission

            | Référence | {{reference_demande}} |
            | Nom et prénom | {{demandeur_nom_complet}} |
            | Objet de la mission | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Il est demandé à toutes autorités civiles et militaires et à tous services de l'Université Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}}, dont l'objet est précisé ci-dessus.

            Déroulement et motifs de la mission : {{description_demande}}

            La présente mission est régie par la réglementation en vigueur de l'Université Hassan 1er.

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V2_AUT_ABS = """
            # Demande d'autorisation d'absence

            À
            Monsieur le Doyen
            de la Faculté des Sciences et Techniques de Settat

            | Référence | {{reference_demande}} |
            | Nom et prénom | {{demandeur_nom_complet}} |
            | Objet de la demande | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d'absence dont l'objet est exposé ci-après.

            {{description_demande}}

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    private static final String V2_DOC_ADMIN = """
            # Demande de document administratif

            À
            Monsieur le Doyen
            de la Faculté des Sciences et Techniques de Settat

            | Référence | {{reference_demande}} |
            | Nom et prénom | {{demandeur_nom_complet}} |
            | Document sollicité | {{objet_demande}} |
            | Date de la demande | {{date_demande}} |

            Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite la délivrance du document administratif mentionné ci-dessus.

            {{description_demande}}

            Fait à Settat, le {{date_demande_longue}}.

            ---
            ===SIGNATURES===
            """;

    /** Réunit et dédoublonne plusieurs listes de formes antérieures. */
    @SafeVarargs
    private static List<String> fusionner(List<String>... listes) {
        java.util.LinkedHashSet<String> formes = new java.util.LinkedHashSet<>();
        for (List<String> liste : listes) {
            formes.addAll(liste);
        }
        return List.copyOf(formes);
    }

    private static final Map<String, List<String>> CONTENUS_ANTERIEURS = Map.of(
            "ATT_TRAV", fusionner(formesAnterieures(V1_ATT_TRAV), formesAnterieures(V2_ATT_TRAV)),
            "ATT_SAL", fusionner(formesAnterieures(V1_ATT_SAL), formesAnterieures(V2_ATT_SAL)),
            "CONGE_ANN", fusionner(formesAnterieures(V1_CONGE_ANN), formesAnterieures(V2_CONGE_ANN)),
            "CONGE_EXC", fusionner(formesAnterieures(V1_CONGE_EXC), formesAnterieures(V2_CONGE_EXC)),
            "CONGE_MAL", fusionner(formesAnterieures(V1_CONGE_MAL), formesAnterieures(V2_CONGE_MAL)),
            "ORD_MISS", fusionner(formesAnterieures(V1_ORD_MISS), formesAnterieures(V2_ORD_MISS)),
            "AUT_ABS", fusionner(formesAnterieures(V1_AUT_ABS), formesAnterieures(V2_AUT_ABS)),
            "DOC_ADMIN", fusionner(formesAnterieures(V1_DOC_ADMIN), formesAnterieures(V2_DOC_ADMIN)));

    // ---------------------------------------------------------------------
    // Catalogue officiel des huit modèles de la FST Settat (rédaction finale).
    // Corps du document en français, en-tête institutionnel bilingue géré par
    // le moteur. Les demandes (congé annuel, exceptionnel, absence, document
    // administratif) affichent les avis RÉELS du circuit via le marqueur
    // ===VALIDATIONS=== (FN22/FN12) ; attestations, ordre de mission et
    // notification de congé de maladie sont signés par le Doyen (cachet).
    // Variables supportées (données réelles, catégorie A/B) :
    // demandeur_prenom, demandeur_nom, demandeur_nom_complet, demandeur_email,
    // date_demande, date_demande_longue, date_generation, date_generation_longue,
    // reference_demande, objet_demande, description_demande, type_document,
    // statut_demande, service_demande, signataire_fonction, date_debut,
    // date_fin, nombre_jours, motif_conge, date_absence, heure_debut, heure_fin,
    // destination, date_depart, date_retour, objet_mission, moyen_transport,
    // nombre_exemplaires, motif_demande, periode_concernee, nature_document,
    // observation, periode_conge, duree_jours, duree_mission, annee_concernee.
    // ---------------------------------------------------------------------

    private static final List<GabaritDefaut> GABARITS = List.of(
            new GabaritDefaut("ATT_TRAV", "Attestation de travail", TypeDocument.ATTESTATION_TRAVAIL,
                    """
                    # Attestation de travail

                    | Référence | {{reference_demande}} |
                    | Intéressé(e) | {{demandeur_nom_complet}} |
                    | Date de la demande | {{date_demande}} |

                    Je soussigné(e), Doyen de la Faculté des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} est membre du personnel de la Faculté des Sciences et Techniques de Settat et exerce, au titre du contrat en vigueur, des fonctions au sein de l'établissement.

                    La présente attestation de travail est délivrée à l'intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

                    Fait à Settat, le {{date_demande_longue}}.

                    ---
                    ===SIGNATURES===
                    """),
            new GabaritDefaut("ATT_SAL", "Attestation de salaire", TypeDocument.ATTESTATION_SALAIRE,
                    """
                    # Attestation de salaire

                    | Référence | {{reference_demande}} |
                    | Intéressé(e) | {{demandeur_nom_complet}} |
                    | Date de la demande | {{date_demande}} |

                    Je soussigné(e), Doyen de la Faculté des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, perçoit une rémunération mensuelle versée régulièrement par l'établissement au titre de ses fonctions.

                    La présente attestation de salaire est délivrée à l'intéressé(e) pour tout usage conforme à la réglementation en vigueur, sans mention de montant.

                    Fait à Settat, le {{date_demande_longue}}.

                    ---
                    ===SIGNATURES===
                    """),
            new GabaritDefaut("CONGE_ANN", "Congé annuel", TypeDocument.CONGE_ANNUEL,
                    """
                    # Demande de congé annuel

                    À
                    Monsieur le Doyen
                    de la Faculté des Sciences et Techniques de Settat

                    | Référence | {{reference_demande}} |
                    | Nom et prénom | {{demandeur_nom_complet}} |
                    | Date de la demande | {{date_demande}} |

                    Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l'octroi d'un congé annuel au titre de l'année {{annee_concernee}} :

                    | Période demandée | {{periode_conge}} |
                    | Durée | {{duree_jours}} |

                    {{description_demande}}

                    La présente demande est soumise à l'appréciation du chef de service et du service des ressources humaines, conformément à la réglementation en vigueur.

                    Fait à Settat, le {{date_demande_longue}}.

                    ---
                    ===VALIDATIONS===
                    ===SIGNATURES===
                    """),
            new GabaritDefaut("CONGE_EXC", "Congé exceptionnel", TypeDocument.CONGE_EXCEPTIONNEL,
                    """
                    # Demande de congé exceptionnel

                    À
                    Monsieur le Doyen
                    de la Faculté des Sciences et Techniques de Settat

                    | Référence | {{reference_demande}} |
                    | Nom et prénom | {{demandeur_nom_complet}} |
                    | Date de la demande | {{date_demande}} |

                    Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l'octroi d'un congé exceptionnel pour le motif suivant : {{motif_conge}}

                    | Période demandée | {{periode_conge}} |
                    | Durée | {{duree_jours}} |

                    {{description_demande}}

                    La présente demande est soumise à l'appréciation des responsables compétents, conformément à la réglementation en vigueur.

                    Fait à Settat, le {{date_demande_longue}}.

                    ---
                    ===VALIDATIONS===
                    ===SIGNATURES===
                    """),
            new GabaritDefaut("CONGE_MAL", "Congé maladie", TypeDocument.CONGE_MALADIE,
                    """
                    # Notification de congé de maladie

                    La Faculté des Sciences et Techniques de Settat, agissant par son service des ressources humaines, notifie à Madame / Monsieur {{demandeur_nom_complet}} la prise en compte de son congé de maladie :

                    | Référence | {{reference_demande}} |
                    | Nom et prénom | {{demandeur_nom_complet}} |
                    | Période | {{periode_conge}} |
                    | Durée | {{duree_jours}} |

                    Le congé de maladie est pris en compte conformément aux pièces justificatives fournies avec la demande, dans le cadre de la réglementation en vigueur en matière de congés de maladie.

                    Pendant cette période, l'intéressé(e) demeure assujetti(e) aux obligations prévues par la réglementation applicable.

                    Fait à Settat, le {{date_generation_longue}}.

                    ---
                    ===SIGNATURES===
                    """),
            new GabaritDefaut("ORD_MISS", "Ordre de mission", TypeDocument.ORDRE_MISSION,
                    """
                    # Ordre de mission

                    | Référence | {{reference_demande}} |
                    | Intéressé(e) | {{demandeur_nom_complet}} |
                    | Destination | {{destination}} |
                    | Date de départ | {{date_depart}} |
                    | Date de retour | {{date_retour}} |
                    | Durée | {{duree_mission}} |
                    | Objet de la mission | {{objet_mission}} |
                    | Moyen de transport | {{moyen_transport}} |

                    Il est demandé à toutes autorités civiles et militaires ainsi qu'aux services de l'Université Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}}, dont l'objet et les modalités figurent ci-dessus.

                    Les frais de mission sont pris en charge conformément à la réglementation de l'Université Hassan 1er.

                    Fait à Settat, le {{date_generation_longue}}.

                    ---
                    ===SIGNATURES===
                    """),
            new GabaritDefaut("AUT_ABS", "Autorisation d'absence", TypeDocument.AUTORISATION_ABSENCE,
                    """
                    # Demande d'autorisation d'absence

                    À
                    Monsieur le Doyen
                    de la Faculté des Sciences et Techniques de Settat

                    | Référence | {{reference_demande}} |
                    | Nom et prénom | {{demandeur_nom_complet}} |
                    | Date de la demande | {{date_demande}} |

                    Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d'absence pour le motif suivant : {{motif_conge}}

                    | Date d'absence | {{date_absence}} |
                    | De | {{heure_debut}} |
                    | À | {{heure_fin}} |

                    {{description_demande}}

                    La présente demande est soumise à l'appréciation du chef de service et du service des ressources humaines, conformément à la réglementation en vigueur.

                    Fait à Settat, le {{date_demande_longue}}.

                    ---
                    ===VALIDATIONS===
                    ===SIGNATURES===
                    """),
            new GabaritDefaut("DOC_ADMIN", "Document administratif", TypeDocument.DOCUMENT_ADMINISTRATIF,
                    """
                    # Demande de document administratif

                    À
                    Monsieur le Doyen
                    de la Faculté des Sciences et Techniques de Settat

                    | Référence | {{reference_demande}} |
                    | Nom et prénom | {{demandeur_nom_complet}} |
                    | Date de la demande | {{date_demande}} |

                    Madame / Monsieur {{demandeur_nom_complet}} sollicite la délivrance du document administratif suivant :

                    | Nature du document | {{nature_document}} |
                    | Objet de la demande | {{objet_demande}} |
                    | Nombre d'exemplaires | {{nombre_exemplaires}} |

                    {{description_demande}}

                    Fait à Settat, le {{date_demande_longue}}.

                    ---
                    ## Réservé à l'administration

                    ===VALIDATIONS===

                    ===SIGNATURES===
                    """));

    private record GabaritDefaut(String code, String nom, TypeDocument type, String contenu) {
    }
}