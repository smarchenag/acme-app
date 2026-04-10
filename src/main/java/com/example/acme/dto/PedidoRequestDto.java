package com.example.acme.dto;

import lombok.Data;

@Data
public class PedidoRequestDto {
    private String numPedido;
    private String cantidadPedido;
    private String codigoEAN;
    private String nombreProducto;
    private String numDocumento;
    private String direccion;
}
