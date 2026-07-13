# Docker — HCT Alquiler de Vehículos

Microservicios backend + frontend listos para correr con un solo comando.  
Las imágenes están publicadas en Docker Hub: `salvaqc/hct-cliente`, `salvaqc/hct-alquiler`, `salvaqc/hct-frontend`.

---

## Requisitos

- Docker Desktop instalado y corriendo
- Puertos disponibles: `9083`, `9084`, `4200`

---

## Levantar todo

Desde la raíz del proyecto (donde está el `docker-compose.yml`):

```bash
docker compose up -d
```

Esto descarga las imágenes de Docker Hub y levanta los tres servicios.  
La primera vez tarda unos minutos mientras descarga las imágenes.

Para ver los logs mientras arrancan:

```bash
docker compose logs -f
```

---

## Verificar que está corriendo

```bash
docker compose ps
```

Deberías ver los tres contenedores en estado `Up`:

```
NAME                      STATUS
salvador-hct-cliente-1    Up
salvador-hct-alquiler-1   Up
salvador-hct-frontend-1   Up
```

---

## URLs disponibles

| Servicio | URL |
|---|---|
| ms-cliente (maestro) | http://localhost:9083 |
| ms-alquiler (transaccional) | http://localhost:9084 |
| Frontend Angular | http://localhost:4200 |

---

## Endpoints — ms-cliente (http://localhost:9083)

| Método | URL | Descripción |
|---|---|---|
| GET | `/api/clientes` | Listar todos los clientes |
| GET | `/api/clientes/{id}` | Obtener un cliente por ID |
| POST | `/api/clientes` | Crear cliente |
| PUT | `/api/clientes/{id}` | Actualizar cliente |
| DELETE | `/api/clientes/{id}` | Eliminar cliente |

Body para POST / PUT:
```json
{
  "dni": "12345678",
  "nombres": "Salvador",
  "apellidos": "Quispe",
  "celular": "999888777",
  "correo": "salvador@hct.com",
  "licencia": "Q-12345678",
  "estado": "ACTIVO"
}
```

---

## Endpoints — ms-alquiler (http://localhost:9084)

| Método | URL | Descripción |
|---|---|---|
| GET | `/api/alquileres` | Listar todos los alquileres |
| GET | `/api/alquileres/{id}` | Obtener un alquiler por ID |
| POST | `/api/alquileres` | Crear alquiler |
| PUT | `/api/alquileres/{id}` | Actualizar alquiler |
| DELETE | `/api/alquileres/{id}` | Eliminar alquiler |

Body para POST / PUT (el `clienteId` debe ser un UUID real de ms-cliente):
```json
{
  "clienteId": "<UUID-de-un-cliente-existente>",
  "vehiculoId": "veh-001",
  "dias": 5,
  "fechaInicio": "2026-07-11",
  "fechaFin": "2026-07-16",
  "total": 250.00,
  "estado": "PENDIENTE"
}
```

Estados válidos: `PENDIENTE`, `EN_CURSO`, `FINALIZADO`, `CANCELADO`.

> `ms-alquiler` valida el `clienteId` llamando a `ms-cliente` por HTTP.  
> Si el cliente no existe, responde `400 Bad Request`.

---

## Prueba rápida con curl

```bash
# 1. Crear un cliente
curl -X POST http://localhost:9083/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "dni": "12345678",
    "nombres": "Salvador",
    "apellidos": "Quispe",
    "celular": "999888777",
    "correo": "salvador@hct.com",
    "licencia": "Q-12345678",
    "estado": "ACTIVO"
  }'

# Guarda el "id" que devuelve, lo necesitas para el alquiler

# 2. Crear un alquiler (reemplaza <UUID> con el id del paso anterior)
curl -X POST http://localhost:9084/api/alquileres \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": "<UUID>",
    "vehiculoId": "veh-001",
    "dias": 5,
    "fechaInicio": "2026-07-11",
    "fechaFin": "2026-07-16",
    "total": 250.00,
    "estado": "PENDIENTE"
  }'

# 3. Listar clientes
curl http://localhost:9083/api/clientes

# 4. Listar alquileres
curl http://localhost:9084/api/alquileres
```

---

## Bajar los contenedores

```bash
# Solo para, no borra nada
docker compose stop

# Para y elimina los contenedores
docker compose down
```

---

## Si modificas el código

Después de cambiar el código hay que reconstruir las imágenes:

```bash
# Bajar contenedores
docker compose down

# Reconstruir e iniciar
docker compose build
docker compose up -d
```

Si quieres subir las nuevas imágenes a Docker Hub:

```bash
docker push salvaqc/hct-cliente:latest
docker push salvaqc/hct-alquiler:latest
docker push salvaqc/hct-frontend:latest
```

---

## Variables de entorno

Las credenciales y URLs se configuran en el `docker-compose.yml`.  
Para cambiar el puerto de un servicio, edita `SERVER_PORT` y el mapeo de puertos:

```yaml
hct-cliente:
  environment:
    SERVER_PORT: 9083       # puerto interno
  ports:
    - "9083:9083"           # host:contenedor
```

---

## Cómo funciona la comunicación entre servicios

```
[Frontend :4200]
      │  HTTP (browser → 9083 / 9084)
      ▼
[ms-cliente  :9083] ◄──── [ms-alquiler :9084]
  (interno 8083)              (interno 8084)
      │                          │
      └──── Neon PostgreSQL ─────┘
```

- El **frontend** llama directamente a `localhost:9083` y `localhost:9084` desde el navegador.
- **ms-alquiler** llama a `ms-cliente` usando el nombre del servicio Docker (`http://hct-cliente:8083`) — dentro de la red Docker ese nombre se resuelve automáticamente.
- Ambos backends se conectan a **Neon PostgreSQL** en la nube.
