package com.agentsandbox.security;

import com.agentsandbox.entity.AppUser;
import com.agentsandbox.service.AppUserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            AppUserService appUserService) throws Exception {
        return http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/health", "/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2Login(oauth -> oauth
                        .successHandler((request, response, authentication) -> {
                            OAuth2AuthenticationToken oauthToken =
                                    (OAuth2AuthenticationToken) authentication;

                            OidcUser googleUser =
                                    (OidcUser) oauthToken.getPrincipal();

                            AppUser user = appUserService.findOrCreate(
                                    googleUser.getSubject(),
                                    googleUser.getEmail(),
                                    googleUser.getFullName()
                            );
                        }))
                .build();
    }
}
