package fr.miage.kadi.ticket.application.port.out;

import java.util.List;

/** Transforme la photo du ticket en lignes de texte. Adaptateur prévu : Tesseract (Tess4J, langue fra). */
public interface LecteurOcr {

    List<String> lire(byte[] image, String typeMime);
}
