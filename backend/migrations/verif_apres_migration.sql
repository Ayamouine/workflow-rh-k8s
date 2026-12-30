USE workflow_rh;
SELECT '== DOUBLONS ACTIFS PAR TYPE ==' AS info;
SELECT type_document, COUNT(*) AS modeles_actifs
FROM modeles_documents WHERE active = 1 GROUP BY type_document HAVING COUNT(*) > 1;

SELECT '== DOUBLON LEGACY ATT_TRAVAIL ==' AS info;
SELECT id, code, active FROM modeles_documents WHERE code = 'ATT_TRAVAIL';

SELECT '== 8 MODELES OFFICIELS ==' AS info;
SELECT id, code, active,
       (LOCATE('===VALIDATIONS===', contenu) > 0) AS zone_validations,
       (LOCATE('Identite :', contenu) > 0) AS contenu_legacy,
       CHAR_LENGTH(contenu) AS taille
FROM modeles_documents ORDER BY id;

SELECT '== FIN DE CONTENU DOC_ADMIN (preuve brute) ==' AS info;
SELECT id, HEX(RIGHT(contenu, 45)) AS fin_contenu FROM modeles_documents WHERE code='DOC_ADMIN';