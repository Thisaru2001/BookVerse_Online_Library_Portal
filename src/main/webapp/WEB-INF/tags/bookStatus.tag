<%@ tag description="Badge that tells how many copies of a book are available" pageEncoding="UTF-8" body-content="empty" %>
<%@ tag import="com.bookverse.model.BookStatus" %>
<%@ attribute name="book" required="true" type="com.bookverse.beans.BookBean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="status" value="${BookStatus.of(book.totalCopies, book.available)}"/>
<span class="badge ${status == BookStatus.AVAILABLE ? 'badge--ok' : 'badge--neutral'}">${status.label}<c:if test="${status != BookStatus.NO_COPIES}">: ${book.availableCopies} of ${book.totalCopies}</c:if></span>
