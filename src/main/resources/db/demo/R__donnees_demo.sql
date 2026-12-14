-- Catalogue de démonstration, chargé uniquement par le profil demo.
-- Migration répétable : elle doit rester idempotente (ON CONFLICT DO NOTHING...).
-- Les relevés sont datés par rapport à aujourd'hui (now() - n jours) : à chaque chargement, ceux déjà présents sont
-- redatés (ON CONFLICT ... DO UPDATE), sinon ils sortiraient de la fenêtre de 180 jours de F2 et la démo serait vide.
-- Le marqueur ci-dessous change à chaque démarrage : Flyway voit un nouveau contenu et rejoue donc le script à chaque fois.
-- Chargement du ${flyway:timestamp}
-- Les codes-barres commençant par 200 sont réservés à un usage interne : ils ne désignent aucun vrai produit.
-- Chaque feature ajoute sa section à la suite, avec sa propre plage de codes.

-- ---------------------------------------------------------------------------------------------
-- F1 · Construire ma liste (Assia) — codes 2001000000xxx
-- Scénario du dossier : « lait », « pâtes barilla », « coca 6 », plus « yaort » et des besoins génériques.
-- Les produits réels avec photo (laits, pâtes Barilla, Coca-Cola, yaourts Danone...) viennent d'Open Food Facts :
-- voir R__images_open_food_facts.sql. Ne restent ici que les fiches fictives sans équivalent réel retenu
-- (packs Coca-Cola 6 x 33 cl du scénario « coca 6 », farine, articles non alimentaires...) : leurs marques et
-- formats servent à jouer le scénario, pas à décrire l'offre réelle.
-- ---------------------------------------------------------------------------------------------

-- Anciennes fiches fictives remplacées par des fiches Open Food Facts réelles : retirées des bases de démo déjà
-- chargées, sauf si une liste, un relevé de prix ou une proposition modérée y renvoie encore.
DELETE FROM produit p
WHERE p.code_barres IN ('2001000000011', '2001000000028', '2001000000035', '2001000000042',
                        '2001000000059', '2001000000066', '2001000000080', '2001000000103')
  AND NOT EXISTS (SELECT 1 FROM ligne_liste l WHERE l.produit_id = p.id)
  AND NOT EXISTS (SELECT 1 FROM releve_de_prix r WHERE r.produit_id = p.id)
  AND NOT EXISTS (SELECT 1 FROM besoin_personnalise b WHERE b.produit_id = p.id);

INSERT INTO produit (libelle, code_barres, marque, format)
VALUES ('Coca-Cola pack 6 x 33 cl', '2001000000073', 'Coca-Cola', '6 x 33 cl'),
       ('Coca-Cola zéro pack 6 x 33 cl', '2001000000097', 'Coca-Cola', '6 x 33 cl'),
       ('Yaourt à la fraise pack 4 x 125 g', '2001000000110', 'Danone', '4 x 125 g'),
       ('Yaourt nature au lait entier 8 x 125 g', '2001000000127', 'Marque Repère', '8 x 125 g'),
       ('Farine de blé T45 1 kg', '2001000000134', 'Francine', '1 kg'),
       ('Haricots verts extra-fins surgelés 1 kg', '2001000000141', 'Picard', '1 kg'),
       ('Crème fraîche épaisse 20 cl', '2001000000158', 'Président', '20 cl'),
       ('Lessive liquide 2 L', '2001000000165', 'Le Chat', '2 L'),
       ('Gobelets carton 25 cl x 50', '2001000000172', 'Auchan', '50 gobelets')
ON CONFLICT (code_barres) DO NOTHING;

-- Besoins génériques : sans marque ni code-barres ; leur nature fixe les unités proposées.
INSERT INTO produit (libelle, type_reference, nature_besoin)
SELECT besoin.libelle, 'GENERIQUE', besoin.nature
FROM (VALUES ('Lait demi-écrémé', 'LIQUIDE'),
             ('Yaourt nature', 'SOLIDE'),
             ('Pâtes', 'SOLIDE'),
             ('Farine', 'SOLIDE'),
             ('Pommes', 'SOLIDE'),
             ('Haricots verts surgelés', 'SOLIDE'),
             ('Crème fraîche', 'LIQUIDE'),
             ('Eau minérale', 'LIQUIDE'),
             ('Lessive', 'UNITAIRE'),
             ('Gobelets', 'UNITAIRE'),
             ('Papier toilette', 'UNITAIRE')) AS besoin(libelle, nature)
WHERE NOT EXISTS (
    SELECT 1 FROM produit p WHERE p.type_reference = 'GENERIQUE' AND lower(p.libelle) = lower(besoin.libelle)
);

-- ---------------------------------------------------------------------------
-- F2 · Prix fiable (Adam) — codes 2000000000xxx (doc/features/v0.1.0-F2-prix-fiable.md)
-- Données inventées et présentées comme telles : une enseigne, des magasins et des produits marqués « démonstration »,
-- des codes-barres en 200… (plage réservée aux codes internes, jamais attribuée à un vrai produit), source DEMO.
-- Les dates sont relatives au chargement : recharger la base avant une démonstration pour garder des relevés récents.
-- ---------------------------------------------------------------------------

INSERT INTO enseigne (nom) VALUES ('E.Leclerc (démonstration)') ON CONFLICT (nom) DO NOTHING;

INSERT INTO magasin (enseigne_id, nom)
SELECT e.id, m.nom
FROM enseigne e
CROSS JOIN (VALUES ('Leclerc Clichy (démonstration)'),
                   ('Leclerc Gennevilliers (démonstration)'),
                   ('Leclerc Levallois (démonstration)')) AS m (nom)
WHERE e.nom = 'E.Leclerc (démonstration)'
  AND NOT EXISTS (SELECT 1 FROM magasin WHERE magasin.nom = m.nom);

INSERT INTO produit (libelle, code_barres) VALUES
    ('Lait demi-écrémé 1 L (démonstration)', '2000000000015'),
    ('Pâtes spaghetti 500 g (démonstration)', '2000000000022'),
    ('Café moulu 250 g (démonstration)', '2000000000039'),
    ('Yaourt nature x4 (démonstration)', '2000000000046')
ON CONFLICT (code_barres) DO NOTHING;

-- Un relevé par ligne : code-barres, magasin, prix, âge en jours, preuve, contributeur, promotion, référence (idempotence)
INSERT INTO releve_de_prix
    (produit_id, magasin_id, prix, releve_le, source, type_preuve, contributeur, unite, en_promotion, reference_externe)
SELECT p.id, m.id, r.prix, now() - make_interval(days => r.age), 'DEMO', r.preuve, r.contributeur, 'PIECE', r.promotion, r.reference
FROM (VALUES
    -- Scénario de Karim (dossier, section 03) : l'exemple chiffré de la fiche.
    -- 1,09 € attendu, 0,10 € écarté comme aberrant, E plafonné à un seul témoin, confiance élevée (0,65).
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.09, 3,  'TICKET',    'demo:A', false, 'lait-R1'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.09, 7,  'ETIQUETTE', 'demo:B', false, 'lait-R2'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.12, 12, 'ETIQUETTE', 'demo:C', false, 'lait-R3'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 0.10, 13, 'SAISIE',    'demo:D', false, 'lait-R4'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.15, 1,  'ETIQUETTE', 'demo:E', false, 'lait-R5'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.15, 2,  'ETIQUETTE', 'demo:E', false, 'lait-R6'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.15, 3,  'ETIQUETTE', 'demo:E', false, 'lait-R7'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.15, 4,  'ETIQUETTE', 'demo:E', false, 'lait-R8'),
    ('2000000000015', 'Leclerc Clichy (démonstration)', 1.15, 5,  'ETIQUETTE', 'demo:E', false, 'lait-R9'),
    -- Repli : un seul témoin à Clichy, trois autres dans l'enseigne. Prix de l'enseigne, confiance divisée par deux.
    ('2000000000022', 'Leclerc Clichy (démonstration)',        0.95, 2,  'SAISIE',    'demo:F', false, 'pates-R1'),
    ('2000000000022', 'Leclerc Gennevilliers (démonstration)', 0.89, 4,  'TICKET',    'demo:G', false, 'pates-R2'),
    ('2000000000022', 'Leclerc Levallois (démonstration)',     0.89, 9,  'ETIQUETTE', 'demo:H', false, 'pates-R3'),
    ('2000000000022', 'Leclerc Gennevilliers (démonstration)', 0.90, 15, 'ETIQUETTE', 'demo:I', false, 'pates-R4'),
    -- Exclusions expliquées : une promotion et un relevé hors fenêtre (200 jours) ne comptent pas.
    ('2000000000039', 'Leclerc Clichy (démonstration)', 3.49, 6,   'ETIQUETTE', 'demo:J', false, 'cafe-R1'),
    ('2000000000039', 'Leclerc Clichy (démonstration)', 2.49, 4,   'ETIQUETTE', 'demo:K', true,  'cafe-R2'),
    ('2000000000039', 'Leclerc Clichy (démonstration)', 2.99, 200, 'TICKET',    'demo:L', false, 'cafe-R3')
    -- Le yaourt n'a aucun relevé : « pas encore de prix connu ici ».
) AS r (code_barres, magasin, prix, age, preuve, contributeur, promotion, reference)
JOIN produit p ON p.code_barres = r.code_barres
JOIN magasin m ON m.nom = r.magasin
ON CONFLICT (source, reference_externe) DO UPDATE SET releve_le = EXCLUDED.releve_le;

-- ---------------------------------------------------------------------------
-- F3 · Où acheter ce produit (Adam) — code 2000000000053 (doc/features/v0.2.0-F3-ou-acheter.md)
-- Données inventées et présentées comme telles, comme pour F2 : enseignes, magasins et prix « démonstration », source DEMO.
-- Les positions sont placées autour de Karim, à Clichy (latitude 48.9040, longitude 2.3060), aux distances de la fiche.
-- Les prix réels d'Open Prices autour de Clichy sont trop anciens pour F2 (fenêtre de 180 jours) : voir le bilan de F3.
-- Essai : GET /api/v1/produits/{id de la lessive}/ou-acheter?latitude=48.904&longitude=2.306
--   → 12 magasins dans le rayon de 5 km, comme dans le dossier ; Aldi est en dehors.
--   → gardés : Carrefour City (le plus proche), Leclerc (prix sûr), Auchan (le moins cher) ;
--     les 9 autres sont écartés avec leur témoin : Franprix, Casino, Monoprix, Carrefour Market, Lidl Clichy,
--     Lidl Gennevilliers, Super U, Intermarché, Netto.
-- ---------------------------------------------------------------------------

INSERT INTO produit (libelle, code_barres) VALUES ('Lessive liquide 2 L (démonstration)', '2000000000053')
ON CONFLICT (code_barres) DO NOTHING;

INSERT INTO enseigne (nom) VALUES
    ('Carrefour City (démonstration)'), ('Franprix (démonstration)'), ('Monoprix (démonstration)'),
    ('Lidl (démonstration)'), ('Auchan (démonstration)'), ('Intermarché (démonstration)'), ('Aldi (démonstration)'),
    ('Casino Shop (démonstration)'), ('Carrefour Market (démonstration)'), ('Super U (démonstration)'), ('Netto (démonstration)')
ON CONFLICT (nom) DO NOTHING;

-- Le Leclerc Clichy de F2 reçoit une position ; les autres magasins sont créés avec la leur.
UPDATE magasin SET latitude = 48.912085, longitude = 2.284696
WHERE nom = 'Leclerc Clichy (démonstration)' AND latitude IS NULL;

INSERT INTO magasin (enseigne_id, nom, latitude, longitude)
SELECT e.id, m.nom, m.latitude, m.longitude
FROM (VALUES
    ('Carrefour City (démonstration)', 'Carrefour City Clichy (démonstration)',  48.908129, 2.311271),  -- 0,6 km
    ('Franprix (démonstration)',       'Franprix Clichy (démonstration)',        48.896403, 2.310207),  -- 0,9 km
    ('Casino Shop (démonstration)',    'Casino Shop Clichy (démonstration)',     48.900308, 2.290573),  -- 1,2 km
    ('Monoprix (démonstration)',       'Monoprix Levallois (démonstration)',     48.884585, 2.295250),  -- 2,3 km
    ('Carrefour Market (démonstration)', 'Carrefour Market Levallois (démonstration)', 48.881182, 2.293371),  -- 2,7 km
    ('Lidl (démonstration)',           'Lidl Clichy (démonstration)',            48.899164, 2.347722),  -- 3,1 km
    ('Lidl (démonstration)',           'Lidl Gennevilliers (démonstration)',     48.935848, 2.297457),  -- 3,6 km, sans relevé
    ('Super U (démonstration)',        'Super U Asnières (démonstration)',       48.921528, 2.259774),  -- 3,9 km
    ('Auchan (démonstration)',         'Auchan Gennevilliers (démonstration)',   48.939454, 2.325631),  -- 4,2 km
    ('Netto (démonstration)',          'Netto Saint-Ouen (démonstration)',       48.924222, 2.359340),  -- 4,5 km
    ('Intermarché (démonstration)',    'Intermarché Colombes (démonstration)',   48.889252, 2.244358),  -- 4,8 km
    ('Aldi (démonstration)',           'Aldi Saint-Ouen (démonstration)',        48.869355, 2.368814)   -- 6,0 km
) AS m (enseigne, nom, latitude, longitude)
JOIN enseigne e ON e.nom = m.enseigne
WHERE NOT EXISTS (SELECT 1 FROM magasin WHERE magasin.nom = m.nom);

-- Des étiquettes au même prix, une par jour et par contributeur : le nombre de témoins fixe la confiance de F2
-- (1 témoin : faible ; 3 : moyenne ; 5 : élevée). Le Lidl de Gennevilliers n'a aucun relevé : F2 se replie sur l'enseigne.
INSERT INTO releve_de_prix
    (produit_id, magasin_id, prix, releve_le, source, type_preuve, contributeur, unite, en_promotion, reference_externe)
SELECT p.id, m.id, r.prix, now() - make_interval(days => jour), 'DEMO', 'ETIQUETTE', 'demo:F3-' || jour, 'PIECE', false,
       'lessive-' || r.cle || '-' || jour
FROM (VALUES
    ('Carrefour City Clichy (démonstration)', 'A', 13.40, 3),
    ('Franprix Clichy (démonstration)',       'B', 13.90, 1),
    ('Casino Shop Clichy (démonstration)',    'I', 13.95, 1),
    ('Leclerc Clichy (démonstration)',        'C', 12.60, 5),
    ('Monoprix Levallois (démonstration)',    'D', 14.20, 5),
    ('Carrefour Market Levallois (démonstration)', 'J', 13.10, 3),
    ('Lidl Clichy (démonstration)',           'E', 12.80, 1),
    ('Super U Asnières (démonstration)',      'K', 12.90, 3),
    ('Auchan Gennevilliers (démonstration)',  'F', 11.95, 3),
    ('Netto Saint-Ouen (démonstration)',      'L', 12.20, 1),
    ('Intermarché Colombes (démonstration)',  'G', 12.60, 3),
    ('Aldi Saint-Ouen (démonstration)',       'H', 10.50, 5)
) AS r (magasin, cle, prix, temoins)
CROSS JOIN LATERAL generate_series(1, r.temoins) AS jour
JOIN produit p ON p.code_barres = '2000000000053'
JOIN magasin m ON m.nom = r.magasin
ON CONFLICT (source, reference_externe) DO UPDATE SET releve_le = EXCLUDED.releve_le;
