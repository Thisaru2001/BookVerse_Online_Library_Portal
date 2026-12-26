<%@ tag description="The cover of a book: its image, or a drawn cover with title and author if it has none" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="book" required="true" type="com.bookverse.beans.BookBean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Decorative: the title always stands next to it as text. If the image fails, the drawn cover shows --%>
<div class="cover cover--${book.id % 6}" aria-hidden="true">
    <span class="cover__title"><c:out value="${book.title}"/></span>
    <span class="cover__author"><c:out value="${book.author}"/></span>
    <c:if test="${not empty book.coverImage}">
        <c:url var="local" value="${fn:startsWith(book.coverImage, '/') ? book.coverImage : '/'}"/>
        <img src="<c:out value="${fn:startsWith(book.coverImage, '/') ? local : book.coverImage}"/>" alt="" loading="lazy">
    </c:if>
</div>
