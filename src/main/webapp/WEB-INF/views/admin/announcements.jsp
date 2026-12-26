<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminAnnouncementServlet. Model: announcements --%>
<t:layout title="Manage announcements" sidebar="true">
    <t:pageHeader title="Manage announcements">
        <a class="button" href="<c:url value='/admin/announcements?action=new'/>"><t:icon name="plus"/>Write an announcement</a>
    </t:pageHeader>
    <c:choose>
        <c:when test="${empty announcements}"><t:emptyState title="There are no announcements" icon="megaphone"/></c:when>
        <c:otherwise>
            <table class="card table">
                <thead><tr><th scope="col">Title</th><th scope="col">Category</th><th scope="col">Published</th><th scope="col">Visibility</th><th scope="col">Actions</th></tr></thead>
                <tbody>
                    <c:forEach var="announcement" items="${announcements}">
                        <tr>
                            <td data-label="Title"><c:out value="${announcement.title}"/></td>
                            <td data-label="Category">${bv:label(announcement.category)}</td>
                            <td data-label="Published">${empty announcement.publishedAt ? '&ndash;' : bv:date(announcement.publishedAt)}</td>
                            <td data-label="Visibility"><span class="badge ${announcement.active ? 'badge--ok' : 'badge--neutral'}">${announcement.active ? 'Public' : 'Hidden'}</span></td>
                            <td data-label="Actions">
                                <form class="actions" method="post" action="<c:url value='/admin/announcements'/>">
                                    <t:csrf/>
                                    <a class="button button--secondary button--small" href="<c:url value='/admin/announcements?action=edit&amp;id=${announcement.id}'/>"><t:icon name="edit"/>Edit<span class="visually-hidden"> <c:out value="${announcement.title}"/></span></a>
                                    <input type="hidden" name="id" value="${announcement.id}">
                                    <button class="button button--danger button--small" name="action" value="delete"
                                            data-confirm="Delete the announcement <c:out value='${announcement.title}'/>?"><t:icon name="trash"/>Delete<span class="visually-hidden"> <c:out value="${announcement.title}"/></span></button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</t:layout>
