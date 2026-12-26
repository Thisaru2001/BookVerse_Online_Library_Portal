<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<t:layout title="Page not found">
    <section class="card">
        <h1>404 &ndash; Page not found</h1>
        <p>There is no page at <code><c:out value="${pageContext.errorData.requestURI}"/></code>.</p>
        <p><a href="<c:url value='/home'/>">Back to the home page</a></p>
    </section>
</t:layout>
