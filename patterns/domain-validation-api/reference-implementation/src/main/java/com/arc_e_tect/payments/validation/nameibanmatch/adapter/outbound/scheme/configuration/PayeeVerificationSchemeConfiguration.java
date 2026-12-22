package com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.configuration;

import com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.PayeeVerificationScheme;
import com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.PayeeVerificationSchemeClient;
import com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.PayeeVerificationSchemeProperties;
import com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.SimulatedPayeeVerificationScheme;
import com.arc_e_tect.payments.validation.nameibanmatch.application.port.outbound.AccountHolderRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.stream.Collectors;

@Configuration(proxyBeanMethods = false)
public class PayeeVerificationSchemeConfiguration {

    @Bean
    public PayeeVerificationScheme payeeVerificationScheme(PayeeVerificationSchemeProperties properties) {
        return new SimulatedPayeeVerificationScheme(properties.accounts().stream().collect(Collectors.toMap(
                PayeeVerificationSchemeProperties.Account::iban, PayeeVerificationSchemeProperties.Account::simulated)));
    }

    @Bean
    public AccountHolderRegistry payeeVerificationSchemeClient(PayeeVerificationScheme scheme, PayeeVerificationSchemeProperties properties) {
        return new PayeeVerificationSchemeClient(scheme, properties.timeout());
    }
}
