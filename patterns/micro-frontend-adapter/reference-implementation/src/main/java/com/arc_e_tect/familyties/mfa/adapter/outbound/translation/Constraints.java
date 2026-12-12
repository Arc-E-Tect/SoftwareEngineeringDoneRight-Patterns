package com.arc_e_tect.familyties.mfa.adapter.outbound.translation;

import java.util.Locale;

import org.hibernate.validator.HibernateValidator;

import jakarta.validation.Validator;

/** Bean Validation of the generated models, with its messages in English whatever the locale of the machine, as the contracts' messages are. */
final class Constraints {

    static final Validator VALIDATOR = jakarta.validation.Validation.byProvider(HibernateValidator.class)
            .configure()
            .defaultLocale(Locale.ENGLISH)
            .locales(Locale.ENGLISH)
            .buildValidatorFactory()
            .getValidator();

    private Constraints() {
    }
}
