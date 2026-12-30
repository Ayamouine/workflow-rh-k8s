-- FN22 - RÃ©daction finale des huit modÃ¨les officiels de la FST Settat.
-- Migration idempotente : UPDATE par code, sans suppression, sans doublon.
-- Seuls sont mis Ã  niveau les contenus legacy (marqueur Â« Identite : Â») ou
-- une rÃ©daction officielle antÃ©rieure (avec / sans le marqueur ===VALIDATIONS===).
-- Un contenu personnalisÃ© (FN10) n'est jamais Ã©crasÃ©.
SET NAMES utf8mb4;

UPDATE modeles_documents SET
    nom = 'Attestation de travail',
    active = 1,
    contenu = '# Attestation de travail

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), agissant au nom de la Faculté des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} est membre du personnel de l''établissement et exerce ses fonctions au sein de la faculté, dans le cadre du contrat en vigueur.

La présente attestation est délivrée à l''intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
WHERE code = 'ATT_TRAV'
  AND contenu <> '# Attestation de travail

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), agissant au nom de la Faculté des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} est membre du personnel de l''établissement et exerce ses fonctions au sein de la faculté, dans le cadre du contrat en vigueur.

La présente attestation est délivrée à l''intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Attestation de travail

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Type de document | {{type_document}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), au nom de la Faculté des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} exerce, en qualité de personnel de l''établissement, des fonctions au sein de la faculté dans le cadre du contrat en vigueur.

La présente attestation de travail est délivrée à l''intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Attestation de travail

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Type de document | {{type_document}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), au nom de la Faculté des Sciences et Techniques de Settat, atteste que Madame / Monsieur {{demandeur_nom_complet}} exerce, en qualité de personnel de l''établissement, des fonctions au sein de la faculté dans le cadre du contrat en vigueur.

La présente attestation de travail est délivrée à l''intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

UPDATE modeles_documents SET
    nom = 'Attestation de salaire',
    active = 1,
    contenu = '# Attestation de salaire

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), agissant au nom de la Faculté des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}}, en sa qualité de membre du personnel de l''établissement, perçoit un salaire dans le cadre du contrat en vigueur.

La présente attestation est délivrée à l''intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
WHERE code = 'ATT_SAL'
  AND contenu <> '# Attestation de salaire

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), agissant au nom de la Faculté des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}}, en sa qualité de membre du personnel de l''établissement, perçoit un salaire dans le cadre du contrat en vigueur.

La présente attestation est délivrée à l''intéressé(e) pour valoir ce que de droit et servir en cas de besoin.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Attestation de salaire

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Type de document | {{type_document}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), au nom de la Faculté des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}} perçoit un salaire dans le cadre des fonctions qu''il / elle exerce au sein de l''établissement.

La présente attestation de salaire est délivrée à l''intéressé(e) pour tout usage conforme à la loi (avenant aux emprunts, régularisations administratives, etc.).

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Attestation de salaire

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Type de document | {{type_document}} |
| Date de la demande | {{date_demande}} |

Je soussigné(e), au nom de la Faculté des Sciences et Techniques de Settat, certifie que Madame / Monsieur {{demandeur_nom_complet}} perçoit un salaire dans le cadre des fonctions qu''il / elle exerce au sein de l''établissement.

La présente attestation de salaire est délivrée à l''intéressé(e) pour tout usage conforme à la loi (avenant aux emprunts, régularisations administratives, etc.).

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

UPDATE modeles_documents SET
    nom = 'Congé annuel',
    active = 1,
    contenu = '# Demande de congé annuel

À
Monsieur le Doyen
de la Faculté des Sciences et Techniques de Settat

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Période souhaitée | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé annuel pour la période précisée ci-dessus.

{{description_demande}}

Le présent congé est sollicité dans le cadre de la réglementation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
WHERE code = 'CONGE_ANN'
  AND contenu <> '# Demande de congé annuel

À
Monsieur le Doyen
de la Faculté des Sciences et Techniques de Settat

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Période souhaitée | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé annuel pour la période précisée ci-dessus.

{{description_demande}}

Le présent congé est sollicité dans le cadre de la réglementation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Demande de congé annuel

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Période souhaitée | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé annuel dont la période est précisée ci-dessus.

{{description_demande}}

Le présent congé est soumis à l''approbation du responsable compétent conformément au circuit de validation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===VALIDATIONS===
===SIGNATURES===', '# Demande de congé annuel

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Période souhaitée | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé annuel dont la période est précisée ci-dessus.

{{description_demande}}

Le présent congé est soumis à l''approbation du responsable compétent conformément au circuit de validation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Demande de congé annuel

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Période souhaitée | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé annuel dont la période est précisée ci-dessus.

{{description_demande}}

Le présent congé est soumis à l''approbation du responsable compétent conformément au circuit de validation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

UPDATE modeles_documents SET
    nom = 'Congé exceptionnel',
    active = 1,
    contenu = '# Demande de congé exceptionnel

À
Monsieur le Doyen
de la Faculté des Sciences et Techniques de Settat

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Objet de la demande | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé exceptionnel dont l''objet est exposé ci-après.

{{description_demande}}

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
WHERE code = 'CONGE_EXC'
  AND contenu <> '# Demande de congé exceptionnel

À
Monsieur le Doyen
de la Faculté des Sciences et Techniques de Settat

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Objet de la demande | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé exceptionnel dont l''objet est exposé ci-après.

{{description_demande}}

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Demande de congé exceptionnel

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé exceptionnel dont le motif est précisé ci-dessus.

{{description_demande}}

Cette demande est présentée pour considération par le responsable compétent, conformément à la réglementation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===VALIDATIONS===
===SIGNATURES===', '# Demande de congé exceptionnel

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé exceptionnel dont le motif est précisé ci-dessus.

{{description_demande}}

Cette demande est présentée pour considération par le responsable compétent, conformément à la réglementation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Demande de congé exceptionnel

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite l''octroi d''un congé exceptionnel dont le motif est précisé ci-dessus.

{{description_demande}}

Cette demande est présentée pour considération par le responsable compétent, conformément à la réglementation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

UPDATE modeles_documents SET
    nom = 'Congé maladie',
    active = 1,
    contenu = '# Demande de congé de maladie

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
'
WHERE code = 'CONGE_MAL'
  AND contenu <> '# Demande de congé de maladie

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
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Demande de congé maladie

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
===SIGNATURES===', '# Demande de congé maladie

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite un congé de maladie justifié par le document médical joint à la présente demande.

{{description_demande}}

La présente demande sera transmise au responsable compétent pour approbation, conformément à la réglementation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Demande de congé maladie

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite un congé de maladie justifié par le document médical joint à la présente demande.

{{description_demande}}

La présente demande sera transmise au responsable compétent pour approbation, conformément à la réglementation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

UPDATE modeles_documents SET
    nom = 'Ordre de mission',
    active = 1,
    contenu = '# Ordre de mission

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Objet de la mission | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Il est demandé à toutes autorités civiles et militaires et à tous services de l''Université Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}}, dont l''objet est précisé ci-dessus.

Déroulement et motifs de la mission : {{description_demande}}

La présente mission est régie par la réglementation en vigueur de l''Université Hassan 1er.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
WHERE code = 'ORD_MISS'
  AND contenu <> '# Ordre de mission

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Objet de la mission | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Il est demandé à toutes autorités civiles et militaires et à tous services de l''Université Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}}, dont l''objet est précisé ci-dessus.

Déroulement et motifs de la mission : {{description_demande}}

La présente mission est régie par la réglementation en vigueur de l''Université Hassan 1er.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Ordre de mission

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Objet de la mission | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Il est demandé à toutes autorités civiles et militaires ainsi qu''aux services de l''Université Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}} dans le cadre de l''objet précisé ci-dessus.

Déroulement et motifs : {{description_demande}}

La présente mission est régie par la réglementation en vigueur de l''Université Hassan 1er.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Ordre de mission

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Objet de la mission | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Il est demandé à toutes autorités civiles et militaires ainsi qu''aux services de l''Université Hassan 1er de faciliter la mission de Madame / Monsieur {{demandeur_nom_complet}} dans le cadre de l''objet précisé ci-dessus.

Déroulement et motifs : {{description_demande}}

La présente mission est régie par la réglementation en vigueur de l''Université Hassan 1er.

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

UPDATE modeles_documents SET
    nom = 'Autorisation d''absence',
    active = 1,
    contenu = '# Demande d''autorisation d''absence

À
Monsieur le Doyen
de la Faculté des Sciences et Techniques de Settat

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Objet de la demande | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d''absence dont l''objet est exposé ci-après.

{{description_demande}}

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
WHERE code = 'AUT_ABS'
  AND contenu <> '# Demande d''autorisation d''absence

À
Monsieur le Doyen
de la Faculté des Sciences et Techniques de Settat

| Référence | {{reference_demande}} |
| Nom et prénom | {{demandeur_nom_complet}} |
| Objet de la demande | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d''absence dont l''objet est exposé ci-après.

{{description_demande}}

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES=== 
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Demande d''autorisation d''absence

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d''absence pour le motif précisé ci-dessus.

{{description_demande}}

Cette demande est soumise à l''approbation du responsable compétent conformément au circuit de validation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===VALIDATIONS===
===SIGNATURES===', '# Demande d''autorisation d''absence

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d''absence pour le motif précisé ci-dessus.

{{description_demande}}

Cette demande est soumise à l''approbation du responsable compétent conformément au circuit de validation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Demande d''autorisation d''absence

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Motif | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Madame / Monsieur {{demandeur_nom_complet}}, membre du personnel de la Faculté des Sciences et Techniques de Settat, sollicite une autorisation d''absence pour le motif précisé ci-dessus.

{{description_demande}}

Cette demande est soumise à l''approbation du responsable compétent conformément au circuit de validation en vigueur.

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

UPDATE modeles_documents SET
    nom = 'Document administratif',
    active = 1,
    contenu = '# Demande de document administratif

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
'
WHERE code = 'DOC_ADMIN'
  AND contenu <> '# Demande de document administratif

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
'
  AND (TRIM(TRAILING '\n' FROM contenu) IN ('# Document administratif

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
===SIGNATURES===', '# Document administratif

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Objet | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Le présent document administratif est établi pour le compte de Madame / Monsieur {{demandeur_nom_complet}}, dans le cadre de la faculté.

Objet de la demande : {{objet_demande}}
Détail : {{description_demande}}

Fait à Settat, le {{date_demande_longue}}.

---
===SIGNATURES===', '# Document administratif

| Référence | {{reference_demande}} |
| Intéressé(e) | {{demandeur_nom_complet}} |
| Objet | {{objet_demande}} |
| Date de la demande | {{date_demande}} |

Le présent document administratif est établi pour le compte de Madame / Monsieur {{demandeur_nom_complet}}, dans le cadre de la faculté.

Objet de la demande : {{objet_demande}}
Détail : {{description_demande}}

Fait à Settat, le {{date_demande_longue}}.

===VALIDATIONS===
---
===SIGNATURES===')
       OR contenu LIKE '%Identite :%');

-- ContrÃ´le : huit modÃ¨les officiels actifs, aucune zone de validation restante.
SELECT id, code, active, TRIM(TRAILING '\n' FROM contenu) LIKE '%===VALIDATIONS===%' AS a_zone_validations FROM modeles_documents WHERE code IN ('ATT_TRAV','ATT_SAL','CONGE_ANN','CONGE_EXC','CONGE_MAL','ORD_MISS','AUT_ABS','DOC_ADMIN') ORDER BY id;