<%@ tag description="Badge that tells how many copies of a book are available" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="book" required="true" type="com.bookverse.beans.BookBean" %>
<span class="badge ${book.available ? 'badge--ok' : 'badge--neutral'}">${book.available ? 'Available: ' : 'Not available: '}${book.availableCopies} of ${book.totalCopies}</span>
