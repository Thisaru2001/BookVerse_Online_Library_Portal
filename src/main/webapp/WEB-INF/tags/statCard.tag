<%@ tag description="A figure with its label" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="value" required="true" %>
<%@ attribute name="icon" required="true" %>
<%@ attribute name="path" description="Page with the details behind the figure" %>
<%@ attribute name="warning" type="java.lang.Boolean" description="Highlights a figure that needs attention" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="card stat ${warning ? 'stat--warning' : ''}">
    <t:icon name="${icon}"/>
    <p class="stat__value"><c:out value="${value}"/></p>
    <p class="stat__label">
        <c:choose>
            <c:when test="${not empty path}"><a href="<c:url value='${path}'/>"><c:out value="${label}"/></a></c:when>
            <c:otherwise><c:out value="${label}"/></c:otherwise>
        </c:choose>
    </p>
</div>
