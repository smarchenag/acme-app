package com.example.acme.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PedidoResponseDto {
    private String codigoEnvio;
    private String estado;
}
