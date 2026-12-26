<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of BookDetailsServlet. Model: book --%>
<t:layout title="${book.title}">
    <h1><c:out value="${book.title}"/></h1>
    <section class="card">
        <p><c:out value="${book.description}"/></p>
        <dl class="details">
            <dt>Author</dt><dd><c:out value="${book.author}"/></dd>
            <dt>Publisher</dt><dd><c:out value="${book.publisher}"/></dd>
            <dt>Year</dt><dd>${book.publicationYear}</dd>
            <dt>ISBN</dt><dd><c:out value="${book.isbn}"/></dd>
            <dt>Category</dt><dd><c:out value="${book.category}"/></dd>
            <dt>Available</dt><dd>${book.availableCopies} of ${book.totalCopies}</dd>
        </dl>
        <c:choose>
            <c:when test="${not book.available}"><p>This book is currently not available.</p></c:when>
            <c:when test="${empty sessionScope.currentUser}">
                <c:url var="loginUrl" value="/login"><c:param name="next" value="/books/details?id=${book.id}"/></c:url>
                <p><a href="<c:out value='${loginUrl}'/>">Log in to reserve this book</a></p>
            </c:when>
            <c:when test="${sessionScope.currentUser.role == UserRole.MEMBER.name()}">
                <form method="post" action="<c:url value='/reservations'/>">
                    <input type="hidden" name="bookId" value="${book.id}">
                    <button name="action" value="create">Reserve</button>
                </form>
            </c:when>
        </c:choose>
    </section>
</t:layout>
