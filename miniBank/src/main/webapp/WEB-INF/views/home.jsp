<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>MiniBank</title>
</head>
<body>

    <h1>MiniBank</h1>

    <h2>Главная страница</h2>

    <p>Количество клиентов:
        <c:out value="${userCount}"/>
    </p>

    <p>Количество банковских счетов:
        <c:out value="${accountCount}"/>
    </p>

    <p>
        <a href="<c:url value='/users'/>">Управление клиентами</a>
    </p>

    <p>
        <a href="<c:url value='/accounts'/>">
            Управление банковскими счетами
        </a>
    </p>

    <p>
        <a href="<c:url value='/operations'/>">
            Денежные операции
        </a>
    </p>

    <p>
        <a href="<c:url value='/transactions'/>">
            История операций
        </a>
    </p>

</body>
</html>