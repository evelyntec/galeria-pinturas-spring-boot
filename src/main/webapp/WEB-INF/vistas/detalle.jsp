<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_CL"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${pintura.titulo}"/> · Galería de pinturas</title>
    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
    <link rel="stylesheet" href="/css/estilos.css">
</head>
<body class="sala">
    <a class="saltar" href="#contenido">Saltar al contenido</a>
    <jsp:include page="fragmentos/menu.jsp"/>
    <main id="contenido">
        <c:if test="${not empty aviso}"><p class="aviso" role="status"><c:out value="${aviso}"/></p></c:if>
        <article class="detalle">
            <div class="marco marco--grande">
                <img src="<c:out value='${pintura.urlImagen}'/>" alt="<c:out value='${pintura.titulo}'/>">
            </div>
            <div class="ficha ficha--grande">
                <h1><c:out value="${pintura.titulo}"/></h1>
                <p class="ficha__anio">${pintura.anio}</p>
                <p class="ficha__texto"><c:out value="${pintura.descripcion}"/></p>
                <dl>
                    <dt>Publicada por</dt><dd><c:out value="${pintura.creador.nombre} ${pintura.creador.apellido}"/></dd>
                    <dt>Precio de la copia</dt><dd>$ <fmt:formatNumber value="${pintura.precio}" maxFractionDigits="2"/></dd>
                    <dt>Copias disponibles</dt><dd>${pintura.cantidad}</dd>
                </dl>
                <c:choose>
                    <c:when test="${pintura.cantidad > 0}">
                        <form action="/pinturas/${pintura.id}/comprar" method="post">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <button type="submit" class="boton">Comprar una copia</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <p class="ficha__precio"><span class="punto" aria-hidden="true"></span>Agotada</p>
                    </c:otherwise>
                </c:choose>
                <c:if test="${pintura.creador.id == usuario.id}">
                    <p><a class="ficha__editar" href="/pinturas/${pintura.id}/editar">Editar ficha</a></p>
                </c:if>
                <c:if test="${not empty compradores}">
                    <h2>Quiénes tienen una copia</h2>
                    <ul class="compradores">
                        <c:forEach var="comprador" items="${compradores}">
                            <li><c:out value="${comprador.nombre} ${comprador.apellido}"/></li>
                        </c:forEach>
                    </ul>
                </c:if>
            </div>
        </article>
    </main>
    <jsp:include page="fragmentos/pie.jsp"/>
</body>
</html>
