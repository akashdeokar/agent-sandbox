package com.agentsandbox.security;

import com.agentsandbox.entity.AppUser;
import com.agentsandbox.service.AppUserService;
import com.agentsandbox.service.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseCookie;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            AppUserService appUserService,
                                            JwtService jwtService,
                                            JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/health", "/error").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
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

                            String jwt = jwtService.generateToken(user);

                            ResponseCookie cookie = ResponseCookie.from("access_token", jwt)
                                    .httpOnly(true)
                                    .secure(false)
                                    .path("/")
                                    .maxAge(3600)
                                    .build();

                            response.addHeader("Set-Cookie", cookie.toString());

                            response.sendRedirect("/");
                        }))
                .build();
    }
}
