<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminReservationServlet. Model: reservations, booksById, membersById --%>
<t:layout title="Manage reservations">
    <h1>Manage reservations</h1>
    <table>
        <thead><tr><th>Member</th><th>Book</th><th>Reserved</th><th>Status</th><th>Actions</th></tr></thead>
        <tbody>
            <c:forEach var="reservation" items="${reservations}">
                <c:set var="status" value="${ReservationStatus.valueOf(reservation.status)}"/>
                <tr>
                    <td><c:out value="${membersById[reservation.memberId].fullName}"/></td>
                    <td><c:out value="${booksById[reservation.bookId].title}"/></td>
                    <td>${reservation.reservationDate.toLocalDate()}</td>
                    <td>${status}</td>
                    <td>
                        <form method="post" action="<c:url value='/admin/reservations'/>">
                            <input type="hidden" name="reservationId" value="${reservation.id}">
                            <c:if test="${status.canChangeTo(ReservationStatus.APPROVED)}"><button name="action" value="approve">Approve</button></c:if>
                            <c:if test="${status.canChangeTo(ReservationStatus.CANCELLED)}"><button name="action" value="reject">Reject</button></c:if>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
