<%@ tag description="Badge that tells how many copies of a book are available" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="book" required="true" type="com.bookverse.beans.BookBean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${book.available}"><span class="badge badge--ok">Available: ${book.availableCopies} of ${book.totalCopies}</span></c:when>
    <c:when test="${book.totalCopies == 0}"><span class="badge badge--neutral">No copies in the library</span></c:when>
    <c:otherwise><span class="badge badge--neutral">Not available: 0 of ${book.totalCopies}</span></c:otherwise>
</c:choose>
