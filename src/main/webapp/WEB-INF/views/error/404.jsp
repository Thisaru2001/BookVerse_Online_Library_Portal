<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<t:layout title="Page not found">
    <div class="container section">
        <h1>Page not found</h1>
        <p>There is nothing at <code><c:out value="${pageContext.errorData.requestURI}"/></code> (status 404).</p>
        <p><a class="button" href="<c:url value='/home'/>">Go to the home page</a></p>
    </div>
</t:layout>
