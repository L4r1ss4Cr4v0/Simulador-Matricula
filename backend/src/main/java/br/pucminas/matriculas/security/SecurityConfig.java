package br.pucminas.matriculas.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        throw new UnsupportedOperationException("Não implementado");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        throw new UnsupportedOperationException("Não implementado");
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        throw new UnsupportedOperationException("Não implementado");
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        throw new UnsupportedOperationException("Não implementado");
    }

    @Bean
    public JwtAuthenticationConverter perfis() {
        throw new UnsupportedOperationException("Não implementado");
    }

    @Bean
    public CorsConfigurationSource cors() {
        throw new UnsupportedOperationException("Não implementado");
    }
}
