package fr.miage.kadi.ticket.adapter.out.ocr;

import fr.miage.kadi.ticket.application.exception.FormatNonPrisEnChargeException;
import fr.miage.kadi.ticket.application.port.out.LecteurOcr;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Lecteur provisoire, en attendant l'adaptateur Tesseract : accepte le texte d'un ticket tel qu'un OCR
 * le rendrait (un fichier .txt, une ligne du ticket par ligne). Une image est refusée en 415.
 */
@Component
class LecteurTexteBrut implements LecteurOcr {

    static final String TEXTE = "text/plain";

    @Override
    public List<String> lire(byte[] contenu, String typeMime) {
        if (typeMime == null || !typeMime.toLowerCase(Locale.ROOT).startsWith(TEXTE)) {
            throw new FormatNonPrisEnChargeException("Format " + typeMime + " non pris en charge : la lecture "
                    + "des photos (OCR) n'est pas encore disponible, envoyez le texte du ticket (" + TEXTE + ")");
        }
        return new String(contenu, StandardCharsets.UTF_8).lines()
                .map(ligne -> ligne.replace("﻿", "").strip())   // BOM d'un fichier enregistré sous Windows
                .filter(ligne -> !ligne.isEmpty())
                .toList();
    }
}
