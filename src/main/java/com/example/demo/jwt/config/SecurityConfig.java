package com.example.demo.jwt.config;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DOCTOR = "DOCTOR";
    private static final String ROLE_PATIENT = "PATIENT";
    private static final String ROLE_RECEPTIONIST = "RECEPTIONIST";
    private static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /* ================= CORS CONFIGURATION (Fixes status 0 / CORS Errors) ================= */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200")); // Your Angular App
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /* ================= SECURITY FILTER CHAIN ================= */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // Link CORS bean
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/auth/**", "/api/users/**","/api/patients/register").permitAll()
                        .requestMatchers("/api/contact/send").permitAll()
                        .requestMatchers("/api/contact/**")
                        .hasAnyRole(ROLE_ADMIN,ROLE_RECEPTIONIST,ROLE_SUPER_ADMIN)
                        .requestMatchers("/api/contact/reply/**")
                        .hasAnyRole(ROLE_ADMIN,ROLE_RECEPTIONIST,ROLE_SUPER_ADMIN)
                        .requestMatchers("/api/contact/status/**")
                        .hasAnyRole(ROLE_ADMIN,ROLE_RECEPTIONIST,ROLE_SUPER_ADMIN)
                        .requestMatchers("/api/doctors/**")
                        .hasAnyRole(ROLE_ADMIN, ROLE_RECEPTIONIST, ROLE_DOCTOR, ROLE_SUPER_ADMIN)

                        /* --- FIX: Allow PATIENT to see their own profile (/me) and search --- */
                        .requestMatchers("/api/patients/appointments", "/api/patients/search/**")
                        .hasAnyRole(ROLE_PATIENT, ROLE_RECEPTIONIST, ROLE_ADMIN, ROLE_SUPER_ADMIN, ROLE_DOCTOR)

                        /* --- Keep management endpoints for staff only --- */
                        .requestMatchers("/api/patients/**")
                        .hasAnyRole(ROLE_RECEPTIONIST, ROLE_ADMIN, ROLE_SUPER_ADMIN,ROLE_PATIENT)

                        .requestMatchers("/api/appointments/**")
                        .hasAnyRole(ROLE_RECEPTIONIST, ROLE_ADMIN, ROLE_DOCTOR, ROLE_PATIENT, ROLE_SUPER_ADMIN)

                                /* ================= MEDICINE SEARCH (PUBLIC / UI) ================= */
                                .requestMatchers(HttpMethod.GET, "/api/medicines/search/**").permitAll()
                                .requestMatchers(HttpMethod.OPTIONS, "/api/medicines/search/**").permitAll()

/* ================= MEDICINE MANAGEMENT ================= */
                                .requestMatchers("/api/medicines/**")
                                .hasAnyRole(ROLE_ADMIN, ROLE_DOCTOR, ROLE_SUPER_ADMIN, ROLE_RECEPTIONIST)


                                .requestMatchers("/api/prescriptions/**")
                        .hasAnyRole(ROLE_DOCTOR, ROLE_PATIENT, ROLE_RECEPTIONIST, ROLE_SUPER_ADMIN,ROLE_ADMIN)

                        .requestMatchers("/api/bills/**")
                        .hasAnyRole(ROLE_RECEPTIONIST, ROLE_ADMIN, ROLE_PATIENT, ROLE_SUPER_ADMIN)

                        .requestMatchers("/api/payments/create-order/**")
                        .hasRole(ROLE_PATIENT)

                        .requestMatchers("/api/reports/**")
                        .hasRole(ROLE_SUPER_ADMIN)

                        .requestMatchers("/api/doctor-availability/**")
                        .hasAnyRole(ROLE_DOCTOR, ROLE_RECEPTIONIST, ROLE_ADMIN, ROLE_SUPER_ADMIN)

                        .requestMatchers("/api/invoices/**")
                        .hasRole(ROLE_PATIENT)
                                .requestMatchers(HttpMethod.POST, "/api/reviews/**")
                                .hasRole(ROLE_PATIENT)
                                .requestMatchers(HttpMethod.POST, "/api/reviews/{id}/approve")
                                .hasAnyRole(ROLE_ADMIN,ROLE_SUPER_ADMIN)

                                .requestMatchers(HttpMethod.GET, "/api/reviews/approved")
                                .permitAll()

                                .requestMatchers(HttpMethod.GET, "/api/reviews/pending")
                                .hasAnyRole(ROLE_ADMIN, ROLE_SUPER_ADMIN)

                                .requestMatchers(HttpMethod.POST,"/api/reviews/{id}/reject")
                                .hasAnyRole(ROLE_ADMIN,ROLE_SUPER_ADMIN)
                                /* ================= HEALTH PACKAGES ================= */

/* Public + Patient: view health packages */
                                .requestMatchers(HttpMethod.GET, "/api/health-packages/**")
                                .permitAll()

/* Admin: manage health packages */
                                .requestMatchers(HttpMethod.POST, "/api/admin/health-packages/**")
                                .hasAnyRole(ROLE_ADMIN, ROLE_SUPER_ADMIN,ROLE_RECEPTIONIST)

                                .requestMatchers(HttpMethod.PUT, "/api/admin/health-packages/**")
                                .hasAnyRole(ROLE_ADMIN, ROLE_SUPER_ADMIN,ROLE_RECEPTIONIST)

                                .requestMatchers(HttpMethod.DELETE, "/api/admin/health-packages/**")
                                .hasAnyRole(ROLE_ADMIN, ROLE_SUPER_ADMIN,ROLE_RECEPTIONIST)

/* ================= HEALTH PACKAGE BOOKINGS ================= */

/* Patient / Public: book health package */
                                .requestMatchers(HttpMethod.POST, "/api/health-packages/**")
                                .permitAll()

/* Admin: view all bookings */
                                .requestMatchers(HttpMethod.GET, "/api/admin/health-packages/bookings")
                                .hasAnyRole(ROLE_ADMIN, ROLE_SUPER_ADMIN)

/* Admin: approve / reject booking */

                                .requestMatchers(HttpMethod.PUT, "/api/reviews/*/approve")
                                .hasAnyRole(ROLE_ADMIN,ROLE_SUPER_ADMIN)

                                .requestMatchers(HttpMethod.PUT, "/api/reviews/*/reject")
                                .hasAnyRole(ROLE_ADMIN,ROLE_SUPER_ADMIN)

                                .requestMatchers("/api/bookings/**").permitAll()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}