<%@ tag description="Badge for the status of a loan or reservation" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="status" required="true" description="Name of an enum constant" %>
<%@ attribute name="label" description="Text; by default derived from the name" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="bv" uri="https://bookverse.com/tags" %>
<span class="badge badge--${fn:toLowerCase(status)}"><c:out value="${empty label ? bv:label(status) : label}"/></span>
