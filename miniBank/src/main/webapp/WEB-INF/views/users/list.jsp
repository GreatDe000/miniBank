<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
    <title>Клиенты — MiniBank</title>
</head>
<body>

    <%@ include file="/WEB-INF/views/fragments/header.jspf" %>

    <main>

        <h1>Клиенты</h1>

        <a class="button" href="<c:url value='/users/new'/>">
            Добавить клиента
        </a>

        <form method="get" action="<c:url value='/users'/>">

            <input type="text"
                   name="query"
                   value="<c:out value='${query}'/>"
                   placeholder="ID или номер телефона">

            <button type="submit">Найти</button>

            <a href="<c:url value='/users'/>">Сбросить</a>

        </form>

        <c:if test="${not empty error}">
            <p class="error">
                <c:out value="${error}"/>
            </p>
        </c:if>

        <c:choose>

            <c:when test="${empty users}">
                <p>Клиенты не найдены.</p>
            </c:when>

            <c:otherwise>

                <table>

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>ФИО</th>
                            <th>Телефон</th>
                            <th>Действия</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:forEach var="user" items="${users}">

                            <tr>
                                <td><c:out value="${user.id}"/></td>
                                <td><c:out value="${user.fullName}"/></td>
                                <td><c:out value="${user.phoneNumber}"/></td>

                                <td>

                                    <c:url var="editUrl" value="/users/edit">
                                        <c:param name="id" value="${user.id}"/>
                                    </c:url>

                                    <a href="${editUrl}">Редактировать</a>

                                    <c:url var="accountsUrl" value="/accounts">
                                        <c:param name="userId" value="${user.id}"/>
                                    </c:url>

                                    <a href="${accountsUrl}">Счета клиента</a>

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