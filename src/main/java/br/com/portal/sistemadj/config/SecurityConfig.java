package br.com.portal.sistemadj.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // rotas publicas: autocadastro e login
                .requestMatchers(HttpMethod.POST, "/api/profissionais", "/api/profissionais/login", "/api/profissionais/recuperar-senha", "/api/profissionais/redefinir-senha").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/administradores/login", "/api/administradores/recuperar-senha", "/api/administradores/redefinir-senha").permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                // rotas exclusivas do Administrador (inclui o cadastro de novos admins - RN15)
                .requestMatchers("/api/administradores/**").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.POST, "/api/profissionais/cadastro-admin").hasRole("ADMINISTRADOR")
                .requestMatchers(HttpMethod.PATCH, "/api/profissionais/*/situacao").hasRole("ADMINISTRADOR")
                .requestMatchers("/api/clientes/**").hasRole("PROFISSIONAL")
                .requestMatchers("/api/eventos/**").hasRole("PROFISSIONAL")
                .requestMatchers("/api/equipamentos/**").hasRole("PROFISSIONAL")
                .requestMatchers("/api/evento-equipamentos/**").hasRole("PROFISSIONAL")
                .requestMatchers("/api/relatorios/**").hasRole("PROFISSIONAL")
                .requestMatchers(HttpMethod.DELETE, "/api/profissionais/*").hasRole("ADMINISTRADOR")
                .anyRequest().authenticated()
                
                )
            
             // qualquer outra rota so exige estar autenticado (Profissional ou Administrador)
                
                .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(200))
               
            );
        return http.build();
    }
}