<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of BorrowingServlet. Model: borrowings, booksById --%>
<t:layout title="Current loans">
    <h1>Current loans</h1>
    <table>
        <thead><tr><th>Book</th><th>Borrowed</th><th>Due</th><th>Status</th><th>Fine so far</th></tr></thead>
        <tbody>
            <c:forEach var="borrowing" items="${borrowings}">
                <tr>
                    <td><c:out value="${booksById[borrowing.bookId].title}"/></td>
                    <td>${borrowing.borrowDate}</td>
                    <td>${borrowing.dueDate}</td>
                    <td>${borrowing.status}</td>
                    <td>${borrowing.fineAmount}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
