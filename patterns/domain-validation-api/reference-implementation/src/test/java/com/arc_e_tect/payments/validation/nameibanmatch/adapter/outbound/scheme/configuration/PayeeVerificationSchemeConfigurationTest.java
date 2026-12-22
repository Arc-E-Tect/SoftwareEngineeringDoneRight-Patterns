package com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.configuration;

import com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.PayeeVerificationScheme;
import com.arc_e_tect.payments.validation.nameibanmatch.adapter.outbound.scheme.PayeeVerificationSchemeProperties;
import com.arc_e_tect.payments.validation.nameibanmatch.application.domain.model.Iban;
import com.arc_e_tect.payments.validation.nameibanmatch.application.domain.model.RegisteredAccountHolder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("The payee verification scheme configuration")
class PayeeVerificationSchemeConfigurationTest {

    @Test
    @DisplayName("gives the simulated scheme the configured accounts")
    void configuresTheSchemeAccounts() {
        PayeeVerificationSchemeProperties settings = new PayeeVerificationSchemeProperties(Duration.ofSeconds(2), List.of(
                new PayeeVerificationSchemeProperties.Account("NL91ABNA0417164300", "Jan de Vries", Duration.ZERO, true)));

        assertEquals(Optional.of("Jan de Vries"),
                new PayeeVerificationSchemeConfiguration().payeeVerificationScheme(settings).registeredNameOf("NL91ABNA0417164300"));
    }

    @Test
    @DisplayName("refuses duplicate configured accounts")
    void refusesDuplicateConfiguredAccounts() {
        PayeeVerificationSchemeProperties settings = new PayeeVerificationSchemeProperties(Duration.ofSeconds(2), List.of(
                new PayeeVerificationSchemeProperties.Account("NL91ABNA0417164300", "Jan de Vries", Duration.ZERO, true),
                new PayeeVerificationSchemeProperties.Account("NL91ABNA0417164300", "Jan Jansen", Duration.ZERO, true)));

        assertThrows(IllegalStateException.class, () -> new PayeeVerificationSchemeConfiguration().payeeVerificationScheme(settings));
    }

    @Test
    @DisplayName("gives the client the configured timeout")
    void configuresTheClientTimeout() {
        PayeeVerificationScheme scheme = iban -> {
            try {
                Thread.sleep(Duration.ofSeconds(10));
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            return Optional.empty();
        };
        PayeeVerificationSchemeProperties settings = new PayeeVerificationSchemeProperties(Duration.ofMillis(50), List.of());

        assertEquals(new RegisteredAccountHolder.Unavailable(),
                new PayeeVerificationSchemeConfiguration().payeeVerificationSchemeClient(scheme, settings)
                        .accountHolderOf(new Iban("NL91ABNA0417164300")));
    }
}
