package fr.epsi.donjon.marchand.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder encoder,
            @Value("${marchand.username}") String username,
            @Value("${marchand.password}") String password,
            @Value("${aventurier.username}") String aventurierUsername,
            @Value("${aventurier.password}") String aventurierPassword
            )

    {
        UserDetails marchand = User.withUsername(username)
                .password(encoder.encode(password))
                .roles("MARCHAND")
                .build();

        UserDetails aventurier = User.withUsername(aventurierUsername)
                .password(encoder.encode(aventurierPassword))
                .roles("AVENTURIER")
                .build();
        return new InMemoryUserDetailsManager(marchand, aventurier);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable());
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/objets", "/api/objets/**").hasAnyRole("MARCHAND", "AVENTURIER")
                .requestMatchers(HttpMethod.POST, "/api/commandes").hasRole("AVENTURIER")
                .requestMatchers(HttpMethod.GET, "/api/commandes/mes-commandes").hasRole("AVENTURIER")
                .requestMatchers(HttpMethod.GET, "/api/utilisateur").hasAnyRole("MARCHAND", "AVENTURIER")
                .requestMatchers("/api/**").hasRole("MARCHAND")
                .anyRequest().authenticated()
        );
        http.httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
