<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of HomeServlet. Model: portalInfo (com.bookverse.beans.PortalInfo) --%>
<t:layout title="Home">
    <section class="hero">
        <h1>Welcome to BookVerse</h1>
        <p>Your online library portal.</p>
    </section>
    <section class="card">
        <h2>Portal status</h2>
        <dl class="details">
            <dt>Application</dt>
            <dd><c:out value="${portalInfo.name}"/></dd>
            <dt>Version</dt>
            <dd><c:out value="${portalInfo.version}"/></dd>
            <dt>Database</dt>
            <dd>
                <c:choose>
                    <c:when test="${portalInfo.databaseAvailable}">
                        <span class="badge badge--ok">Connected</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge badge--error">Unavailable</span>
                    </c:otherwise>
                </c:choose>
            </dd>
        </dl>
    </section>
</t:layout>
