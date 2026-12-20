<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>

    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>

    <title>Ошибка — MiniBank</title>

</head>
<body>

    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main class="error-page">

        <c:set var="statusCode"
               value="${requestScope['jakarta.servlet.error.status_code']}"/>

        <div class="error-code">
            <c:out value="${statusCode}"/>
        </div>

        <c:choose>

            <c:when test="${statusCode eq 400}">
                <h1>Некорректный запрос</h1>
                <p>Проверьте введённые данные.</p>
            </c:when>

            <c:when test="${statusCode eq 404}">
                <h1>Страница не найдена</h1>
                <p>Запрашиваемая страница отсутствует.</p>
            </c:when>

            <c:otherwise>
                <h1>Внутренняя ошибка сервера</h1>
                <p>Не удалось выполнить операцию.</p>
            </c:otherwise>

        </c:choose>

        <a class="button" href="<c:url value='/home'/>">
            Вернуться на главную
        </a>

    </main>

</body>
</html>