<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_CL"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>La sala · Galería de pinturas</title>
    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="/css/estilos.css">
</head>
<body class="sala">
    <a class="saltar" href="#contenido">Saltar al contenido</a>
    <jsp:include page="fragmentos/menu.jsp"/>
    <main id="contenido">
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <div class="titular">
            <h1>La sala</h1>
            <p>Hola, <c:out value="${usuario.nombre}"/>. Recorre las obras, compra una copia o cuelga la tuya.</p>
        </div>
        <ul class="muro">
            <c:forEach var="pintura" items="${pinturas}">
            <li class="obra">
                <a class="marco" href="/pinturas/${pintura.id}" tabindex="-1" aria-hidden="true">
                    <img src="<c:out value='${pintura.urlImagen}'/>" alt="" loading="lazy">
                </a>
                <div class="ficha">
                    <h2><a href="/pinturas/${pintura.id}"><c:out value="${pintura.titulo}"/></a></h2>
                    <p class="ficha__anio">${pintura.anio}</p>
                    <p class="ficha__quien">Publicada por <c:out value="${pintura.creador.nombre} ${pintura.creador.apellido}"/></p>
                    <p class="ficha__precio">
                        <c:choose>
                            <c:when test="${pintura.cantidad > 0}">$ <fmt:formatNumber value="${pintura.precio}" maxFractionDigits="2"/></c:when>
                            <c:otherwise><span class="punto" aria-hidden="true"></span>Agotada</c:otherwise>
                        </c:choose>
                    </p>
                    <c:if test="${pintura.creador.id == usuario.id}">
                        <a class="ficha__editar" href="/pinturas/${pintura.id}/editar">Editar ficha<span class="oculto"> de <c:out value="${pintura.titulo}"/></span></a>
                    </c:if>
                </div>
            </li>
            </c:forEach>
        </ul>
    </main>
    <jsp:include page="fragmentos/pie.jsp"/>
</body>
</html>
