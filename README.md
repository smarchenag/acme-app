# ACME – Servicio de Envío de Pedidos

Servicio intermediario REST↔SOAP construido con **Spring Boot 3 + WebFlux**.

Recibe pedidos vía API REST (JSON), los transforma a mensajería SOAP (XML), los envía al sistema externo de envío de pedidos y retorna la respuesta transformada nuevamente a JSON.

---

## Flujo

```
Cliente  ──[POST JSON]──▶  /api/pedidos  ──[SOAP XML]──▶  Endpoint externo
Cliente  ◀──[JSON]──────   /api/pedidos  ◀──[SOAP XML]───  Endpoint externo
```

---

## Endpoint REST

### `POST /api/pedidos`

**Request:**
```json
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
```

**Response:**
```json
{
  "enviarPedidoRespuesta": {
    "codigoEnvio": "80375472",
    "estado": "Entregado exitosamente al cliente"
  }
}
```

### Mapeo de campos

| JSON (entrada)    | SOAP XML   |
|-------------------|------------|
| `numPedido`       | `pedido`   |
| `cantidadPedido`  | `Cantidad` |
| `codigoEAN`       | `EAN`      |
| `nombreProducto`  | `Producto` |
| `numDocumento`    | `Cedula`   |
| `direccion`       | `Direccion`|

| SOAP XML  | JSON (salida)   |
|-----------|-----------------|
| `Codigo`  | `codigoEnvio`   |
| `Mensaje` | `estado`        |

---

## Estructura del proyecto

```
src/main/java/com/example/acme/
├── controller/
│   └── PedidoController.java   # POST /api/pedidos
├── service/
│   ├── PedidoService.java      # Orquestación reactiva
│   └── SoapMapper.java         # Transformación JSON↔SOAP XML
├── dto/
│   ├── EnviarPedidoRequest.java
│   ├── PedidoRequestDto.java
│   ├── EnviarPedidoResponse.java
│   └── PedidoResponseDto.java
├── config/
│   └── WebClientConfig.java    # WebClient reactivo
└── AcmeApplication.java
```

---

## Requisitos

- Java 17
- Gradle 8+
- Docker (opcional)

---

## Ejecución local

```bash
./gradlew bootRun
```

La aplicación inicia en `http://localhost:8080`.

Prueba rápida con curl:
```bash
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "enviarPedido": {
      "numPedido": "75630275",
      "cantidadPedido": "1",
      "codigoEAN": "00110000765191002104587",
      "nombreProducto": "Armario INVAL",
      "numDocumento": "1113987400",
      "direccion": "CR 72B 45 12 APT 301"
    }
  }'
```

---

## Ejecución con Docker

```bash
# Construir imagen y levantar contenedor
docker compose up --build

# Detener
docker compose down
```

La aplicación estará disponible en `http://localhost:8080`.

---

## Tecnologías

| Tecnología            | Versión   |
|-----------------------|-----------|
| Spring Boot           | 3.5.x     |
| Spring WebFlux        | 3.5.x     |
| Project Reactor       | 3.x       |
| Lombok                | -         |
| Java                  | 17        |
| Docker                | -         |
