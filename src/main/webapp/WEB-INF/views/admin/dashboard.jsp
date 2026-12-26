<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminDashboardServlet. Model: books, members, pendingReservations, overdueBorrowings --%>
<t:layout title="Administration">
    <h1>Administration</h1>
    <ul>
        <li><a href="<c:url value='/admin/books'/>">Books</a> (${fn:length(books)})</li>
        <li><a href="<c:url value='/admin/categories'/>">Categories</a></li>
        <li><a href="<c:url value='/admin/members'/>">Accounts</a> (${fn:length(members)})</li>
        <li><a href="<c:url value='/admin/reservations'/>">Reservations</a> (${fn:length(pendingReservations)} pending)</li>
        <li><a href="<c:url value='/admin/borrowings'/>">Loans</a> (<a href="<c:url value='/admin/borrowings?overdue=true'/>">${fn:length(overdueBorrowings)} overdue</a>)</li>
        <li><a href="<c:url value='/admin/announcements'/>">Announcements</a></li>
    </ul>
</t:layout>
