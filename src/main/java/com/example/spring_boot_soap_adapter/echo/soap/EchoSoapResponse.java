package com.example.spring_boot_soap_adapter.echo.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import org.springframework.oxm.UnmarshallingFailureException;

@XmlRootElement(name = "EchoResponse", namespace = EchoSoapRequest.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
class EchoSoapResponse {

	@XmlElement(namespace = EchoSoapRequest.NAMESPACE, required = true)
	private String message;

	String message() {
		if (message == null) {
			throw new UnmarshallingFailureException("SOAP echo response is missing its message.");
		}
		return message;
	}

}
