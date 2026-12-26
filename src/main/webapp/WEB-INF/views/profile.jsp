<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of ProfileServlet. Model: member, errors --%>
<t:layout title="Profile" sidebar="true">
    <t:pageHeader title="Profile"/>
    <div class="split">
        <form class="card form" method="post" action="<c:url value='/profile'/>" data-validate>
            <t:csrf/>
            <h2>Your details</h2>
            <dl class="details">
                <dt>Email</dt><dd><c:out value="${member.email}"/></dd>
                <dt>Account</dt><dd>${bv:label(member.role)} since ${bv:date(member.createdAt)}</dd>
            </dl>
            <p class="field__hint">You log in with this email address. It cannot be changed online.</p>
            <t:field name="fullName" label="Full name" value="${member.fullName}" required="true" maxlength="100" autocomplete="name"/>
            <t:field name="phone" label="Phone" type="tel" value="${member.phone}" maxlength="21" autocomplete="tel"/>
            <t:field name="address" label="Address" value="${member.address}" maxlength="255" autocomplete="street-address"/>
            <button class="button" name="action" value="update">Save details</button>
        </form>
        <form class="card form" method="post" action="<c:url value='/profile'/>" data-validate>
            <t:csrf/>
            <h2>Change password</h2>
            <t:field name="currentPassword" label="Current password" type="password" required="true" autocomplete="current-password"/>
            <t:field name="password" label="New password" type="password" required="true" minlength="8" hint="At least 8 characters" autocomplete="new-password"/>
            <t:field name="confirmPassword" label="Repeated password" type="password" required="true" matches="password" autocomplete="new-password"/>
            <button class="button" name="action" value="password">Change password</button>
        </form>
    </div>
</t:layout>
