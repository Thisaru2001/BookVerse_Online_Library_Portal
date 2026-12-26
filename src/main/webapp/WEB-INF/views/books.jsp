<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of BookServlet and SearchBookServlet. Model: bookPage, categories --%>
<t:layout title="Books">
    <div class="container section">
        <h1>Books</h1>
        <form class="card toolbar" role="search" action="<c:url value='/books/search'/>" data-autosubmit>
            <div class="toolbar__grow">
                <label for="q">Search</label>
                <input id="q" name="q" type="search" value="<c:out value='${param.q}'/>" placeholder="Title, author, ISBN or category">
            </div>
            <div>
                <label for="category">Category</label>
                <select id="category" name="category">
                    <option value="">All categories</option>
                    <c:forEach var="category" items="${categories}">
                        <option ${category.name == param.category ? 'selected' : ''}><c:out value="${category.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <label class="checkbox"><input type="checkbox" name="available" value="true" ${param.available == 'true' ? 'checked' : ''}> Available only</label>
            <button class="button"><t:icon name="search"/>Search</button>
        </form>
        <p class="muted" role="status">
            ${bookPage.totalBooks} ${bookPage.totalBooks == 1 ? 'book' : 'books'} found<c:if test="${bookPage.totalPages > 1}">, page ${bookPage.page} of ${bookPage.totalPages}</c:if>
        </p>
        <c:choose>
            <c:when test="${empty bookPage.books}">
                <t:emptyState title="No book matches your search" icon="search">
                    <p>Try another word or remove a filter.</p>
                    <a class="button button--secondary" href="<c:url value='/books'/>">Show all books</a>
                </t:emptyState>
            </c:when>
            <c:otherwise>
                <h2 class="visually-hidden">Results</h2>
                <div class="book-grid">
                    <c:forEach var="book" items="${bookPage.books}"><t:bookCard book="${book}"/></c:forEach>
                </div>
                <t:pagination bookPage="${bookPage}" path="/books/search"/>
            </c:otherwise>
        </c:choose>
    </div>
</t:layout>
