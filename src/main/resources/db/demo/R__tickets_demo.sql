-- F4 : magasins des tickets de démonstration (src/test/resources/tickets) et abréviations de caisse.
-- Chargé seulement avec le profil demo ; rejouable sans doublon.

INSERT INTO enseigne (nom) VALUES ('Super Kadi (démonstration)') ON CONFLICT (nom) DO NOTHING;
INSERT INTO enseigne (nom) VALUES ('Marché Kadi (démonstration)') ON CONFLICT (nom) DO NOTHING;

INSERT INTO magasin (enseigne_id, nom)
SELECT e.id, 'Super Kadi Demo'
FROM enseigne e
WHERE e.nom = 'Super Kadi (démonstration)'
  AND NOT EXISTS (SELECT 1 FROM magasin m WHERE m.nom = 'Super Kadi Demo');

INSERT INTO magasin (enseigne_id, nom)
SELECT e.id, 'Marché Kadi Centre'
FROM enseigne e
WHERE e.nom = 'Marché Kadi (démonstration)'
  AND NOT EXISTS (SELECT 1 FROM magasin m WHERE m.nom = 'Marché Kadi Centre');

-- Abréviations normalisées (minuscules, sans accent) → marque officielle normalisée
INSERT INTO abreviation_marque (enseigne_id, abreviation, marque)
SELECT e.id, a.abreviation, a.marque
FROM enseigne e
CROSS JOIN (VALUES ('coca', 'coca cola')) AS a (abreviation, marque)
WHERE e.nom IN ('Super Kadi (démonstration)', 'Marché Kadi (démonstration)')
ON CONFLICT (enseigne_id, abreviation) DO NOTHING;
