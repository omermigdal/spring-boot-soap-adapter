package com.example.spring_boot_soap_adapter.echo.soap;

import java.net.URI;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("adapter.echo.soap")
record EchoSoapProperties(URI endpoint, @DefaultValue("2s") Duration connectTimeout,
		@DefaultValue("5s") Duration readTimeout) {

	EchoSoapProperties {
		if (endpoint == null || endpoint.getHost() == null || endpoint.getUserInfo() != null
				|| endpoint.getFragment() != null
				|| !("http".equalsIgnoreCase(endpoint.getScheme()) || "https".equalsIgnoreCase(endpoint.getScheme()))) {
			throw new IllegalArgumentException("adapter.echo.soap.endpoint must be an HTTP or HTTPS endpoint.");
		}
		if (connectTimeout.isZero() || connectTimeout.isNegative() || readTimeout.isZero() || readTimeout.isNegative()) {
			throw new IllegalArgumentException("SOAP connection and read timeouts must be positive.");
		}
	}

}
