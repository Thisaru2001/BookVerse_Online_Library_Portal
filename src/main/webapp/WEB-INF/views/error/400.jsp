<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<t:layout title="Bad request">
    <div class="container section">
        <h1>Bad request</h1>
        <p>The address or the form contains a value that is missing or not valid (status 400). Please go back and check it.</p>
        <p><a class="button" href="<c:url value='/home'/>">Go to the home page</a></p>
    </div>
</t:layout>
