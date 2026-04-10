package com.example.acme.service;

import com.example.acme.dto.PedidoRequestDto;
import com.example.acme.dto.PedidoResponseDto;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

@Component
public class SoapMapper {

    private static final String SOAP_TEMPLATE = """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:env="http://WSDLs/EnvioPedidos/EnvioPedidosAcme">
               <soapenv:Header/>
               <soapenv:Body>
                  <env:EnvioPedidoAcme>
                     <EnvioPedidoRequest>
                        <pedido>%s</pedido>
                        <Cantidad>%s</Cantidad>
                        <EAN>%s</EAN>
                        <Producto>%s</Producto>
                        <Cedula>%s</Cedula>
                        <Direccion>%s</Direccion>
                     </EnvioPedidoRequest>
                  </env:EnvioPedidoAcme>
               </soapenv:Body>
            </soapenv:Envelope>
            """;

    public String buildSoapRequest(PedidoRequestDto dto) {
        return String.format(SOAP_TEMPLATE,
                dto.getNumPedido(),
                dto.getCantidadPedido(),
                dto.getCodigoEAN(),
                dto.getNombreProducto(),
                dto.getNumDocumento(),
                dto.getDireccion());
    }

    public PedidoResponseDto parseSoapResponse(String xml) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            Document doc = factory.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

            String codigo = getNodeValue(doc, "Codigo");
            String mensaje = getNodeValue(doc, "Mensaje");

            return new PedidoResponseDto(codigo, mensaje);
        } catch (Exception e) {
            throw new RuntimeException("Error al parsear la respuesta SOAP", e);
        }
    }

    private String getNodeValue(Document doc, String tagName) {
        NodeList nodes = doc.getElementsByTagName(tagName);
        return nodes.getLength() > 0 ? nodes.item(0).getTextContent() : null;
    }
}
