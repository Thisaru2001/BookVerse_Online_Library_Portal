<%@ tag description="A labelled form control with the error message of its field. For type=select, the body contains the options" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="name" required="true" description="Parameter name, also the key of the error message" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="value" description="Current value; leave out for passwords" %>
<%@ attribute name="type" description="Input type, textarea or select; text by default" %>
<%@ attribute name="required" type="java.lang.Boolean" %>
<%@ attribute name="hint" description="Short help shown below the label" %>
<%@ attribute name="maxlength" type="java.lang.Integer" %>
<%@ attribute name="minlength" type="java.lang.Integer" %>
<%@ attribute name="min" description="Smallest number or earliest date" %>
<%@ attribute name="max" description="Largest number or latest date" %>
<%@ attribute name="autocomplete" %>
<%@ attribute name="matches" description="Id of a field that must have the same value" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="error" value="${requestScope.errors[name]}"/>
<c:set var="common">id="${name}" name="${name}" aria-describedby="${name}-error${empty hint ? '' : ' '.concat(name).concat('-hint')}"${required ? ' required' : ''}${empty error ? '' : ' aria-invalid="true"'}${empty maxlength ? '' : ' maxlength="'.concat(maxlength).concat('"')}</c:set>
<div class="field">
    <label for="${name}"><c:out value="${label}"/><c:if test="${not required}"> <span class="field__optional">(optional)</span></c:if></label>
    <c:if test="${not empty hint}"><p class="field__hint" id="${name}-hint"><c:out value="${hint}"/></p></c:if>
    <c:choose>
        <c:when test="${type == 'textarea'}">
            <textarea ${common} rows="6"><c:out value="${value}"/></textarea>
        </c:when>
        <c:when test="${type == 'select'}">
            <select ${common}><jsp:doBody/></select>
        </c:when>
        <c:otherwise>
            <input ${common} type="${empty type ? 'text' : type}" value="<c:out value='${value}'/>"
                   <c:if test="${type == 'email'}">pattern="[^@ ]+@[^@ .]+([.][^@ .]+)+"</c:if>
                   <c:if test="${not empty minlength}">minlength="${minlength}"</c:if>
                   <c:if test="${not empty min}">min="${min}"</c:if>
                   <c:if test="${not empty max}">max="${max}"</c:if>
                   <c:if test="${not empty autocomplete}">autocomplete="${autocomplete}"</c:if>
                   <c:if test="${not empty matches}">data-matches="${matches}"</c:if>>
        </c:otherwise>
    </c:choose>
    <p class="field__error" id="${name}-error"><c:if test="${not empty error}"><c:out value="${label} ${error}"/></c:if></p>
</div>
