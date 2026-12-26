<%@ tag description="A navigation link, marked as current on its own page and on the pages below it" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="path" required="true" description="Path inside the application" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="icon" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%-- The path that the browser requested, before the controller forwarded to the view --%>
<c:set var="current" value="${requestScope['jakarta.servlet.forward.servlet_path']}"/>
<a class="nav-link" href="<c:url value='${path}'/>" ${current == path or fn:startsWith(current, path.concat('/')) ? 'aria-current="page"' : ''}>
    <c:if test="${not empty icon}"><t:icon name="${icon}"/></c:if><span><c:out value="${label}"/></span>
</a>
