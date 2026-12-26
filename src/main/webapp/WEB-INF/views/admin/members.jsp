<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminMemberServlet. Model: members --%>
<t:layout title="Manage members" sidebar="true">
    <t:pageHeader title="Manage members" lead="A deactivated member cannot log in or borrow books. Loans and history are kept."/>
    <table class="card table">
        <thead><tr><th scope="col">Name</th><th scope="col">Email</th><th scope="col">Phone</th><th scope="col">Role</th><th scope="col">Since</th><th scope="col">Account</th><th scope="col">Action</th></tr></thead>
        <tbody>
            <c:forEach var="member" items="${members}">
                <tr>
                    <td data-label="Name"><c:out value="${member.fullName}"/></td>
                    <td data-label="Email"><c:out value="${member.email}"/></td>
                    <td data-label="Phone"><c:out value="${member.phone}" default="&ndash;" escapeXml="${not empty member.phone}"/></td>
                    <td data-label="Role">${bv:label(member.role)}</td>
                    <td data-label="Since">${bv:date(member.createdAt)}</td>
                    <td data-label="Account"><span class="badge ${member.active ? 'badge--ok' : 'badge--neutral'}">${member.active ? 'Active' : 'Deactivated'}</span></td>
                    <td data-label="Action">
                        <c:choose>
                            <c:when test="${member.id == sessionScope.currentUser.id}"><span class="muted">Your own account</span></c:when>
                            <c:otherwise>
                                <form method="post" action="<c:url value='/admin/members'/>">
                                    <t:csrf/>
                                    <input type="hidden" name="memberId" value="${member.id}">
                                    <c:choose>
                                        <c:when test="${member.active}">
                                            <button class="button button--danger button--small" name="action" value="deactivate"
                                                    data-confirm="Deactivate the account of <c:out value='${member.fullName}'/>?">Deactivate<span class="visually-hidden"> <c:out value="${member.fullName}"/></span></button>
                                        </c:when>
                                        <c:otherwise>
                                            <button class="button button--secondary button--small" name="action" value="activate">Activate<span class="visually-hidden"> <c:out value="${member.fullName}"/></span></button>
                                        </c:otherwise>
                                    </c:choose>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
