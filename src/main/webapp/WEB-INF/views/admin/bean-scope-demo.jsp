<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminBeanScopeDemoServlet. Model: requestBook, now --%>
<jsp:useBean id="pageBook" class="com.bookverse.beans.BookBean" scope="page">
    <%-- The body of jsp:useBean runs only if the bean did not exist and was created --%>
    <jsp:setProperty name="pageBook" property="title" value="Draft in this page"/>
    <jsp:setProperty name="pageBook" property="description" value="${now}"/>
</jsp:useBean>
<jsp:useBean id="requestBook" class="com.bookverse.beans.BookBean" scope="request"/>
<jsp:useBean id="sessionReader" class="com.bookverse.beans.MemberBean" scope="session">
    <%-- Name only: no email or other account details are copied --%>
    <jsp:setProperty name="sessionReader" property="fullName" value="${sessionScope.currentUser.fullName}"/>
    <jsp:setProperty name="sessionReader" property="createdAt" value="${now}"/>
</jsp:useBean>
<jsp:useBean id="applicationInfo" class="com.bookverse.beans.ApplicationInfo" scope="application"/>
<t:layout title="Bean scopes" sidebar="true">
    <t:pageHeader title="Bean scopes"/>
    <p>Reload this page and compare the times: beans in page and request scope are new each time, the others stay.
        In another browser, the session bean differs, but the application bean is the same.</p>
    <table class="card table">
        <thead><tr><th scope="col">Scope</th><th scope="col">Available</th><th scope="col">Bean</th><th scope="col">Content</th><th scope="col">Since</th></tr></thead>
        <tbody>
            <tr>
                <td data-label="Scope"><strong class="nowrap">page</strong></td>
                <td data-label="Available">Only in the current JSP page</td>
                <td data-label="Bean"><span><code>pageBook</code> (BookBean)</span></td>
                <td data-label="Content"><c:out value="${pageScope.pageBook.title}"/></td>
                <td data-label="Since"><time class="timestamp" id="page-time">${fn:replace(pageScope.pageBook.description, 'T', ' ')}</time></td>
            </tr>
            <tr>
                <td data-label="Scope"><strong class="nowrap">request</strong></td>
                <td data-label="Available">During the current request, including forwards and includes</td>
                <td data-label="Bean"><span><code>requestBook</code> (BookBean)</span></td>
                <td data-label="Content"><c:out value="${requestScope.requestBook.title}"/>, loaded by the servlet</td>
                <td data-label="Since"><time class="timestamp" id="request-time">${fn:replace(requestScope.now, 'T', ' ')}</time></td>
            </tr>
            <tr>
                <td data-label="Scope"><strong class="nowrap">session</strong></td>
                <td data-label="Available">For one user, from login to logout</td>
                <td data-label="Bean"><span><code>sessionReader</code> (MemberBean)</span></td>
                <td data-label="Content"><c:out value="${sessionScope.sessionReader.fullName}"/></td>
                <td data-label="Since"><time class="timestamp" id="session-time">${fn:replace(sessionScope.sessionReader.createdAt, 'T', ' ')}</time></td>
            </tr>
            <tr>
                <td data-label="Scope"><strong class="nowrap">application</strong></td>
                <td data-label="Available">For all users, while the application runs</td>
                <td data-label="Bean"><span><code>applicationInfo</code> (ApplicationInfo)</span></td>
                <td data-label="Content">Loans last <jsp:getProperty name="applicationInfo" property="loanDays"/> days</td>
                <td data-label="Since"><time class="timestamp" id="application-time">${fn:replace(applicationScope.applicationInfo.startedAt, 'T', ' ')}</time></td>
            </tr>
        </tbody>
    </table>
    <p class="muted">Application scope is visible to everyone, so it holds library rules only and never data of members.</p>

    <div class="demo-list">
        <t:demoPanel title="Creating or finding a bean">
            <jsp:attribute name="code">&lt;jsp:useBean id="sessionReader" class="com.bookverse.beans.MemberBean" scope="session"&gt;
    &lt;jsp:setProperty name="sessionReader" property="fullName" value="\${sessionScope.currentUser.fullName}"/&gt;
    &lt;jsp:setProperty name="sessionReader" property="createdAt" value="\${now}"/&gt;
&lt;/jsp:useBean&gt;</jsp:attribute>
            <jsp:body>
                <p>jsp:useBean first looks for the bean in its scope. Only if there is none, it creates one and runs the body. This is why the session time stays the same when you reload.</p>
            </jsp:body>
        </t:demoPanel>
        <section class="card demo" id="include">
            <h2>Include directive or jsp:include</h2>
            <p>This page includes the same file in both ways. The file reports which beans it can see.</p>
            <div class="split">
                <div id="static-include">
                    <h3>Include directive</h3>
                    <pre class="code" tabindex="0">&lt;%@ include file="demo/scope-probe.jsp" %&gt;</pre>
                    <%@ include file="demo/scope-probe.jsp" %>
                    <p class="muted">Copied into this page when it is compiled, so it shares the page scope. Suits fixed parts: the header, sidebar and footer are included this way.</p>
                </div>
                <div id="dynamic-include">
                    <h3>jsp:include</h3>
                    <pre class="code" tabindex="0">&lt;jsp:include page="demo/scope-probe.jsp"/&gt;</pre>
                    <jsp:include page="demo/scope-probe.jsp"/>
                    <p class="muted">Runs as a page of its own on every request, with its own page scope. Suits parts that need parameters or are chosen at runtime.</p>
                </div>
            </div>
        </section>
    </div>
</t:layout>
