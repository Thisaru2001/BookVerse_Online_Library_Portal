<%@ tag description="Shown in place of an empty list. The body may offer a next step" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="icon" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="empty-state">
    <t:icon name="${empty icon ? 'inbox' : icon}"/>
    <p class="empty-state__title"><c:out value="${title}"/></p>
    <jsp:doBody/>
</div>
