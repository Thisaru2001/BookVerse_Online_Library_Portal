<%@ tag description="Heading of a personal page. The body may add messages for the user" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="name" required="true" description="Name of the user" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<h1>Welcome, <c:out value="${name}"/></h1>
<jsp:doBody/>
