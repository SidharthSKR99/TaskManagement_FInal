package com.management.springtask.config;

import com.management.springtask.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig
 *
 * Configures the Spring Security filter chain.
 * Defines which endpoints are public and which require authentication.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * The main security filter chain.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF because we use stateless JWTs (no session cookies)
                .csrf(AbstractHttpConfigurer::disable)

                // Allow CORS (Spring Security will look for a CorsConfigurationSource bean or
                // WebMvcConfigurer)
                .cors(org.springframework.security.config.Customizer.withDefaults())

                // Session Management: Stateless
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Define URL permissions
                .authorizeHttpRequests(auth -> auth
                        // Allow Auth endpoints (Login/Register)
                        .requestMatchers("/api/auth/**").permitAll()
                        // Allow WebSocket endpoints
                        .requestMatchers("/ws/**").permitAll()
                        // Allow H2 Console (optional, for debugging)
                        .requestMatchers("/h2-console/**").permitAll()
                        // Require authentication for everything else
                        .anyRequest().authenticated())
                // Fix for H2 Console rendering (frames)
                .headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()))

                // Add our JWT Filter before the standard UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Expose the AuthenticationManager as a Bean so we can use it in
     * AuthController.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Define the PasswordEncoder we use (BCrypt).
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
