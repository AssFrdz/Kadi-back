package fr.miage.kadi.ticket.adapter.out.ocr;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Découpe un texte de ticket en lignes non vides : celui d'un fichier .txt (une ligne du ticket par ligne,
 * comme les tickets de test), ou celui rendu par Tesseract.
 */
final class LecteurTexteBrut {

    private LecteurTexteBrut() {
    }

    static List<String> lignes(byte[] contenu) {
        return lignes(new String(contenu, StandardCharsets.UTF_8));
    }

    static List<String> lignes(String texte) {
        return texte.lines()
                .map(ligne -> ligne.replace("﻿", "").strip())   // BOM d'un fichier enregistré sous Windows
                .filter(ligne -> !ligne.isEmpty())
                .toList();
    }
}
