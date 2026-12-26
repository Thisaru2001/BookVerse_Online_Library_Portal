<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of BorrowingServlet. Model: borrowings, booksById --%>
<t:layout title="My loans" sidebar="true">
    <h1>My loans</h1>
    <c:choose>
        <c:when test="${empty borrowings}">
            <t:emptyState title="You have no books on loan" icon="clock">
                <p>Reserve a book online and collect it at the library.</p>
                <a class="button" href="<c:url value='/books'/>">Browse books</a>
            </t:emptyState>
        </c:when>
        <c:otherwise>
            <p class="muted">You can keep a book for ${applicationScope.applicationInfo.loanDays} days. Each day after the due date costs ${applicationScope.applicationInfo.dailyFine}, until you return the book at the library desk.</p>
            <table class="card table">
                <thead><tr><th scope="col">Book</th><th scope="col">Borrowed</th><th scope="col">Due</th><th scope="col">Status</th><th scope="col">Fine so far</th></tr></thead>
                <tbody>
                    <c:forEach var="borrowing" items="${borrowings}">
                        <tr>
                            <td data-label="Book"><a href="<c:url value='/books/details?id=${borrowing.bookId}'/>"><c:out value="${booksById[borrowing.bookId].title}"/></a></td>
                            <td data-label="Borrowed">${bv:date(borrowing.borrowDate)}</td>
                            <td data-label="Due">${bv:date(borrowing.dueDate)}</td>
                            <td data-label="Status"><t:statusBadge status="${borrowing.status}"/></td>
                            <td data-label="Fine so far">${borrowing.fineAmount}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</t:layout>
