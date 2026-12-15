package com.pinturas.configuracion;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Arrays;

/**
 * Pone la variable "demo" en todas las vistas: vale true cuando la app corre
 * con el perfil "demo" (la versión pública con base de datos en memoria).
 */
@ControllerAdvice
public class AvisoDemo {

    private final boolean esDemo;

    public AvisoDemo(Environment entorno) {
        this.esDemo = Arrays.asList(entorno.getActiveProfiles()).contains("demo");
    }

    @ModelAttribute("demo")
    public boolean esDemo() {
        return esDemo;
    }
}
