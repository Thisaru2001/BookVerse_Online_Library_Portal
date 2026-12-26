<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of LoginServlet. Model: errors.login --%>
<t:layout title="Log in">
    <div class="container narrow section">
        <t:pageHeader title="Log in"/>
        <bv:libraryWelcome>Members reserve books and follow their loans here.</bv:libraryWelcome>
        <form class="card form" method="post" action="<c:url value='/login'/>" data-validate>
            <t:csrf/>
            <c:if test="${not empty errors.login}">
                <p class="alert" role="alert"><t:icon name="alert"/><c:out value="${errors.login}"/></p>
            </c:if>
            <input type="hidden" name="next" value="<c:out value='${param.next}'/>">
            <t:field name="email" label="Email" type="email" value="${param.email}" required="true" autocomplete="username"/>
            <t:field name="password" label="Password" type="password" required="true" autocomplete="current-password"/>
            <button class="button"><t:icon name="log-in"/>Log in</button>
        </form>
        <p>New to BookVerse? <a href="<c:url value='/register'/>">Create an account</a></p>
    </div>
</t:layout>
