package com.clothingexchange.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;


// facciamo comunicare il backend con il frontend senza errori
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // Consenti preflight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Auth pubblica
                        .requestMatchers("/api/auth/login", "/api/auth/register", "/api/auth/me").permitAll()

                        // Pubblico (se vuoi lasciarlo pubblico)
                        .requestMatchers("/api/clothing/community").permitAll()

                        // Protetto: rotte legate all'utente
                        .requestMatchers("/api/clothing/user/**").authenticated()
                        .requestMatchers("/api/clothing/favorites").authenticated()
                        .requestMatchers("/api/clothing/*/favorite").authenticated()
                        .requestMatchers("/api/clothing/positions").authenticated()
                        .requestMatchers("/api/exchanges/**").authenticated()

                        // le restanti
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
