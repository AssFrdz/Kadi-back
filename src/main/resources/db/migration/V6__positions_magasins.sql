-- V6 (F3, Adam) : position des magasins, pour comparer les magasins autour de l'utilisateur.
-- Remplie par l'import Open Prices (position OpenStreetMap du magasin). Facultative : un magasin sans position
-- garde ses prix, mais F3 ne peut pas le comparer. Six décimales suffisent (environ 10 cm).
ALTER TABLE magasin
    ADD COLUMN latitude  NUMERIC(8, 6) CHECK (latitude BETWEEN -90 AND 90),
    ADD COLUMN longitude NUMERIC(9, 6) CHECK (longitude BETWEEN -180 AND 180),
    ADD CONSTRAINT magasin_position_complete CHECK ((latitude IS NULL) = (longitude IS NULL));

-- Recherche par zone : d'abord un carré autour de l'utilisateur (latitude, puis longitude), affiné ensuite en Java.
CREATE INDEX idx_magasin_position ON magasin (latitude, longitude) WHERE latitude IS NOT NULL;
