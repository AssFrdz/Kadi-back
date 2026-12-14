# OCR des tickets (F4)

L'import de tickets lit les photos avec Tesseract, par la bibliothèque Tess4J.

## Installation

1. Télécharger le modèle français (une fois), depuis `back/` :

   ```sh
   sh outils/tesseract/telecharger-modele.sh
   ```

   Le fichier `outils/tesseract/tessdata/fra.traineddata` n'est pas versionné (`.gitignore`).

2. **Windows** : rien d'autre, Tess4J embarque les bibliothèques natives de Tesseract.
   **Linux / macOS** : installer Tesseract (`sudo apt install tesseract-ocr`, `brew install tesseract`).

Le dossier du modèle se règle avec `kadi.ocr.tessdata` (par défaut `outils/tesseract/tessdata`).
Sans modèle, le back démarre quand même : une photo est alors refusée en `503`, le texte d'un ticket (`text/plain`) reste accepté.

## Conseils pour la photo

Ticket à plat, bien éclairé, photographié de face et en entier. Aucun redressement d'image n'est fait :
une photo floue, froissée ou de travers donne des lignes mal lues, que la correction par le total ne rattrape qu'en partie.
