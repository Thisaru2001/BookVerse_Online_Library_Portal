<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminReservationServlet. Model: reservations, booksById, membersById --%>
<t:layout title="Manage reservations" sidebar="true">
    <t:pageHeader title="Manage reservations"/>
    <nav class="tabs" aria-label="Filter">
        <a href="<c:url value='/admin/reservations'/>" ${param.pending == 'true' ? '' : 'aria-current="page"'}>All</a>
        <a href="<c:url value='/admin/reservations?pending=true'/>" ${param.pending == 'true' ? 'aria-current="page"' : ''}>Pending</a>
    </nav>
    <c:choose>
        <c:when test="${empty reservations}"><t:emptyState title="There are no reservations here" icon="bookmark"/></c:when>
        <c:otherwise>
            <p class="muted">Approving holds a copy for the member. A reservation is fulfilled when the book is lent to the member, and expires if it is not collected in time.</p>
            <table class="card table">
                <thead><tr><th scope="col">Member</th><th scope="col">Book</th><th scope="col">Reserved</th><th scope="col">Status</th><th scope="col">Collect by</th><th scope="col">Actions</th></tr></thead>
                <tbody>
                    <c:forEach var="reservation" items="${reservations}">
                        <c:set var="status" value="${ReservationStatus.valueOf(reservation.status)}"/>
                        <c:set var="memberName" value="${membersById[reservation.memberId].fullName}"/>
                        <c:set var="title" value="${booksById[reservation.bookId].title}"/>
                        <tr>
                            <td data-label="Member"><c:out value="${memberName}"/></td>
                            <td data-label="Book"><c:out value="${title}"/></td>
                            <td data-label="Reserved">${bv:date(reservation.reservationDate)}</td>
                            <td data-label="Status"><t:statusBadge status="${reservation.status}"/></td>
                            <td data-label="Collect by">${status == ReservationStatus.APPROVED ? bv:dateTime(reservation.expiryDate) : '&ndash;'}</td>
                            <td data-label="Actions">
                                <c:choose>
                                    <c:when test="${status.active}">
                                        <form class="actions" method="post" action="<c:url value='/admin/reservations'/>">
                                            <t:csrf/>
                                            <input type="hidden" name="reservationId" value="${reservation.id}">
                                            <c:if test="${status.canChangeTo(ReservationStatus.APPROVED)}">
                                                <button class="button button--small" name="action" value="approve">Approve<span class="visually-hidden"> <c:out value="${title} for ${memberName}"/></span></button>
                                            </c:if>
                                            <button class="button button--danger button--small" name="action" value="reject"
                                                    data-confirm="Reject the reservation of <c:out value='${title}'/> by <c:out value='${memberName}'/>?">Reject<span class="visually-hidden"> <c:out value="${title} for ${memberName}"/></span></button>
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
