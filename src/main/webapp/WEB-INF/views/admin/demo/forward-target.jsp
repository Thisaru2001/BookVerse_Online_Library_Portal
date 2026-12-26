<%@ page contentType="text/html; charset=UTF-8" %>
<%-- Second page of the forward example, also reached by the redirect of AdminJspDemoServlet --%>
<c:set var="forwarded" value="${not empty param.sentBy}"/>
<t:layout title="Forward or redirect" sidebar="true">
    <t:pageHeader title="${forwarded ? 'Reached by a forward' : 'Reached by a new request'}"/>
    <p>${forwarded
        ? 'The server passed the same request on. The address in the browser did not change, and request data is still here.'
        : 'The browser was told to ask for this address, so request data from before is gone.'}</p>
    <t:exampleTable>
        <t:example code="\${param.sentBy}" note="Added by jsp:param"><c:out value="${empty param.sentBy ? '(empty)' : param.sentBy}"/></t:example>
        <t:example code="\${requestScope.servletNote}" note="Set by the servlet"><c:out value="${empty requestScope.servletNote ? '(empty)' : requestScope.servletNote}"/></t:example>
        <t:example code="\${requestScope.forwardedBook.title}" note="Bean created by the forwarding page in request scope"><c:out value="${empty requestScope.forwardedBook ? '(empty)' : requestScope.forwardedBook.title}"/></t:example>
        <t:example code="\${pageScope.pageNote}" note="Set by the forwarding page in page scope: never arrives"><c:out value="${empty pageScope.pageNote ? '(empty)' : pageScope.pageNote}"/></t:example>
        <t:example code="\${requestScope.flash.text}" note="Kept in the session until the next page. Used by the redirect"><c:out value="${empty requestScope.flash ? '(empty)' : requestScope.flash.text}"/></t:example>
    </t:exampleTable>
    <p><a class="back-link" href="<c:url value='/admin/jsp-demo'/>"><t:icon name="arrow-left"/>JSP objects and actions</a></p>
</t:layout>
