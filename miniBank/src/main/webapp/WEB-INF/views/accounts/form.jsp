<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title>Открытие счёта — MiniBank</title>
</head>
<body>

    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main>

        <h1>Открытие банковского счёта</h1>

        <c:if test="${not empty error}">
            <p class="error">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <c:choose>

            <c:when test="${empty users}">

                <p>Сначала необходимо зарегистрировать клиента.</p>

                <a class="button" href="<c:url value='/users/new'/>">
                    Зарегистрировать клиента
                </a>

            </c:when>

            <c:otherwise>

                <form method="post"
                      action="<c:url value='/accounts/new'/>">

                    <p>

                        <label>Выберите клиента:</label>

                        <select name="userId" required>

                            <option value="">Выберите клиента</option>

                            <c:forEach var="user" items="${users}">

                                <option value="${user.id}"
                                    ${selectedUserId eq user.id.toString()
                                        ? 'selected' : ''}>

                                    <c:out value="${user.fullName}"/>
                                    (ID: <c:out value="${user.id}"/>)

                                </option>

                            </c:forEach>

                        </select>

                    </p>

                    <button type="submit">Открыть счёт</button>

                    <a href="<c:url value='/accounts'/>">Отмена</a>

                </form>

            </c:otherwise>

        </c:choose>

    </main>

</body>
</html>