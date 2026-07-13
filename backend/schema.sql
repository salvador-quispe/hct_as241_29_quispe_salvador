-- ============================================================
-- HCT - Alquiler de Vehículos | Quispe Salvador
-- Ejecutar este script UNA SOLA VEZ en la base de datos Neon
-- ============================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ── CLIENTES (ms-cliente, puerto 8083) ──────────────────────
CREATE TABLE IF NOT EXISTS clientes (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    dni         VARCHAR(20)  UNIQUE NOT NULL,
    nombres     VARCHAR(100) NOT NULL,
    apellidos   VARCHAR(100) NOT NULL,
    celular     VARCHAR(20)  NOT NULL,
    correo      VARCHAR(150) NOT NULL,
    licencia    VARCHAR(50)  NOT NULL,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO'
                CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_clientes_estado ON clientes (estado);

-- ── ALQUILERES (ms-alquiler, puerto 8084) ───────────────────
CREATE TABLE IF NOT EXISTS alquileres (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cliente_id   VARCHAR(50)   NOT NULL,
    vehiculo_id  VARCHAR(50)   NOT NULL,
    dias         INTEGER       NOT NULL CHECK (dias > 0),
    fecha_inicio DATE          NOT NULL,
    fecha_fin    DATE          NOT NULL,
    total        NUMERIC(10,2) NOT NULL CHECK (total > 0),
    estado       VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE'
                 CHECK (estado IN ('PENDIENTE', 'EN_CURSO', 'FINALIZADO', 'CANCELADO')),
    created_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ   NOT NULL DEFAULT now(),

    CONSTRAINT chk_fechas CHECK (fecha_fin >= fecha_inicio)
);

CREATE INDEX IF NOT EXISTS idx_alquileres_cliente_id  ON alquileres (cliente_id);
CREATE INDEX IF NOT EXISTS idx_alquileres_vehiculo_id ON alquileres (vehiculo_id);
CREATE INDEX IF NOT EXISTS idx_alquileres_estado      ON alquileres (estado);
