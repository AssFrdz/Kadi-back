#!/usr/bin/env sh
# Télécharge le modèle de langue française de Tesseract (tessdata_best, environ 4 Mo) pour l'OCR des tickets (F4).
# Il n'est pas versionné : à lancer une fois depuis back/, avant de démarrer le back.
#   sh outils/tesseract/telecharger-modele.sh
set -eu
dossier="$(dirname "$0")/tessdata"
mkdir -p "$dossier"
curl -fL -o "$dossier/fra.traineddata" https://github.com/tesseract-ocr/tessdata_best/raw/main/fra.traineddata
echo "Modèle installé : $dossier/fra.traineddata"
