package com.smartgrocery.config;

import com.smartgrocery.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ---------------------------------------------------------------
    // Chain 1: API + Swagger — stateless, HTTP Basic Auth
    // Matched first (Order = 1) for /api/**, /v3/**, /swagger-ui/**
    // ---------------------------------------------------------------
    @Bean
    @Order(1)
    public SecurityFilterChain apiFilterChain(HttpSecurity http, AuthService authService) throws Exception {
        http
            .securityMatcher(
                "/api/**",
                "/v3/api-docs/**",
                "/v3/api-docs",
                "/v3/api-docs.yaml",
                "/swagger-ui/**",
                "/swagger-ui.html",
                "/webjars/**"
            )
            .authenticationProvider(authenticationProvider(authService))
            .authorizeHttpRequests(auth -> auth
                // Swagger & OpenAPI — always public
                .requestMatchers(
                    "/v3/api-docs/**", "/v3/api-docs", "/v3/api-docs.yaml",
                    "/swagger-ui/**", "/swagger-ui.html", "/webjars/**"
                ).permitAll()
                // Public API endpoints
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/api/v1/products/**").permitAll()
                .requestMatchers("/api/products/**").permitAll()
                // Role-secured API endpoints
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/supplier/**").hasRole("SUPPLIER")
                .requestMatchers("/api/v1/inventory/**").hasRole("INVENTORY_MANAGER")
                .requestMatchers("/api/v1/delivery/**").hasRole("DELIVERY_AGENT")
                .requestMatchers("/api/v1/customer/**").hasRole("CUSTOMER")
                .anyRequest().authenticated()
            )
            // Stateless — no session, no redirect to login page
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .httpBasic(httpBasic -> httpBasic
                .authenticationEntryPoint(jsonAuthenticationEntryPoint())
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(jsonAuthenticationEntryPoint())
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter().write("{\"status\":403,\"error\":\"Forbidden\",\"message\":\"Access denied\"}");
                })
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    // ---------------------------------------------------------------
    // Chain 2: Web UI — form login, session-based
    // Matched second (Order = 2) for everything else
    // ---------------------------------------------------------------
    @Bean
    @Order(2)
    public SecurityFilterChain webFilterChain(HttpSecurity http, AuthService authService) throws Exception {
        http
            .authenticationProvider(authenticationProvider(authService))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/logout",
                                 "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/supplier/**").hasRole("SUPPLIER")
                .requestMatchers("/inventory/**").hasRole("INVENTORY_MANAGER")
                .requestMatchers("/delivery/**").hasRole("DELIVERY_AGENT")
                .requestMatchers("/customer/**").hasRole("CUSTOMER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/")
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint jsonAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(
                "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"" +
                authException.getMessage() + "\"}"
            );
        };
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(AuthService authService) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(authService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
