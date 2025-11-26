package com.popcorn.jrp.config;

import org.apache.catalina.filters.CorsFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.popcorn.jrp.security.JwtFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // service này không xác thực
                )
                // .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.disable())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // @Bean
    // public SecurityFilterChain securityFilterChain(HttpSecurity http) throws
    // Exception {
    // http
    // .csrf(csrf -> csrf.disable())
    // // .cors(cors -> cors.configurationSource(corsConfigurationSource()))
    // // .cors(Customizer.withDefaults()) // kích hoạt CORS từ CorsConfig
    // .sessionManagement(session ->
    // session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
    // .authorizeHttpRequests(auth -> auth
    // // Public endpoints
    // .requestMatchers(
    // "/api/v1/auth/login",
    // "/api/v1/auth/register",
    // "/refresh")
    // .permitAll()
    // // Protected endpoints
    // .requestMatchers("/api/v1/auth/logout").authenticated()
    // .requestMatchers("/api/v1/auth/account").authenticated()
    // .requestMatchers("/api/v1/conversations/**").authenticated()
    // // Các endpoint khác yêu cầu xác thực
    // // .anyRequest().authenticated()
    // // Cho phép bất kì endpoint khác (test only)
    // .anyRequest().permitAll())
    // .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    // return http.build();
    // }

    // @Bean
    // public CorsConfigurationSource corsConfigurationSource() {
    // CorsConfiguration config = new CorsConfiguration();
    // config.setAllowedOrigins(List.of("http://localhost:3001")); // domain
    // frontend
    // config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE",
    // "OPTIONS"));
    // config.setAllowedHeaders(List.of("*"));
    // config.setAllowCredentials(true); // nếu bạn dùng cookie hoặc Authorization
    // header

    // UrlBasedCorsConfigurationSource source = new
    // UrlBasedCorsConfigurationSource();
    // source.registerCorsConfiguration("/**", config);
    // return source;
    // }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}