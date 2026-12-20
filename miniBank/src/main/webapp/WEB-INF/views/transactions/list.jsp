<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title>История операций — MiniBank</title>
</head>
<body>

    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main>

        <h1>История операций</h1>

        <form method="get" action="<c:url value='/transactions'/>">

            <p>
                <label>Банковский счёт:</label>

                <select name="accountId">

                    <option value="">Все счета</option>

                    <c:forEach var="account" items="${accounts}">

                        <option value="${account.id}"
                            ${selectedAccountId eq account.id.toString()
                                ? 'selected' : ''}>

                            <c:out value="${account.accountNumber}"/>

                        </option>

                    </c:forEach>

                </select>
            </p>

            <p>
                <label>Тип операции:</label>

                <select name="type">

                    <option value="">Все операции</option>

                    <option value="DEPOSIT"
                        ${selectedType eq 'DEPOSIT' ? 'selected' : ''}>
                        Пополнение
                    </option>

                    <option value="WITHDRAWAL"
                        ${selectedType eq 'WITHDRAWAL' ? 'selected' : ''}>
                        Снятие
                    </option>

                    <option value="TRANSFER"
                        ${selectedType eq 'TRANSFER' ? 'selected' : ''}>
                        Перевод
                    </option>

                </select>
            </p>

            <p>
                <label>Начальная дата:</label>

                <input type="date"
                       name="startDate"
                       value="<c:out value='${startDate}'/>">
            </p>

            <p>
                <label>Конечная дата:</label>

                <input type="date"
                       name="endDate"
                       value="<c:out value='${endDate}'/>">
            </p>

            <button type="submit">Показать</button>

            <a href="<c:url value='/transactions'/>">Сбросить</a>

        </form>

        <c:if test="${not empty error}">
            <p class="error">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <c:if test="${not empty income and not empty expenses}">

            <h2>Статистика счёта за всё время</h2>

            <div class="dashboard">

                <div class="dashboard-card">

                    <span>Общие поступления</span>

                    <strong>
                        <c:out value="${income}"/> ₽
                    </strong>

                </div>

                <div class="dashboard-card">

                    <span>Общие расходы</span>

                    <strong>
                        <c:out value="${expenses}"/> ₽
                    </strong>

                </div>

            </div>

        </c:if>

        <c:choose>

            <c:when test="${empty transactions}">
                <p>Операции не найдены.</p>
            </c:when>

            <c:otherwise>

                <table>

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Тип операции</th>
                            <th>ID отправителя</th>
                            <th>ID получателя</th>
                            <th>Сумма</th>
                            <th>Дата и время</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="transaction" items="${transactions}">

                            <tr>

                                <td>
                                    <c:out value="${transaction.id}"/>
                                </td>

                                <td>

                                    <c:choose>

                                        <c:when test="${transaction.type eq 'DEPOSIT'}">
                                            Пополнение
                                        </c:when>

                                        <c:when test="${transaction.type eq 'WITHDRAWAL'}">
                                            Снятие
                                        </c:when>

                                        <c:when test="${transaction.type eq 'TRANSFER'}">
                                            Перевод
                                        </c:when>

                                    </c:choose>

                                </td>

                                <td>
                                    <c:out value="${transaction.fromAccountId}"
                                           default="—"/>
                                </td>

                                <td>
                                    <c:out value="${transaction.toAccountId}"
                                           default="—"/>
                                </td>

                                <td>
                                    <c:out value="${transaction.amount}"/> ₽
                                </td>

                                <td>
                                    <c:out value="${dateFormat.format(transaction.createdAt)}"/>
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