package hct.quispe.salvador.service;

import hct.quispe.salvador.model.Cliente;
import hct.quispe.salvador.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repo;

    private static final Retry NEON_RETRY = Retry.backoff(3, Duration.ofSeconds(2))
            .maxBackoff(Duration.ofSeconds(10))
            .filter(e -> !(e instanceof DuplicateKeyException) && !(e instanceof DataAccessException da && da.getCause() instanceof DuplicateKeyException));

    public Flux<Cliente> listar() {
        return repo.findAll().retryWhen(NEON_RETRY);
    }

    public Mono<Cliente> obtener(UUID id) {
        return repo.findById(id)
                .retryWhen(NEON_RETRY)
                .switchIfEmpty(Mono.error(new RuntimeException("Cliente no encontrado: " + id)));
    }

    public Mono<Cliente> crear(Cliente cliente) {
        cliente.setId(null);
        cliente.setCreatedAt(OffsetDateTime.now());
        if (cliente.getEstado() == null) cliente.setEstado("ACTIVO");
        return repo.save(cliente).retryWhen(NEON_RETRY);
    }

    public Mono<Cliente> actualizar(UUID id, Cliente datos) {
        return obtener(id).flatMap(existing -> {
            existing.setDni(datos.getDni());
            existing.setNombres(datos.getNombres());
            existing.setApellidos(datos.getApellidos());
            existing.setCelular(datos.getCelular());
            existing.setCorreo(datos.getCorreo());
            existing.setLicencia(datos.getLicencia());
            existing.setEstado(datos.getEstado());
            existing.setUpdatedAt(OffsetDateTime.now());
            return repo.save(existing).retryWhen(NEON_RETRY);
        });
    }

    public Mono<Void> eliminar(UUID id) {
        return obtener(id).flatMap(repo::delete);
    }
}
