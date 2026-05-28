package com.todo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.Collection;
import java.util.List;

@Configuration
public class JwtDecoderConfig {

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${auth.issuer-uri}") String issuerUri,
            @Value("${auth.app-code:todo}") String appCode,
            @Value("${auth.enforce-audience:true}") boolean enforceAudience) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(issuerUri + "/oauth2/jwks")
                .build();

        OAuth2TokenValidator<Jwt> validator = JwtValidators.createDefaultWithIssuer(issuerUri);
        if (enforceAudience && appCode != null && !appCode.isBlank()) {
            validator = new DelegatingOAuth2TokenValidator<>(
                    validator,
                    new JwtClaimValidator<>("aud", aud -> audienceContains(aud, appCode)));
        }
        decoder.setJwtValidator(validator);
        return decoder;
    }

    private static boolean audienceContains(Object aud, String appCode) {
        if (aud instanceof String s) {
            return appCode.equals(s);
        }
        if (aud instanceof Collection<?> values) {
            return values.stream().anyMatch(appCode::equals);
        }
        if (aud instanceof String[] values) {
            return List.of(values).contains(appCode);
        }
        return false;
    }
}
