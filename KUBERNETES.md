# ☸️ Kubernetes — HCT Alquiler de Vehículos
**Autor:** Quispe Salvador

---

## ¿Cómo funciona Kubernetes en este proyecto?

Kubernetes descarga las imágenes de **Docker Hub** y las corre como **pods** dentro de un cluster. No necesitas tener Docker Compose corriendo — son independientes.

```
Docker Hub
  ├── salvaqc/hct-cliente:latest
  ├── salvaqc/hct-alquiler:latest
  └── salvaqc/hct-frontend:latest
        ↓
Kubernetes (Docker Desktop)
  └── Namespace: hct-quispe-salvador
        ├── Pod: hct-cliente   (x2 réplicas) → puerto 8083
        ├── Pod: hct-alquiler  (x2 réplicas) → puerto 8084
        └── Pod: hct-frontend  (x2 réplicas) → puerto 80
```

---

## 📁 Estructura de manifests

Cada servicio tiene 4 archivos dentro de su carpeta:

```
k8s/
├── manifest-cliente/
│   ├── hct-cliente-quispe-salvador-namespace.yml   → crea el namespace
│   ├── hct-cliente-quispe-salvador-secret.yml      → credenciales BD
│   ├── hct-cliente-quispe-salvador-deployment.yml  → define los pods
│   └── hct-cliente-quispe-salvador-service.yml     → expone el puerto
│
├── manifest-alquiler/
│   ├── hct-alquiler-quispe-salvador-namespace.yml
│   ├── hct-alquiler-quispe-salvador-secret.yml
│   ├── hct-alquiler-quispe-salvador-deployment.yml
│   └── hct-alquiler-quispe-salvador-service.yml
│
└── manifest-frontend/
    ├── hct-frontend-quispe-salvador-namespace.yml
    ├── hct-frontend-quispe-salvador-secret.yml
    ├── hct-frontend-quispe-salvador-deployment.yml
    └── hct-frontend-quispe-salvador-service.yml
```

---

## 🚀 Desplegar

```bash
kubectl apply -f k8s/manifest-cliente/
kubectl apply -f k8s/manifest-alquiler/
kubectl apply -f k8s/manifest-frontend/
```

---

## ✅ Verificar que está corriendo

```bash
kubectl get pods -n hct-quispe-salvador
```

Debes ver 6 pods en estado `Running`:

```
NAME                           READY   STATUS    RESTARTS
hct-cliente-xxx                1/1     Running   0
hct-cliente-xxx                1/1     Running   0
hct-alquiler-xxx               1/1     Running   0
hct-alquiler-xxx               1/1     Running   0
hct-frontend-xxx               1/1     Running   0
hct-frontend-xxx               1/1     Running   0
```

---

## 🌐 Acceder a los servicios

Kubernetes no expone los puertos en `localhost` automáticamente — necesitas **port-forward**. Abrir 3 terminales y pegar uno en cada una (no cerrarlas):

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

Cuando aparezca `Forwarding from 127.0.0.1:XXXX`, abrir en el navegador:

| Servicio | URL |
|---|---|
| Frontend | http://localhost:4200 |
| ms-cliente | http://localhost:9083/api/clientes |
| ms-alquiler | http://localhost:9084/api/alquileres |
| Health cliente | http://localhost:9083/actuator/health |
| Health alquiler | http://localhost:9084/actuator/health |

---

## 🔍 Comandos útiles

```bash
# Ver todos los recursos del namespace
kubectl get all -n hct-quispe-salvador

# Ver logs de un servicio
kubectl logs -f -l app=hct-cliente -n hct-quispe-salvador
kubectl logs -f -l app=hct-alquiler -n hct-quispe-salvador

# Reiniciar un deployment (para aplicar nueva imagen)
kubectl rollout restart deployment/hct-cliente -n hct-quispe-salvador
kubectl rollout restart deployment/hct-alquiler -n hct-quispe-salvador
kubectl rollout restart deployment/hct-frontend -n hct-quispe-salvador

# Ver eventos si algo falla
kubectl get events -n hct-quispe-salvador --sort-by='.lastTimestamp'
```

---

## 🧹 Eliminar el despliegue

```bash
kubectl delete namespace hct-quispe-salvador
```

---

## 🔄 Actualizar imagen en Kubernetes

Si cambias el código:

```bash
# 1. Reconstruir
docker compose build

# 2. Subir a Docker Hub
docker push salvaqc/hct-cliente:latest
docker push salvaqc/hct-alquiler:latest
docker push salvaqc/hct-frontend:latest

# 3. Reiniciar pods en Kubernetes
kubectl rollout restart deployment/hct-cliente -n hct-quispe-salvador
kubectl rollout restart deployment/hct-alquiler -n hct-quispe-salvador
kubectl rollout restart deployment/hct-frontend -n hct-quispe-salvador
```
