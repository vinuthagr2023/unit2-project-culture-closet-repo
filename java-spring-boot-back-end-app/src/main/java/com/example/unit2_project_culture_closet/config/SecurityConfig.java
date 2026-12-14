package com.example.unit2_project_culture_closet.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    //Securely hash user passwords before saving them in MySQL.
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        //Disable CSRF and enable CORS (cross-origin resource sharing) for the application.
        // CORS allow React frontend and Spring Boot backend to communicate
        // when they run on different origins and permit all requests  without authentication.
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );
        //return the built SecurityFilterChain object to be used by Spring Security.
        return http.build();
    }

    //Configure CORS settings for the application
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        //Create a new CorsConfiguration object to define the CORS settings for the application.
        CorsConfiguration configuration = new CorsConfiguration();

        //Allow requests from the specified origin (React frontend running on localhost:5173).
        configuration.setAllowedOrigins(List.of("http://localhost:5173"));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        //Allow all headers in the requests to the backend.
        configuration.setAllowedHeaders(List.of("*"));

        //Allow credentials (cookies, authorization headers, etc.) to be included in the requests.
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        //Register the CORS configuration for all endpoints (/**) in the application.
        source.registerCorsConfiguration("/**", configuration);

       //Return the configured CorsConfigurationSource object to be used by Spring Security.
        return source;
    }
}
