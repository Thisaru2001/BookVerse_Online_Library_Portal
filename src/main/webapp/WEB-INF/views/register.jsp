<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of RegisterServlet. Model: member, errors --%>
<t:layout title="Register">
    <div class="container narrow section">
        <t:pageHeader title="Create your account"/>
        <form class="card form" method="post" action="<c:url value='/register'/>" data-validate>
            <t:csrf/>
            <t:field name="fullName" label="Full name" value="${member.fullName}" required="true" maxlength="100" autocomplete="name"/>
            <t:field name="email" label="Email" type="email" value="${member.email}" required="true" maxlength="254" autocomplete="email"/>
            <t:field name="phone" label="Phone" type="tel" value="${member.phone}" autocomplete="tel" maxlength="21"/>
            <t:field name="address" label="Address" value="${member.address}" maxlength="255" autocomplete="street-address"/>
            <t:field name="password" label="Password" type="password" required="true" minlength="8" hint="At least 8 characters" autocomplete="new-password"/>
            <t:field name="confirmPassword" label="Repeated password" type="password" required="true" matches="password" autocomplete="new-password"/>
            <button class="button">Create account</button>
        </form>
        <p>Already registered? <a href="<c:url value='/login'/>">Log in</a></p>
    </div>
</t:layout>
