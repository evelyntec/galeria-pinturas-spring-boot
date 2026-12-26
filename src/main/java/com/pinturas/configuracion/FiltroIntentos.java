package com.pinturas.configuracion;

import com.pinturas.servicios.Limitador;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class FiltroIntentos extends OncePerRequestFilter {

    private final Limitador limitador;

    public FiltroIntentos(Limitador limitador) {
        this.limitador = limitador;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest peticion, HttpServletResponse respuesta, FilterChain cadena)
            throws ServletException, IOException {
        boolean esLogin = "POST".equals(peticion.getMethod()) && "/login".equals(peticion.getServletPath());
        if (esLogin && limitador.agotado("login", peticion.getRemoteAddr())) {
            respuesta.sendRedirect("/login?espera");
            return;
        }
        cadena.doFilter(peticion, respuesta);
    }
}
