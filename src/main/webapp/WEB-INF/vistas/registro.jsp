<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Crear cuenta · Galería de pinturas</title>
    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="/css/estilos.css">
</head>
<body class="sala">
    <a class="saltar" href="#contenido">Saltar al contenido</a>
    <jsp:include page="fragmentos/entrada.jsp"/>
    <main id="contenido">
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <section class="hoja">
            <h1>Crear cuenta</h1>
            <c:if test="${demo}"><p class="entrada-libre">Es una demo: usa un correo inventado y una contraseña que no ocupes en otro sitio.</p></c:if>
            <form:form action="/registro" method="post" modelAttribute="registro">
            <form:errors cssClass="error" element="p"/>
            <label for="nombre">Nombre</label>
            <form:input path="nombre" id="nombre" maxlength="60"/>
            <form:errors path="nombre" cssClass="error" element="p"/>
            <label for="apellido">Apellido</label>
            <form:input path="apellido" id="apellido" maxlength="60"/>
            <form:errors path="apellido" cssClass="error" element="p"/>
            <label for="correo">Correo</label>
            <form:input path="correo" id="correo" type="email" maxlength="120" autocomplete="username"/>
            <form:errors path="correo" cssClass="error" element="p"/>
            <label for="password">Contraseña</label>
            <p class="ayuda">Entre 8 y 64 caracteres.</p>
            <form:password path="password" id="password" maxlength="64" autocomplete="new-password"/>
            <form:errors path="password" cssClass="error" element="p"/>
            <label for="confirmarPassword">Repite la contraseña</label>
            <form:password path="confirmarPassword" id="confirmarPassword" maxlength="64" autocomplete="new-password"/>
            <form:errors path="confirmarPassword" cssClass="error" element="p"/>
            <button type="submit" class="boton">Crear cuenta y entrar</button>
            </form:form>
        </section>
    </main>
    <jsp:include page="fragmentos/pie.jsp"/>
</body>
</html>
