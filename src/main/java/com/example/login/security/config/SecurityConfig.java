package com.example.login.security.config;

import com.example.login.security.filter.JwtAuthorizationFilter;
import com.example.login.security.filter.LoginAuthFilter;
import com.example.login.security.provider.LoginAuthProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
//@EnableMethodSecurity
public class SecurityConfig {

    private final LoginAuthProvider loginAuthProvider;

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(LoginAuthProvider loginAuthProvider, JwtUtils jwtUtils, UserDetailsService userDetailsService) {
        this.loginAuthProvider = loginAuthProvider;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        return new ProviderManager(List.of(loginAuthProvider));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationManager authenticationManager) throws Exception {  // ← 파라미터 추가


        LoginAuthFilter loginAuthFilter = new LoginAuthFilter(authenticationManager, jwtUtils);

        JwtAuthorizationFilter jwtAuthorizationFilter =
                new JwtAuthorizationFilter(jwtUtils, userDetailsService);

        http
                .addFilterAt(loginAuthFilter, UsernamePasswordAuthenticationFilter.class)

                .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)

                .formLogin(AbstractHttpConfigurer::disable)

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/signin", "/auth/signup").permitAll()
                        .requestMatchers("/auth/test", "/auth/me").hasRole("DEV")
                        .anyRequest().authenticated());


        return http.build();
    }
}