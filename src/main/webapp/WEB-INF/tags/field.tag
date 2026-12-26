<%@ tag description="A labelled input with the error message of its field" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="name" required="true" description="Parameter name, also the key of the error message" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="value" description="Current value; leave out for passwords" %>
<%@ attribute name="type" description="Input type; text by default" %>
<%@ attribute name="required" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="error" value="${requestScope.errors[name]}"/>
<div class="field">
    <label for="${name}"><c:out value="${label}"/></label>
    <input id="${name}" name="${name}" type="${empty type ? 'text' : type}" value="<c:out value='${value}'/>"
           ${required ? 'required' : ''} <c:if test="${not empty error}">aria-invalid="true" aria-describedby="${name}-error"</c:if>>
    <c:if test="${not empty error}">
        <span class="field__error" id="${name}-error"><c:out value="${error}"/></span>
    </c:if>
</div>
