<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminDashboardServlet. Model: statistics, activities, pendingReservations, booksById, membersById, newestMembers, featuredBooks, portalInfo --%>
<t:layout title="Administration" sidebar="true">
    <t:pageHeader title="Administration"/>
    <bv:memberGreeting member="${sessionScope.currentUser}" class="lead"/>
    <div class="stats">
        <t:statCard label="Books" value="${statistics.books}" icon="book" path="/admin/books"/>
        <t:statCard label="Members" value="${statistics.members}" icon="users" path="/admin/members"/>
        <t:statCard label="Active reservations" value="${statistics.activeReservations}" icon="bookmark" path="/admin/reservations"/>
        <t:statCard label="Current loans" value="${statistics.currentBorrowings}" icon="clock" path="/admin/borrowings"/>
        <t:statCard label="Overdue loans" value="${statistics.overdueBorrowings}" icon="alert" path="/admin/borrowings?overdue=true" warning="${statistics.overdueBorrowings > 0}"/>
    </div>
    <div class="split">
        <section class="card">
            <h2>Recent activity</h2>
            <c:choose>
                <c:when test="${empty activities}"><t:emptyState title="Nothing has happened yet" icon="history"/></c:when>
                <c:otherwise>
                    <ul class="item-list">
                        <c:forEach var="activity" items="${activities}">
                            <li>
                                <span><strong><c:out value="${activity.memberName}"/></strong>
                                    ${fn:toLowerCase(activity.type)} <c:out value="${activity.bookTitle}"/></span>
                                <time class="muted" datetime="${activity.time}">${bv:dateTime(activity.time)}</time>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="card">
            <h2>Common tasks</h2>
            <ul class="task-list">
                <li><a href="<c:url value='/admin/reservations?pending=true'/>"><t:icon name="check"/>Decide on pending reservations</a></li>
                <li><a href="<c:url value='/admin/borrowings'/>"><t:icon name="clock"/>Lend a book or record a return</a></li>
                <li><a href="<c:url value='/admin/books?action=new'/>"><t:icon name="plus"/>Add a book</a></li>
                <li><a href="<c:url value='/admin/announcements?action=new'/>"><t:icon name="megaphone"/>Write an announcement</a></li>
            </ul>
            <p class="muted">Version <c:out value="${portalInfo.version}"/>, database ${portalInfo.databaseAvailable ? 'connected' : 'unavailable'}</p>
        </section>
        <section class="card">
            <h2>Pending reservations</h2>
            <c:if test="${empty pendingReservations}"><t:emptyState title="No reservation is waiting" icon="bookmark"/></c:if>
            <c:if test="${not empty pendingReservations}">
                <ul class="item-list" id="pending-reservations">
                    <c:forEach var="reservation" items="${pendingReservations}" end="4">
                        <c:set var="bookTitle" value="${booksById[reservation.bookId].title}"/>
                        <li>
                            <span><c:out value="${bookTitle}"/><br><span class="muted"><c:out value="${membersById[reservation.memberId].fullName}"/></span></span>
                            <%-- The service checks again whether a copy is available --%>
                            <c:choose>
                                <c:when test="${booksById[reservation.bookId].available}">
                                    <form method="post" action="<c:url value='/admin/reservations'/>">
                                        <t:csrf/>
                                        <input type="hidden" name="reservationId" value="${reservation.id}">
                                        <button class="button button--small" name="action" value="approve">Approve<span class="visually-hidden"> <c:out value="${bookTitle}"/></span></button>
                                    </form>
                                </c:when>
                                <c:otherwise><span class="badge badge--neutral">No copy available</span></c:otherwise>
                            </c:choose>
                        </li>
                    </c:forEach>
                </ul>
                <c:remove var="bookTitle"/>
                <a href="<c:url value='/admin/reservations?pending=true'/>">All pending reservations</a>
            </c:if>
        </section>
        <section class="card">
            <h2>Newest accounts</h2>
            <ul class="item-list" id="newest-members">
                <c:forEach var="member" items="${newestMembers}">
                    <li>
                        <span><c:out value="${member.fullName}"/></span>
                        <c:if test="${not member.active}"><span class="badge badge--neutral">Deactivated</span></c:if>
                        <span class="muted">${bv:date(member.createdAt)}</span>
                    </li>
                </c:forEach>
            </ul>
            <a href="<c:url value='/admin/members'/>">All members</a>
        </section>
    </div>
    <section class="card section">
        <h2>Featured on the home page</h2>
        <c:if test="${empty featuredBooks}"><t:emptyState title="The catalogue is still empty" icon="book"/></c:if>
        <ul class="item-list" id="featured-books">
            <c:forEach var="book" items="${featuredBooks}">
                <c:url var="editUrl" value="/admin/books">
                    <c:param name="action" value="edit"/>
                    <c:param name="id" value="${book.id}"/>
                </c:url>
                <li>
                    <span><c:out value="${book.title}"/></span>
                    <t:bookStatus book="${book}"/>
                    <a href="<c:out value='${editUrl}'/>">Edit<span class="visually-hidden"> <c:out value="${book.title}"/></span></a>
                </li>
            </c:forEach>
        </ul>
    </section>
</t:layout>
