<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Счета — MiniBank</title>
</head>
<body>

    <h1>Банковские счета</h1>

    <a href="<c:url value='/home'/>">Главная</a>
    <a href="<c:url value='/users'/>">Клиенты</a>
    <a href="<c:url value='/accounts/new'/>">Открыть счёт</a>
    <a href="<c:url value='/operations'/>">Денежные операции</a>
    <a href="<c:url value='/transactions'/>">История операций</a>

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
        <p style="color: red">
            <c:out value="${error}"/>
        </p>
    </c:if>

    <c:choose>

        <c:when test="${empty accounts}">

            <p>Банковские счета не найдены.</p>

        </c:when>

        <c:otherwise>

            <table border="1">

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

                            <td>
                                <c:out value="${account.id}"/>
                            </td>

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
                                <c:out value="${account.status}"/>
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

</body>
</html>