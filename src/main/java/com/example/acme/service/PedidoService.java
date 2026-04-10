package com.example.acme.service;

import com.example.acme.dto.EnviarPedidoRequest;
import com.example.acme.dto.EnviarPedidoResponse;
import com.example.acme.dto.PedidoResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final WebClient soapWebClient;
    private final SoapMapper soapMapper;

    public Mono<EnviarPedidoResponse> enviarPedido(EnviarPedidoRequest request) {
        String soapXml = soapMapper.buildSoapRequest(request.getEnviarPedido());

        return soapWebClient.post()
                .contentType(MediaType.TEXT_XML)
                .bodyValue(soapXml)
                .retrieve()
                .bodyToMono(String.class)
                .map(xml -> {
                    PedidoResponseDto responseDto = soapMapper.parseSoapResponse(xml);
                    return new EnviarPedidoResponse(responseDto);
                });
    }
}
