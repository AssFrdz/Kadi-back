-- V8 (F1 étendue par F4, Assia) : plusieurs listes de courses par compte, enregistrées.
-- La liste existante de chaque compte devient sa liste principale, « Ma liste » : c'est celle de /api/v1/liste (F1),
-- qui ne s'archive ni ne se supprime. Les autres listes (créées à la main ou depuis un ticket) passent par
-- /api/v1/listes. Une case « acheté » est ajoutée à chaque ligne.

ALTER TABLE liste_courses DROP CONSTRAINT liste_courses_compte_id_key;

ALTER TABLE liste_courses
    ADD COLUMN nom              VARCHAR(80) NOT NULL DEFAULT 'Ma liste',
    ADD COLUMN principale       BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN archivee         BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN ticket_source_id BIGINT REFERENCES ticket (id) ON DELETE SET NULL,
    ADD CONSTRAINT ck_liste_nom_non_vide CHECK (length(trim(nom)) > 0),
    ADD CONSTRAINT ck_liste_principale_active CHECK (NOT (principale AND archivee));

UPDATE liste_courses SET principale = TRUE;

-- Une seule liste principale par compte ; elle sert de cible à « INSERT ... ON CONFLICT » côté F1.
CREATE UNIQUE INDEX uq_liste_principale_par_compte ON liste_courses (compte_id) WHERE principale;
CREATE INDEX idx_liste_courses_compte ON liste_courses (compte_id, cree_le);

ALTER TABLE ligne_liste ADD COLUMN coche BOOLEAN NOT NULL DEFAULT FALSE;
