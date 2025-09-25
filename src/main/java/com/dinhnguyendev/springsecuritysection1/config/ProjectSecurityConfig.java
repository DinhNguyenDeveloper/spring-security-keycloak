package com.dinhnguyendev.springsecuritysection1.config;

import static org.springframework.security.config.Customizer.withDefaults;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import com.dinhnguyendev.springsecuritysection1.exceptionhadling.CustomAccessDeniedHandler;
import com.dinhnguyendev.springsecuritysection1.exceptionhadling.CustomBasicAuthenticationEntryPoint;

import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class  ProjectSecurityConfig {

    @Value("${spring.security.oauth2.resourceserver.opaque.introspection-uri}")
    private String introspectUri;

     @Value("${spring.security.oauth2.resourceserver.opaque.introspection-client-id}")
    private String clientId;

     @Value("${spring.security.oauth2.resourceserver.opaque.introspection-client-secret}")
    private String clientSecret;




    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
//        http.authorizeHttpRequests((requests) -> requests.anyRequest().authenticated());

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(new KeycloakRoleConverter());
        CsrfTokenRequestAttributeHandler csrfTokenRequestAttributeHandler = new CsrfTokenRequestAttributeHandler();
        http.
                securityContext(contextConfig -> contextConfig.requireExplicitSave(false)) // Remove this config when deploying to Production
                .sessionManagement(sessionConfig -> sessionConfig.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(corsConfig -> corsConfig.configurationSource(new CorsConfigurationSource() {
                    @Override
                    public CorsConfiguration getCorsConfiguration(HttpServletRequest request) {
                        CorsConfiguration config = new CorsConfiguration();
                        //                        config.setAllowedOrigins(Collections.singletonList("http://localhost:4200"));
                        config.setAllowedMethods(Collections.singletonList("*"));
                        config.setAllowCredentials(true);
                        config.setAllowedHeaders(Collections.singletonList("*"));
                        config.setExposedHeaders(List.of("Authorization"));
                        config.setMaxAge(3600L);
                        return config;
                    }
                }))
//                .sessionManagement(smc -> smc.invalidSessionUrl("/InvalidSession"))
//                .redirectToHttps(withDefaults())
                .csrf(csrfConfig -> csrfConfig.csrfTokenRequestHandler(csrfTokenRequestAttributeHandler)
                        .ignoringRequestMatchers("/apiLogin")
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                )

                .authorizeHttpRequests((requests) -> requests
//                .requestMatchers("/cards").hasAuthority("VIEWCARDS")
//                .requestMatchers("/loan").hasAuthority("VIEWLOANS")
//                .requestMatchers("/balance").hasAnyAuthority("VIEWBALANCE", "VIEWACCOUNT")

                    .requestMatchers("/cards").hasRole("ADMIN")
                .requestMatchers("/loan").hasRole("USER")
                .requestMatchers("/user").hasRole("USER")
                .requestMatchers("/balance").hasAnyRole("USER", "ADMIN")
                .requestMatchers( "/register").permitAll()
        );
//        http.oauth2ResourceServer(
//                rsc -> rsc.jwt(jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter)));
//
        http.oauth2ResourceServer(
                rsc -> rsc.opaqueToken(otc -> otc.authenticationConverter(new KeycloakOpaqueConverter())
                        .introspectionUri(this.introspectUri)
                        .introspectionClientCredentials(this.clientId, this.clientSecret))
        );

        http.exceptionHandling(ehc -> ehc.accessDeniedHandler(new CustomAccessDeniedHandler()).accessDeniedPage("/denied"));
        return http.build();
    }
}
