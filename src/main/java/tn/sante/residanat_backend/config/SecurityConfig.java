package tn.sante.residanat_backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tn.sante.residanat_backend.security.JwtFilter; // Import de ton nouveau filtre

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Autowired
  private JwtFilter jwtFilter; // Injection du filtre que tu viens de créer

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
      .csrf(csrf -> csrf.disable())
      .cors(cors -> {}) // On active CORS pour permettre à Angular de discuter avec le Backend
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/auth/**").permitAll() // Public : Inscription et Connexion
        .anyRequest().authenticated()               // Privé : Tout le reste demande un Token
      )
      // --- LA LIGNE MAGIQUE ---
      // On dit à Spring d'utiliser notre JwtFilter AVANT de vérifier l'utilisateur
      .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
