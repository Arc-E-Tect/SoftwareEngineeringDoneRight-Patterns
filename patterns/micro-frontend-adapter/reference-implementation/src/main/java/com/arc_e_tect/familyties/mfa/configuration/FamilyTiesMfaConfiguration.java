package com.arc_e_tect.familyties.mfa.configuration;

import java.net.http.HttpClient;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.DefaultUriBuilderFactory;

import com.arc_e_tect.familyties.mfa.application.domain.model.FamilyTiesRoutes;
import com.arc_e_tect.familyties.mfa.application.domain.service.HandleRequestService;
import com.arc_e_tect.familyties.mfa.application.port.inbound.HandleRequestUseCase;
import com.arc_e_tect.familyties.mfa.application.port.outbound.Microservice;
import com.arc_e_tect.familyties.mfa.application.port.outbound.RequestValidator;
import com.arc_e_tect.familyties.mfa.application.port.outbound.Translator;

/**
 * Wires the adapter: the domain service behind its use case, with the family-ties routes, over
 * whichever adapters implement the outbound ports, and the {@code RestClient} the microservice's adapter calls it
 * with. The adapters are Spring components of their own, which the configuration does not
 * know; it passes them plain values, never its settings.
 */
@Configuration(proxyBeanMethods = false)
public class FamilyTiesMfaConfiguration {

    @Bean
    public HandleRequestUseCase handleRequestUseCase(Microservice microservice, List<RequestValidator> validators, Translator translator) {
        return new HandleRequestService(microservice, FamilyTiesRoutes.ROUTES, validators, translator);
    }

    /**
     * The {@code RestClient} of the microservice: the builder Spring Boot configures, at the configured
     * base URL, and without encoding, because the paths it is given are encoded already. It calls with
     * the JDK's HTTP client, which gives up connecting after the configured time to connect in, and
     * waiting for the answer after the time to answer in, which counts from the start of the request.
     */
    @Bean
    public RestClient restClient(RestClient.Builder builder, MicroserviceProperties properties) {
        DefaultUriBuilderFactory uris = new DefaultUriBuilderFactory(properties.baseUrl().toString());
        uris.setEncodingMode(DefaultUriBuilderFactory.EncodingMode.NONE);
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(httpClient(properties));
        requests.setReadTimeout(properties.timeout());
        return builder.uriBuilderFactory(uris).requestFactory(requests).build();
    }

    /** The JDK's HTTP client, which gives up connecting after the configured time to connect in. */
    static HttpClient httpClient(MicroserviceProperties properties) {
        return HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
    }
}
