<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%-- Default error page, for statuses without a page of their own --%>
<t:layout title="Error">
    <div class="container section">
        <h1>Error <c:out value="${pageContext.errorData.statusCode}"/></h1>
        <p>The request could not be processed.</p>
        <p><a class="button" href="<c:url value='/home'/>">Go to the home page</a></p>
    </div>
</t:layout>
