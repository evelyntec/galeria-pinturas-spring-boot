package com.pinturas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("demo")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "server.servlet.session.cookie.secure=false",
        "galeria.limites.registro=1000",
        "galeria.limites.publicar=1000"
})
class GaleriaTest {

    private static final Pattern CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");
    private static final String IMAGEN = "https://upload.wikimedia.org/wikipedia/commons/9/94/Starry_Night_Over_the_Rhone.jpg";

    @Value("${local.server.port}")
    private int puerto;

    @Autowired
    private JdbcTemplate base;

    private Visitante ana;

    @BeforeEach
    void abrirPuertas() throws Exception {
        ana = visitanteRegistrada("Ana");
    }

    @Test
    void lasPaginasPrivadasPidenEntrar() throws Exception {
        for (String ruta : new String[]{"/pinturas", "/pinturas/1", "/pinturas/nueva", "/pinturas/1/editar", "/compras"}) {
            HttpResponse<String> r = new Visitante().ver(ruta);
            assertThat(r.statusCode()).as(ruta).isEqualTo(302);
            assertThat(destino(r)).as(ruta).endsWith("/login");
        }
    }

    @Test
    void todasLasPaginasSeDibujan() throws Exception {
        for (String ruta : new String[]{"/login", "/registro", "/seguridad", "/css/estilos.css", "/favicon.svg"}) {
            assertThat(new Visitante().ver(ruta).statusCode()).as(ruta).isEqualTo(200);
        }
        for (String ruta : new String[]{"/pinturas", "/pinturas/1", "/pinturas/nueva", "/compras"}) {
            assertThat(ana.ver(ruta).statusCode()).as(ruta).isEqualTo(200);
        }
        assertThat(ana.ver("/pinturas/1").body()).contains("Noche estrellada sobre el Ródano");
    }

    @Test
    void laCuentaDeDemostracionEntraYEditaSuObra() throws Exception {
        Visitante demo = new Visitante();
        HttpResponse<String> r = demo.entrar("demo@evelyntec.com", "demo12345");
        assertThat(destino(r)).endsWith("/pinturas");
        assertThat(demo.ver("/pinturas/1/editar").statusCode()).isEqualTo(200);
    }

    @Test
    void elCodigoInsertadoSeMuestraComoTexto() throws Exception {
        String titulo = "<script>alert(1)</script>" + UUID.randomUUID();
        assertThat(destino(ana.publicar(titulo, "\"><img src=x onerror=alert(1)> descripción", ""))).endsWith("/pinturas");
        Long numero = numeroDe(titulo);
        for (String ruta : new String[]{"/pinturas", "/pinturas/" + numero, "/pinturas/" + numero + "/editar"}) {
            assertThat(ana.ver(ruta).body()).as(ruta)
                    .doesNotContain("<script>").doesNotContain("<img src=x").contains("&lt;script&gt;");
        }
    }

    @Test
    void nadieEditaNiRetiraObrasAjenas() throws Exception {
        String antes = base.queryForObject("select titulo from pinturas where id = 2", String.class);
        assertThat(destino(ana.ver("/pinturas/2/editar"))).endsWith("/pinturas");
        ana.enviar("/pinturas/2/editar", obra("Robada", "Una descripción cualquiera"));
        ana.enviar("/pinturas/2/eliminar", "");
        assertThat(base.queryForObject("select titulo from pinturas where id = 2", String.class)).isEqualTo(antes);
    }

    @Test
    void losCamposOcultosNoCambianDatosInternos() throws Exception {
        Integer usuarios = base.queryForObject("select count(*) from usuarios", Integer.class);
        String correoDemo = base.queryForObject("select correo from usuarios where id = 1", String.class);
        Visitante intrusa = new Visitante();
        intrusa.registrar("Intrusa", UUID.randomUUID() + "@ejemplo.cl", "&id=1");
        assertThat(base.queryForObject("select correo from usuarios where id = 1", String.class)).isEqualTo(correoDemo);
        assertThat(base.queryForObject("select count(*) from usuarios", Integer.class)).isEqualTo(usuarios + 1);

        String titulo = "Obra " + UUID.randomUUID();
        ana.publicar(titulo, "Una descripción cualquiera", "&id=1&creador.id=1&correo=otra@ejemplo.cl&password=cambiada&usuario.password=x");
        assertThat(numeroDe(titulo)).isNotEqualTo(1L);
        assertThat(base.queryForObject("select count(*) from usuarios where correo = 'otra@ejemplo.cl' or password in ('cambiada', 'x')",
                Integer.class)).isZero();
        assertThat(base.queryForObject("select creador_id from pinturas where titulo = ?", Long.class, titulo)).isNotEqualTo(1L);
    }

    @Test
    void unEnvioSinSelloSeRechaza() throws Exception {
        Integer antes = base.queryForObject("select count(*) from compras", Integer.class);
        HttpResponse<String> r = ana.pedir(HttpRequest.newBuilder(uri("/pinturas/1/comprar"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.noBody()).build());
        assertThat(destino(r)).contains("/login?vencida");
        assertThat(base.queryForObject("select count(*) from compras", Integer.class)).isEqualTo(antes);
    }

    @Test
    void comprarDescuentaUnaCopiaYNoBajaDeCero() throws Exception {
        String titulo = "Última copia " + UUID.randomUUID();
        ana.publicar(titulo, "Una descripción cualquiera", "");
        Long numero = numeroDe(titulo);
        base.update("update pinturas set cantidad = 1 where id = ?", numero);
        assertThat(destino(ana.enviar("/pinturas/" + numero + "/comprar", ""))).endsWith("/compras");
        assertThat(ana.ver("/compras").body()).contains("copia");
        assertThat(destino(ana.enviar("/pinturas/" + numero + "/comprar", ""))).endsWith("/pinturas/" + numero);
        assertThat(base.queryForObject("select cantidad from pinturas where id = ?", Integer.class, numero)).isZero();
        ana.enviar("/pinturas/" + numero + "/eliminar", "");
        assertThat(numeroDe(titulo)).isEqualTo(numero);
    }

    @Test
    void laAutoraRetiraSuObra() throws Exception {
        String titulo = "De paso " + UUID.randomUUID();
        ana.publicar(titulo, "Una descripción cualquiera", "");
        ana.enviar("/pinturas/" + numeroDe(titulo) + "/eliminar", "");
        assertThat(base.queryForObject("select count(*) from pinturas where titulo = ?", Integer.class, titulo)).isZero();
    }

    @Test
    void soloSeAceptanImagenesDeWikimedia() throws Exception {
        HttpResponse<String> r = ana.enviar("/pinturas/nueva",
                obra("Imagen ajena", "Una descripción cualquiera").replace(codificar(IMAGEN), codificar("https://ejemplo.com/foto.jpg")));
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.body()).contains("Usa una imagen de Wikimedia Commons");
    }

    @Test
    void editarUnaObraInexistenteNoRompeLaPagina() throws Exception {
        assertThat(destino(ana.enviar("/pinturas/999999/editar", obra("Nada", "Una descripción cualquiera")))).endsWith("/pinturas");
        assertThat(ana.ver("/no-existe").statusCode()).isEqualTo(404);
    }

    @Test
    void laSesionSeRenuevaAlEntrar() throws Exception {
        Visitante demo = new Visitante();
        demo.ver("/login");
        String antes = demo.sesion();
        demo.entrar("demo@evelyntec.com", "demo12345");
        assertThat(demo.sesion()).isNotEqualTo(antes);
    }

    @Test
    void salirCierraLaSesion() throws Exception {
        assertThat(destino(ana.enviar("/logout", ""))).contains("/login?salida");
        assertThat(ana.ver("/pinturas").statusCode()).isEqualTo(302);
    }

    @Test
    void variosIntentosFallidosObliganAEsperar() throws Exception {
        String conexion = "203.0.113.7";
        Visitante apurada = new Visitante(conexion);
        for (int i = 0; i < 15; i++) {
            assertThat(destino(apurada.entrar("demo@evelyntec.com", "equivocada"))).contains("/login?error");
        }
        assertThat(destino(apurada.entrar("demo@evelyntec.com", "demo12345"))).contains("/login?espera");
        assertThat(destino(new Visitante("198.51.100.4").entrar("demo@evelyntec.com", "demo12345"))).endsWith("/pinturas");
    }

    @Test
    void lasCabecerasProtegenCadaPagina() throws Exception {
        HttpResponse<String> r = new Visitante().ver("/login");
        assertThat(r.headers().firstValue("Content-Security-Policy").orElse("")).contains("default-src 'none'").contains("frame-ancestors 'none'");
        assertThat(r.headers().firstValue("X-Frame-Options")).contains("DENY");
        assertThat(r.headers().firstValue("X-Content-Type-Options")).contains("nosniff");
        assertThat(r.headers().firstValue("Set-Cookie").orElse("")).contains("HttpOnly").contains("SameSite=Lax");
    }

    private Long numeroDe(String titulo) {
        return base.queryForObject("select id from pinturas where titulo = ?", Long.class, titulo);
    }

    private Visitante visitanteRegistrada(String nombre) throws Exception {
        Visitante visitante = new Visitante();
        assertThat(destino(visitante.registrar(nombre, UUID.randomUUID() + "@ejemplo.cl", ""))).endsWith("/pinturas");
        return visitante;
    }

    private URI uri(String ruta) {
        return URI.create("http://localhost:" + puerto + ruta);
    }

    private static String destino(HttpResponse<String> r) {
        return r.headers().firstValue("Location").orElse("sin redirección: " + r.statusCode());
    }

    private static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }

    private static String obra(String titulo, String descripcion) {
        return "titulo=" + codificar(titulo) + "&anio=1888&descripcion=" + codificar(descripcion)
                + "&urlImagen=" + codificar(IMAGEN) + "&cantidad=3&precio=1500.50";
    }

    private class Visitante {

        private final CookieManager galletas = new CookieManager();
        private final HttpClient cliente = HttpClient.newBuilder().cookieHandler(galletas).build();
        private final String conexion;

        Visitante() {
            this("192.0.2.10");
        }

        Visitante(String conexion) {
            this.conexion = conexion;
        }

        HttpResponse<String> pedir(HttpRequest peticion) throws Exception {
            HttpRequest conOrigen = HttpRequest.newBuilder(peticion, (n, v) -> true).header("X-Forwarded-For", conexion).build();
            return cliente.send(conOrigen, HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> ver(String ruta) throws Exception {
            return pedir(HttpRequest.newBuilder(uri(ruta)).build());
        }

        HttpResponse<String> enviar(String ruta, String datos) throws Exception {
            String formulario = ruta.equals("/registro") || ruta.equals("/login") ? ruta : "/pinturas/nueva";
            Matcher sello = CSRF.matcher(ver(formulario).body());
            assertThat(sello.find()).as("sello en " + formulario).isTrue();
            return pedir(HttpRequest.newBuilder(uri(ruta))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + codificar(sello.group(1)) + "&" + datos)).build());
        }

        HttpResponse<String> registrar(String nombre, String correo, String extra) throws Exception {
            return enviar("/registro", "nombre=" + nombre + "&apellido=Prueba&correo=" + codificar(correo)
                    + "&password=pintura123&confirmarPassword=pintura123" + extra);
        }

        HttpResponse<String> entrar(String correo, String password) throws Exception {
            return enviar("/login", "correo=" + codificar(correo) + "&password=" + codificar(password));
        }

        HttpResponse<String> publicar(String titulo, String descripcion, String extra) throws Exception {
            return enviar("/pinturas/nueva", obra(titulo, descripcion) + extra);
        }

        String sesion() {
            return galletas.getCookieStore().getCookies().stream()
                    .filter(g -> g.getName().equals("JSESSIONID")).findFirst().orElseThrow().getValue();
        }
    }
}
