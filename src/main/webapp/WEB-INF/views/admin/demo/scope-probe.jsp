<%@ page contentType="text/html; charset=UTF-8" %>
<%-- Reports which beans of bean-scope-demo.jsp it can see. That page includes this file twice:
     with the include directive (as part of itself) and with jsp:include (as a page of its own) --%>
<ul>
    <li>Page scope: ${empty pageScope.pageBook ? 'not visible' : 'visible'}</li>
    <li>Request scope: ${empty requestScope.requestBook ? 'not visible' : 'visible'}</li>
    <li>Session scope: ${empty sessionScope.sessionReader ? 'not visible' : 'visible'}</li>
    <li>Application scope: ${empty applicationScope.applicationInfo ? 'not visible' : 'visible'}</li>
</ul>
