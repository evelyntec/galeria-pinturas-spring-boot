package com.pinturas.formularios;

import com.pinturas.modelos.Pintura;
import jakarta.validation.constraints.*;

public class FormularioPintura {

    @NotBlank(message = "Escribe el título")
    @Size(max = 120, message = "El título puede tener hasta 120 caracteres")
    private String titulo;

    @NotNull(message = "Escribe el año")
    @Min(value = 1, message = "El año debe ser positivo")
    @Max(value = 2100, message = "Revisa el año")
    private Integer anio;

    @NotBlank(message = "Escribe la descripción")
    @Size(min = 10, max = 1000, message = "La descripción debe tener entre 10 y 1.000 caracteres")
    private String descripcion;

    @NotBlank(message = "Pega la dirección de la imagen")
    @Size(max = 600, message = "La dirección es demasiado larga")
    @Pattern(regexp = "^https://upload\\.wikimedia\\.org/[\\w./%(),~+-]+\\.(?i:jpg|jpeg|png|gif|webp)$",
             message = "Usa una imagen de Wikimedia Commons que empiece con https://upload.wikimedia.org/ y termine en .jpg, .png, .gif o .webp")
    private String urlImagen;

    @NotNull(message = "Escribe la cantidad de copias")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Max(value = 9999, message = "La cantidad puede ser hasta 9.999")
    private Integer cantidad;

    @NotNull(message = "Escribe el precio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
    @DecimalMax(value = "99999999", message = "El precio es demasiado alto")
    private Double precio;

    public static FormularioPintura desde(Pintura pintura) {
        FormularioPintura formulario = new FormularioPintura();
        formulario.titulo = pintura.getTitulo();
        formulario.anio = pintura.getAnio();
        formulario.descripcion = pintura.getDescripcion();
        formulario.urlImagen = pintura.getUrlImagen();
        formulario.cantidad = pintura.getCantidad();
        formulario.precio = pintura.getPrecio();
        return formulario;
    }

    public void copiarEn(Pintura pintura) {
        pintura.setTitulo(titulo.trim());
        pintura.setAnio(anio);
        pintura.setDescripcion(descripcion.trim());
        pintura.setUrlImagen(urlImagen);
        pintura.setCantidad(cantidad);
        pintura.setPrecio(precio);
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getUrlImagen() { return urlImagen; }
    public void setUrlImagen(String urlImagen) { this.urlImagen = urlImagen; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
}
