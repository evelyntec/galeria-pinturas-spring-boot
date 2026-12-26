package com.pinturas.servicios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class Limitador {

    private record Ventana(long desde, int cantidad) {}

    private static final int MAXIMO_DE_CLAVES = 10_000;

    private final Map<String, Ventana> ventanas = new ConcurrentHashMap<>();
    private final Map<String, Integer> topes;
    private final long duracion;

    public Limitador(@Value("${galeria.limites.login:15}") int login,
                     @Value("${galeria.limites.registro:20}") int registro,
                     @Value("${galeria.limites.publicar:20}") int publicar,
                     @Value("${galeria.limites.ventana:10m}") Duration ventana) {
        this.topes = Map.of("login", login, "registro", registro, "publicar", publicar);
        this.duracion = ventana.toMillis();
    }

    public boolean agotado(String accion, String origen) {
        Ventana ventana = ventanas.get(clave(accion, origen));
        return ventana != null && !vencida(ventana) && ventana.cantidad() >= topes.get(accion);
    }

    public void anotar(String accion, String origen) {
        if (ventanas.size() >= MAXIMO_DE_CLAVES) {
            ventanas.values().removeIf(this::vencida);
        }
        ventanas.compute(clave(accion, origen), (k, v) -> v == null || vencida(v)
                ? new Ventana(System.currentTimeMillis(), 1)
                : new Ventana(v.desde(), v.cantidad() + 1));
    }

    public void olvidar(String accion, String origen) {
        ventanas.remove(clave(accion, origen));
    }

    private boolean vencida(Ventana ventana) {
        return System.currentTimeMillis() - ventana.desde() > duracion;
    }

    private String clave(String accion, String origen) {
        return accion + "|" + origen;
    }
}
