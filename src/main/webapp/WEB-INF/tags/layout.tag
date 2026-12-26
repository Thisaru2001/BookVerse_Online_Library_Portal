<%@ tag description="Common page layout: head, header, main content and footer" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ tag import="com.bookverse.model.UserRole" %>
<%@ attribute name="title" required="true" description="Page title shown in the browser tab" %>
<%-- The include-prelude of web.xml applies to JSP pages only, so a tag file declares its own libraries --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bv" uri="https://bookverse.com/tags" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | BookVerse</title>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/assets/images/logo.svg'/>">
    <link rel="stylesheet" href="<c:url value='/assets/css/main.css'/>">
    <script src="<c:url value='/assets/js/main.js'/>" defer></script>
</head>
<body>
<header class="site-header">
    <div class="container site-header__inner">
        <a class="brand" href="<c:url value='/home'/>">
            <img src="<c:url value='/assets/images/logo.svg'/>" alt="" width="32" height="32">
            BookVerse
        </a>
        <nav class="site-nav" aria-label="Main navigation">
            <a class="nav-link" href="<c:url value='/home'/>">Home</a>
            <a class="nav-link" href="<c:url value='/books'/>">Books</a>
            <a class="nav-link" href="<c:url value='/announcements'/>">Announcements</a>
            <c:choose>
                <c:when test="${empty sessionScope.currentUser}">
                    <a class="nav-link" href="<c:url value='/login'/>">Log in</a>
                    <a class="nav-link" href="<c:url value='/register'/>">Register</a>
                </c:when>
                <c:otherwise>
                    <c:url var="dashboardUrl" value="${sessionScope.currentUser.role == UserRole.ADMIN.name() ? '/admin/dashboard' : '/dashboard'}"/>
                    <a class="nav-link" href="${dashboardUrl}">Dashboard</a>
                    <form method="post" action="<c:url value='/logout'/>">
                        <button class="link-button">Log out</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>
<main class="container">
    <c:if test="${not empty requestScope.flash}">
        <p class="message ${requestScope.flash.error ? 'message--error' : 'message--ok'}" role="status">
            <c:out value="${requestScope.flash.text}"/>
        </p>
    </c:if>
    <jsp:doBody/>
</main>
<footer class="site-footer">
    <div class="container">&copy; <bv:currentYear/> BookVerse Online Library Portal</div>
</footer>
</body>
</html>
