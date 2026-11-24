package com.example.spring_boot_soap_adapter.echo.soap;

import com.example.spring_boot_soap_adapter.echo.EchoOperation;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.webservices.client.WebServiceMessageSenderFactory;
import org.springframework.boot.webservices.client.WebServiceTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.gateway.GatewayProxyFactoryBean;
import org.springframework.integration.ws.dsl.Ws;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.core.SoapActionCallback;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty("adapter.echo.soap.endpoint")
@EnableConfigurationProperties(EchoSoapProperties.class)
class EchoSoapConfiguration {

	private static final String SOAP_ACTION = EchoSoapRequest.NAMESPACE + ":echo";

	@Bean
	DirectChannel echoSoapRequests() {
		return new DirectChannel();
	}

	@Bean
	GatewayProxyFactoryBean<EchoOperation> echoOperation(DirectChannel echoSoapRequests) {
		var gateway = new GatewayProxyFactoryBean<>(EchoOperation.class);
		gateway.setDefaultRequestChannel(echoSoapRequests);
		gateway.setDefaultReplyTimeout(0L);
		return gateway;
	}

	@Bean
	IntegrationFlow echoSoapFlow(DirectChannel echoSoapRequests, WebServiceTemplate echoSoapTemplate) {
		return IntegrationFlow.from(echoSoapRequests)
			.transform(String.class, EchoSoapRequest::new)
			.handle(Ws.marshallingOutboundGateway(echoSoapTemplate).requestCallback(new SoapActionCallback(SOAP_ACTION)))
			.transform(EchoSoapResponse.class, EchoSoapResponse::message)
			.get();
	}

	@Bean
	WebServiceTemplate echoSoapTemplate(WebServiceTemplateBuilder builder, EchoSoapProperties properties,
			Jaxb2Marshaller echoSoapMarshaller) {
		var httpSettings = HttpClientSettings.defaults()
			.withConnectTimeout(properties.connectTimeout())
			.withReadTimeout(properties.readTimeout());
		return builder.setDefaultUri(properties.endpoint().toASCIIString())
			.setMarshaller(echoSoapMarshaller)
			.setUnmarshaller(echoSoapMarshaller)
			.httpMessageSenderFactory(WebServiceMessageSenderFactory.http(httpSettings))
			.build();
	}

	@Bean
	Jaxb2Marshaller echoSoapMarshaller() {
		var marshaller = new Jaxb2Marshaller();
		marshaller.setClassesToBeBound(EchoSoapRequest.class, EchoSoapResponse.class);
		return marshaller;
	}

}
