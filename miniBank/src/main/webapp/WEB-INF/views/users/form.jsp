<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title>Данные клиента — MiniBank</title>
</head>
<body>

    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main>

        <c:choose>

            <c:when test="${editing}">
                <h1>Редактирование клиента</h1>
                <c:url var="formUrl" value="/users/edit"/>
            </c:when>

            <c:otherwise>
                <h1>Регистрация клиента</h1>
                <c:url var="formUrl" value="/users/new"/>
            </c:otherwise>

        </c:choose>

        <c:if test="${not empty error}">
            <p class="error">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <form method="post" action="${formUrl}">

            <c:if test="${editing}">

                <input type="hidden"
                       name="id"
                       value="<c:out value='${id}'/>">

            </c:if>

            <p>
                <label>
                    ФИО:<br>

                    <input type="text"
                           name="fullName"
                           value="<c:out value='${fullName}'/>"
                           required>
                </label>
            </p>

            <p>
                <label>
                    Номер телефона:<br>

                    <input type="tel"
                           name="phoneNumber"
                           value="<c:out value='${phoneNumber}'/>"
                           placeholder="+79991234567"
                           required>
                </label>
            </p>

            <button type="submit">Сохранить</button>

            <a href="<c:url value='/users'/>">Отмена</a>

        </form>

    </main>

</body>
</html>