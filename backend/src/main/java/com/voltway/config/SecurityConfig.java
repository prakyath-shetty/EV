package com.voltway.config;
import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.core.userdetails.*; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.provisioning.InMemoryUserDetailsManager; import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain api(HttpSecurity http) throws Exception { http.csrf(c->c.disable()).cors(c->{}).authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/swagger-ui/**","/v3/api-docs/**","/api/v1/stations/**","/api/v1/routes/**").permitAll().anyRequest().authenticated()).httpBasic(h->{}); return http.build(); }
    @Bean UserDetailsService users(PasswordEncoder p){return new InMemoryUserDetailsManager(User.withUsername("demo@voltway.local").password(p.encode("change-me")).roles("CUSTOMER").build(),User.withUsername("admin@voltway.local").password(p.encode("change-me")).roles("ADMIN").build());}
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
}

