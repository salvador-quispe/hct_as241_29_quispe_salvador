package hct.quispe.salvador.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class ClienteClient {

    private final WebClient webClient;

    public ClienteClient(@Value("${cliente.service.url}") String clienteUrl) {
        this.webClient = WebClient.builder().baseUrl(clienteUrl).build();
    }

    public Mono<Boolean> existeCliente(String clienteId) {
        return webClient.get()
                .uri("/api/clientes/{id}", clienteId)
                .retrieve()
                .toBodilessEntity()
                .map(r -> true)
                .onErrorResume(e -> Mono.just(false));
    }
}
