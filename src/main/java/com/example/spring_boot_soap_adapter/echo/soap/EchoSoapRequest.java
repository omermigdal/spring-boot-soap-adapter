package com.example.spring_boot_soap_adapter.echo.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "EchoRequest", namespace = EchoSoapRequest.NAMESPACE)
@XmlAccessorType(XmlAccessType.FIELD)
class EchoSoapRequest {

	static final String NAMESPACE = "urn:example:soap-adapter:echo:v1";

	@XmlElement(namespace = NAMESPACE, required = true)
	private String message;

	protected EchoSoapRequest() {
		// JAXB requires a no-argument constructor.
	}

	EchoSoapRequest(String message) {
		this.message = message;
	}

}
