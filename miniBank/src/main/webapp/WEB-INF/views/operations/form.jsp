<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Денежные операции — MiniBank</title>
</head>
<body>

    <h1>Денежные операции</h1>

    <a href="<c:url value='/home'/>">Главная</a>
    <a href="<c:url value='/accounts'/>">Банковские счета</a>
    <a href="<c:url value='/transactions'/>">История операций</a>

    <c:if test="${not empty message}">
        <p style="color: green">
            <c:out value="${message}"/>
        </p>
    </c:if>

    <c:if test="${not empty error}">
        <p style="color: red">
            <c:out value="${error}"/>
        </p>
    </c:if>

    <c:choose>

        <c:when test="${empty accounts}">

            <p>Нет активных банковских счетов.</p>

            <a href="<c:url value='/accounts/new'/>">
                Открыть счёт
            </a>

        </c:when>

        <c:otherwise>

            <h2>Пополнение и снятие</h2>

            <form method="post"
                  action="<c:url value='/operations'/>">

                <p>
                    <label>Банковский счёт:</label>

                    <select name="accountId" required>

                        <option value="">Выберите счёт</option>

                        <c:forEach var="account" items="${accounts}">
                            <option value="${account.id}">
                                <c:out value="${account.accountNumber}"/>
                                —
                                <c:out value="${account.balance}"/> ₽
                            </option>
                        </c:forEach>

                    </select>
                </p>

                <p>
                    <label>Сумма:</label>

                    <input type="number"
                           name="amount"
                           min="0.01"
                           step="0.01"
                           required>
                </p>

                <button type="submit"
                        name="action"
                        value="deposit">
                    Пополнить
                </button>

                <button type="submit"
                        name="action"
                        value="withdraw">
                    Снять
                </button>

            </form>

            <hr>

            <h2>Перевод между счетами</h2>

            <c:choose>

                <c:when test="${accounts.size() lt 2}">
                    <p>Для перевода необходимы два активных счёта.</p>
                </c:when>

                <c:otherwise>

                    <form method="post"
                          action="<c:url value='/operations'/>">

                        <input type="hidden"
                               name="action"
                               value="transfer">

                        <p>
                            <label>Счёт отправителя:</label>

                            <select name="fromAccountId" required>

                                <option value="">Выберите счёт</option>

                                <c:forEach var="account" items="${accounts}">
                                    <option value="${account.id}">
                                        <c:out value="${account.accountNumber}"/>
                                        —
                                        <c:out value="${account.balance}"/> ₽
                                    </option>
                                </c:forEach>

                            </select>
                        </p>

                        <p>
                            <label>Счёт получателя:</label>

                            <select name="toAccountId" required>

                                <option value="">Выберите счёт</option>

                                <c:forEach var="account" items="${accounts}">
                                    <option value="${account.id}">
                                        <c:out value="${account.accountNumber}"/>
                                        —
                                        <c:out value="${account.balance}"/> ₽
                                    </option>
                                </c:forEach>

                            </select>
                        </p>

                        <p>
                            <label>Сумма перевода:</label>

                            <input type="number"
                                   name="amount"
                                   min="0.01"
                                   step="0.01"
                                   required>
                        </p>

                        <button type="submit">Перевести</button>

                    </form>

                </c:otherwise>

            </c:choose>

        </c:otherwise>

    </c:choose>

</body>
</html>