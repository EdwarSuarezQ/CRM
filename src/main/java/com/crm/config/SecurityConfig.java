package com.crm.config;

import com.crm.config.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final CustomUserDetailsService userDetailsService;

  public SecurityConfig(CustomUserDetailsService userDetailsService) {
    this.userDetailsService = userDetailsService;
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
      .userDetailsService(userDetailsService)
      .authorizeHttpRequests(auth -> auth
        .requestMatchers("/css/**", "/js/**", "/images/**").permitAll()
        .requestMatchers("/login").permitAll()
        .requestMatchers("/error/**").permitAll()
        // Solo ADMIN puede gestionar usuarios, roles y vendedores
        .requestMatchers("/usuarios/**", "/roles/**", "/vendedores/nuevo", "/vendedores/guardar", "/vendedores/editar/**", "/vendedores/eliminar/**").hasRole("ADMIN")
        // ADMIN y GERENTE pueden ver reportes completos
        .requestMatchers("/reportes/**").hasAnyRole("ADMIN", "GERENTE")
        .requestMatchers("/tareas/**").hasAnyRole("ADMIN", "VENDEDOR", "GERENTE")
        .requestMatchers("/ventas/**").hasAnyRole("ADMIN", "VENDEDOR", "GERENTE")
        // Cualquier rol autenticado accede al resto (dashboard, clientes, prospectos, oportunidades, actividades, vendedores)
        .anyRequest().authenticated()
      )
      .formLogin(form -> form
        .loginPage("/login")
        .defaultSuccessUrl("/dashboard", true)
        .permitAll()
      )
      .logout(logout -> logout
        .logoutUrl("/logout")
        .logoutSuccessUrl("/login?logout")
        .permitAll()
      )
      .exceptionHandling(ex -> ex
        .accessDeniedPage("/error/403")
      )
      .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));

    return http.build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration auth) throws Exception {
    return auth.getAuthenticationManager();
  }
}
