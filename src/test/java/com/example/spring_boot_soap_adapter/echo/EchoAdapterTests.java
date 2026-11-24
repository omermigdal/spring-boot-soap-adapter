package com.example.spring_boot_soap_adapter.echo;

import java.util.Locale;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.SoapMessage;
import org.springframework.ws.test.client.MockWebServiceServer;
import org.springframework.xml.transform.StringSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.ws.test.client.RequestMatchers.connectionTo;
import static org.springframework.ws.test.client.RequestMatchers.payload;
import static org.springframework.ws.test.client.ResponseCreators.withPayload;
import static org.springframework.ws.test.client.ResponseCreators.withServerOrReceiverFault;

@SpringBootTest(properties = "adapter.echo.soap.endpoint=https://example.invalid/echo")
@AutoConfigureMockMvc
class EchoAdapterTests {

	private static final String ECHO_URI = "https://example.invalid/echo";
	private static final String ECHO_REQUEST = """
			<EchoRequest xmlns="urn:example:soap-adapter:echo:v1">
				<message>hello &amp; goodbye</message>
			</EchoRequest>
			""";
	private static final String ECHO_RESPONSE = """
			<EchoResponse xmlns="urn:example:soap-adapter:echo:v1">
				<message>hello &amp; goodbye</message>
			</EchoResponse>
			""";
	private static final String ECHO_JSON = """
			{"message":"hello & goodbye"}
			""";

	private final MockMvc mockMvc;
	private final WebServiceTemplate echoSoapTemplate;
	private MockWebServiceServer soapServer;

	@Autowired
	EchoAdapterTests(MockMvc mockMvc, WebServiceTemplate echoSoapTemplate) {
		this.mockMvc = mockMvc;
		this.echoSoapTemplate = echoSoapTemplate;
	}

	@Test
	void givenValidJsonWhenEchoedThenReturnsTheSoapResponse() throws Exception {
		soapServer.expect(connectionTo(ECHO_URI))
			.andExpect(payload(new StringSource(ECHO_REQUEST)))
			.andExpect((uri, message) -> assertThat(((SoapMessage) message).getSoapAction())
				.isEqualTo("\"urn:example:soap-adapter:echo:v1:echo\""))
			.andRespond(withPayload(new StringSource(ECHO_RESPONSE)));

		mockMvc.perform(post("/api/v1/echo").contentType(MediaType.APPLICATION_JSON).content(ECHO_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.message").value("hello & goodbye"));

		soapServer.verify();
	}

	@Test
	void givenSoapFaultWhenEchoedThenReturnsSanitizedBadGateway() throws Exception {
		soapServer.expect(payload(new StringSource(ECHO_REQUEST)))
			.andRespond(withServerOrReceiverFault("private upstream detail", Locale.ENGLISH));

		mockMvc.perform(post("/api/v1/echo").contentType(MediaType.APPLICATION_JSON).content(ECHO_JSON))
			.andExpect(status().isBadGateway())
			.andExpect(jsonPath("$.detail").value("The upstream SOAP service failed."))
			.andExpect(content().string(not(containsString("private upstream detail"))));

		soapServer.verify();
	}

	@Test
	void givenBlankJsonMessageWhenEchoedThenRejectsItBeforeCallingSoap() throws Exception {
		mockMvc.perform(post("/api/v1/echo").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"message":"  "}
						"""))
			.andExpect(status().isBadRequest());

		soapServer.verify();
	}

	@BeforeEach
	void bindMockSoapServer() {
		soapServer = MockWebServiceServer.createServer(echoSoapTemplate);
	}

}
