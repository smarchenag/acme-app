package com.example.acme.service;

import com.example.acme.dto.PedidoRequestDto;
import com.example.acme.dto.PedidoResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SoapMapperTest {

    private SoapMapper soapMapper;

    private static final String SOAP_RESPONSE = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:env="http://WSDLs/EnvioPedidos/EnvioPedidosAcme">
               <soapenv:Header/>
               <soapenv:Body>
                  <env:EnvioPedidoAcmeResponse>
                     <EnvioPedidoResponse>
                        <Codigo>80375472</Codigo>
                        <Mensaje>Entregado exitosamente al cliente</Mensaje>
                     </EnvioPedidoResponse>
                  </env:EnvioPedidoAcmeResponse>
               </soapenv:Body>
            </soapenv:Envelope>
            """;

    @BeforeEach
    void setUp() {
        soapMapper = new SoapMapper();
    }

    // ── buildSoapRequest ──────────────────────────────────────────────────────

    @Test
    void buildSoapRequest_deberiaContenerTodosLosCamposMapeados() {
        String xml = soapMapper.buildSoapRequest(crearPedidoRequestDto());

        assertThat(xml)
                .contains("<pedido>75630275</pedido>")
                .contains("<Cantidad>1</Cantidad>")
                .contains("<EAN>00110000765191002104587</EAN>")
                .contains("<Producto>Armario INVAL</Producto>")
                .contains("<Cedula>1113987400</Cedula>")
                .contains("<Direccion>CR 72B 45 12 APT 301</Direccion>");
    }

    @Test
    void buildSoapRequest_deberiaGenerarEstructuraSoapEnvelope() {
        String xml = soapMapper.buildSoapRequest(crearPedidoRequestDto());

        assertThat(xml)
                .contains("soapenv:Envelope")
                .contains("soapenv:Header")
                .contains("soapenv:Body")
                .contains("env:EnvioPedidoAcme")
                .contains("EnvioPedidoRequest");
    }

    @Test
    void buildSoapRequest_deberiaIncluirNamespacesRequeridos() {
        String xml = soapMapper.buildSoapRequest(crearPedidoRequestDto());

        assertThat(xml)
                .contains("http://schemas.xmlsoap.org/soap/envelope/")
                .contains("http://WSDLs/EnvioPedidos/EnvioPedidosAcme");
    }

    // ── parseSoapResponse ─────────────────────────────────────────────────────

    @Test
    void parseSoapResponse_deberiaExtraerCodigoYMensajeCorrectamente() {
        PedidoResponseDto result = soapMapper.parseSoapResponse(SOAP_RESPONSE);

        assertThat(result.getCodigoEnvio()).isEqualTo("80375472");
        assertThat(result.getEstado()).isEqualTo("Entregado exitosamente al cliente");
    }

    @Test
    void parseSoapResponse_deberiaDevolverNullCuandoFaltaEtiquetaCodigo() {
        String xmlSinCodigo = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
                   <soapenv:Body>
                      <EnvioPedidoResponse>
                         <Mensaje>Solo mensaje</Mensaje>
                      </EnvioPedidoResponse>
                   </soapenv:Body>
                </soapenv:Envelope>
                """;

        PedidoResponseDto result = soapMapper.parseSoapResponse(xmlSinCodigo);

        assertThat(result.getCodigoEnvio()).isNull();
        assertThat(result.getEstado()).isEqualTo("Solo mensaje");
    }

    @Test
    void parseSoapResponse_deberiaDevolverNullCuandoAmbasEtiquetasFaltan() {
        String xmlVacio = """
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
                   <soapenv:Body/>
                </soapenv:Envelope>
                """;

        PedidoResponseDto result = soapMapper.parseSoapResponse(xmlVacio);

        assertThat(result.getCodigoEnvio()).isNull();
        assertThat(result.getEstado()).isNull();
    }

    @Test
    void parseSoapResponse_deberiaLanzarExcepcionConXmlInvalido() {
        assertThatThrownBy(() -> soapMapper.parseSoapResponse("esto no es xml válido <<<"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Error al parsear la respuesta SOAP");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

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
}
