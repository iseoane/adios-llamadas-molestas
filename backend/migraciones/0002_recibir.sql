-- SPDX-License-Identifier: GPL-3.0-or-later
-- Lo que recibe el servidor. Qué es cada dato y cuándo se borra: docs/05-fase3-especificacion.md, «Tablas».

-- El identificador es aleatorio, no correlativo: el orden no debe decir qué secreto sustituyó a cuál. Por lo
-- mismo, del alta y de la retirada se guarda solo el día.
CREATE TABLE dispositivo (
    id INTEGER NOT NULL PRIMARY KEY,
    resumen_secreto TEXT NOT NULL UNIQUE,
    dia_alta TEXT NOT NULL,
    dia_retirada TEXT,
    dia_contadores TEXT NOT NULL,
    llamadas_del_dia INTEGER NOT NULL DEFAULT 0,
    respuestas_del_dia INTEGER NOT NULL DEFAULT 0
) STRICT;

CREATE TABLE invitacion (
    resumen_codigo TEXT NOT NULL PRIMARY KEY,
    usada INTEGER NOT NULL DEFAULT 0
) STRICT, WITHOUT ROWID;

-- Cada índice cuenta como otra fila escrita, y ese es el límite diario que antes se agota.
CREATE TABLE llamada (
    id TEXT NOT NULL PRIMARY KEY,
    dispositivo_id INTEGER NOT NULL REFERENCES dispositivo (id),
    numero TEXT NOT NULL,
    hora TEXT NOT NULL,
    orden INTEGER NOT NULL,
    resultado TEXT NOT NULL,
    conversacion TEXT NOT NULL,
    timbre_s INTEGER,
    respuesta TEXT,
    puntuacion INTEGER,
    senales TEXT NOT NULL
) STRICT, WITHOUT ROWID;

CREATE INDEX llamada_dispositivo ON llamada (dispositivo_id);
CREATE INDEX llamada_numero ON llamada (numero);
CREATE INDEX llamada_hora ON llamada (hora);

-- Recibir solo anota qué números cambian; los recuentos los rehace la tarea programada.
CREATE TABLE reputacion_numero (
    numero TEXT NOT NULL PRIMARY KEY,
    pendiente INTEGER NOT NULL DEFAULT 1
) STRICT, WITHOUT ROWID;

CREATE INDEX reputacion_pendiente ON reputacion_numero (numero) WHERE pendiente = 1;
