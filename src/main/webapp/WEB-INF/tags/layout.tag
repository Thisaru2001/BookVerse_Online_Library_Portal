<%@ tag description="Common page layout: head, header, optional sidebar, messages, content and footer" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ tag import="com.bookverse.model.UserRole" %>
<%@ attribute name="title" required="true" description="Page title shown in the browser tab" %>
<%@ attribute name="sidebar" type="java.lang.Boolean" description="Whether to show the menu of the logged-in user's area" %>
<%-- The include-prelude of web.xml applies to JSP pages only, so a tag file declares its own libraries --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bv" uri="https://bookverse.com/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="user" value="${sessionScope.currentUser}"/>
<c:set var="isAdmin" value="${user.role == UserRole.ADMIN.name()}"/>
<c:set var="hasSidebar" value="${sidebar and not empty user}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | BookVerse</title>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/assets/images/logo.svg'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/main.css'/>">
    <%-- Menus are collapsed only if the script that opens them can run --%>
    <script>document.documentElement.classList.add("js");</script>
    <script src="<c:url value='/assets/js/main.js'/>" defer></script>
</head>
<body>
<a class="skip-link" href="#main-content">Skip to content</a>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<%@ include file="/WEB-INF/jspf/flash.jspf" %>
<c:choose>
    <c:when test="${hasSidebar}">
        <div class="container with-sidebar">
            <%@ include file="/WEB-INF/jspf/sidebar.jspf" %>
            <main id="main-content" tabindex="-1"><jsp:doBody/></main>
        </div>
    </c:when>
    <c:otherwise>
        <main id="main-content" tabindex="-1"><jsp:doBody/></main>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
<%@ include file="/WEB-INF/jspf/confirm-dialog.jspf" %>
</body>
</html>
