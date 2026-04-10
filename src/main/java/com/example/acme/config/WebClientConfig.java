package com.example.acme.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient soapWebClient(@Value("${acme.soap.endpoint}") String soapEndpoint) {
        return WebClient.builder()
                .baseUrl(soapEndpoint)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, "text/xml;charset=UTF-8")
                .defaultHeader("SOAPAction", "")
                .build();
    }
}
