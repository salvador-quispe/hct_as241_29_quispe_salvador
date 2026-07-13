# Guía de Despliegue en Kubernetes
**Proyecto:** HCT - Alquiler de Vehículos  
**Autor:** Quispe Salvador

---

## Requisitos previos

- Docker Desktop instalado y corriendo
- Kubernetes habilitado en Docker Desktop (Settings → Kubernetes → Enable Kubernetes)
- `kubectl` disponible en terminal
- Imágenes publicadas en Docker Hub

Verificar que todo esté listo:
```bash
kubectl version --client
kubectl cluster-info
docker --version
```

---

## 1. Publicar imágenes en Docker Hub

Primero construir y subir las imágenes (desde la raíz del proyecto):

```bash
# Construir todas las imágenes
docker compose build

# Login en Docker Hub
docker login

# Subir imágenes
docker push salvaqc/hct-cliente:latest
docker push salvaqc/hct-alquiler:latest
docker push salvaqc/hct-frontend:latest
```

---

## 2. Desplegar en Kubernetes

El orden importa: primero el namespace y secrets, luego el deployment y service.

### 2.1 Microservicio Cliente

```bash
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-namespace.yml
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-secret.yml
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-deployment.yml
kubectl apply -f k8s/manifest-cliente/hct-cliente-quispe-salvador-service.yml
```

### 2.2 Microservicio Alquiler

```bash
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-namespace.yml
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-secret.yml
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-deployment.yml
kubectl apply -f k8s/manifest-alquiler/hct-alquiler-quispe-salvador-service.yml
```

### 2.3 Frontend

```bash
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-namespace.yml
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-secret.yml
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-deployment.yml
kubectl apply -f k8s/manifest-frontend/hct-frontend-quispe-salvador-service.yml
```

---

## 3. Verificar el despliegue

### Ver todos los recursos del namespace
```bash
kubectl get all -n hct-quispe-salvador
```

### Ver pods y su estado
```bash
kubectl get pods -n hct-quispe-salvador
```
Los pods deben aparecer como `Running`. Si están en `Pending` o `CrashLoopBackOff`, revisar logs.

### Ver services y puertos externos
```bash
kubectl get services -n hct-quispe-salvador
```

### Ver deployments
```bash
kubectl get deployments -n hct-quispe-salvador
```

---

## 4. Comandos de diagnóstico

### Ver logs de un servicio
```bash
kubectl logs -l app=hct-cliente -n hct-quispe-salvador
kubectl logs -l app=hct-alquiler -n hct-quispe-salvador
kubectl logs -l app=hct-frontend -n hct-quispe-salvador

# Logs en tiempo real
kubectl logs -f -l app=hct-cliente -n hct-quispe-salvador
```

### Describir un pod (útil si no arranca)
```bash
kubectl describe pod <nombre-pod> -n hct-quispe-salvador
```

### Entrar al contenedor
```bash
kubectl exec -it <nombre-pod> -n hct-quispe-salvador -- /bin/sh
```

### Ver eventos del namespace (errores de despliegue)
```bash
kubectl get events -n hct-quispe-salvador --sort-by='.lastTimestamp'
```

---

## 5. Acceder a los servicios (Docker Desktop)

Con Docker Desktop, los servicios de tipo `LoadBalancer` quedan accesibles en `localhost`:

| Servicio | URL |
|---|---|
| hct-cliente | http://localhost:8083 |
| hct-alquiler | http://localhost:8084 |
| hct-frontend | http://localhost:80 |

Si usas **Minikube** en vez de Docker Desktop:
```bash
minikube service hct-cliente -n hct-quispe-salvador --url
minikube service hct-alquiler -n hct-quispe-salvador --url
minikube service hct-frontend -n hct-quispe-salvador --url
```

---

## 6. Actualizar una imagen

Si cambias el código y quieres redesplegar:

```bash
# 1. Reconstruir la imagen
docker build -t salvaqc/hct-cliente:latest ./backend/cliente

# 2. Subir a Docker Hub
docker push salvaqc/hct-cliente:latest

# 3. Forzar que Kubernetes descargue la nueva imagen
kubectl rollout restart deployment/hct-cliente -n hct-quispe-salvador

# 4. Ver el estado del rollout
kubectl rollout status deployment/hct-cliente -n hct-quispe-salvador
```

---

## 7. Eliminar el despliegue

### Eliminar todo el namespace (borra todo de una vez)
```bash
kubectl delete namespace hct-quispe-salvador
```

### Eliminar recurso por recurso
```bash
kubectl delete -f k8s/manifest-cliente/ -n hct-quispe-salvador
kubectl delete -f k8s/manifest-alquiler/ -n hct-quispe-salvador
kubectl delete -f k8s/manifest-frontend/ -n hct-quispe-salvador
```

---

## Resumen de archivos por servicio

| Carpeta | Namespace | Secret | Deployment | Service |
|---|---|---|---|---|
| manifest-cliente | ✅ | ✅ | ✅ | ✅ |
| manifest-alquiler | ✅ | ✅ | ✅ | ✅ |
| manifest-frontend | ✅ | ✅ | ✅ | ✅ |

**Namespace compartido:** `hct-quispe-salvador`  
**Todos los servicios:** tipo `LoadBalancer`
