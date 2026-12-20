<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title>Главная — MiniBank</title>
</head>
<body>

    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main>
        <h1>Главная</h1>

        <div class="dashboard">

            <div class="dashboard-card">
                <span>Количество клиентов</span>

                <strong>
                    <c:out value="${userCount}"/>
                </strong>

                <a href="<c:url value='/users'/>">
                    Перейти к клиентам
                </a>
            </div>

            <div class="dashboard-card">
                <span>Банковские счета</span>

                <strong>
                    <c:out value="${accountCount}"/>
                </strong>

                <a href="<c:url value='/accounts'/>">
                    Перейти к счетам
                </a>
            </div>

        </div>

    </main>

</body>
</html>