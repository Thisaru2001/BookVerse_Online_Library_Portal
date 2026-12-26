<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of ReadingHistoryServlet. Model: borrowings, booksById --%>
<t:layout title="Reading history">
    <h1>Reading history</h1>
    <table>
        <thead><tr><th>Book</th><th>Borrowed</th><th>Returned</th><th>Fine</th></tr></thead>
        <tbody>
            <c:forEach var="borrowing" items="${borrowings}">
                <tr>
                    <td><c:out value="${booksById[borrowing.bookId].title}"/></td>
                    <td>${borrowing.borrowDate}</td>
                    <td>${borrowing.returnDate}</td>
                    <td>${borrowing.fineAmount}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
