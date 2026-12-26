<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminBookServlet. Model: books --%>
<t:layout title="Manage books">
    <h1>Manage books</h1>
    <p><a href="<c:url value='/admin/books?action=new'/>">Add a book</a></p>
    <table>
        <thead><tr><th>Title</th><th>ISBN</th><th>Available</th><th>Actions</th></tr></thead>
        <tbody>
            <c:forEach var="book" items="${books}">
                <tr>
                    <td><c:out value="${book.title}"/></td>
                    <td><c:out value="${book.isbn}"/></td>
                    <td>${book.availableCopies} of ${book.totalCopies}</td>
                    <td>
                        <a href="<c:url value='/admin/books?action=edit&amp;id=${book.id}'/>">Edit</a>
                        <form method="post" action="<c:url value='/admin/books'/>">
                            <input type="hidden" name="id" value="${book.id}">
                            <button name="action" value="delete">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
