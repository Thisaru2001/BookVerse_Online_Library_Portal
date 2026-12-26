<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminBookServlet. Model: bookPage --%>
<t:layout title="Manage books" sidebar="true">
    <t:pageHeader title="Manage books">
        <a class="button" href="<c:url value='/admin/books?action=new'/>"><t:icon name="plus"/>Add a book</a>
    </t:pageHeader>
    <form class="card toolbar" role="search" action="<c:url value='/admin/books'/>">
        <div class="toolbar__grow">
            <label for="q">Search</label>
            <input id="q" name="q" type="search" value="<c:out value='${param.q}'/>" placeholder="Title, author, ISBN or category">
        </div>
        <button class="button"><t:icon name="search"/>Search</button>
    </form>
    <p class="muted" role="status"><bv:bookCount value="${bookPage.totalBooks}"/> found</p>
    <c:choose>
        <c:when test="${empty bookPage.books}">
            <t:emptyState title="No book was found" icon="book"><a href="<c:url value='/admin/books'/>">Show all books</a></t:emptyState>
        </c:when>
        <c:otherwise>
            <table class="card table">
                <thead><tr><th scope="col">Title</th><th scope="col">Author</th><th scope="col">ISBN</th><th scope="col">Copies</th><th scope="col">Actions</th></tr></thead>
                <tbody>
                    <c:forEach var="book" items="${bookPage.books}">
                        <tr>
                            <td data-label="Title"><a href="<c:url value='/books/details?id=${book.id}'/>"><c:out value="${book.title}"/></a></td>
                            <td data-label="Author"><c:out value="${book.author}"/></td>
                            <td data-label="ISBN"><c:out value="${book.isbn}"/></td>
                            <td data-label="Copies"><t:bookStatus book="${book}"/></td>
                            <td data-label="Actions">
                                <form class="actions" method="post" action="<c:url value='/admin/books'/>">
                                    <t:csrf/>
                                    <a class="button button--secondary button--small" href="<c:url value='/admin/books?action=edit&amp;id=${book.id}'/>"><t:icon name="edit"/>Edit<span class="visually-hidden"> <c:out value="${book.title}"/></span></a>
                                    <input type="hidden" name="id" value="${book.id}">
                                    <button class="button button--danger button--small" name="action" value="delete"
                                            data-confirm="Delete <c:out value='${book.title}'/> and its closed loans and reservations? This cannot be undone."><t:icon name="trash"/>Delete<span class="visually-hidden"> <c:out value="${book.title}"/></span></button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            <t:pagination bookPage="${bookPage}" path="/admin/books"/>
        </c:otherwise>
    </c:choose>
</t:layout>
