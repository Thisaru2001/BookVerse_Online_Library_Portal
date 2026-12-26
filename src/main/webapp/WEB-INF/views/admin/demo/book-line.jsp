<%@ page contentType="text/html; charset=UTF-8" %>
<%-- Included by jsp-demo.jsp with jsp:include. Reads the parameters index and position, and the request attribute featuredBooks --%>
<c:set var="book" value="${requestScope.featuredBooks[param.index]}"/>
<li><span>${param.position}. <c:out value="${book.title}"/></span> <t:availability book="${book}"/></li>
