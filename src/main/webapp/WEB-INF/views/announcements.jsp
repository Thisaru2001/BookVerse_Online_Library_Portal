<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AnnouncementServlet. Model: announcements --%>
<t:layout title="Announcements">
    <h1>Announcements</h1>
    <c:forEach var="announcement" items="${announcements}">
        <article class="card">
            <h2><c:out value="${announcement.title}"/></h2>
            <p>${announcement.publishedAt.toLocalDate()}</p>
            <p><c:out value="${announcement.content}"/></p>
        </article>
    </c:forEach>
</t:layout>
