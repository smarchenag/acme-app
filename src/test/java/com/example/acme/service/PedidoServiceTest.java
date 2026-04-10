package com.example.acme.service;

import com.example.acme.dto.EnviarPedidoRequest;
import com.example.acme.dto.EnviarPedidoResponse;
import com.example.acme.dto.PedidoRequestDto;
import com.example.acme.dto.PedidoResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock private WebClient soapWebClient;
    @Mock private WebClient.RequestBodyUriSpec requestBodyUriSpec;
    @Mock private WebClient.RequestBodySpec requestBodySpec;
    @SuppressWarnings("rawtypes")
    @Mock private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;
    @Mock private SoapMapper soapMapper;

    @InjectMocks
    private PedidoService pedidoService;

    private static final String SOAP_XML_RESPONSE = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
               <soapenv:Body>
                  <EnvioPedidoResponse>
                     <Codigo>80375472</Codigo>
                     <Mensaje>Entregado exitosamente al cliente</Mensaje>
                  </EnvioPedidoResponse>
               </soapenv:Body>
            </soapenv:Envelope>
            """;

    // ── Happy path ────────────────────────────────────────────────────────────

    @Test
    void enviarPedido_deberiaRetornarRespuestaMapeadaCorrectamente() {
        PedidoRequestDto pedidoDto = crearPedidoRequestDto();
        EnviarPedidoRequest request = crearRequest(pedidoDto);
        PedidoResponseDto responseDto = new PedidoResponseDto("80375472", "Entregado exitosamente al cliente");

        configurarWebClientMock(SOAP_XML_RESPONSE);
        when(soapMapper.buildSoapRequest(pedidoDto)).thenReturn("<soap>request</soap>");
        when(soapMapper.parseSoapResponse(SOAP_XML_RESPONSE)).thenReturn(responseDto);

        StepVerifier.create(pedidoService.enviarPedido(request))
                .assertNext(response -> {
                    assertThat(response.getEnviarPedidoRespuesta()).isNotNull();
                    assertThat(response.getEnviarPedidoRespuesta().getCodigoEnvio()).isEqualTo("80375472");
                    assertThat(response.getEnviarPedidoRespuesta().getEstado())
                            .isEqualTo("Entregado exitosamente al cliente");
                })
                .verifyComplete();
    }

    // ── Verificación de interacciones ─────────────────────────────────────────

    @Test
    void enviarPedido_deberiaInvocarBuildSoapRequestConElDtoCorrecto() {
        PedidoRequestDto pedidoDto = crearPedidoRequestDto();
        EnviarPedidoRequest request = crearRequest(pedidoDto);
        PedidoResponseDto responseDto = new PedidoResponseDto("80375472", "Entregado");

        configurarWebClientMock(SOAP_XML_RESPONSE);
        when(soapMapper.buildSoapRequest(pedidoDto)).thenReturn("<soap/>");
        when(soapMapper.parseSoapResponse(any())).thenReturn(responseDto);

        StepVerifier.create(pedidoService.enviarPedido(request))
                .expectNextCount(1)
                .verifyComplete();

        verify(soapMapper).buildSoapRequest(pedidoDto);
    }

    @Test
    void enviarPedido_deberiaInvocarParseSoapResponseConLaRespuestaDelServicio() {
        PedidoRequestDto pedidoDto = crearPedidoRequestDto();
        EnviarPedidoRequest request = crearRequest(pedidoDto);
        PedidoResponseDto responseDto = new PedidoResponseDto("80375472", "Entregado");

        configurarWebClientMock(SOAP_XML_RESPONSE);
        when(soapMapper.buildSoapRequest(any())).thenReturn("<soap/>");
        when(soapMapper.parseSoapResponse(SOAP_XML_RESPONSE)).thenReturn(responseDto);

        StepVerifier.create(pedidoService.enviarPedido(request))
                .expectNextCount(1)
                .verifyComplete();

        verify(soapMapper).parseSoapResponse(SOAP_XML_RESPONSE);
    }

    // ── Manejo de errores ─────────────────────────────────────────────────────

    @Test
    void enviarPedido_deberiaPropagrarErrorCuandoElMapperFallaAlParsear() {
        PedidoRequestDto pedidoDto = crearPedidoRequestDto();
        EnviarPedidoRequest request = crearRequest(pedidoDto);

        configurarWebClientMock(SOAP_XML_RESPONSE);
        when(soapMapper.buildSoapRequest(any())).thenReturn("<soap/>");
        when(soapMapper.parseSoapResponse(any()))
                .thenThrow(new RuntimeException("Error al parsear la respuesta SOAP"));

        StepVerifier.create(pedidoService.enviarPedido(request))
                .expectErrorMatches(e ->
                        e instanceof RuntimeException &&
                        e.getMessage().equals("Error al parsear la respuesta SOAP"))
                .verify();
    }

    @Test
    void enviarPedido_deberiaPropagrarErrorCuandoElWebClientFalla() {
        PedidoRequestDto pedidoDto = crearPedidoRequestDto();
        EnviarPedidoRequest request = crearRequest(pedidoDto);

        when(soapMapper.buildSoapRequest(any())).thenReturn("<soap/>");
        when(soapWebClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.contentType(any(MediaType.class))).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class))
                .thenReturn(Mono.error(new RuntimeException("Error de conexión")));

        StepVerifier.create(pedidoService.enviarPedido(request))
                .expectErrorMatches(e ->
                        e instanceof RuntimeException &&
                        e.getMessage().equals("Error de conexión"))
                .verify();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void configurarWebClientMock(String xmlResponse) {
        when(soapWebClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.contentType(any(MediaType.class))).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(xmlResponse));
    }

    private PedidoRequestDto crearPedidoRequestDto() {
        PedidoRequestDto dto = new PedidoRequestDto();
        dto.setNumPedido("75630275");
        dto.setCantidadPedido("1");
        dto.setCodigoEAN("00110000765191002104587");
        dto.setNombreProducto("Armario INVAL");
        dto.setNumDocumento("1113987400");
        dto.setDireccion("CR 72B 45 12 APT 301");
        return dto;
    }

    private EnviarPedidoRequest crearRequest(PedidoRequestDto dto) {
        EnviarPedidoRequest request = new EnviarPedidoRequest();
        request.setEnviarPedido(dto);
        return request;
    }
}
