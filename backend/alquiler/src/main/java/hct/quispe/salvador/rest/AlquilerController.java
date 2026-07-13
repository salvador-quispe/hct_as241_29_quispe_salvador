package hct.quispe.salvador.rest;

import hct.quispe.salvador.model.Alquiler;
import hct.quispe.salvador.service.AlquilerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/alquileres")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AlquilerController {

    private final AlquilerService service;

    @GetMapping
    public Flux<Alquiler> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Mono<Alquiler> obtener(@PathVariable UUID id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Alquiler> crear(@RequestBody Alquiler alquiler) {
        return service.crear(alquiler);
    }

    @PutMapping("/{id}")
    public Mono<Alquiler> actualizar(@PathVariable UUID id, @RequestBody Alquiler alquiler) {
        return service.actualizar(id, alquiler);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminar(@PathVariable UUID id) {
        return service.eliminar(id);
    }
}
