-- SPDX-License-Identifier: GPL-3.0-or-later
-- Los umbrales de docs/05-fase3-especificacion.md, «Cuándo se marca un número».
CREATE TABLE ajuste_servidor (
    clave TEXT NOT NULL PRIMARY KEY,
    valor INTEGER NOT NULL
) STRICT;

INSERT INTO ajuste_servidor (clave, valor)
VALUES
    ('personas_para_marcar', 5),
    ('porcentaje_de_quienes_contestaron', 20),
    ('personas_para_silenciar', 20),
    ('dias_en_la_lista', 90),
    ('dias_para_silenciar', 30);
