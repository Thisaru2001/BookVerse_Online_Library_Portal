<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of ReservationServlet. Model: reservations, booksById --%>
<t:layout title="My reservations">
    <h1>My reservations</h1>
    <table>
        <thead><tr><th>Book</th><th>Reserved</th><th>Status</th><th>Collect by</th><th>Action</th></tr></thead>
        <tbody>
            <c:forEach var="reservation" items="${reservations}">
                <tr>
                    <td><c:out value="${booksById[reservation.bookId].title}"/></td>
                    <td>${reservation.reservationDate.toLocalDate()}</td>
                    <td>${reservation.status}</td>
                    <td>${reservation.expiryDate.toLocalDate()}</td>
                    <td>
                        <c:if test="${ReservationStatus.valueOf(reservation.status).active}">
                            <form method="post" action="<c:url value='/reservations'/>">
                                <input type="hidden" name="reservationId" value="${reservation.id}">
                                <button name="action" value="cancel">Cancel</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
