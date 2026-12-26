<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of LoginServlet. Model: errors.login --%>
<t:layout title="Log in">
    <h1>Log in</h1>
    <form class="card form" method="post" action="<c:url value='/login'/>">
        <c:if test="${not empty errors.login}">
            <p class="message message--error" role="alert"><c:out value="${errors.login}"/></p>
        </c:if>
        <input type="hidden" name="next" value="<c:out value='${param.next}'/>">
        <t:field name="email" label="Email" type="email" value="${param.email}" required="true"/>
        <t:field name="password" label="Password" type="password" required="true"/>
        <button>Log in</button>
    </form>
</t:layout>
