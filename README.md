# Spring Boot SOAP Adapter

A Spring Boot example that accepts a JSON request and calls an upstream SOAP service. The echo operation provides a small contract to replace when the real WSDL is available.

`POST /api/v1/echo` → `EchoController` → `EchoOperation` → Spring Integration flow → Spring Web Services → upstream SOAP endpoint. The response follows the same path back as JSON.

## Run the example

Use Java 25 and set `ADAPTER_ECHO_SOAP_ENDPOINT` to the URL of a SOAP 1.1 echo service you control. The route is registered only when the endpoint is configured. Set `adapter.echo.soap.connect-timeout` and `adapter.echo.soap.read-timeout` to override the defaults of 2 and 5 seconds.

```bash
ADAPTER_ECHO_SOAP_ENDPOINT=http://localhost:8081/ws ./mvnw spring-boot:run
curl -H 'Content-Type: application/json' -d '{"message":"hello"}' http://localhost:8080/api/v1/echo
```

A successful response has the shape `{"message":"hello"}`. Blank or oversized messages return HTTP 400. A SOAP fault or upstream transport failure returns HTTP 502 without exposing the upstream fault details.

The sample sends SOAP action `urn:example:soap-adapter:echo:v1:echo` and expects the following response payload inside the SOAP body.

```xml
<EchoResponse xmlns="urn:example:soap-adapter:echo:v1">
  <message>hello</message>
</EchoResponse>
```

The request uses the same namespace and child element under `EchoRequest`. Run `./mvnw test` to exercise the JSON route and verify the SOAP exchange with a mock server, without an upstream service.

## Adapt it to a real service

Replace the echo request and response classes with the real contract types, typically generated from the WSDL or schema. Set the SOAP version, action, and endpoint for that contract. Update the flow’s request and response mapping and translate contract-specific fault codes at the boundary. Keep SOAP transport and XML types in the `echo.soap` package so the JSON API can evolve independently.

[Spring Integration SOAP gateways](https://docs.spring.io/spring-integration/reference/7.2/ws.html) · [Spring Boot SOAP clients](https://docs.spring.io/spring-boot/reference/io/webservices.html)
