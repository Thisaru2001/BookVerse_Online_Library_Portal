<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%-- Default error page, for statuses without a page of their own --%>
<t:layout title="Error">
    <section class="card">
        <h1>Error <c:out value="${pageContext.errorData.statusCode}"/></h1>
        <p>The request could not be processed.</p>
        <p><a href="<c:url value='/home'/>">Back to the home page</a></p>
    </section>
</t:layout>
