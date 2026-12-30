package com.voltway.config;
import com.voltway.auth.JwtAuthenticationFilter;import com.voltway.auth.TokenService;import org.springframework.context.annotation.*;import org.springframework.security.config.http.SessionCreationPolicy;import org.springframework.security.config.annotation.web.builders.HttpSecurity;import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.security.web.SecurityFilterChain;import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;import org.springframework.web.cors.*;import java.util.List;
@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain api(HttpSecurity http,TokenService tokens) throws Exception {http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/swagger-ui/**","/v3/api-docs/**","/api/v1/auth/register","/api/v1/auth/login","/api/v1/auth/refresh","/api/v1/stations/**","/api/v1/routes/**").permitAll().anyRequest().authenticated()).addFilterBefore(new JwtAuthenticationFilter(tokens),UsernamePasswordAuthenticationFilter.class);return http.build();}
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean CorsConfigurationSource corsConfigurationSource(){var c=new CorsConfiguration();c.setAllowedOrigins(List.of("http://localhost:5173"));c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Authorization","Content-Type"));c.setAllowCredentials(true);var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/api/**",c);return source;}
}

