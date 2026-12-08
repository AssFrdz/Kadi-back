# Compile le dossier en PDF : Markdown -> HTML (pandoc) -> PDF (WeasyPrint), mise en page dans style.css
# Prérequis : pandoc et weasyprint (pip install weasyprint)
# Contrat attendu par la CI : « make -C doc » produit doc/dossier.pdf
PANDOC_OPTS = --standalone --css=style.css --pdf-engine=weasyprint -V document-css=false -M lang=fr

# une araignée « part IA / part humaine » par livrable (part-ia/*.json)
PARTIES = $(wildcard part-ia/*.json)

# diagrammes dessinés à la main en SVG (architecture, UML, circuit d'une feature)
DIAGRAMMES = $(wildcard diagrammes/*.svg)

dossier.pdf: dossier.md style.css part-ia.png $(PARTIES:.json=.svg) $(DIAGRAMMES)
	pandoc dossier.md -o $@ $(PANDOC_OPTS)

# graphe en araignée, généré depuis un fichier JSON
%.svg: %.json outils/araignee.py
	python3 outils/araignee.py $< $@

# page de projet (GitHub Pages) : site/ + dernière version du dossier, assemblés dans build/site
site: dossier.pdf
	rm -rf ../build/site && mkdir -p ../build/site
	cp -R ../site/. ../build/site/
	cp dossier.pdf ../build/site/
	mkdir -p ../build/site/part-ia && cp part-ia.png ../build/site/ && cp part-ia/*.svg ../build/site/part-ia/

.PHONY: clean site
clean:
	rm -f dossier.pdf part-ia/*.svg
