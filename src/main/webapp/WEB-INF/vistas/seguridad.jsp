<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Cómo se protege esta galería</title>
    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="/css/estilos.css">
</head>
<body class="sala">
    <a class="saltar" href="#contenido">Saltar al contenido</a>
    <jsp:include page="fragmentos/entrada.jsp"/>
    <main id="contenido">
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <section class="hoja hoja--ancha">
            <h1>Cómo se protege esta galería</h1>
            <p>Un museo cuida sus obras con vitrinas, guardias y registros. Esta aplicación hace lo mismo con el código.</p>
            <div class="vitrinas">
                <div>
                    <h2>La vitrina</h2>
                    <p>Lo que escribe una persona se muestra siempre como texto, nunca como código.</p>
                    <p class="prueba">Pruébalo: publica una obra con <code>&lt;b&gt;negrita&lt;/b&gt;</code> en el título.</p>
                </div>
                <div>
                    <h2>El guardia de sala</h2>
                    <p>Solo quien publicó una obra puede editarla o retirarla. Se comprueba en el servidor, al abrir la ficha y al guardarla.</p>
                    <p class="prueba">Pruébalo: crea una cuenta y abre <code>/pinturas/1/editar</code>.</p>
                </div>
                <div>
                    <h2>El libro de visitas</h2>
                    <p>Los formularios aceptan solo sus propios campos. Nadie puede cambiar un número interno agregando datos ocultos.</p>
                </div>
                <div>
                    <h2>El sello</h2>
                    <p>Cada formulario lleva un código único por sesión. Un envío preparado desde otro sitio se rechaza.</p>
                </div>
                <div>
                    <h2>La puerta giratoria</h2>
                    <p>Tras varios intentos fallidos de ingreso, la conexión debe esperar unos minutos.</p>
                </div>
                <div>
                    <h2>La caja fuerte</h2>
                    <p>Las contraseñas se guardan cifradas con BCrypt. Ni la administradora puede leerlas.</p>
                </div>
            </div>
            <a class="boton" href="/">Ir a la galería</a>
        </section>
    </main>
    <jsp:include page="fragmentos/pie.jsp"/>
</body>
</html>
