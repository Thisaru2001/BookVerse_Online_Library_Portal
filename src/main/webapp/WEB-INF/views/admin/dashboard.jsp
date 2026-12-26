<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminDashboardServlet. Model: statistics, activities, portalInfo --%>
<t:layout title="Administration" sidebar="true">
    <h1>Administration</h1>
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
    </div>
</t:layout>
