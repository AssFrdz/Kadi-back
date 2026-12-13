package fr.miage.kadi.ticket.adapter.out.ocr;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.miage.kadi.ticket.application.exception.FormatNonPrisEnChargeException;
import fr.miage.kadi.ticket.application.exception.OcrIndisponibleException;
import fr.miage.kadi.ticket.domain.algo.LecteurDeTicket;
import fr.miage.kadi.ticket.domain.model.Montant;
import fr.miage.kadi.ticket.domain.model.TicketLu;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

class LecteurOcrTesseractTest {

    private static final Path TESSDATA = Path.of("outils/tesseract/tessdata");
    private static final Path TICKET_SIMPLE = Path.of("src/test/resources/tickets/ticket-simple.txt");

    private final LecteurOcrTesseract lecteur = new LecteurOcrTesseract(TESSDATA);

    @Test
    void le_texte_d_un_ticket_est_decoupe_en_lignes_non_vides() {
        byte[] texte = "﻿SUPER KADI DEMO\n\n   2 x 1,05  \r\nTOTAL 3,90\n".getBytes(StandardCharsets.UTF_8);

        assertThat(lecteur.lire(texte, "text/plain; charset=UTF-8"))
                .containsExactly("SUPER KADI DEMO", "2 x 1,05", "TOTAL 3,90");
    }

    @Test
    void un_pdf_est_refuse() {
        assertThatThrownBy(() -> lecteur.lire(new byte[] {1, 2, 3}, "application/pdf"))
                .isInstanceOf(FormatNonPrisEnChargeException.class);
    }

    @Test
    void une_image_corrompue_est_refusee() {
        assertThatThrownBy(() -> lecteur.lire("pas une image".getBytes(StandardCharsets.UTF_8), "image/png"))
                .isInstanceOf(FormatNonPrisEnChargeException.class);
    }

    @Test
    void sans_modele_une_photo_est_refusee_mais_le_texte_reste_accepte() throws IOException {
        LecteurOcrTesseract sansModele = new LecteurOcrTesseract(Path.of("dossier/inexistant"));

        assertThatThrownBy(() -> sansModele.lire(png(List.of("TOTAL 1,00")), "image/png"))
                .isInstanceOf(OcrIndisponibleException.class);
        assertThat(sansModele.lire("TOTAL 1,00".getBytes(StandardCharsets.UTF_8), "text/plain")).hasSize(1);
    }

    @Test
    void une_petite_image_est_agrandie_et_passee_en_niveaux_de_gris() {
        BufferedImage petite = new BufferedImage(400, 100, BufferedImage.TYPE_INT_RGB);

        BufferedImage preparee = LecteurOcrTesseract.preparer(petite);

        assertThat(preparee.getWidth()).isEqualTo(LecteurOcrTesseract.LARGEUR_MINIMALE);
        assertThat(preparee.getHeight()).isEqualTo(300);
        assertThat(preparee.getType()).isEqualTo(BufferedImage.TYPE_BYTE_GRAY);
    }

    /**
     * De bout en bout : le ticket de test est dessiné dans une image nette, lu par Tesseract, puis par la
     * machine à états. Une image nette n'est pas une photo réelle : ce test vérifie le branchement et les
     * réglages (espaces conservés, une colonne), pas la qualité de l'OCR sur une photo de téléphone.
     */
    @Test
    @EnabledIf("modeleInstalle")
    void une_photo_nette_du_ticket_simple_est_lue_par_la_machine_a_etats() throws IOException {
        List<String> lignesDuTicket = Files.readAllLines(TICKET_SIMPLE);

        List<String> lues = lecteur.lire(png(lignesDuTicket), "image/png");
        TicketLu ticket = new LecteurDeTicket().lire(lues);

        assertThat(ticket.totalImprime()).contains(Montant.de("11.78"));
        assertThat(ticket.articles()).hasSize(5);
        assertThat(ticket.articles().get(0).libelleBrut()).isEqualTo("COCA ZERO 15L");
        assertThat(ticket.articles().get(2).prixUnitaire()).isEqualTo(Optional.of(Montant.de("1.05")));
    }

    static boolean modeleInstalle() {
        return Files.isRegularFile(TESSDATA.resolve("fra.traineddata"));
    }

    /** Dessine les lignes en police à chasse fixe, noir sur blanc, comme une imprimante de caisse. */
    private static byte[] png(List<String> lignes) throws IOException {
        int hauteurLigne = 40;
        BufferedImage image = new BufferedImage(900, hauteurLigne * (lignes.size() + 2), BufferedImage.TYPE_INT_RGB);
        Graphics2D dessin = image.createGraphics();
        try {
            dessin.setColor(Color.WHITE);
            dessin.fillRect(0, 0, image.getWidth(), image.getHeight());
            dessin.setColor(Color.BLACK);
            dessin.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
            dessin.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            for (int i = 0; i < lignes.size(); i++) {
                dessin.drawString(lignes.get(i), 30, hauteurLigne * (i + 1) + 10);
            }
        } finally {
            dessin.dispose();
        }
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ImageIO.write(image, "png", sortie);
        return sortie.toByteArray();
    }
}
