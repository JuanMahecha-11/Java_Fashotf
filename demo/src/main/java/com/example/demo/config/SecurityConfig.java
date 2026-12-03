package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfFilter;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AccessDeniedHandler staleFormHandler = (request, response, exception) -> {
            String requestPath = request.getRequestURI().substring(request.getContextPath().length());
            String formPath = "POST".equals(request.getMethod())
                    ? switch (requestPath) {
                        case "/login", "/register", "/register/rider", "/register/restaurant" -> requestPath;
                        default -> null;
                    }
                    : null;
            if (formPath != null) {
                response.sendRedirect(request.getContextPath() + formPath + "?csrfError");
                return;
            }
            new AccessDeniedHandlerImpl().handle(request, response, exception);
        };
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/menu", "/login", "/register", "/register/rider", "/register/restaurant", "/error", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/products/**", "/restaurants/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/rider", "/rider/**").hasRole("REPARTIDOR")
                        .requestMatchers("/account/**", "/history", "/tracking", "/api/orders/**").authenticated()
                        .requestMatchers("/support/*/reply", "/support/*/delete").hasRole("ADMINISTRADOR")
                        .requestMatchers("/support").authenticated()
                        .requestMatchers("/orders/new", "/orders").hasAnyRole("CLIENTE", "ADMINISTRADOR")
                        .requestMatchers("/orders/*/status").hasRole("ADMINISTRADOR")
                        .requestMatchers("/orders/*/customer-location").hasRole("CLIENTE")
                        .requestMatchers("/orders/*/review").hasRole("CLIENTE")
                        .requestMatchers("/orders/**").authenticated()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("correo")
                        .passwordParameter("contrasena")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        SecurityFilterChain filterChain = http.build();
        CsrfFilter csrfFilter = filterChain.getFilters().stream()
                .filter(CsrfFilter.class::isInstance)
                .map(CsrfFilter.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("El filtro CSRF no está configurado."));
        csrfFilter.setAccessDeniedHandler(staleFormHandler);
        return filterChain;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
