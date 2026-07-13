# 🚗 Guía de Deployment - HCT Alquiler de Vehículos

**Autor:** Quispe Salvador  
**Stack:** Spring WebFlux · R2DBC · Angular 21 · PostgreSQL Neon · Docker · Kubernetes · JDK 21

---

## 🌐 URLs del Sistema

### Docker Compose
| Servicio | URL |
|---|---|
| Frontend | http://localhost:4200 |
| ms-cliente (API) | http://localhost:9083/api/clientes |
| ms-alquiler (API) | http://localhost:9084/api/alquileres |
| Health cliente | http://localhost:9083/actuator/health |
| Health alquiler | http://localhost:9084/actuator/health |

### Kubernetes (requiere port-forward activo)
| Servicio | URL |
|---|---|
| Frontend | http://localhost:4200 |
| ms-cliente (API) | http://localhost:9083/api/clientes |
| ms-alquiler (API) | http://localhost:9084/api/alquileres |

> **⚠️ Port-forward obligatorio para Kubernetes** — abrir 3 terminales y pegar una línea en cada una. No cerrarlas.

**Terminal 1 — ms-cliente:**
```bash
kubectl port-forward -n hct-quispe-salvador svc/hct-cliente 9083:8083
```

**Terminal 2 — ms-alquiler:**
```bash
kubectl port-forward -n hct-quispe-salvador svc/hct-alquiler 9084:8084
```

**Terminal 3 — frontend:**
```bash
kubectl port-forward -n hct-quispe-salvador svc/hct-frontend 4200:80
```

✅ http://localhost:9083/api/clientes  
✅ http://localhost:9084/api/alquileres  
✅ http://localhost:4200

---

## 📋 Tabla de Contenidos
1. [Pre-requisitos](#pre-requisitos)
2. [Estructura del Proyecto](#estructura-del-proyecto)
3. [Base de Datos](#base-de-datos)
4. [Correr en Local](#correr-en-local-sin-docker)
5. [Imágenes Docker](#imágenes-docker)
6. [Deployment Kubernetes](#deployment-kubernetes)
7. [Verificación](#verificación)
8. [Acceso a los Servicios](#acceso-a-los-servicios)
9. [Pruebas Rápidas](#pruebas-rápidas)
10. [Troubleshooting](#troubleshooting)
11. [Limpieza](#limpieza)

---

## 📦 Pre-requisitos

- ✅ Docker Desktop instalado y corriendo
- ✅ Kubernetes habilitado en Docker Desktop → Settings → Kubernetes → **Enable Kubernetes**
- ✅ `kubectl` disponible (viene incluido con Docker Desktop)
- ✅ JDK 21 + Maven (solo si corres en local sin Docker)

Verificar que todo esté listo:
```bash
docker --version
kubectl version --client
kubectl cluster-info
```

> **¿Dónde se corren los comandos `kubectl`?**  
> En la misma terminal de siempre — **PowerShell o CMD**. No es una app aparte.  
> Kubernetes está dentro de Docker Desktop. Una vez habilitado, `kubectl` ya funciona desde cualquier terminal.

---

## 🏗️ Estructura del Proyecto

```
📁 hct_as241_29_quispe_salvador/
├── 📁 backend/
│   ├── 📁 cliente/          → Maestro      | puerto 8083
│   │   ├── src/
│   │   ├── Dockerfile
│   │   └── pom.xml
│   └── 📁 alquiler/         → Transaccional | puerto 8084
│       ├── src/
│       ├── Dockerfile
│       └── pom.xml
│
├── 📁 frontend/              → Angular 21   | puerto 4200 / 80
│   ├── src/
│   ├── Dockerfile
│   └── nginx.conf
│
├── 📁 k8s/
│   ├── 📁 manifest-cliente/
│   ├── 📁 manifest-alquiler/
│   └── 📁 manifest-frontend/
│
├── 🐳 docker-compose.yml
└── 📄 README.md
```

---

## 🗄️ Base de Datos

Proveedor: **Neon PostgreSQL** (cloud, ya creada)

El schema completo está en [`backend/DATABASE.md`](backend/DATABASE.md).  
Las tablas `clientes` y `alquileres` ya están creadas — no necesitas correr nada extra.

---

## 💻 Correr en Local (sin Docker)

Requisitos: JDK 21, Maven 3.9+

> Abrir **3 terminales** desde la raíz del proyecto. Cada una queda bloqueada mientras el servicio corre — no la cierres.

**Terminal 1 — ms-cliente:**
```bash
cd backend/cliente
mvn clean package -DskipTests -q
java -jar target/cliente-1.0.0.jar
cd ../..
```
✅ Disponible en: http://localhost:8083/api/clientes

**Terminal 2 — ms-alquiler:**
```bash
cd backend/alquiler
mvn clean package -DskipTests -q
java -jar target/alquiler-1.0.0.jar
cd ../..
```
✅ Disponible en: http://localhost:8084/api/alquileres

**Terminal 3 — Frontend:**
```bash
cd frontend
npm install
npm start
cd ..
```
✅ Disponible en: http://localhost:4200

✅ Disponible en: http://localhost:4200

> ⚠️ Levantar primero `ms-cliente` — `ms-alquiler` lo llama para validar el `clienteId`.

---

## 🐳 Imágenes Docker

### Imágenes publicadas en Docker Hub

```
salvaqc/hct-cliente:latest
salvaqc/hct-alquiler:latest
salvaqc/hct-frontend:latest
```

### Levantar todo con Docker Compose

```bash
docker compose up -d
```

### Ver que estén corriendo

```bash
docker compose ps
```

### Ver logs

```bash
# Todos los servicios
docker compose logs -f

# Solo uno
docker compose logs -f hct-cliente
docker compose logs -f hct-alquiler
```

### Bajar los contenedores

```bash
docker compose down
```

### Reconstruir y subir imágenes a Docker Hub

```bash
docker login

docker compose build

docker push salvaqc/hct-cliente:latest
docker push salvaqc/hct-alquiler:latest
docker push salvaqc/hct-frontend:latest
```

### Reconstruir después de cambiar código

```bash
docker compose down
docker compose build
docker compose up -d
```

---

## ☸️ Deployment Kubernetes

### 🎯 OPCIÓN A: Paso a paso por servicio (RECOMENDADO)

El orden importa: **namespace → secret → deployment → service**

```bash
# ── Cliente ─────────────────────────────────────────────────
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-namespace.yml
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-secret.yml
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-deployment.yml
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-service.yml

# ── Alquiler ────────────────────────────────────────────────
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-namespace.yml
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-secret.yml
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-deployment.yml
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-service.yml

# ── Frontend ────────────────────────────────────────────────
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-namespace.yml
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-secret.yml
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-deployment.yml
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-service.yml
```

### ⚡ OPCIÓN B: Todo en uno (rápido)

```bash
kubectl apply -f k8s/manifest-cliente/ -f k8s/manifest-alquiler/ -f k8s/manifest-frontend/
```

### 📂 OPCIÓN C: Por servicio individual

```bash
kubectl apply -f k8s/manifest-cliente/
kubectl apply -f k8s/manifest-alquiler/
kubectl apply -f k8s/manifest-frontend/
```

### 💡 ¿Cuál opción usar?

| Opción | Cuándo usarla |
|---|---|
| **A (paso a paso)** | Primera vez, para entender qué aplica cada comando |
| **B (todo en uno)** | Cuando ya conoces el proyecto y quieres ir rápido |
| **C (individual)** | Cuando solo necesitas redesplegar un servicio |

---

## ✅ Verificación

### Ver todos los recursos del namespace

```bash
kubectl get all -n hct-quispe-salvador
```

### Ver pods y su estado

```bash
kubectl get pods -n hct-quispe-salvador
```

Los pods deben aparecer como `Running`. Si están en `Pending` o `CrashLoopBackOff` ver la sección [Troubleshooting](#troubleshooting).

### Ver services

```bash
kubectl get services -n hct-quispe-salvador
```

### Ver deployments

```bash
kubectl get deployments -n hct-quispe-salvador
```

### Ver todos los namespaces HCT

```bash
kubectl get namespaces | findstr hct
```

---

## 🌐 Acceso a los Servicios

### Con Docker Desktop (LoadBalancer → localhost automático)

| Servicio | URL |
|---|---|
| hct-cliente | http://localhost:9083 |
| hct-alquiler | http://localhost:9084 |
| hct-frontend | http://localhost:80 |

### Con Minikube (port-forward)

**Terminal 1:**
```bash
kubectl port-forward -n hct-quispe-salvador svc/hct-cliente 9083:8083
```

**Terminal 2:**
```bash
kubectl port-forward -n hct-quispe-salvador svc/hct-alquiler 9084:8084
```

**Terminal 3:**
```bash
kubectl port-forward -n hct-quispe-salvador svc/hct-frontend 4200:80
```

Luego acceder a:
- http://localhost:9083
- http://localhost:9084
- http://localhost:8080

---

## 🧪 Pruebas Rápidas

```bash
# 1. Crear cliente
curl -X POST http://localhost:9083/api/clientes \
  -H "Content-Type: application/json" \
  -d "{\"dni\":\"12345678\",\"nombres\":\"Salvador\",\"apellidos\":\"Quispe\",\"celular\":\"999888777\",\"correo\":\"salvador@hct.com\",\"licencia\":\"Q-001\",\"estado\":\"ACTIVO\"}"

# 2. Listar clientes (copia el "id" para usarlo en el alquiler)
curl http://localhost:9083/api/clientes

# 3. Crear alquiler (reemplaza <UUID> con el id del paso 1)
curl -X POST http://localhost:9084/api/alquileres \
  -H "Content-Type: application/json" \
  -d "{\"clienteId\":\"<UUID>\",\"vehiculoId\":\"veh-001\",\"dias\":5,\"fechaInicio\":\"2026-07-11\",\"fechaFin\":\"2026-07-16\",\"total\":250.00,\"estado\":\"PENDIENTE\"}"

# 4. Listar alquileres
curl http://localhost:9084/api/alquileres

# 5. Health checks
curl http://localhost:9083/actuator/health
curl http://localhost:9084/actuator/health
```

---

## 🔧 Troubleshooting

### Ver logs de un servicio

```bash
kubectl logs -f -l app=hct-cliente -n hct-quispe-salvador
kubectl logs -f -l app=hct-alquiler -n hct-quispe-salvador
kubectl logs -f -l app=hct-frontend -n hct-quispe-salvador
```

### Pod no arranca — ver detalles

```bash
kubectl describe pod -l app=hct-cliente -n hct-quispe-salvador
```

### Ver eventos de error

```bash
kubectl get events -n hct-quispe-salvador --sort-by='.lastTimestamp'
```

### Reiniciar un deployment

```bash
kubectl rollout restart deployment/hct-cliente -n hct-quispe-salvador
kubectl rollout restart deployment/hct-alquiler -n hct-quispe-salvador
kubectl rollout restart deployment/hct-frontend -n hct-quispe-salvador
```

### Ver estado del rollout

```bash
kubectl rollout status deployment/hct-cliente -n hct-quispe-salvador
```

### Entrar al contenedor

```bash
kubectl exec -it -n hct-quispe-salvador -l app=hct-cliente -- /bin/sh
```

### Verificar secrets

```bash
kubectl get secrets -n hct-quispe-salvador
kubectl describe secret hct-cliente-secret -n hct-quispe-salvador
```

### Verificar comunicación entre servicios desde dentro del pod

```bash
kubectl exec -it -n hct-quispe-salvador -l app=hct-alquiler -- \
  wget -qO- http://hct-cliente:8083/api/clientes
```

---

## 🧹 Limpieza

### Eliminar todo el namespace de una vez

```bash
kubectl delete namespace hct-quispe-salvador
```

### Eliminar por carpeta de manifiestos

```bash
kubectl delete -f k8s/manifest-cliente/
kubectl delete -f k8s/manifest-alquiler/
kubectl delete -f k8s/manifest-frontend/
```

### Eliminar solo los deployments (mantener secrets y services)

```bash
kubectl delete deployment hct-cliente -n hct-quispe-salvador
kubectl delete deployment hct-alquiler -n hct-quispe-salvador
kubectl delete deployment hct-frontend -n hct-quispe-salvador
```

---

## 📊 Información Técnica

### ms-cliente (Maestro)
- **Namespace:** hct-quispe-salvador
- **Puerto:** 8083
- **Réplicas:** 1
- **Base de datos:** PostgreSQL Neon · tabla `clientes`
- **Tecnología:** Spring WebFlux + R2DBC + JDK 21
- **Endpoints:** `GET POST PUT DELETE /api/clientes`

### ms-alquiler (Transaccional)
- **Namespace:** hct-quispe-salvador
- **Puerto:** 8084
- **Réplicas:** 1
- **Base de datos:** PostgreSQL Neon · tabla `alquileres`
- **Tecnología:** Spring WebFlux + R2DBC + JDK 21
- **Dependencia:** Valida `clienteId` llamando a ms-cliente por HTTP
- **Endpoints:** `GET POST PUT DELETE /api/alquileres`

### Frontend
- **Namespace:** hct-quispe-salvador
- **Puerto:** 80 (contenedor) / 4200 (local)
- **Réplicas:** 1
- **Tecnología:** Angular 21 + Nginx
- **Consume:** APIs de cliente y alquiler

---

## ✨ Autor

**Quispe Salvador**  
- Docker Hub: https://hub.docker.com/u/salvaqc  
- Repositorio: https://github.com/salvador-quispe/hct_as241_29_quispe_salvador  
- Hackathon: AS241 — Alquiler de Vehículos
