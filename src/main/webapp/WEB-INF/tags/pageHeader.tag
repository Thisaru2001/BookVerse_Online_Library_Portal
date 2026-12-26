<%@ tag description="Main heading of a page. The body may contain buttons, shown next to the heading" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="lead" description="Short explanation below the heading" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="section__head">
    <h1><c:out value="${title}"/></h1>
    <jsp:doBody/>
</div>
<c:if test="${not empty lead}"><p class="muted"><c:out value="${lead}"/></p></c:if>
