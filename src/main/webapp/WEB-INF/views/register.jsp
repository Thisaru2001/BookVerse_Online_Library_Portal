<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of RegisterServlet. Model: member, errors --%>
<t:layout title="Register">
    <h1>Register</h1>
    <form class="card form" method="post" action="<c:url value='/register'/>">
        <t:field name="fullName" label="Full name" value="${member.fullName}" required="true"/>
        <t:field name="email" label="Email" type="email" value="${member.email}" required="true"/>
        <t:field name="phone" label="Phone (optional)" type="tel" value="${member.phone}"/>
        <t:field name="address" label="Address (optional)" value="${member.address}"/>
        <t:field name="password" label="Password (at least 8 characters)" type="password" required="true"/>
        <t:field name="confirmPassword" label="Repeat password" type="password" required="true"/>
        <button>Create account</button>
    </form>
</t:layout>
