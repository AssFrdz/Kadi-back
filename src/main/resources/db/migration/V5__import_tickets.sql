-- V5 (F4, Assia) : import de tickets de caisse (doc/features/v0.2.0-F4-import-tickets.md).
-- V3 est réservée à F3.

-- Un ticket importé par un utilisateur. Le même ticket (même empreinte) n'est importé qu'une fois par utilisateur.
-- achete_le est l'heure imprimée sur le ticket, sans fuseau : c'est l'heure locale du magasin.
CREATE TABLE ticket (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    compte_id            BIGINT NOT NULL REFERENCES compte_utilisateur (id) ON DELETE CASCADE,
    magasin_id           BIGINT NOT NULL REFERENCES magasin (id),
    achete_le            TIMESTAMP NOT NULL,
    total                NUMERIC(10, 2) NOT NULL CHECK (total >= 0),
    -- SHA-256 en hexadécimal du magasin, de la date d'achat, du total et du numéro de ticket
    empreinte            CHAR(64) NOT NULL,
    reutiliser_prix      BOOLEAN NOT NULL,
    reutiliser_catalogue BOOLEAN NOT NULL,
    importe_le           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_ticket_compte_empreinte UNIQUE (compte_id, empreinte)
);

-- Une ligne d'article du ticket, avec le rapprochement calculé à l'import.
-- montant_lu garde le texte d'origine (« 185 ») ; montant est vide s'il n'a pas pu être lu comme un nombre.
CREATE TABLE ligne_ticket (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ticket_id         BIGINT NOT NULL REFERENCES ticket (id) ON DELETE CASCADE,
    rang              INTEGER NOT NULL CHECK (rang >= 1),
    libelle_brut      VARCHAR(255) NOT NULL CHECK (length(trim(libelle_brut)) > 0),
    libelle_normalise VARCHAR(255) NOT NULL,
    quantite          NUMERIC(12, 3) NOT NULL CHECK (quantite > 0),
    prix_unitaire     NUMERIC(10, 2) CHECK (prix_unitaire >= 0),
    remise            NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (remise >= 0),
    montant_lu        VARCHAR(30) NOT NULL,
    montant           NUMERIC(10, 2) CHECK (montant >= 0),
    produit_id        BIGINT REFERENCES produit (id),
    score             NUMERIC(5, 4) NOT NULL CHECK (score BETWEEN 0 AND 1),
    etat              VARCHAR(20) NOT NULL
        CHECK (etat IN ('RAPPROCHEE_AUTO', 'A_VALIDER', 'INCONNUE', 'VALIDEE')),
    CONSTRAINT uq_ligne_ticket_rang UNIQUE (ticket_id, rang),
    -- Seule une ligne INCONNUE est sans produit (invariant de Rapprochement)
    CONSTRAINT ck_ligne_ticket_produit_selon_etat CHECK ((etat = 'INCONNUE') = (produit_id IS NULL))
);

-- Listes de l'administrateur : lignes à valider et lignes inconnues
CREATE INDEX idx_ligne_ticket_etat ON ligne_ticket (etat);

-- Libellé de caisse validé par un administrateur pour une enseigne : reconnu directement au ticket suivant.
CREATE TABLE correspondance_libelle (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    enseigne_id       BIGINT NOT NULL REFERENCES enseigne (id),
    libelle_normalise VARCHAR(255) NOT NULL CHECK (length(trim(libelle_normalise)) > 0),
    produit_id        BIGINT NOT NULL REFERENCES produit (id),
    valide_par        BIGINT NOT NULL REFERENCES compte_utilisateur (id),
    valide_le         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_correspondance_enseigne_libelle UNIQUE (enseigne_id, libelle_normalise)
);

-- Dictionnaire des abréviations de caisse d'une enseigne, normalisées : « coca » → « coca cola ».
CREATE TABLE abreviation_marque (
    enseigne_id BIGINT NOT NULL REFERENCES enseigne (id),
    abreviation VARCHAR(100) NOT NULL CHECK (length(trim(abreviation)) > 0),
    marque      VARCHAR(255) NOT NULL CHECK (length(trim(marque)) > 0),
    PRIMARY KEY (enseigne_id, abreviation)
);

-- Article inconnu proposé à l'administrateur, seulement si l'utilisateur l'a accepté à l'import.
CREATE TABLE proposition_produit (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ticket_id    BIGINT NOT NULL REFERENCES ticket (id) ON DELETE CASCADE,
    rang         INTEGER NOT NULL CHECK (rang >= 1),
    libelle_brut VARCHAR(255) NOT NULL CHECK (length(trim(libelle_brut)) > 0),
    enseigne_id  BIGINT NOT NULL REFERENCES enseigne (id),
    source       VARCHAR(20) NOT NULL DEFAULT 'TICKET' CHECK (source = 'TICKET'),
    etat         VARCHAR(20) NOT NULL DEFAULT 'A_COMPLETER' CHECK (etat IN ('A_COMPLETER', 'TRAITEE')),
    cree_le      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_proposition_ticket_rang UNIQUE (ticket_id, rang)
);

CREATE INDEX idx_proposition_produit_etat ON proposition_produit (etat);
