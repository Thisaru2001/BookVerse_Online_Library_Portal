<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminMemberServlet. Model: members --%>
<t:layout title="Manage accounts">
    <h1>Manage accounts</h1>
    <table>
        <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Active</th><th>Action</th></tr></thead>
        <tbody>
            <c:forEach var="member" items="${members}">
                <tr>
                    <td><c:out value="${member.fullName}"/></td>
                    <td><c:out value="${member.email}"/></td>
                    <td>${member.role}</td>
                    <td>${member.active ? 'Yes' : 'No'}</td>
                    <td>
                        <form method="post" action="<c:url value='/admin/members'/>">
                            <input type="hidden" name="memberId" value="${member.id}">
                            <button name="action" value="${member.active ? 'deactivate' : 'activate'}">${member.active ? 'Deactivate' : 'Activate'}</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
