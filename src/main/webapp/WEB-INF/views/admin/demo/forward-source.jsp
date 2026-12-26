<%@ page contentType="text/html; charset=UTF-8" %>
<%-- First page of the forward example. It writes nothing: jsp:forward discards the output so far
     and needs a response that has not been sent yet --%>
<c:set var="pageNote" value="Set by forward-source.jsp in page scope"/>
<jsp:useBean id="forwardedBook" class="com.bookverse.beans.BookBean" scope="request"/>
<jsp:setProperty name="forwardedBook" property="title" value="Book prepared by forward-source.jsp"/>
<jsp:forward page="/WEB-INF/views/admin/demo/forward-target.jsp">
    <jsp:param name="sentBy" value="forward-source.jsp"/>
</jsp:forward>
