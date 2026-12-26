<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of BookServlet and SearchBookServlet. Model: books, categories --%>
<t:layout title="Books">
    <h1>Books</h1>
    <form class="toolbar" action="<c:url value='/books/search'/>">
        <input type="search" name="q" value="<c:out value='${param.q}'/>" aria-label="Title, author, ISBN or category"
               placeholder="Title, author, ISBN or category">
        <select name="category" aria-label="Category">
            <option value="">All categories</option>
            <c:forEach var="category" items="${categories}">
                <option ${category.name == param.category ? 'selected' : ''}><c:out value="${category.name}"/></option>
            </c:forEach>
        </select>
        <label><input type="checkbox" name="available" value="true" ${param.available ? 'checked' : ''}> Available only</label>
        <button>Search</button>
    </form>
    <p>${fn:length(books)} book(s) found</p>
    <table>
        <thead><tr><th>Title</th><th>Author</th><th>Category</th><th>Available</th></tr></thead>
        <tbody>
            <c:forEach var="book" items="${books}">
                <tr>
                    <td><a href="<c:url value='/books/details'><c:param name='id' value='${book.id}'/></c:url>"><c:out value="${book.title}"/></a></td>
                    <td><c:out value="${book.author}"/></td>
                    <td><c:out value="${book.category}"/></td>
                    <td>${book.availableCopies} of ${book.totalCopies}</td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
