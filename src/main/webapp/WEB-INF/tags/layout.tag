<%@ tag description="Common page layout: head, header, main content and footer" pageEncoding="UTF-8" body-content="scriptless" %>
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
        <nav aria-label="Main navigation">
            <a class="nav-link" href="<c:url value='/home'/>">Home</a>
        </nav>
    </div>
</header>
<main class="container">
    <jsp:doBody/>
</main>
<footer class="site-footer">
    <div class="container">&copy; <bv:currentYear/> BookVerse Online Library Portal</div>
</footer>
</body>
</html>
