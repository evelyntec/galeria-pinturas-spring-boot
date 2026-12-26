<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Entrar · Galería de pinturas</title>
    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="/css/estilos.css">
</head>
<body class="sala">
    <a class="saltar" href="#contenido">Saltar al contenido</a>
    <jsp:include page="fragmentos/entrada.jsp"/>
    <main id="contenido">
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <section class="hoja">
            <h1>Entrar a la galería</h1>
            <c:if test="${demo}">
                <p class="entrada-libre">
                    <strong>Entrada libre.</strong> Usa <code>demo@evelyntec.com</code> con la contraseña <code>demo12345</code>, o crea tu cuenta con datos inventados. Todo se reinicia cada cierto tiempo.
                </p>
            </c:if>
            <c:if test="${param.error != null}"><p class="error" role="alert">El correo o la contraseña no coinciden.</p></c:if>
            <c:if test="${param.espera != null}"><p class="error" role="alert">Hubo muchos intentos desde tu conexión. Espera unos minutos y vuelve a probar.</p></c:if>
            <c:if test="${param.vencida != null}"><p class="error" role="alert">La sesión venció. Entra de nuevo para continuar.</p></c:if>
            <c:if test="${param.salida != null}"><p class="aviso" role="status">Saliste de la galería. Vuelve pronto.</p></c:if>
            <form action="/login" method="post">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <label for="correo">Correo</label>
                <input id="correo" type="email" name="correo" autocomplete="username" maxlength="120" required>
                <label for="password">Contraseña</label>
                <input id="password" type="password" name="password" autocomplete="current-password" maxlength="64" required>
                <button type="submit" class="boton">Entrar</button>
            </form>
        </section>
    </main>
    <jsp:include page="fragmentos/pie.jsp"/>
</body>
</html>
