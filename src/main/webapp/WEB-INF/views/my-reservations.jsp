<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of ReservationServlet. Model: reservations, booksById --%>
<t:layout title="My reservations" sidebar="true">
    <t:pageHeader title="My reservations"/>
    <c:choose>
        <c:when test="${empty reservations}">
            <t:emptyState title="You have not reserved any books yet" icon="bookmark">
                <a class="button" href="<c:url value='/books'/>">Browse books</a>
            </t:emptyState>
        </c:when>
        <c:otherwise>
            <p class="muted">
                <c:import url="/WEB-INF/views/shared/library-rules.jsp"><c:param name="topic" value="reservations"/></c:import>
            </p>
            <table class="card table">
                <thead><tr><th scope="col">Book</th><th scope="col">Reserved</th><th scope="col">Status</th><th scope="col">Collect by</th><th scope="col">Action</th></tr></thead>
                <tbody>
                    <c:forEach var="reservation" items="${reservations}">
                        <c:set var="title" value="${booksById[reservation.bookId].title}"/>
                        <c:set var="status" value="${ReservationStatus.valueOf(reservation.status)}"/>
                        <tr>
                            <td data-label="Book"><a href="<c:url value='/books/details?id=${reservation.bookId}'/>"><c:out value="${title}"/></a></td>
                            <td data-label="Reserved">${bv:date(reservation.reservationDate)}</td>
                            <td data-label="Status"><t:reservationStatus status="${reservation.status}"/></td>
                            <td data-label="Collect by">${status == ReservationStatus.APPROVED ? bv:dateTime(reservation.expiryDate) : '&ndash;'}</td>
                            <td data-label="Action">
                                <c:choose>
                                    <c:when test="${status.active}">
                                        <form method="post" action="<c:url value='/reservations'/>">
                                            <t:csrf/>
                                            <input type="hidden" name="reservationId" value="${reservation.id}">
                                            <button class="button button--secondary button--small" name="action" value="cancel"
                                                    data-confirm="Cancel your reservation of <c:out value='${title}'/>?">Cancel<span class="visually-hidden"> the reservation of <c:out value="${title}"/></span></button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>&ndash;</c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</t:layout>
