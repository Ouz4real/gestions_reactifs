package com.uasz.reactifs_management.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/auth/changer-mot-de-passe").authenticated()
                .requestMatchers("/api/auth/password/**").permitAll()
                .requestMatchers("/api/demandes-compte/soumettre").permitAll()
                .requestMatchers("/api/demandes-compte/en-attente/count").authenticated()
                .requestMatchers("/api/auth/register").hasRole("ADMIN")
                .requestMatchers("/api/auth/profil").authenticated()
                .requestMatchers("/api/dashboard/**").authenticated()
                // Produits : lecture pour tous les authentifiés, écriture pour ADMIN/MAGASINIER
                .requestMatchers(HttpMethod.GET, "/api/produits/**").authenticated()
                .requestMatchers("/api/produits/**").hasAnyRole("ADMIN", "MAGASINIER")
                // Lots : création par MAGASINIER, lecture pour tous
                .requestMatchers(HttpMethod.GET, "/api/lots/**").authenticated()
                .requestMatchers("/api/lots/**").hasAnyRole("MAGASINIER", "ADMIN")
                // Stock : consommation par TECHNICIEN/MAJOR, alertes pour tous
                .requestMatchers(HttpMethod.GET, "/api/stock/**").authenticated()
                .requestMatchers("/api/stock/consommer").hasAnyRole("TECHNICIEN", "MAJOR", "MAGASINIER")
                // Demandes
                .requestMatchers("/api/demandes/**").authenticated()
                .requestMatchers("/api/notifications/**").authenticated()
                // Admin
                .requestMatchers("/api/utilisateurs/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(frontendUrl));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
