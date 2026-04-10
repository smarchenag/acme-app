package com.example.acme.controller;

import com.example.acme.dto.EnviarPedidoRequest;
import com.example.acme.dto.EnviarPedidoResponse;
import com.example.acme.dto.PedidoResponseDto;
import com.example.acme.service.PedidoService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(PedidoController.class)
class PedidoControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private PedidoService pedidoService;

    private static final String REQUEST_JSON = """
            {
                "enviarPedido": {
                    "numPedido": "75630275",
                    "cantidadPedido": "1",
                    "codigoEAN": "00110000765191002104587",
                    "nombreProducto": "Armario INVAL",
                    "numDocumento": "1113987400",
                    "direccion": "CR 72B 45 12 APT 301"
                }
            }
            """;

    // ── Respuestas HTTP ───────────────────────────────────────────────────────

    @Test
    void enviarPedido_deberiaRetornar200CuandoElRequestEsValido() {
        when(pedidoService.enviarPedido(any())).thenReturn(Mono.just(crearMockResponse()));

        webTestClient.post()
                .uri("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(REQUEST_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.APPLICATION_JSON);
    }

    @Test
    void enviarPedido_deberiaRetornar415CuandoElContentTypeEsIncorrecto() {
        webTestClient.post()
                .uri("/api/pedidos")
                .contentType(MediaType.TEXT_XML)
                .bodyValue("<xml/>")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    // ── Cuerpo de la respuesta ────────────────────────────────────────────────

    @Test
    void enviarPedido_deberiaRetornarJsonConCamposMapeados() {
        when(pedidoService.enviarPedido(any())).thenReturn(Mono.just(crearMockResponse()));

        webTestClient.post()
                .uri("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(REQUEST_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.enviarPedidoRespuesta.codigoEnvio").isEqualTo("80375472")
                .jsonPath("$.enviarPedidoRespuesta.estado").isEqualTo("Entregado exitosamente al cliente");
    }

    @Test
    void enviarPedido_deberiaRetornar500CuandoElServicioLanzaError() {
        when(pedidoService.enviarPedido(any()))
                .thenReturn(Mono.error(new RuntimeException("Error interno")));

        webTestClient.post()
                .uri("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(REQUEST_JSON)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    // ── Deserialización del request ───────────────────────────────────────────

    @Test
    void enviarPedido_deberiaDeserializarCorrectamenteElRequestEntrante() {
        ArgumentCaptor<EnviarPedidoRequest> captor = ArgumentCaptor.forClass(EnviarPedidoRequest.class);
        when(pedidoService.enviarPedido(captor.capture())).thenReturn(Mono.just(crearMockResponse()));

        webTestClient.post()
                .uri("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(REQUEST_JSON)
                .exchange()
                .expectStatus().isOk();

        EnviarPedidoRequest captured = captor.getValue();
        assertThat(captured.getEnviarPedido()).isNotNull();
        assertThat(captured.getEnviarPedido().getNumPedido()).isEqualTo("75630275");
        assertThat(captured.getEnviarPedido().getCantidadPedido()).isEqualTo("1");
        assertThat(captured.getEnviarPedido().getCodigoEAN()).isEqualTo("00110000765191002104587");
        assertThat(captured.getEnviarPedido().getNombreProducto()).isEqualTo("Armario INVAL");
        assertThat(captured.getEnviarPedido().getNumDocumento()).isEqualTo("1113987400");
        assertThat(captured.getEnviarPedido().getDireccion()).isEqualTo("CR 72B 45 12 APT 301");
    }

    @Test
    void enviarPedido_deberiaDelegarAlServicio() {
        when(pedidoService.enviarPedido(any())).thenReturn(Mono.just(crearMockResponse()));

        webTestClient.post()
                .uri("/api/pedidos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(REQUEST_JSON)
                .exchange()
                .expectStatus().isOk();

        verify(pedidoService).enviarPedido(any(EnviarPedidoRequest.class));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private EnviarPedidoResponse crearMockResponse() {
        return new EnviarPedidoResponse(
                new PedidoResponseDto("80375472", "Entregado exitosamente al cliente")
        );
    }
}
