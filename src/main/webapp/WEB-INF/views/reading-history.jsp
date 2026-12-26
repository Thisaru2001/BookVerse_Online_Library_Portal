<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of ReadingHistoryServlet. Model: borrowings, booksById --%>
<t:layout title="Reading history" sidebar="true">
    <t:pageHeader title="Reading history"/>
    <c:choose>
        <c:when test="${empty borrowings}"><t:emptyState title="Books you have returned will be listed here" icon="history"/></c:when>
        <c:otherwise>
            <table class="card table">
                <thead><tr><th scope="col">Book</th><th scope="col">Borrowed</th><th scope="col">Returned</th><th scope="col">Fine</th></tr></thead>
                <tbody>
                    <c:forEach var="borrowing" items="${borrowings}">
                        <tr>
                            <td data-label="Book"><a href="<c:url value='/books/details?id=${borrowing.bookId}'/>"><c:out value="${booksById[borrowing.bookId].title}"/></a></td>
                            <td data-label="Borrowed">${bv:date(borrowing.borrowDate)}</td>
                            <td data-label="Returned">${bv:date(borrowing.returnDate)}</td>
                            <td data-label="Fine">${borrowing.fineAmount}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</t:layout>
