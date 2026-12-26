<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Obra no encontrada · Galería de pinturas</title>
    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="/css/estilos.css">
</head>
<body class="sala">
    <a class="saltar" href="#contenido">Saltar al contenido</a>
    <jsp:include page="fragmentos/entrada.jsp"/>
    <main id="contenido">
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <div class="vacio">
            <h1>Este clavo no sostiene ningún cuadro</h1>
            <p>La página que buscas no existe o tuvo un problema.</p>
            <a class="boton" href="/">Volver a la entrada</a>
        </div>
    </main>
    <jsp:include page="fragmentos/pie.jsp"/>
</body>
</html>
