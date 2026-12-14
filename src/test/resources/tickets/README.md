# Tickets de test (F4)

Textes de tickets **fictifs**, tels qu'un OCR les rendrait, une entrée par ligne du ticket.
Ils servent à tester le domaine (machine à états, correction par le total, rapprochement) sans image ni Tesseract.

| Fichier | Ce qu'il teste |
|---|---|
| `ticket-simple.txt` | en-tête, articles, ligne de quantité « 2 x », total juste, pied |
| `ticket-remise-et-doublon.txt` | remise rattachée à l'article précédent, même article scanné deux fois, produit pesé, ligne illisible, virgule dans un libellé |
| `ticket-prix-mal-lu.txt` | virgule perdue par l'OCR (« 185 » au lieu de « 1,85 ») : la somme ne correspond pas au total |

Les montants sont calculés pour que la somme des articles égale le total, sauf dans `ticket-prix-mal-lu.txt`,
où l'écart est volontaire. Les noms et adresses des magasins sont inventés.
