<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminBorrowingServlet. Model: borrowings, booksById, membersById, books, members --%>
<t:layout title="Manage loans">
    <h1>Manage loans</h1>
    <form class="toolbar" method="post" action="<c:url value='/admin/borrowings'/>">
        <select name="memberId" aria-label="Member">
            <c:forEach var="member" items="${members}">
                <c:if test="${member.active and member.role == UserRole.MEMBER.name()}">
                    <option value="${member.id}"><c:out value="${member.fullName} (${member.email})"/></option>
                </c:if>
            </c:forEach>
        </select>
        <select name="bookId" aria-label="Book">
            <c:forEach var="book" items="${books}">
                <option value="${book.id}"><c:out value="${book.title}"/> (${book.availableCopies} available)</option>
            </c:forEach>
        </select>
        <button name="action" value="borrow">Lend</button>
    </form>
    <p><a href="<c:url value='/admin/borrowings'/>">All loans</a> | <a href="<c:url value='/admin/borrowings?overdue=true'/>">Overdue only</a></p>
    <table>
        <thead><tr><th>Member</th><th>Book</th><th>Due</th><th>Returned</th><th>Status</th><th>Fine</th><th>Action</th></tr></thead>
        <tbody>
            <c:forEach var="borrowing" items="${borrowings}">
                <tr>
                    <td><c:out value="${membersById[borrowing.memberId].fullName}"/></td>
                    <td><c:out value="${booksById[borrowing.bookId].title}"/></td>
                    <td>${borrowing.dueDate}</td>
                    <td>${borrowing.returnDate}</td>
                    <td>${borrowing.status}</td>
                    <td>${borrowing.fineAmount}</td>
                    <td>
                        <c:if test="${empty borrowing.returnDate}">
                            <form method="post" action="<c:url value='/admin/borrowings'/>">
                                <input type="hidden" name="borrowingId" value="${borrowing.id}">
                                <button name="action" value="return">Return</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
