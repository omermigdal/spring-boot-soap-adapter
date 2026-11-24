package com.example.spring_boot_soap_adapter.echo.http;

import com.example.spring_boot_soap_adapter.echo.EchoOperation;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.oxm.XmlMappingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ws.client.WebServiceClientException;

@RestController
@ConditionalOnProperty("adapter.echo.soap.endpoint")
class EchoController {

	private static final int MAX_MESSAGE_LENGTH = 256;

	private final EchoOperation echoOperation;

	EchoController(EchoOperation echoOperation) {
		this.echoOperation = echoOperation;
	}

	@PostMapping(path = "/api/v1/echo", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	EchoMessage echo(@RequestBody EchoMessage request) {
		var message = request.message();
		if (message == null || message.isBlank() || message.length() > MAX_MESSAGE_LENGTH) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a message between 1 and 256 characters.");
		}

		var reply = echoOperation.echo(message);
		if (reply == null) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The upstream SOAP service returned no response.");
		}
		return new EchoMessage(reply);
	}

	@ExceptionHandler({ WebServiceClientException.class, XmlMappingException.class })
	ProblemDetail handleSoapFailure() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "The upstream SOAP service failed.");
	}

}
