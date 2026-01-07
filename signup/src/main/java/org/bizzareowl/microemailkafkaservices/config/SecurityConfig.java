package org.bizzareowl.microemailkafkaservices.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.bizzareowl.microemailkafkaservices.security.CodesForEmailRepository;
import org.bizzareowl.microemailkafkaservices.security.JwtFilter;
import org.bizzareowl.microemailkafkaservices.security.JwtService;
import org.bizzareowl.microemailkafkaservices.security.SecretKeyUnsafeVault;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public CodesForEmailRepository codesForEmailRepository() {
        return new  CodesForEmailRepository();
    }

    @Bean
    public JwtService jwtService(@Value("${application.secret-signature-key}") String key) {
        return new JwtService(new SecretKeyUnsafeVault(Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8))));
    }

    @Bean
    public JwtFilter jwtFilter(JwtService jwtService) {
        return new JwtFilter(jwtService);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) {

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorizationManagerRequestMatcherRegistry -> authorizationManagerRequestMatcherRegistry
                        .requestMatchers("/signup/**").permitAll()
                        .requestMatchers("/signin/**").permitAll()
                        .anyRequest().authenticated()
                ).addFilterAfter(jwtFilter, AnonymousAuthenticationFilter.class)
                .build();

    }

}
