<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AnnouncementServlet. Model: announcements. Public; logged-in users also see their menu --%>
<t:layout title="Announcements" sidebar="true">
    <div class="${empty sessionScope.currentUser ? 'container section' : ''}">
        <t:pageHeader title="Announcements"/>
        <c:choose>
            <c:when test="${empty announcements}"><t:emptyState title="There are no announcements" icon="megaphone"/></c:when>
            <c:otherwise>
                <h2 class="visually-hidden">Latest first</h2>
                <div class="card-grid">
                    <c:forEach var="announcement" items="${announcements}"><t:announcementCard announcement="${announcement}"/></c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</t:layout>
