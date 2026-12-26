<%@ tag description="Links to the pages of a book list. Keeps the search parameters" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="bookPage" required="true" type="com.bookverse.beans.BookPage" %>
<%@ attribute name="path" required="true" description="Path of the controller that shows the list" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${bookPage.totalPages > 1}">
    <nav class="pagination" aria-label="Pages">
        <c:forEach var="number" begin="1" end="${bookPage.totalPages}">
            <c:url var="link" value="${path}">
                <c:if test="${not empty param.q}"><c:param name="q" value="${param.q}"/></c:if>
                <c:if test="${not empty param.category}"><c:param name="category" value="${param.category}"/></c:if>
                <c:if test="${param.available == 'true'}"><c:param name="available" value="true"/></c:if>
                <c:param name="page" value="${number}"/>
            </c:url>
            <a href="<c:out value='${link}'/>" aria-label="Page ${number}" ${number == bookPage.page ? 'aria-current="page"' : ''}>${number}</a>
        </c:forEach>
    </nav>
</c:if>
