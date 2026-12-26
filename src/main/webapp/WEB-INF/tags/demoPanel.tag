<%@ tag description="A demonstration: explanation, source code and the live result (the body)" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="code" fragment="true" description="Source code, passed with jsp:attribute because it is markup of several lines" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section class="card demo">
    <h3><c:out value="${title}"/></h3>
    <c:if test="${not empty code}"><pre class="code" tabindex="0"><jsp:invoke fragment="code"/></pre></c:if>
    <jsp:doBody/>
</section>
