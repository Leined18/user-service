package com.health.tools.userservice.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class JwtRoleAuthoritiesConverterTest {

    private final SecurityConfig securityConfig = new SecurityConfig();

    @Test
    void mapsOnlyKnownRolesFromConfiguredClaim() {
        AbstractAuthenticationToken authentication = converter().convert(jwt(List.of(
                "ADMIN", "therapist", "unknown")));

        assertThat(authorities(authentication)).containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_THERAPIST");
    }

    @Test
    void acceptsSingleRoleAndRolePrefix() {
        AbstractAuthenticationToken authentication = converter().convert(jwt("ROLE_VIEWER"));

        assertThat(authorities(authentication)).containsExactly("ROLE_VIEWER");
    }

    @Test
    void missingRoleClaimGrantsNoAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .claim("sub", "auth0|user")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();

        assertThat(authorities(converter().convert(jwt))).isEmpty();
    }

    @Test
    void acceptsOnlyTheConfiguredAudience() {
        var validator = securityConfig.audienceValidator("health-tools-api");

        assertThat(validator.validate(jwtWithAudience("health-tools-api")).hasErrors()).isFalse();
        assertThat(validator.validate(jwtWithAudience("another-api")).hasErrors()).isTrue();
    }

    private org.springframework.core.convert.converter.Converter<Jwt, AbstractAuthenticationToken> converter() {
        return securityConfig.jwtAuthenticationConverter("permissions");
    }

    private Jwt jwt(Object permissions) {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .claim("sub", "auth0|user")
                .claim("permissions", permissions)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
    }

    private Jwt jwtWithAudience(String audience) {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .claim("sub", "auth0|user")
                .audience(List.of(audience))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
    }

    private Set<String> authorities(AbstractAuthenticationToken authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }
}
