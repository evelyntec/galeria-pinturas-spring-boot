<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<header class="cartel">
    <a href="/pinturas" class="logo">Galería <span>de pinturas</span></a>
    <nav aria-label="Principal">
        <a href="/pinturas">La sala</a>
        <a href="/compras">Mi colección</a>
        <a href="/pinturas/nueva">Colgar una obra</a>
        <form action="/logout" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <button type="submit" class="enlace">Salir</button>
        </form>
    </nav>
</header>
