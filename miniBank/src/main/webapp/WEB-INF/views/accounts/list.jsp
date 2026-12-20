<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title>Счета — MiniBank</title>
</head>
<body>

    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main>

        <h1>Банковские счета</h1>

        <a class="button" href="<c:url value='/accounts/new'/>">
            Открыть счёт
        </a>

        <form method="get" action="<c:url value='/accounts'/>">

            <label>Клиент:</label>

            <select name="userId">

                <option value="">Все клиенты</option>

                <c:forEach var="user" items="${users}">

                    <option value="${user.id}"
                        ${selectedUserId eq user.id.toString()
                            ? 'selected' : ''}>

                        <c:out value="${user.fullName}"/>
                        (ID: <c:out value="${user.id}"/>)

                    </option>

                </c:forEach>

            </select>

            <button type="submit">Показать</button>

            <a href="<c:url value='/accounts'/>">Сбросить</a>

        </form>

        <c:if test="${not empty error}">
            <p class="error">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <c:choose>

            <c:when test="${empty accounts}">
                <p>Банковские счета не найдены.</p>
            </c:when>

            <c:otherwise>

                <table>

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Номер счёта</th>
                            <th>ID клиента</th>
                            <th>Баланс</th>
                            <th>Статус</th>
                            <th>Действия</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="account" items="${accounts}">

                            <tr>

                                <td><c:out value="${account.id}"/></td>

                                <td>
                                    <c:out value="${account.accountNumber}"/>
                                </td>

                                <td>
                                    <c:out value="${account.userId}"/>
                                </td>

                                <td>
                                    <c:out value="${account.balance}"/> ₽
                                </td>

                                <td>

                                    <c:choose>

                                        <c:when test="${account.status eq 'ACTIVE'}">
                                            Активен
                                        </c:when>

                                        <c:when test="${account.status eq 'BLOCKED'}">
                                            Заблокирован
                                        </c:when>

                                        <c:when test="${account.status eq 'CLOSED'}">
                                            Закрыт
                                        </c:when>

                                    </c:choose>

                                </td>

                                <td>

                                    <c:url var="historyUrl" value="/transactions">
                                        <c:param name="accountId"
                                                 value="${account.id}"/>
                                    </c:url>

                                    <a href="${historyUrl}">История</a>

                                    <c:if test="${account.status ne 'CLOSED'}">

                                        <form method="post"
                                              action="<c:url value='/accounts'/>">

                                            <input type="hidden"
                                                   name="id"
                                                   value="${account.id}">

                                            <input type="hidden"
                                                   name="userId"
                                                   value="<c:out value='${selectedUserId}'/>">

                                            <c:if test="${account.status eq 'ACTIVE'}">

                                                <button type="submit"
                                                        name="action"
                                                        value="block">
                                                    Заблокировать
                                                </button>

                                            </c:if>

                                            <c:if test="${account.status eq 'BLOCKED'}">

                                                <button type="submit"
                                                        name="action"
                                                        value="unblock">
                                                    Разблокировать
                                                </button>

                                            </c:if>

                                            <button type="submit"
                                                    name="action"
                                                    value="close">
                                                Закрыть
                                            </button>

                                        </form>

                                    </c:if>

                                </td>

                            </tr>

                        </c:forEach>

                    </tbody>

                </table>

            </c:otherwise>

        </c:choose>

    </main>

</body>
</html>