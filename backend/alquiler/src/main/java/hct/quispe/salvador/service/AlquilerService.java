package hct.quispe.salvador.service;

import hct.quispe.salvador.client.ClienteClient;
import hct.quispe.salvador.model.Alquiler;
import hct.quispe.salvador.repository.AlquilerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AlquilerService {

    private final AlquilerRepository repo;
    private final ClienteClient clienteClient;

    private static final Retry NEON_RETRY = Retry.backoff(3, Duration.ofSeconds(2))
            .maxBackoff(Duration.ofSeconds(10))
            .filter(e -> !(e instanceof org.springframework.dao.DuplicateKeyException));

    public Flux<Alquiler> listar() {
        return repo.findAll().retryWhen(NEON_RETRY);
    }

    public Mono<Alquiler> obtener(UUID id) {
        return repo.findById(id)
                .retryWhen(NEON_RETRY)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Alquiler no encontrado: " + id)));
    }

    public Mono<Alquiler> crear(Alquiler alquiler) {
        return clienteClient.existeCliente(alquiler.getClienteId())
                .flatMap(existe -> {
                    if (!existe) {
                        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Cliente no encontrado: " + alquiler.getClienteId()));
                    }
                    alquiler.setId(null);
                    alquiler.setCreatedAt(OffsetDateTime.now());
                    if (alquiler.getEstado() == null) alquiler.setEstado("PENDIENTE");
                    return repo.save(alquiler).retryWhen(NEON_RETRY);
                });
    }

    public Mono<Alquiler> actualizar(UUID id, Alquiler datos) {
        return obtener(id).flatMap(existing -> {
            existing.setClienteId(datos.getClienteId());
            existing.setVehiculoId(datos.getVehiculoId());
            existing.setDias(datos.getDias());
            existing.setFechaInicio(datos.getFechaInicio());
            existing.setFechaFin(datos.getFechaFin());
            existing.setTotal(datos.getTotal());
            existing.setEstado(datos.getEstado());
            existing.setUpdatedAt(OffsetDateTime.now());
            return repo.save(existing).retryWhen(NEON_RETRY);
        });
    }

    public Mono<Void> eliminar(UUID id) {
        return obtener(id).flatMap(repo::delete);
    }
}
