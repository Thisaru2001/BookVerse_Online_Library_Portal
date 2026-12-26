<%@ tag description="Reusable card of a book, linked to its details" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="book" required="true" type="com.bookverse.beans.BookBean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<article class="book-card">
    <t:cover book="${book}"/>
    <div class="book-card__text">
        <p class="eyebrow"><c:out value="${book.category}"/></p>
        <h3><a href="<c:url value='/books/details'><c:param name='id' value='${book.id}'/></c:url>"><c:out value="${book.title}"/></a></h3>
        <p class="muted"><c:out value="${book.author}"/></p>
        <t:availability book="${book}"/>
    </div>
</article>
