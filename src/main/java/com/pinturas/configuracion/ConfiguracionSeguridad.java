package com.pinturas.configuracion;

import com.pinturas.repositorios.RepositorioUsuario;
import com.pinturas.servicios.Limitador;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;

@Configuration
public class ConfiguracionSeguridad {

    private static final String CSP = String.join("; ",
            "default-src 'none'",
            "style-src 'self'",
            "img-src 'self' https://upload.wikimedia.org",
            "form-action 'self'",
            "base-uri 'none'",
            "frame-ancestors 'none'");

    @Bean
    public BCryptPasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuariosDeLaGaleria(RepositorioUsuario repositorio) {
        return correo -> repositorio.findByCorreo(correo.trim().toLowerCase())
                .map(u -> User.withUsername(u.getCorreo()).password(u.getPassword()).roles("VISITANTE").build())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales incorrectas"));
    }

    @Bean
    public SecurityFilterChain cadenaFiltros(HttpSecurity http, Limitador limitador) throws Exception {
        FiltroIntentos filtroIntentos = new FiltroIntentos(limitador);
        http
            .authorizeHttpRequests(p -> p
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.INCLUDE, DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/login", "/registro", "/seguridad", "/css/**", "/favicon.svg").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/", "/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/registro").permitAll()
                .requestMatchers("/error").permitAll()
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                .usernameParameter("correo")
                .passwordParameter("password")
                .successHandler((peticion, respuesta, autenticacion) -> {
                    limitador.olvidar("login", peticion.getRemoteAddr());
                    respuesta.sendRedirect("/pinturas");
                })
                .failureHandler((peticion, respuesta, error) -> {
                    limitador.anotar("login", peticion.getRemoteAddr());
                    respuesta.sendRedirect("/login?error");
                }))
            .logout(l -> l.logoutUrl("/logout").logoutSuccessUrl("/login?salida"))
            .exceptionHandling(e -> e.accessDeniedHandler((peticion, respuesta, error) -> respuesta.sendRedirect("/login?vencida")))
            .headers(h -> h
                .contentSecurityPolicy(c -> c.policyDirectives(CSP))
                .referrerPolicy(r -> r.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicyHeader(p -> p.policy("camera=(), microphone=(), geolocation=()")))
            .addFilterBefore(filtroIntentos, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
