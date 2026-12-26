<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of DashboardServlet. Model: borrowings, overdueCount, history, reservations, booksById, recentlyViewed, announcements --%>
<t:layout title="Dashboard" sidebar="true">
    <h1>Welcome, <c:out value="${sessionScope.currentUser.fullName}"/></h1>
    <div class="stats">
        <t:statCard label="Active reservations" value="${fn:length(reservations)}" icon="bookmark" path="/reservations"/>
        <t:statCard label="Current loans" value="${fn:length(borrowings)}" icon="book" path="/borrowings"/>
        <t:statCard label="Overdue books" value="${overdueCount}" icon="alert" path="/borrowings" warning="${overdueCount > 0}"/>
        <t:statCard label="Books read" value="${fn:length(history)}" icon="history" path="/reading-history"/>
    </div>

    <div class="split">
        <section class="card">
            <h2>Books on loan</h2>
            <c:choose>
                <c:when test="${empty borrowings}">
                    <t:emptyState title="You have no books on loan" icon="book"><a href="<c:url value='/books'/>">Find something to read</a></t:emptyState>
                </c:when>
                <c:otherwise>
                    <ul class="item-list">
                        <c:forEach var="borrowing" items="${borrowings}" end="3">
                            <li>
                                <a href="<c:url value='/books/details?id=${borrowing.bookId}'/>"><c:out value="${booksById[borrowing.bookId].title}"/></a>
                                <t:statusBadge status="${borrowing.status}"/>
                                <span class="muted">Due ${bv:date(borrowing.dueDate)}</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="card">
            <h2>Reading activity</h2>
            <c:choose>
                <c:when test="${empty history}"><t:emptyState title="Books you return will be listed here" icon="history"/></c:when>
                <c:otherwise>
                    <ul class="item-list">
                        <c:forEach var="borrowing" items="${history}" end="3">
                            <li>
                                <a href="<c:url value='/books/details?id=${borrowing.bookId}'/>"><c:out value="${booksById[borrowing.bookId].title}"/></a>
                                <span class="muted">Returned ${bv:date(borrowing.returnDate)}</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <c:if test="${not empty recentlyViewed}">
        <section class="section">
            <h2>Recently viewed</h2>
            <div class="book-grid">
                <c:forEach var="book" items="${recentlyViewed}"><t:bookCard book="${book}"/></c:forEach>
            </div>
        </section>
    </c:if>

    <section class="section">
        <div class="section__head">
            <h2>Recent announcements</h2>
            <a href="<c:url value='/announcements'/>">All announcements</a>
        </div>
        <c:choose>
            <c:when test="${empty announcements}"><t:emptyState title="There are no announcements" icon="megaphone"/></c:when>
            <c:otherwise>
                <div class="card-grid">
                    <c:forEach var="announcement" items="${announcements}" end="1"><t:announcementCard announcement="${announcement}"/></c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</t:layout>
