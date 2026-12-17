package com.developer.gabiback.config;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. Ativa a configuração de CORS usando o Bean abaixo
            .cors(Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // 2. Libera explicitamente requisições OPTIONS (preflight do navegador)
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
            );
        return http.build();
    }
	
	@Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Libera o frontend Angular
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        
        // Libera os métodos HTTP utilizados
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // Libera todos os cabeçalhos (fundamental para o "Authorization" e "Content-Type")
        configuration.setAllowedHeaders(List.of("*"));
        
        // Permite envio de credenciais/tokens
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        return converter;
    }

    static class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
        @Override
        public Collection<GrantedAuthority> convert(Jwt jwt) {
            // 1. Extrai Realm Roles
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            List<String> realmRoles = (realmAccess != null && realmAccess.get("roles") instanceof List<?> list)
                    ? list.stream().map(Object::toString).toList()
                    : Collections.emptyList();

            // 2. Extrai Client Roles (substitua "seu-client-id" pelo nome exato do seu client no Keycloak)
            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
            List<String> clientRoles = Collections.emptyList();
            if (resourceAccess != null && resourceAccess.get("angular-client") instanceof Map<?, ?> clientMap) {
                if (clientMap.get("roles") instanceof List<?> list) {
                    clientRoles = list.stream().map(Object::toString).toList();
                }
            }

            // 3. Junta tudo e adiciona o prefixo "ROLE_" exigido pelo hasRole() do Spring
            return Stream.concat(realmRoles.stream(), clientRoles.stream())
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                    .collect(Collectors.toList());
        }
    }
}