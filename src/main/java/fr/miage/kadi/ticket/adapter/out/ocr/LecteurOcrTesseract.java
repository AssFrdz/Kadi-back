package fr.miage.kadi.ticket.adapter.out.ocr;

import fr.miage.kadi.ticket.application.exception.FormatNonPrisEnChargeException;
import fr.miage.kadi.ticket.application.exception.OcrIndisponibleException;
import fr.miage.kadi.ticket.application.port.out.LecteurOcr;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.imageio.ImageIO;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Lit un ticket avec Tesseract (Tess4J, langue fra). Le texte d'un ticket (text/plain) est aussi accepté :
 * c'est ce qu'utilisent les tests et la démonstration sans photo.
 *
 * <p>Réglages choisis pour un ticket de caisse :
 * <ul>
 *   <li>segmentation en une colonne de texte de tailles variables (mode 4) : un ticket est une seule colonne ;</li>
 *   <li>espaces entre les mots conservés : la machine à états sépare le libellé du prix par ces espaces ;</li>
 *   <li>image passée en niveaux de gris et agrandie si elle est petite : Tesseract lit mal sous 300 dpi.</li>
 * </ul>
 */
@Component
class LecteurOcrTesseract implements LecteurOcr {

    static final String TEXTE = "text/plain";
    static final Set<String> IMAGES = Set.of("image/png", "image/jpeg");
    static final String LANGUE = "fra";

    /** Mode de segmentation 4 de Tesseract : une seule colonne de texte de tailles variables. */
    static final int UNE_COLONNE = 4;

    /** En dessous de cette largeur, l'image est agrandie : les caractères d'un ticket sont petits. */
    static final int LARGEUR_MINIMALE = 1200;

    private final Path tessdata;

    LecteurOcrTesseract(@Value("${kadi.ocr.tessdata:outils/tesseract/tessdata}") Path tessdata) {
        this.tessdata = tessdata;
    }

    @Override
    public List<String> lire(byte[] contenu, String typeMime) {
        String type = typeMime == null ? "" : typeMime.toLowerCase(Locale.ROOT);
        if (type.startsWith(TEXTE)) {
            return LecteurTexteBrut.lignes(contenu);
        }
        if (!IMAGES.contains(type)) {
            throw new FormatNonPrisEnChargeException(
                    "Format " + typeMime + " non pris en charge : envoyez une photo PNG ou JPEG, ou le texte du ticket");
        }
        return LecteurTexteBrut.lignes(reconnaitre(preparer(decoder(contenu))));
    }

    private static BufferedImage decoder(byte[] contenu) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(contenu));
            if (image == null) {
                throw new FormatNonPrisEnChargeException("Le fichier envoyé n'est pas une image lisible");
            }
            return image;
        } catch (IOException erreur) {
            throw new FormatNonPrisEnChargeException("Le fichier envoyé n'est pas une image lisible");
        }
    }

    /** Niveaux de gris, et agrandissement des petites images. */
    static BufferedImage preparer(BufferedImage image) {
        double facteur = image.getWidth() < LARGEUR_MINIMALE ? (double) LARGEUR_MINIMALE / image.getWidth() : 1.0;
        int largeur = (int) Math.round(image.getWidth() * facteur);
        int hauteur = (int) Math.round(image.getHeight() * facteur);
        BufferedImage gris = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D dessin = gris.createGraphics();
        try {
            dessin.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            dessin.drawImage(image, 0, 0, largeur, hauteur, null);
        } finally {
            dessin.dispose();
        }
        return gris;
    }

    private String reconnaitre(BufferedImage image) {
        if (!Files.isRegularFile(tessdata.resolve(LANGUE + ".traineddata"))) {
            throw new OcrIndisponibleException("La lecture des photos n'est pas installée sur ce serveur "
                    + "(modèle " + LANGUE + " absent de " + tessdata.toAbsolutePath()
                    + ") : envoyez le texte du ticket, ou voir outils/tesseract/README.md");
        }
        // une instance par lecture : Tesseract n'est pas utilisable par plusieurs requêtes à la fois
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tessdata.toAbsolutePath().toString());
        tesseract.setLanguage(LANGUE);
        tesseract.setPageSegMode(UNE_COLONNE);
        tesseract.setVariable("preserve_interword_spaces", "1");
        tesseract.setVariable("user_defined_dpi", "300");
        try {
            return tesseract.doOCR(image);
        } catch (TesseractException | UnsatisfiedLinkError erreur) {
            throw new OcrIndisponibleException("La lecture de la photo a échoué : " + erreur.getMessage(), erreur);
        }
    }
}
