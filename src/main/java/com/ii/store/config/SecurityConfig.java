package com.ii.store.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuration class responsible for setting up application-wide security settings.
 * Replaces manual session and URI interception with a standard Spring Security Filter Chain
 * to enforce authentication, authorize HTTP requests, and secure static assets.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;

    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Autowired
    private CustomSuccessHandler customSuccessHandler;

    @Autowired //+=
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());
    }

    /**
     * Configures the HTTP security filter chain to manage access rules and authentication.
     * Replaces the manual logic of checking request URIs and managing redirects for unauthenticated users.
     *
     * @param http the {@link HttpSecurity} object used to build security configurations
     * @return the configured {@link SecurityFilterChain} bean
     * @throws Exception if an error occurs while configuring the security options
     */
    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.ALWAYS) // Всегда создавать сессию
                )
                .authorizeHttpRequests(auth -> auth
                        // Доступно абсолютно всем (включая неавторизованных)
                        .antMatchers("/login", "/register", "/").permitAll()
                        .antMatchers("/resources/**", "/static/**", "/css/**", "/js/**", "/**/*.css", "/**/*.js").permitAll() //"/resources/**", "/static/**", "/css/**", "/js/**"

                        // Доступно ТОЛЬКО Администратору
                        .antMatchers("/users/**", "/admin/**").hasRole("ADMIN")

                        // Доступно ТОЛЬКО Клиенту (Админ сюда зайти не сможет)
                        .antMatchers("/cart/**", "/profile/**").hasRole("CUSTOMER")

                        // Общие разделы (Каталог и Заказы видят оба, но каждый свой интерфейс)
                        .antMatchers("/catalog").hasAnyRole("CUSTOMER", "ADMIN")
                        .antMatchers("/orders/**").hasAnyRole("CUSTOMER", "ADMIN").anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/perform_login")
                        //            .defaultSuccessUrl("/catalog", true)
                              .successHandler(customSuccessHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );
        return http.build();
    }

    /**
     * Provides an application-wide password encoder bean utilizing the adaptive BCrypt hashing function.
     * Automatically handles robust cryptographic salting for secure credential storage.
     *
     * @return a thread-safe {@link PasswordEncoder} instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }


}

