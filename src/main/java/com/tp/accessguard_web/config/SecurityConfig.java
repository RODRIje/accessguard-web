package com.tp.accessguard_web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import com.tp.accessguard_web.service.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService){
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                         //Autorizaciones para person

                        .requestMatchers(HttpMethod.GET,"/api/persons/**")
                        .hasAnyRole("ADMIN", "SUPERVISOR")

                        .requestMatchers(HttpMethod.POST, "/api/persons/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/api/persons/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/persons/**")
                        .hasRole("ADMIN")

                         //Autorizaciones para sector

                        .requestMatchers(HttpMethod.GET, "/api/sector/**")
                        .hasAnyRole("ADMIN", "SUPERVISOR")

                        .requestMatchers(HttpMethod.POST, "/api/sector/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/api/sector/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/sector/**")
                        .hasRole("ADMIN")

                        // Autorizaciones para permission

                        .requestMatchers(HttpMethod.GET, "/api/permission/**")
                        .hasAnyRole("ADMIN", "SUPERVISOR")

                        .requestMatchers(HttpMethod.POST, "/api/permission/**")
                        .hasAnyRole("ADMIN", "SUPERVISOR")

                        .requestMatchers(HttpMethod.PUT, "/api/permission/**")
                        .hasAnyRole("ADMIN", "SUPERVISOR")

                        .requestMatchers(HttpMethod.DELETE, "/api/permission/**")
                        .hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
        .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }
}
