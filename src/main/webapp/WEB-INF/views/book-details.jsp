<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of BookDetailsServlet. Model: book, reservation (the member's active one, if any) --%>
<t:layout title="${book.title}">
    <div class="container section">
        <p><a class="back-link" href="<c:url value='/books'/>"><t:icon name="arrow-left"/>All books</a></p>
        <div class="card book-details">
            <t:cover book="${book}"/>
            <div>
                <p class="eyebrow"><c:out value="${book.category}"/></p>
                <h1><c:out value="${book.title}"/></h1>
                <p class="lead">by <c:out value="${book.author}"/></p>
                <p><t:bookStatus book="${book}"/></p>
                <c:if test="${not empty book.description}"><p><c:out value="${book.description}"/></p></c:if>
                <dl class="details">
                    <dt>ISBN</dt><dd><c:out value="${book.isbn}"/></dd>
                    <dt>Author</dt><dd><c:out value="${book.author}"/></dd>
                    <c:if test="${not empty book.publisher}"><dt>Publisher</dt><dd><c:out value="${book.publisher}"/></dd></c:if>
                    <dt>Published</dt><dd>${book.publicationYear}</dd>
                </dl>
                <div class="book-details__action">
                    <c:choose>
                        <c:when test="${sessionScope.currentUser.role == UserRole.ADMIN.name()}">
                            <a class="button" href="<c:url value='/admin/books?action=edit&amp;id=${book.id}'/>"><t:icon name="edit"/>Edit this book</a>
                            <p class="muted">Only members can reserve books.</p>
                        </c:when>
                        <c:when test="${not empty reservation}">
                            <button class="button" disabled aria-describedby="reserve-note"><t:icon name="bookmark"/>Reserve</button>
                            <p class="muted" id="reserve-note">You already have a reservation for this book. See <a href="<c:url value='/reservations'/>">my reservations</a>.</p>
                        </c:when>
                        <c:when test="${not book.available}">
                            <button class="button" disabled aria-describedby="reserve-note"><t:icon name="bookmark"/>Reserve</button>
                            <p class="muted" id="reserve-note">All copies are on loan or held for other members. You can reserve the book once a copy is back.</p>
                        </c:when>
                        <c:when test="${empty sessionScope.currentUser}">
                            <c:url var="loginUrl" value="/login"><c:param name="next" value="/books/details?id=${book.id}"/></c:url>
                            <a class="button" href="<c:out value='${loginUrl}'/>"><t:icon name="log-in"/>Log in to reserve</a>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="<c:url value='/reservations'/>">
                                <t:csrf/>
                                <input type="hidden" name="bookId" value="${book.id}">
                                <button class="button" name="action" value="create"><t:icon name="bookmark"/>Reserve</button>
                            </form>
                            <p class="muted">The library confirms your reservation and then holds a copy for you.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</t:layout>
