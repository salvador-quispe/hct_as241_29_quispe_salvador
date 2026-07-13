# Base de Datos — HCT Alquiler de Vehículos

Proveedor: **Neon PostgreSQL** (serverless)  
Host: `ep-twilight-union-adfs9lp2-pooler.c-2.us-east-1.aws.neon.tech`  
Base de datos: `neondb`

---

## Schema SQL

Ejecutar **una sola vez** en la consola SQL de Neon antes de levantar los microservicios.  
Todos los `CREATE TABLE` usan `IF NOT EXISTS`, por lo que es seguro volver a ejecutarlo.

```sql
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ─────────────────────────────────────────────────────────────
-- CLIENTES  →  ms-cliente  (puerto 8083)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS clientes (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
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

-- ─────────────────────────────────────────────────────────────
-- ALQUILERES  →  ms-alquiler  (puerto 8084)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS alquileres (
    id           UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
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
```

---

## Descripción de tablas

### `clientes`

| Columna | Tipo | Descripción |
|---|---|---|
| `id` | UUID | Clave primaria, generada automáticamente |
| `dni` | VARCHAR(20) | Documento de identidad, único |
| `nombres` | VARCHAR(100) | Nombres del cliente |
| `apellidos` | VARCHAR(100) | Apellidos del cliente |
| `celular` | VARCHAR(20) | Número de celular |
| `correo` | VARCHAR(150) | Correo electrónico |
| `licencia` | VARCHAR(50) | Número de licencia de conducir |
| `estado` | VARCHAR(20) | `ACTIVO` o `INACTIVO` |
| `created_at` | TIMESTAMPTZ | Fecha de creación (automática) |
| `updated_at` | TIMESTAMPTZ | Fecha de última modificación |

### `alquileres`

| Columna | Tipo | Descripción |
|---|---|---|
| `id` | UUID | Clave primaria, generada automáticamente |
| `cliente_id` | VARCHAR(50) | UUID del cliente en `ms-cliente` (validado por HTTP, no FK) |
| `vehiculo_id` | VARCHAR(50) | Identificador del vehículo |
| `dias` | INTEGER | Cantidad de días de alquiler (mínimo 1) |
| `fecha_inicio` | DATE | Fecha de inicio del alquiler |
| `fecha_fin` | DATE | Fecha de fin (debe ser ≥ fecha_inicio) |
| `total` | NUMERIC(10,2) | Monto total en soles |
| `estado` | VARCHAR(20) | `PENDIENTE`, `EN_CURSO`, `FINALIZADO` o `CANCELADO` |
| `created_at` | TIMESTAMPTZ | Fecha de creación (automática) |
| `updated_at` | TIMESTAMPTZ | Fecha de última modificación |

---

## Notas de diseño

**`cliente_id` no es una foreign key real.**  
Cada microservicio tiene su propia base de datos lógica. La validación de que el cliente existe se hace por HTTP: cuando se crea un alquiler, `ms-alquiler` le pregunta a `ms-cliente` si el UUID existe. Si no existe o `ms-cliente` no responde, devuelve `400 Bad Request`.

**`gen_random_uuid()` requiere `pgcrypto`.**  
La extensión se activa con el `CREATE EXTENSION` al inicio del script. En Neon ya viene disponible.

**Los `CHECK` en vez de `ENUM`.**  
Permiten agregar nuevos estados con un simple `ALTER TABLE ... DROP CONSTRAINT / ADD CONSTRAINT` sin necesidad de migrar el tipo de dato.

**`updated_at` se actualiza desde el código Java.**  
Cada vez que se hace un `PUT`, el service setea `updatedAt = OffsetDateTime.now()` antes de guardar. No se usa un trigger de base de datos para mantener la lógica en la capa de aplicación.

---

## Datos de prueba

Puedes insertar estos registros para probar el sistema rápidamente:

```sql
-- Cliente de prueba
INSERT INTO clientes (dni, nombres, apellidos, celular, correo, licencia, estado)
VALUES ('12345678', 'Salvador', 'Quispe', '999888777', 'salvador@hct.com', 'Q-12345678', 'ACTIVO');

-- Ver el UUID generado para usarlo en el alquiler
SELECT id, nombres, apellidos FROM clientes WHERE dni = '12345678';

-- Alquiler de prueba (reemplazar <UUID> con el id del cliente de arriba)
INSERT INTO alquileres (cliente_id, vehiculo_id, dias, fecha_inicio, fecha_fin, total, estado)
VALUES ('<UUID>', 'veh-001', 5, '2026-07-10', '2026-07-15', 250.00, 'PENDIENTE');
```

---

## Cómo conectarse a Neon

**Desde la consola web:** [console.neon.tech](https://console.neon.tech) → SQL Editor

**Desde psql:**
```bash
psql "postgresql://neondb_owner:***@ep-twilight-union-adfs9lp2-pooler.c-2.us-east-1.aws.neon.tech/neondb?sslmode=require"
```

**Verificar tablas creadas:**
```sql
\dt
SELECT COUNT(*) FROM clientes;
SELECT COUNT(*) FROM alquileres;
```
