package hct.quispe.salvador.repository;

import hct.quispe.salvador.model.Cliente;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ClienteRepository extends ReactiveCrudRepository<Cliente, UUID> {
    Mono<Cliente> findByDni(String dni);
    Flux<Cliente> findByEstado(String estado);
}
