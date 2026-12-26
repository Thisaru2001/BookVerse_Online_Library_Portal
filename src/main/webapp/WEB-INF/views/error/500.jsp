<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<%-- Exception details go to the server log only, never to the visitor --%>
<t:layout title="Server error">
    <section class="card">
        <h1>500 &ndash; Something went wrong</h1>
        <p>The request could not be completed. Please try again later.</p>
        <p><a href="<c:url value='/home'/>">Back to the home page</a></p>
    </section>
</t:layout>
