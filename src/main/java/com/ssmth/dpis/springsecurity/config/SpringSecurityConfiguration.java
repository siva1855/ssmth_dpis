package com.ssmth.dpis.springsecurity.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.firewall.DefaultHttpFirewall;
import org.springframework.security.web.firewall.HttpFirewall;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.ssmth.dpis.common.util.EncryptAndDecryptUtils;
import com.ssmth.dpis.springsecurity.handler.CustomAuthenticationFailureHandler;

@Configuration
@EnableWebSecurity
public class SpringSecurityConfiguration {

    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private CustomAuthenticationFailureHandler customAuthenticationFailureHandler;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                if (rawPassword == null) {
                    return null;
                }
                try {
                    return EncryptAndDecryptUtils.encrypt(rawPassword.toString());
                } catch (Exception e) {
                    throw new IllegalStateException("Failed to encrypt password", e);
                }
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                if (rawPassword == null || encodedPassword == null) {
                    return false;
                }
                try {
                    String decryptedPassword = EncryptAndDecryptUtils.decrypt(encodedPassword);
                    return MessageDigest.isEqual(
                            rawPassword.toString().getBytes(StandardCharsets.UTF_8),
                            decryptedPassword.getBytes(StandardCharsets.UTF_8)
                    );
                } catch (Exception e) {
                    return false;
                }
            }
        };
    }

    @Bean
    public AuthenticationProvider authProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    // Allow encoded slash
    @Bean
    public HttpFirewall allowUrlEncodedSlashHttpFirewall() {
        DefaultHttpFirewall firewall = new DefaultHttpFirewall();
        firewall.setAllowUrlEncodedSlash(true);
        return firewall;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").denyAll()
                .requestMatchers(HttpMethod.HEAD, "/**").denyAll()
                .requestMatchers(HttpMethod.DELETE, "/**").denyAll()
                .requestMatchers(HttpMethod.PATCH, "/**").denyAll()
                .requestMatchers(HttpMethod.PUT, "/**").denyAll()
                .requestMatchers(HttpMethod.TRACE, "/**").denyAll()

                // Allow WebJars
                .requestMatchers("/webjars/**").permitAll()

                // Your public endpoints
                .requestMatchers("/", "/login", "/getLogin", "/forgotPassword", "/confirmPassword",
                        "/previewFile/**", "/download/**", "/files/**", "/uploads/**",
                        "/validateLogin.cgg", "/verifySingleQR.cgg", "/getCurrentAppVersion"
                ).permitAll()

                // Allow static resources (for WAR + external folders)
                .requestMatchers("/resources/**", "/static/**", "/css/**", "/js/**", "/images/**").permitAll()

                // Everything else requires login
                .anyRequest().authenticated()
        );

        // Form Login
        http.formLogin(login -> login
                .loginPage("/login")
                .usernameParameter("userName")
                .passwordParameter("encryptPwd")
                .defaultSuccessUrl("/getLogin", true)
               // .failureUrl("/?error=true")
                .failureHandler(customAuthenticationFailureHandler)
                .permitAll()
        );

        // Logout
        http.logout(logout -> logout
                .logoutRequestMatcher(PathPatternRequestMatcher.pathPattern(HttpMethod.GET, "/logout"))
                .clearAuthentication(true)
                .invalidateHttpSession(true)
                .logoutSuccessUrl("/")
                .permitAll()
        );

        // Access Denied Page
        http.exceptionHandling(ex -> ex.accessDeniedPage("/PageAccessDenied"));

        return http.build();
    }
}