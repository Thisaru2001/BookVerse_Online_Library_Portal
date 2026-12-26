<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of DashboardServlet. Model: borrowings, reservations, booksById, announcements --%>
<t:layout title="Dashboard">
    <h1>Welcome, <c:out value="${sessionScope.currentUser.fullName}"/></h1>
    <p>
        <a href="<c:url value='/borrowings'/>">Current loans</a> |
        <a href="<c:url value='/reservations'/>">Reservations</a> |
        <a href="<c:url value='/reading-history'/>">Reading history</a>
    </p>
    <h2>Books on loan (${fn:length(borrowings)})</h2>
    <ul>
        <c:forEach var="borrowing" items="${borrowings}">
            <li><c:out value="${booksById[borrowing.bookId].title}"/>, due ${borrowing.dueDate} (${borrowing.status})</li>
        </c:forEach>
    </ul>
    <h2>Active reservations (${fn:length(reservations)})</h2>
    <ul>
        <c:forEach var="reservation" items="${reservations}">
            <li><c:out value="${booksById[reservation.bookId].title}"/> (${reservation.status})</li>
        </c:forEach>
    </ul>
    <h2>Announcements</h2>
    <ul>
        <c:forEach var="announcement" items="${announcements}">
            <li><c:out value="${announcement.title}"/></li>
        </c:forEach>
    </ul>
</t:layout>
