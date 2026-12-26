<%@ page contentType="text/html; charset=UTF-8" isErrorPage="true" %>
<t:layout title="Access denied">
    <div class="container section">
        <h1>Access denied</h1>
        <c:choose>
            <c:when test="${requestScope.invalidToken}">
                <p>This form could not be verified, so nothing was changed (status 403). Please go back, reload the page and try again. Cookies must be allowed.</p>
            </c:when>
            <c:otherwise><p>Your account does not have access to this page (status 403).</p></c:otherwise>
        </c:choose>
        <p><a class="button" href="<c:url value='/home'/>">Go to the home page</a></p>
    </div>
</t:layout>
