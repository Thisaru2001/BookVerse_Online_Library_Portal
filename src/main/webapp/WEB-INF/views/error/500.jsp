<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%-- Exception details go to the server log only, never to the visitor --%>
<t:layout title="Server error">
    <div class="container section">
        <h1>Something went wrong</h1>
        <p>The request could not be completed (status 500). Please try again later.</p>
        <c:if test="${not empty requestScope.requestId}"><p class="muted">Reference for the library: <code><c:out value="${requestScope.requestId}"/></code></p></c:if>
        <p><a class="button" href="<c:url value='/home'/>">Go to the home page</a></p>
    </div>
</t:layout>
