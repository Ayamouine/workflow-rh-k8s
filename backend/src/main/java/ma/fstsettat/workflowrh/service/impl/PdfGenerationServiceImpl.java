package ma.fstsettat.workflowrh.service.impl;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.service.ContexteGenerationPdf;
import ma.fstsettat.workflowrh.service.PdfGenerationService;
import ma.fstsettat.workflowrh.service.ValidationPdf;

/**
 * FN22 - Génération des documents PDF administratifs avec OpenPDF.
 *
 * <p>Mise en page institutionnelle officielle FST Settat (page A4) :</p>
 * <pre>
 *  ┌──────────────────────────────────────────────────────────┐
 *  │ ROYAUME DU MAROC         [LOGO FST]       المملكة المغربية │
 *  │ Université Hassan 1er                     جامعة الحسن الأول │
 *  │ Faculté des Sciences et         كلية العلوم والتقنيات -   │
 *  │ Techniques de Settat                        سطات         │
 *  │ ──────────────────── filet or / bleu ──────────────────── │
 *  │              SERVICE DES RESSOURCES HUMAINES              │
 *  │                    ATTESTATION DE TRAVAIL                 │
 *  │  | Référence            | DEM-STT-2026-0001 |             │
 *  │  | Nom et prénom        | LAMAIDAR YOUSSEF  |             │
 *  │  Corps administratif justifié                            │
 *  │ Fait à Settat, le ...  (aligné à droite)                 │
 *  │                                    Le Doyen               │
 *  │                                    Signature et cachet   │
 *  ├──────────────────────────────────────────────────────────┤
 *  │ FST de Settat — coordonnées — Page X / Y                 │
 *  └──────────────────────────────────────────────────────────┘
 * </pre>
 *
 * <p>Les avis réels du circuit de validation (rôle, acteur, décision,
 * commentaire si disponible, date) sont affichés dans une table dédiée
 * lorsque le gabarit contient le marqueur {@code ===VALIDATIONS===} et que la
 * demande dispose de validations réellement enregistrées (FN22/FN12). Aucune
 * donnée de workflow fictive n'est jamais produite.</p>
 *
 * <p>Le contenu du gabarit (FN10) reste administrable. Mini-syntaxe :</p>
 * <ul>
 *   <li>{@code # TITRE}          → titre du document (centré, bleu nuit)</li>
 *   <li>{@code ## Section}       → intitulé de section</li>
 *   <li>{@code | label | valeur |} → ligne du tableau d'identification</li>
 *   <li>{@code ---}              → filet horizontal</li>
 *   <li>{@code ===VALIDATIONS===} → table des avis réels du circuit (rôle /
 *   acteur / décision / date / commentaire) ; rien si aucune validation</li>
 *   <li>{@code ===SIGNATURES===} → zone de signature</li>
 * </ul>
 *
 * <p>Identité visuelle FST Settat (logo officiel + palette bleu/or), typographie
 * Source Sans 3 embarquée, et représentation arabe de l'en-tête rendue via
 * Java2D (mise en forme RTL correcte), police Amiri embarquée.</p>
 */
@Service
public class PdfGenerationServiceImpl implements PdfGenerationService {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([^{}]+)}}");
    private static final String SIGNATURES_MARKER = "===SIGNATURES===";
    private static final String VALIDATIONS_MARKER = "===VALIDATIONS===";

    /** Types dont la signature est institutionnelle (Doyen de la FST / autorité
     * compétente) et qui bénéficient de la mention « Signature et cachet » :
     * attestations, ordres de mission et notification de congé de maladie.
     * Les demandes sont signées par le demandeur, sans cachet. */
    private static final Set<TypeDocument> TYPES_SIGNATURE_INSTITUTIONNELLE = Set.of(
            TypeDocument.ATTESTATION_TRAVAIL, TypeDocument.ATTESTATION_SALAIRE,
            TypeDocument.ORDRE_MISSION, TypeDocument.CONGE_MALADIE);

    private static final Color VERT_AVIS = new Color(0x1E, 0x84, 0x49);

    // Palette institutionnelle FST Settat (même identité que fstsTheme.ts).
    private static final Color BLEU_FST = new Color(0x0B, 0x4A, 0x8B);
    private static final Color BLEU_FONCE = new Color(0x08, 0x2F, 0x5E);
    private static final Color OR_FST = new Color(0xF2, 0xB3, 0x00);
    private static final Color OR_FONCE = new Color(0xC9, 0x8F, 0x00);
    private static final Color OR_CLAIR = new Color(0xFF, 0xD5, 0x4F);
    private static final Color TEXTE = new Color(0x1E, 0x2A, 0x38);
    private static final Color MUTE = new Color(0x5B, 0x67, 0x74);
    private static final Color LIGNE = new Color(0xC7, 0xD4, 0xE3);
    private static final Color BANDE_INFO = new Color(0xEF, 0xF4, 0xFA);
    private static final Color FOND_CACHET = new Color(0xF3, 0xF7, 0xFB);

    // Coordonnées institutionnelles officielles FST Settat (réf. documents FST).
    static final String ETABLISSEMENT = "Faculté des Sciences et Techniques de Settat — Université Hassan 1er";
    static final String ADRESSE = "FST de Settat, Km 3, B.P. : 577, Route de Casablanca — Settat 26000, Maroc";
    static final String CONTACT = "Tél. : +212 5 23 40 12 00 — E-mail : contact_fsts@uhp.ac.ma";

    /** Texte institutionnel arabe de l'en-tête (rendu par image : RTL correct). */
    private static final List<String> LIGNES_ARABES = List.of(
            "المملكة المغربية",
            "جامعة الحسن الأول",
            "كلية العلوم والتقنيات بسطات");

    private static final Map<String, BaseFont> CACHE_POLICES = new ConcurrentHashMap<>();
    private static byte[] LOGO_OFFICIEL;

    @Override
    public byte[] genererPdf(ContexteGenerationPdf contexte) {
        String contenuSubstitue = substituerVariables(
                contexte.contenuModele(), contexte.variables());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 56f, 56f, 96f, 92f);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new PiedDePage());
            writer.setPdfVersion(PdfWriter.VERSION_1_7);
            String titre = contexte.titre() == null || contexte.titre().isBlank()
                    ? "Document administratif" : contexte.titre();
            document.addTitle(titre);
            document.addAuthor("FST Settat - Workflow RH");
            document.addSubject("Document administratif - FST Settat (FN22)");
            document.open();

            document.add(enteteInstitutionnelle());

            String service = nettoyer(contexte.serviceEmetteur());
            if (!service.isBlank()) {
                document.add(ligneService(service));
            }

            String[] lignes = contenuSubstitue == null || contenuSubstitue.isBlank()
                    ? new String[0]
                    : contenuSubstitue.split("\\r?\\n");

            boolean titrePose = false;

            StringBuilder paragraphe = new StringBuilder();
            List<String[]> infos = new ArrayList<>();

            for (String ligne : lignes) {
                String l = ligne.trim();

                if (l.isEmpty()) {
                    flushParagraphe(document, paragraphe);
                    flushInfos(document, infos);
                    continue;
                }

                if (l.equals(VALIDATIONS_MARKER)) {
                    // Avis réels du circuit (FN22/FN12) : table rendue uniquement
                    // si au moins une validation de workflow est réellement enregistrée.
                    flushParagraphe(document, paragraphe);
                    flushInfos(document, infos);
                    PdfPTable avis = zoneValidations(contexte.validations());
                    if (avis != null) {
                        document.add(avis);
                    }
                    continue;
                }

                if (l.equals(SIGNATURES_MARKER)) {
                    flushParagraphe(document, paragraphe);
                    flushInfos(document, infos);
                    document.add(zoneSignature(contexte));
                    continue;
                }

                if (l.matches("----+")) {
                    flushParagraphe(document, paragraphe);
                    flushInfos(document, infos);
                    document.add(filetHorizontal());
                    continue;
                }

                if (l.startsWith("# ")) {
                    flushParagraphe(document, paragraphe);
                    flushInfos(document, infos);
                    if (!titrePose) {
                        document.add(titreDocument(l.substring(2).trim()));
                        titrePose = true;
                    } else {
                        document.add(sousTitre(l.substring(2).trim()));
                    }
                    continue;
                }

                if (l.startsWith("## ")) {
                    flushParagraphe(document, paragraphe);
                    flushInfos(document, infos);
                    document.add(titreSection(l.substring(3).trim()));
                    continue;
                }

                if (l.startsWith("|") && l.endsWith("|")) {
                    flushParagraphe(document, paragraphe);
                    String[] cellules = l.substring(1, l.length() - 1).split("\\|");
                    if (cellules.length >= 2) {
                        infos.add(new String[]{cellules[0].trim(), cellules[1].trim()});
                    } else {
                        ajoutLigneParagraphe(paragraphe, ligne);
                    }
                    continue;
                }

                if (!infos.isEmpty()) {
                    flushInfos(document, infos);
                }
                ajoutLigneParagraphe(paragraphe, ligne);
            }
            flushParagraphe(document, paragraphe);
            flushInfos(document, infos);

            if (!titrePose && titre != null && !titre.isBlank()) {
                document.add(titreDocument(titre.trim()));
            }

        } catch (Exception e) {
            throw new IllegalStateException("Impossible de générer le document PDF", e);
        } finally {
            document.close();
        }
        return out.toByteArray();
    }

    @Override
    public byte[] genererPdf(String contenuModele, Map<String, String> variables, String titre) {
        return genererPdf(new ContexteGenerationPdf(
                contenuModele, variables, titre, null, null, null, List.of()));
    }

    // ---------------------------------------------------------------------
    // Éléments de la page
    // ---------------------------------------------------------------------

    private void ajoutLigneParagraphe(StringBuilder sb, String ligne) {
        if (sb.length() > 0) {
            sb.append('\n');
        }
        sb.append(ligne);
    }

    private void flushParagraphe(Document document, StringBuilder sb) {
        if (sb == null || sb.length() == 0) {
            return;
        }
        Paragraph p = paragraphe(sb.toString());
        if (p != null) {
            document.add(p);
        }
        sb.setLength(0);
    }

    private void flushInfos(Document document, List<String[]> infos) {
        if (infos == null || infos.isEmpty()) {
            return;
        }
        document.add(tableauInformations(infos));
        infos.clear();
    }

    /** En-tête institutionnel : logo | identité FR | identité AR, puis filets. */
    private PdfPTable enteteInstitutionnelle() throws Exception {
        Image logo = logoFst();

        PdfPTable corps = new PdfPTable(3);
        corps.setWidthPercentage(100);
        corps.setWidths(new float[]{235f, 95f, 150f});
        corps.setHorizontalAlignment(Element.ALIGN_LEFT);
        corps.setSpacingAfter(6f);

        PdfPCell cLogo = new PdfPCell(logo);
        cLogo.setBorder(Rectangle.NO_BORDER);
        cLogo.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cLogo.setHorizontalAlignment(Element.ALIGN_CENTER);
        cLogo.setPadding(0f);

        PdfPCell cIdentite = new PdfPCell();
        cIdentite.setBorder(Rectangle.NO_BORDER);
        cIdentite.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cIdentite.setPaddingLeft(4f);

        Paragraph royaume = new Paragraph("ROYAUME DU MAROC",
                new Font(police("SourceSans3-Bold"), 9f, Font.NORMAL, OR_FONCE));
        royaume.setSpacingAfter(3f);
        royaume.setAlignment(Element.ALIGN_LEFT);
        Paragraph universite = new Paragraph("Université Hassan 1er",
                new Font(police("SourceSans3-Bold"), 14f, Font.NORMAL, BLEU_FONCE));
        universite.setSpacingAfter(2f);
        universite.setAlignment(Element.ALIGN_LEFT);
        Paragraph faculte = new Paragraph("Faculté des Sciences et Techniques de Settat",
                new Font(police("SourceSans3-Regular"), 11f, Font.NORMAL, TEXTE));
        faculte.setSpacingAfter(1f);
        faculte.setAlignment(Element.ALIGN_LEFT);
        Paragraph devise = new Paragraph("L'Excellence Scientifique au Service du Progrès",
                new Font(police("SourceSans3-Italic"), 8f, Font.NORMAL, MUTE));
        devise.setAlignment(Element.ALIGN_LEFT);

        cIdentite.addElement(royaume);
        cIdentite.addElement(universite);
        cIdentite.addElement(faculte);
        cIdentite.addElement(devise);

        PdfPCell cArabe = new PdfPCell();
        cArabe.setBorder(Rectangle.NO_BORDER);
        cArabe.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cArabe.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cArabe.setPadding(0f);
        Image arabe = imageArabe();
        if (arabe != null) {
            cArabe.addElement(arabe);
        }

        corps.addCell(cIdentite);
        corps.addCell(cLogo);
        corps.addCell(cArabe);

        PdfPTable filets = new PdfPTable(1);
        filets.setWidthPercentage(100);
        filets.setSpacingAfter(8f);
        PdfPCell or = new PdfPCell();
        or.setFixedHeight(1.8f);
        or.setBorder(Rectangle.NO_BORDER);
        or.setBackgroundColor(OR_FST);
        PdfPCell bleu = new PdfPCell();
        bleu.setFixedHeight(0.8f);
        bleu.setBorder(Rectangle.NO_BORDER);
        bleu.setBackgroundColor(BLEU_FST);
        filets.addCell(or);
        filets.addCell(bleu);

        PdfPTable groupe = new PdfPTable(1);
        groupe.setWidthPercentage(100);
        PdfPCell cellule = new PdfPCell();
        cellule.setBorder(Rectangle.NO_BORDER);
        cellule.setPadding(0f);
        cellule.setPaddingBottom(8f);
        cellule.addElement(corps);
        cellule.addElement(filets);
        groupe.addCell(cellule);
        return groupe;
    }

    /** Ligne du service émetteur (sous l'en-tête, au-dessus du titre). */
    private Paragraph ligneService(String service) {
        String libelle = service.toUpperCase();
        Paragraph p = new Paragraph(libelle,
                new Font(police("SourceSans3-Bold"), 8f, Font.NORMAL, BLEU_FST));
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(0f);
        p.setSpacingAfter(10f);
        p.setLeading(11f);
        return p;
    }

    /** Titre principal : centré, bleu nuit, grande taille, filet or court. */
    private PdfPTable titreDocument(String texte) {
        Paragraph p = new Paragraph(texte.toUpperCase(),
                new Font(police("SourceSans3-Bold"), 16f, Font.NORMAL, BLEU_FONCE));
        p.setAlignment(Element.ALIGN_CENTER);
        p.setLeading(21f);
        p.setSpacingBefore(2f);
        p.setSpacingAfter(3f);

        PdfPTable filet = new PdfPTable(1);
        filet.setWidthPercentage(26);
        filet.setHorizontalAlignment(Element.ALIGN_CENTER);
        PdfPCell c = new PdfPCell();
        c.setFixedHeight(1.6f);
        c.setBorder(Rectangle.NO_BORDER);
        c.setBackgroundColor(OR_FST);
        filet.addCell(c);
        filet.setSpacingAfter(14f);

        PdfPTable groupe = new PdfPTable(1);
        groupe.setWidthPercentage(100);
        groupe.setKeepTogether(true);
        PdfPCell cellule = new PdfPCell();
        cellule.setBorder(Rectangle.NO_BORDER);
        cellule.setHorizontalAlignment(Element.ALIGN_CENTER);
        cellule.setPadding(0f);
        cellule.addElement(p);
        cellule.addElement(filet);
        groupe.addCell(cellule);
        return groupe;
    }

    /** Titre secondaire factice du gabarit : centré, bleu, corps moyen. */
    private Paragraph sousTitre(String texte) {
        Paragraph p = new Paragraph(texte,
                new Font(police("SourceSans3-Bold"), 12f, Font.NORMAL, BLEU_FST));
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(8f);
        p.setSpacingAfter(4f);
        return p;
    }

    /** Intitulé de section : gauche, gras, bleu institutionnel. */
    private Paragraph titreSection(String texte) {
        Paragraph p = new Paragraph(texte,
                new Font(police("SourceSans3-Bold"), 10.5f, Font.NORMAL, BLEU_FST));
        p.setSpacingBefore(8f);
        p.setSpacingAfter(5f);
        return p;
    }

    /** Tableau d'identification groupé : libellés gras sur bande claire, valeurs sobres. */
    private PdfPTable tableauInformations(List<String[]> infos) {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{34f, 66f});
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.setSpacingAfter(8f);
        table.setKeepTogether(true);

        for (String[] paire : infos) {
            String libelle = paire[0] == null ? "" : paire[0];
            String valeur = paire[1] == null ? "" : paire[1];

            PdfPCell cLabel = new PdfPCell(new Phrase(valeurOuTiret(libelle),
                    new Font(police("SourceSans3-Bold"), 9.5f, Font.NORMAL, BLEU_FONCE)));
            cLabel.setBorder(Rectangle.BOX);
            cLabel.setBorderColor(LIGNE);
            cLabel.setBorderWidth(0.5f);
            cLabel.setPadding(5.5f);
            cLabel.setBackgroundColor(BANDE_INFO);
            cLabel.setVerticalAlignment(Element.ALIGN_MIDDLE);

            PdfPCell cValeur = new PdfPCell(new Phrase(nettoyer(valeurOuTiret(valeur)),
                    new Font(police("SourceSans3-Regular"), 9.5f, Font.NORMAL, TEXTE)));
            cValeur.setBorder(Rectangle.BOX);
            cValeur.setBorderColor(LIGNE);
            cValeur.setBorderWidth(0.5f);
            cValeur.setPadding(5.5f);
            cValeur.setVerticalAlignment(Element.ALIGN_MIDDLE);

            table.addCell(cLabel);
            table.addCell(cValeur);
        }
        return table;
    }

    /** Zone de signature officielle, alignée à droite, sous un filet or. */
    private PdfPTable zoneSignature(ContexteGenerationPdf contexte) {
        String fonction = nettoyer(contexte.signataireFonction());
        if (fonction.isBlank()) {
            fonction = "Le Responsable compétent";
        }
        boolean cachet = contexte.typeDocument() != null
                && TYPES_SIGNATURE_INSTITUTIONNELLE.contains(contexte.typeDocument());

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(46);
        table.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.setSpacingBefore(16f);
        table.setSpacingAfter(4f);
        table.setKeepTogether(true);

        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColorTop(OR_FONCE);
        cell.setBorderWidthTop(1.2f);
        cell.setPaddingTop(8f);
        cell.setPaddingLeft(10f);
        cell.setPaddingRight(10f);
        cell.setPaddingBottom(4f);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph f1 = new Paragraph(fonction,
                new Font(police("SourceSans3-Bold"), 11f, Font.NORMAL, BLEU_FONCE));
        f1.setAlignment(Element.ALIGN_RIGHT);
        f1.setSpacingAfter(2f);
        cell.addElement(f1);
        if (cachet) {
            Paragraph f2 = new Paragraph("Signature et cachet",
                    new Font(police("SourceSans3-Italic"), 8.5f, Font.NORMAL, MUTE));
            f2.setAlignment(Element.ALIGN_RIGHT);
            cell.addElement(f2);
        }
        table.addCell(cell);
        return table;
    }

    /**
     * FN22 - Table des avis réels du circuit de validation. Rendu uniquement si
     * au moins une validation est enregistrée : rôle, acteur, décision (case
     * cochée pour un avis favorable), date et commentaire si disponible.
     */
    private PdfPTable zoneValidations(List<ValidationPdf> validations) {
        if (validations == null || validations.isEmpty()) {
            return null;
        }
        Paragraph titre = new Paragraph("Circuit de validation",
                new Font(police("SourceSans3-Bold"), 10.5f, Font.NORMAL, BLEU_FST));
        titre.setSpacingBefore(8f);
        titre.setSpacingAfter(5f);

        PdfPTable data = new PdfPTable(5);
        data.setWidthPercentage(100);
        data.setWidths(new float[]{24f, 22f, 13f, 18f, 23f});
        data.setSpacingAfter(10f);
        String[] entetes = {"Rôle", "Acteur", "Décision", "Date", "Commentaire"};
        for (String e : entetes) {
            PdfPCell c = new PdfPCell(new Phrase(e,
                    new Font(police("SourceSans3-Bold"), 8.5f, Font.NORMAL, Color.WHITE)));
            c.setBackgroundColor(BLEU_FST);
            c.setBorder(Rectangle.NO_BORDER);
            c.setPadding(4.5f);
            data.addCell(c);
        }
        for (ValidationPdf v : validations) {
            data.addCell(cellValidation(v.etape(), true));
            data.addCell(cellValidation(v.decideur(), false));
            data.addCell(cellDecision(v.decision()));
            data.addCell(cellValidation(formatValidationDate(v.date()), false));
            data.addCell(cellValidation(v.commentaire(), false));
        }

        PdfPTable groupe = new PdfPTable(1);
        groupe.setWidthPercentage(100);
        groupe.setSpacingBefore(4f);
        PdfPCell cTitre = new PdfPCell();
        cTitre.setBorder(Rectangle.NO_BORDER);
        cTitre.setPadding(0f);
        cTitre.addElement(titre);
        PdfPCell cData = new PdfPCell();
        cData.setBorder(Rectangle.NO_BORDER);
        cData.setPadding(0f);
        cData.addElement(data);
        groupe.addCell(cTitre);
        groupe.addCell(cData);
        return groupe;
    }

    /** Cellule texte d'une ligne d'avis (rôle, acteur, date, commentaire). */
    private PdfPCell cellValidation(String texte, boolean gras) {
        PdfPCell c = new PdfPCell(phraseAvecCases(valeurOuTiret(nettoyer(texte)),
                new Font(police(gras ? "SourceSans3-Bold" : "SourceSans3-Regular"),
                        8.5f, Font.NORMAL, gras ? BLEU_FONCE : TEXTE)));
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(LIGNE);
        c.setBorderWidth(0.5f);
        c.setPadding(4f);
        return c;
    }

    /** Cellule décision : case cochée (avis favorable) ou non, décision réelle. */
    private PdfPCell cellDecision(String decision) {
        String propre = nettoyer(decision);
        boolean coche = !propre.isBlank()
                && (propre.toLowerCase().contains("valid")
                        || propre.toLowerCase().contains("favorable")
                        || propre.toLowerCase().contains("accord"));
        Font font = new Font(police("SourceSans3-Bold"), 8.5f, Font.NORMAL,
                coche ? VERT_AVIS : BLEU_FONCE);
        Phrase phrase = new Phrase();
        phrase.add(chunkCase(coche));
        phrase.add(new Chunk(" " + valeurOuTiret(propre), font));
        PdfPCell c = new PdfPCell(phrase);
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(LIGNE);
        c.setBorderWidth(0.5f);
        c.setPadding(4f);
        return c;
    }

    private String formatValidationDate(LocalDateTime date) {
        return date == null ? ""
                : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    /** Découpe un texte en Chunk en remplaçant les cases ☐/☑ par des images. */
    private List<Chunk> chunksAvecCases(String texte, Font font) {
        List<Chunk> chunks = new ArrayList<>();
        if (texte == null || texte.isEmpty()) {
            return chunks;
        }
        StringBuilder courant = new StringBuilder();
        for (int i = 0; i < texte.length(); i++) {
            char c = texte.charAt(i);
            if (c == '\u2610' || c == '\u2611') {
                if (courant.length() > 0) {
                    chunks.add(new Chunk(courant.toString(), font));
                    courant.setLength(0);
                }
                chunks.add(chunkCase(c == '\u2611'));
            } else {
                courant.append(c);
            }
        }
        if (courant.length() > 0) {
            chunks.add(new Chunk(courant.toString(), font));
        }
        return chunks;
    }

    private Phrase phraseAvecCases(String texte, Font font) {
        Phrase phrase = new Phrase();
        for (Chunk c : chunksAvecCases(texte, font)) {
            phrase.add(c);
        }
        return phrase;
    }

    /** Case à cocher dessinée en vecteur (☑ cochée / ☐ vide) : aucune police requise. */
    private Chunk chunkCase(boolean coche) {
        try {
            int taille = 12;
            BufferedImage img = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(coche ? BLEU_FST : LIGNE);
            g.drawRoundRect(1, 1, taille - 3, taille - 3, 3, 3);
            if (coche) {
                g.setColor(BLEU_FST);
                g.fillRoundRect(2, 2, taille - 5, taille - 5, 3, 3);
                g.setColor(Color.WHITE);
                g.setStroke(new java.awt.BasicStroke(1.4f, java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                g.drawLine(4, 6, 6, 8);
                g.drawLine(6, 8, 9, 4);
            }
            g.dispose();

            ByteArrayOutputStream png = new ByteArrayOutputStream();
            ImageIO.write(img, "png", png);
            Image caseImg = Image.getInstance(png.toByteArray());
            caseImg.scaleToFit(7.5f, 7.5f);
            return new Chunk(caseImg, 0, -1.2f, true);
        } catch (Exception e) {
            return new Chunk(coche ? "[x]" : "[ ]");
        }
    }

    /** Filet horizontal doré clair. */
    private PdfPTable filetHorizontal() {
        PdfPTable filet = new PdfPTable(1);
        filet.setWidthPercentage(100);
        filet.setSpacingBefore(8f);
        filet.setSpacingAfter(8f);
        PdfPCell c = new PdfPCell();
        c.setFixedHeight(0.7f);
        c.setBorder(Rectangle.NO_BORDER);
        c.setBackgroundColor(OR_CLAIR);
        filet.addCell(c);
        return filet;
    }

    /** Paragraphe courant : justifié (aligné à droite pour « Fait à Settat »),
     * avec rendu des cases à cocher ☐/☑ (dessinées, polices sans glyphes). */
    private Paragraph paragraphe(String texte) {
        if (texte == null || texte.isBlank()) {
            return null;
        }
        String propre = nettoyer(texte);
        Font font = new Font(police("SourceSans3-Regular"), 10f, Font.NORMAL, TEXTE);
        Paragraph p = new Paragraph();
        p.setAlignment(propre.startsWith("Fait à ") ? Element.ALIGN_RIGHT : Element.ALIGN_JUSTIFIED);
        p.setLeading(14.5f);
        p.setSpacingAfter(7f);
        for (Chunk c : chunksAvecCases(propre, font)) {
            p.add(c);
        }
        return p;
    }

    // ---------------------------------------------------------------------
    // Ressources : logo officiel + polices embarquées
    // ---------------------------------------------------------------------

    private Image logoFst() throws Exception {
        byte[] octets = logoOfficiel();
        if (octets != null) {
            Image logo = Image.getInstance(octets);
            logo.scaleToFit(60f, 60f);
            return logo;
        }
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(emblemeFst(), "png", png);
        Image embleme = Image.getInstance(png.toByteArray());
        embleme.scaleToFit(60f, 60f);
        return embleme;
    }

    private static byte[] logoOfficiel() {
        if (LOGO_OFFICIEL != null) {
            return LOGO_OFFICIEL;
        }
        try (InputStream in = PdfGenerationServiceImpl.class
                .getResourceAsStream("/static/images/fsts_logo.png")) {
            if (in != null) {
                LOGO_OFFICIEL = in.readAllBytes();
            }
        } catch (IOException e) {
            LOGO_OFFICIEL = null;
        }
        return LOGO_OFFICIEL;
    }

    /** Police PDF embarquée (Source Sans 3 / Amiri), mise en cache en mémoire. */
    private BaseFont police(String nom) {
        return CACHE_POLICES.computeIfAbsent(nom, n -> {
            try {
                Path temp = Files.createTempFile("fst-pdf-" + n.replaceAll("\\W", ""), ".ttf");
                temp.toFile().deleteOnExit();
                try (InputStream in = PdfGenerationServiceImpl.class
                        .getResourceAsStream("/fonts/" + n + ".ttf")) {
                    if (in == null) {
                        throw new IOException("Police PDF absente du classpath : " + n);
                    }
                    Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
                }
                return BaseFont.createFont(
                        temp.toAbsolutePath().toString(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            } catch (Exception e) {
                throw new IllegalStateException("Police PDF indisponible : " + n, e);
            }
        });
    }

    /**
     * En-tête arabe rendu hors canal OpenPDF : la mise en forme RTL et la
     * ligature des lettres arabes sont réalisées par Java2D (Amiri embarquée),
     * puis l'image est intégrée au document. Résultat : aucune casse de
     * caractères, aucun « ? » ni « □ ».
     */
    private Image imageArabe() {
        try {
            float renderScale = 1.75f;
            float pxTaille = 11.5f * renderScale;
            java.awt.Font awt;
            try (InputStream in = policeRessource("Amiri-Regular")) {
                awt = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, in)
                        .deriveFont(java.awt.Font.PLAIN, pxTaille);
            }
            FontRenderContext frc = new FontRenderContext(null,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON, true);

            List<TextLayout> layouts = new ArrayList<>();
            float largeurMax = 0f;
            float hauteurTotale = 0f;
            for (String ligne : LIGNES_ARABES) {
                TextLayout tl = new TextLayout(ligne, awt, frc);
                layouts.add(tl);
                largeurMax = Math.max(largeurMax, tl.getAdvance());
                hauteurTotale += tl.getAscent() + tl.getDescent() + tl.getLeading() + 2f;
            }

            int w = Math.max(1, Math.round(largeurMax) + 4);
            int h = Math.max(1, Math.round(hauteurTotale));
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setColor(BLEU_FONCE);

            float y = tlAscent(layouts.get(0));
            for (TextLayout tl : layouts) {
                float x = w - 2f - tl.getAdvance();
                tl.draw(g, x, y);
                y += tl.getAscent() + tl.getDescent() + tl.getLeading() + 2f;
            }
            g.dispose();

            ByteArrayOutputStream png = new ByteArrayOutputStream();
            ImageIO.write(img, "png", png);
            Image pdf = Image.getInstance(png.toByteArray());
            pdf.scaleToFit(w / renderScale, h / renderScale);
            return pdf;
        } catch (Exception e) {
            return null;
        }
    }

    private static float tlAscent(TextLayout tl) {
        return tl.getAscent();
    }

    private static InputStream policeRessource(String nom) {
        InputStream in = PdfGenerationServiceImpl.class.getResourceAsStream("/fonts/" + nom + ".ttf");
        if (in == null) {
            throw new IllegalStateException("Police arabe absente du classpath : " + nom);
        }
        return in;
    }

    // ---------------------------------------------------------------------
    // Utilitaires texte
    // ---------------------------------------------------------------------

    /** Nettoie les données avant injection PDF : jamais de « null », contrôle. */
    static String nettoyer(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return "";
        }
        return valeur.replace("\u0000", "").replaceAll("\\s+", " ").trim();
    }

    private static String valeurOuTiret(String s) {
        return s == null || s.isBlank() ? "—" : s;
    }

    static String substituerVariables(String contenu, Map<String, String> variables) {
        if (contenu == null || contenu.isEmpty()) {
            return "";
        }
        Matcher matcher = VARIABLE_PATTERN.matcher(contenu);
        StringBuilder resultat = new StringBuilder();
        Map<String, String> vars = variables == null ? Map.of() : variables;
        while (matcher.find()) {
            String cle = matcher.group(1).trim();
            String valeur;
            if (vars.containsKey(cle) && vars.get(cle) != null) {
                valeur = vars.get(cle);
            } else if (!vars.containsKey(cle)) {
                // Variable inconnue du moteur : conservée telle quelle.
                valeur = matcher.group(0);
            } else {
                // Variable connue mais sans valeur disponible : retirée proprement
                // (jamais de « {{...}} » ni de « null » dans le document).
                valeur = "";
            }
            matcher.appendReplacement(resultat, Matcher.quoteReplacement(valeur));
        }
        matcher.appendTail(resultat);
        return resultat.toString();
    }

    /**
     * Emblème FST de secours dessiné en Java2D, utilisé uniquement si le logo
     * officiel embarqué ne peut être chargé.
     */
    private BufferedImage emblemeFst() {
        int taille = 128;
        BufferedImage img = new BufferedImage(taille, taille, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(BLEU_FST);
        g.fillRoundRect(2, 2, taille - 4, taille - 4, 30, 30);

        int diam = 46;
        g.setColor(OR_FST);
        g.fillOval(40, 43, diam, diam);
        g.setColor(BLEU_FST);
        g.fillOval(54, 53, diam, diam);

        g.setColor(OR_CLAIR);
        g.fillOval(88, 30, 9, 9);
        g.fillOval(96, 46, 6, 6);

        g.dispose();
        return img;
    }

    /**
     * FN23 - Appose le cachet numérique sur la dernière page du PDF : bloc
     * arrondi bleu/or avec l'identification de l'établissement, le signataire
     * et la référence datée. Marqueur de test : {@code CACHET_NUMERIQUE_FN23}.
     */
    @Override
    public byte[] apposerCachet(byte[] pdf,
                                String etablissement,
                                String signataireNom,
                                String signataireRole,
                                String reference) {
        if (pdf == null || pdf.length == 0) {
            throw new IllegalArgumentException("Aucun PDF à cacheter");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfReader reader = new PdfReader(new ByteArrayInputStream(pdf));
            int dernierePage = reader.getNumberOfPages();
            PdfStamper stamper = new PdfStamper(reader, out);
            PdfContentByte over = stamper.getOverContent(dernierePage);

            BaseFont base;
            try {
                base = police("SourceSans3-Bold");
            } catch (Exception e) {
                base = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
            }

            float pageW = reader.getPageSize(dernierePage).getWidth();
            float w = 268f;
            float h = 72f;
            float x = (pageW - w) / 2f;
            float y = 60f;

            over.setColorFill(FOND_CACHET);
            over.roundRectangle(x, y, w, h, 10f);
            over.fill();
            over.setColorStroke(BLEU_FST);
            over.setLineWidth(1.3f);
            over.roundRectangle(x, y, w, h, 10f);
            over.stroke();

            String etab = (etablissement == null || etablissement.isBlank()) ? "" : etablissement;
            String[] lignes = {
                    "CACHET_NUMERIQUE_FN23" + (etab.isBlank() ? "" : " - " + etab),
                    "Signé par : " + signataireNom + " (" + signataireRole + ")",
                    reference,
                    "FST Settat - Université Hassan 1er",
            };
            over.beginText();
            over.setFontAndSize(base, 7.4f);
            over.setColorFill(BLEU_FONCE);
            float cy = y + h - 13f;
            for (String ligne : lignes) {
                over.showTextAligned(PdfContentByte.ALIGN_CENTER, ligne, pageW / 2f, cy, 0);
                cy -= 10.5f;
            }
            over.endText();
            stamper.close();
            reader.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Impossible d'apposer le cachet numérique", e);
        }
    }

    /**
     * Pied de page et en-tête réduit (pages 2 et suivantes) dessinés sur chaque
     * page : filets bleu/or, coordonnées de l'établissement et pagination
     * « Page X sur Y ».
     */
    private final class PiedDePage extends PdfPageEventHelper {

        private PdfTemplate totalTemplate;
        private int nbPages;

        @Override
        public void onOpenDocument(PdfWriter writer, Document d) {
            totalTemplate = writer.getDirectContent().createTemplate(24f, 9f);
        }

        @Override
        public void onEndPage(PdfWriter writer, Document d) {
            nbPages++;
            PdfContentByte canvas = writer.getDirectContent();
            float margeGauche = d.leftMargin();
            float margeDroite = d.rightMargin();
            float largeur = d.getPageSize().getWidth() - margeGauche - margeDroite;

            // En-tête réduit sur les pages de continuation (zone de marge haute).
            if (nbPages > 1) {
                try {
                    byte[] octets = logoOfficiel();
                    if (octets != null) {
                        Image mini = Image.getInstance(octets);
                        mini.scaleToFit(18f, 18f);
                        mini.setAbsolutePosition(margeGauche,
                                d.getPageSize().getHeight() - d.topMargin() - 52f);
                        canvas.addImage(mini);
                    }
                    BaseFont bold = police("SourceSans3-Bold");
                    canvas.beginText();
                    canvas.setFontAndSize(bold, 6.3f);
                    canvas.setColorFill(BLEU_FONCE);
                    String identite = "ROYAUME DU MAROC — UNIVERSITÉ HASSAN 1er — "
                            + "FACULTÉ DES SCIENCES ET TECHNIQUES DE SETTAT";
                    canvas.showTextAligned(PdfContentByte.ALIGN_RIGHT, identite,
                            margeGauche + largeur, d.getPageSize().getHeight() - d.topMargin() - 46f, 0);
                    canvas.endText();

                    canvas.setColorStroke(OR_FST);
                    canvas.setLineWidth(0.9f);
                    canvas.moveTo(margeGauche, d.getPageSize().getHeight() - d.topMargin() + 4f);
                    canvas.lineTo(margeGauche + largeur, d.getPageSize().getHeight() - d.topMargin() + 4f);
                    canvas.stroke();
                } catch (Exception e) {
                    throw new IllegalStateException("Impossible d'écrire l'en-tête réduit", e);
                }
            }

            // Filet or au-dessus du pied de page.
            canvas.setColorStroke(OR_FST);
            canvas.setLineWidth(1.2f);
            canvas.moveTo(margeGauche, 44f);
            canvas.lineTo(margeGauche + largeur, 44f);
            canvas.stroke();

            try {
                BaseFont base = police("SourceSans3-Regular");
                BaseFont bold = police("SourceSans3-Bold");

                canvas.beginText();
                canvas.setColorFill(MUTE);
                canvas.setFontAndSize(base, 6.8f);

                canvas.showTextAligned(PdfContentByte.ALIGN_LEFT, ETABLISSEMENT, margeGauche, 34f, 0);
                canvas.showTextAligned(PdfContentByte.ALIGN_LEFT, ADRESSE, margeGauche, 27f, 0);
                canvas.showTextAligned(PdfContentByte.ALIGN_LEFT, CONTACT, margeGauche, 20f, 0);

                canvas.setFontAndSize(bold, 6.8f);
                canvas.setColorFill(BLEU_FONCE);
                float xPage = margeGauche + largeur;
                canvas.showTextAligned(PdfContentByte.ALIGN_RIGHT, "Page " + nbPages + " / ",
                        xPage, 34f, 0);
                canvas.addTemplate(totalTemplate, xPage, 32.2f);
                canvas.endText();
            } catch (Exception e) {
                throw new IllegalStateException("Impossible d'écrire le pied de page", e);
            }
        }

        @Override
        public void onCloseDocument(PdfWriter writer, Document d) {
            PdfContentByte canvas = writer.getDirectContent();
            canvas.beginText();
            try {
                BaseFont bold = police("SourceSans3-Bold");
                totalTemplate.beginText();
                totalTemplate.setFontAndSize(bold, 6.8f);
                totalTemplate.setColorFill(BLEU_FONCE);
                totalTemplate.showText(String.valueOf(nbPages));
                totalTemplate.endText();
            } catch (Exception e) {
                throw new IllegalStateException("Impossible de finaliser le pied de page", e);
            }
        }
    }
}