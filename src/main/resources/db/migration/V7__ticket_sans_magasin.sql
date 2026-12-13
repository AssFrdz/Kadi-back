-- V6 (F4, Assia) : un ticket peut être importé même si son magasin n'est pas dans la base.
-- Il est alors enregistré sans magasin ; aucun relevé de prix n'en est tiré (fiche F4, limites connues).

ALTER TABLE ticket ALTER COLUMN magasin_id DROP NOT NULL;

-- Sans magasin, l'enseigne de l'article inconnu proposé à l'administrateur n'est pas connue non plus.
ALTER TABLE proposition_produit ALTER COLUMN enseigne_id DROP NOT NULL;
