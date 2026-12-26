<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Editar ficha · Galería de pinturas</title>
    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="/css/estilos.css">
</head>
<body class="sala">
    <a class="saltar" href="#contenido">Saltar al contenido</a>
    <jsp:include page="fragmentos/menu.jsp"/>
    <main id="contenido">
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <section class="hoja">
            <h1>Editar ficha</h1>
            <form:form action="/pinturas/${pintura.id}/editar" method="post" modelAttribute="formulario">
            <form:errors cssClass="error" element="p"/>
            <label for="titulo">Título</label>
            <form:input path="titulo" id="titulo" maxlength="120"/>
            <form:errors path="titulo" cssClass="error" element="p"/>
            <label for="anio">Año</label>
            <form:input path="anio" id="anio" type="number" min="1" max="2100"/>
            <form:errors path="anio" cssClass="error" element="p"/>
            <label for="descripcion">Descripción</label>
            <form:textarea path="descripcion" id="descripcion" rows="4" maxlength="1000"/>
            <form:errors path="descripcion" cssClass="error" element="p"/>
            <label for="urlImagen">Dirección de la imagen</label>
            <p class="ayuda">Elige una obra en <a href="https://commons.wikimedia.org/wiki/Category:Google_Art_Project" target="_blank" rel="noopener">Wikimedia Commons</a> y copia la dirección de la imagen. Empieza con https://upload.wikimedia.org/</p>
            <form:input path="urlImagen" id="urlImagen" type="url" maxlength="600"/>
            <form:errors path="urlImagen" cssClass="error" element="p"/>
            <div class="pareja">
                <div>
            <label for="cantidad">Copias</label>
            <form:input path="cantidad" id="cantidad" type="number" min="1" max="9999"/>
            <form:errors path="cantidad" cssClass="error" element="p"/>
                </div>
                <div>
            <label for="precio">Precio</label>
            <form:input path="precio" id="precio" type="number" min="0.01" max="99999999" step="0.01"/>
            <form:errors path="precio" cssClass="error" element="p"/>
                </div>
            </div>
            <button type="submit" class="boton">Guardar cambios</button>
            </form:form>
            <form class="retirar" action="/pinturas/${pintura.id}/eliminar" method="post">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button type="submit" class="boton boton--retirar">Retirar de la sala</button>
            </form>
        </section>
    </main>
    <jsp:include page="fragmentos/pie.jsp"/>
</body>
</html>
