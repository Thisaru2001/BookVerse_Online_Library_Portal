<%@ tag description="Table row with an EL expression as text, its result (the body) and an explanation" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="code" required="true" description="The expression, escaped as \\${...}" %>
<%@ attribute name="note" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<tr>
    <td data-label="Expression"><code><c:out value="${code}"/></code></td>
    <td data-label="Result"><jsp:doBody/></td>
    <td data-label="Meaning"><c:out value="${note}"/></td>
</tr>
