package com.septeo.ulyses.technical.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	
	/*
	 * 
	 * i didn't use JWT because of the requirements
	 * 
	 * */

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(new AntPathRequestMatcher("/**", "GET")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/**", "POST")).hasAnyRole("ADMIN", "USER")
                .requestMatchers(new AntPathRequestMatcher("/**", "PUT")).hasAnyRole("ADMIN", "USER")
                .requestMatchers(new AntPathRequestMatcher("/**", "DELETE")).hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    /*
     * In a production environment, I always use bcrypt.
     */

    
    
    @Bean
    UserDetailsService users() {
        return new InMemoryUserDetailsManager(
            User.withUsername("saif")
                .password("{noop}saifmbarki")
                .roles("ADMIN")
                .build(),
            User.withUsername("septeo")
                .password("{noop}septeo")
                .roles("USER")
                .build()
        );
    }
}
