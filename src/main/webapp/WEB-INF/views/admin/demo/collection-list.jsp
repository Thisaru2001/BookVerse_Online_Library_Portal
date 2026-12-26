<%@ page contentType="text/html; charset=UTF-8" %>
<%-- Included twice by custom-tag-demo.jsp. Without books, bv:bookStatus returns SKIP_PAGE and the rest of this page is not processed --%>
<bv:bookStatus items="${param.withBooks == 'true' ? featuredBooks : null}" stopWhenEmpty="true">
    <p><c:out value="${book.title}"/></p>
</bv:bookStatus>
<p>Please bring your library card to collect these books.</p>
