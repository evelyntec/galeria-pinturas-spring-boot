package com.pinturas.configuracion;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Arrays;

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
