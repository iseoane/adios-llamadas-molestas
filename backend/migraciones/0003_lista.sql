-- SPDX-License-Identifier: GPL-3.0-or-later
-- La reputación de cada número y la lista que bajan los móviles.

ALTER TABLE reputacion_numero ADD COLUMN recibieron INTEGER NOT NULL DEFAULT 0;
ALTER TABLE reputacion_numero ADD COLUMN contestaron INTEGER NOT NULL DEFAULT 0;
ALTER TABLE reputacion_numero ADD COLUMN marcaron INTEGER NOT NULL DEFAULT 0;
ALTER TABLE reputacion_numero ADD COLUMN ultima_marca TEXT;
-- NINGUNO, AVISAR o SILENCIAR: el que le toca y el que dice la última versión de la lista.
ALTER TABLE reputacion_numero ADD COLUMN estado TEXT NOT NULL DEFAULT 'NINGUNO';
ALTER TABLE reputacion_numero ADD COLUMN publicado TEXT NOT NULL DEFAULT 'NINGUNO';

CREATE INDEX reputacion_publicada ON reputacion_numero (numero) WHERE publicado <> 'NINGUNO';

-- Una fila por versión, con sus tres listas ya escritas en JSON: bajarlas no recorre los números.
CREATE TABLE version_lista (
    version INTEGER NOT NULL PRIMARY KEY,
    dia TEXT NOT NULL,
    cambios TEXT NOT NULL
) STRICT;

-- Una sola fila. La lista completa se rehace una vez al día, así que puede ir por detrás de [version].
CREATE TABLE lista (
    unica INTEGER NOT NULL PRIMARY KEY CHECK (unica = 1),
    version INTEGER NOT NULL,
    borrada_hasta INTEGER NOT NULL,
    version_completa INTEGER NOT NULL,
    dia_completa TEXT NOT NULL,
    completa TEXT NOT NULL
) STRICT;

INSERT INTO lista (unica, version, borrada_hasta, version_completa, dia_completa, completa)
VALUES (1, 0, 0, 0, '', '{"avisar":[],"silenciar":[]}');

CREATE TABLE numero_excluido (
    numero TEXT NOT NULL PRIMARY KEY,
    dia TEXT NOT NULL
) STRICT, WITHOUT ROWID;

-- Excluir un número, o cambiar un umbral, se hace a mano en la base: así no hay que acordarse de recontar.
CREATE TRIGGER al_excluir AFTER INSERT ON numero_excluido
BEGIN
    INSERT INTO reputacion_numero (numero) VALUES (new.numero) ON CONFLICT DO UPDATE SET pendiente = 1;
END;

CREATE TRIGGER al_dejar_de_excluir AFTER DELETE ON numero_excluido
BEGIN
    INSERT INTO reputacion_numero (numero) VALUES (old.numero) ON CONFLICT DO UPDATE SET pendiente = 1;
END;

CREATE TRIGGER al_cambiar_un_umbral AFTER UPDATE OF valor ON ajuste_servidor
BEGIN
    UPDATE reputacion_numero SET pendiente = 1 WHERE pendiente = 0;
END;
