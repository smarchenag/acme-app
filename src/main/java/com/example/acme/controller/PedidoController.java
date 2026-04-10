package com.example.acme.controller;

import com.example.acme.dto.EnviarPedidoRequest;
import com.example.acme.dto.EnviarPedidoResponse;
import com.example.acme.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public Mono<EnviarPedidoResponse> enviarPedido(@RequestBody EnviarPedidoRequest request) {
        return pedidoService.enviarPedido(request);
    }
}
