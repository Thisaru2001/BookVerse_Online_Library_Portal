<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminBorrowingServlet. Model: borrowings, booksById, membersById, books, members, usualDueDate, earliestDueDate, latestDueDate, errors --%>
<t:layout title="Manage loans" sidebar="true">
    <t:pageHeader title="Manage loans"/>
    <form class="card toolbar" method="post" action="<c:url value='/admin/borrowings'/>" data-validate>
        <t:csrf/>
        <t:field name="memberId" label="Member" type="select" required="true">
            <option value="">Choose a member</option>
            <c:forEach var="member" items="${members}">
                <c:if test="${member.active and member.role == UserRole.MEMBER.name()}">
                    <option value="${member.id}"${param.memberId == member.id.toString() ? ' selected' : ''}><c:out value="${member.fullName} (${member.email})"/></option>
                </c:if>
            </c:forEach>
        </t:field>
        <t:field name="bookId" label="Book" type="select" required="true">
            <option value="">Choose a book</option>
            <c:forEach var="book" items="${books}">
                <option value="${book.id}"${param.bookId == book.id.toString() ? ' selected' : ''}><c:out value="${book.title}"/> (${book.availableCopies} available)</option>
            </c:forEach>
        </t:field>
        <t:field name="dueDate" label="Due date" type="date" value="${empty param.dueDate ? usualDueDate : param.dueDate}" min="${earliestDueDate}" max="${latestDueDate}" required="true"/>
        <button class="button" name="action" value="borrow"><t:icon name="plus"/>Lend book</button>
        <p class="field__hint">A copy held for the member's approved reservation is used first, even if no other copy is available. A loan can last up to ${applicationScope.applicationInfo.maxLoanDays} days.</p>
    </form>
    <nav class="tabs" aria-label="Filter">
        <a href="<c:url value='/admin/borrowings'/>" ${param.overdue == 'true' ? '' : 'aria-current="page"'}>All</a>
        <a href="<c:url value='/admin/borrowings?overdue=true'/>" ${param.overdue == 'true' ? 'aria-current="page"' : ''}>Overdue</a>
    </nav>
    <c:choose>
        <c:when test="${empty borrowings}"><t:emptyState title="There are no loans here" icon="clock"/></c:when>
        <c:otherwise>
            <table class="card table">
                <thead><tr><th scope="col">Member</th><th scope="col">Book</th><th scope="col">Due</th><th scope="col">Returned</th><th scope="col">Status</th><th scope="col">Fine</th><th scope="col">Action</th></tr></thead>
                <tbody>
                    <c:forEach var="borrowing" items="${borrowings}">
                        <c:set var="memberName" value="${membersById[borrowing.memberId].fullName}"/>
                        <c:set var="title" value="${booksById[borrowing.bookId].title}"/>
                        <tr>
                            <td data-label="Member"><c:out value="${memberName}"/></td>
                            <td data-label="Book"><c:out value="${title}"/></td>
                            <td data-label="Due">${bv:date(borrowing.dueDate)}</td>
                            <td data-label="Returned">${empty borrowing.returnDate ? '&ndash;' : bv:date(borrowing.returnDate)}</td>
                            <td data-label="Status"><t:statusBadge status="${borrowing.status}"/></td>
                            <td data-label="Fine">${borrowing.fineAmount}</td>
                            <td data-label="Action">
                                <c:choose>
                                    <c:when test="${empty borrowing.returnDate}">
                                        <form method="post" action="<c:url value='/admin/borrowings'/>">
                                            <t:csrf/>
                                            <input type="hidden" name="borrowingId" value="${borrowing.id}">
                                            <button class="button button--small" name="action" value="return"
                                                    data-confirm="Record that <c:out value='${memberName}'/> returned <c:out value='${title}'/>?">Return<span class="visually-hidden"> <c:out value="${title} from ${memberName}"/></span></button>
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
