<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminAnnouncementServlet. Model: announcements --%>
<t:layout title="Manage announcements">
    <h1>Manage announcements</h1>
    <p><a href="<c:url value='/admin/announcements?action=new'/>">Write an announcement</a></p>
    <table>
        <thead><tr><th>Title</th><th>Category</th><th>Published</th><th>Visible</th><th>Actions</th></tr></thead>
        <tbody>
            <c:forEach var="announcement" items="${announcements}">
                <tr>
                    <td><c:out value="${announcement.title}"/></td>
                    <td>${announcement.category}</td>
                    <td>${announcement.publishedAt.toLocalDate()}</td>
                    <td>${announcement.active ? 'Yes' : 'No'}</td>
                    <td>
                        <a href="<c:url value='/admin/announcements?action=edit&amp;id=${announcement.id}'/>">Edit</a>
                        <form method="post" action="<c:url value='/admin/announcements'/>">
                            <input type="hidden" name="id" value="${announcement.id}">
                            <button name="action" value="delete">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
