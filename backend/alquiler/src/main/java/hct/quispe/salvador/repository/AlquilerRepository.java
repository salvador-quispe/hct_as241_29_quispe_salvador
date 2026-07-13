package hct.quispe.salvador.repository;

import hct.quispe.salvador.model.Alquiler;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface AlquilerRepository extends ReactiveCrudRepository<Alquiler, UUID> {
    Flux<Alquiler> findByClienteId(String clienteId);
    Flux<Alquiler> findByEstado(String estado);
}
