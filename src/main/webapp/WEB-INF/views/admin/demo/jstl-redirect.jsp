<%@ page contentType="text/html; charset=UTF-8" %>
<%-- Sends the browser to another address. c:redirect adds the context path and encodes the parameter --%>
<c:redirect url="/admin/jstl-demo">
    <c:param name="redirected" value="true"/>
</c:redirect>
