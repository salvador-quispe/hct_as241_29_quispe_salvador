package hct.quispe.salvador.rest;

import hct.quispe.salvador.model.Cliente;
import hct.quispe.salvador.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;

    @GetMapping
    public Flux<Cliente> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Mono<Cliente> obtener(@PathVariable UUID id) {
        return service.obtener(id)
                .onErrorMap(RuntimeException.class, e ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Cliente> crear(@RequestBody Cliente cliente) {
        return service.crear(cliente)
                .onErrorMap(DuplicateKeyException.class, e ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "El DNI ya está registrado"));
    }

    @PutMapping("/{id}")
    public Mono<Cliente> actualizar(@PathVariable UUID id, @RequestBody Cliente cliente) {
        return service.actualizar(id, cliente)
                .onErrorMap(DuplicateKeyException.class, e ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "El DNI ya está registrado"))
                .onErrorMap(RuntimeException.class, e ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminar(@PathVariable UUID id) {
        return service.eliminar(id)
                .onErrorMap(RuntimeException.class, e ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()));
    }
}
