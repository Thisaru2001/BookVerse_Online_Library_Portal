<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminJspDemoServlet. Model: featuredBooks, categories, searchMessage; parameters q and categories --%>
<t:layout title="JSP objects and actions" sidebar="true">
    <t:pageHeader title="JSP objects and actions"/>
    <p>The 11 implicit objects of the Expression Language and the JSP standard actions, used with live data. See also
        <a href="<c:url value='/admin/el-demo'/>">EL operators</a> and <a href="<c:url value='/admin/bean-scope-demo'/>">bean scopes</a>.</p>

    <h2>Implicit objects</h2>
    <form class="card toolbar" action="<c:url value='/admin/jsp-demo'/>">
        <div class="toolbar__grow">
            <label for="q">Search word</label>
            <input id="q" name="q" type="search" value="<c:out value='${param.q}'/>">
        </div>
        <fieldset class="checkbox-group">
            <legend>Categories</legend>
            <c:forEach var="category" items="${categories}">
                <c:set var="chosen" value="false"/>
                <c:forEach var="value" items="${paramValues.categories}">
                    <c:if test="${value == category.name}"><c:set var="chosen" value="true"/></c:if>
                </c:forEach>
                <label class="checkbox"><input type="checkbox" name="categories" value="<c:out value='${category.name}'/>" ${chosen ? 'checked' : ''}> <c:out value="${category.name}"/></label>
            </c:forEach>
        </fieldset>
        <button class="button"><t:icon name="search"/>Search</button>
        <p class="field__hint">Search to see how param, paramValues and requestScope change.</p>
    </form>

    <c:set var="pageHeading" value="Implicit objects"/>
    <t:exampleTable>
        <t:example code="\${pageScope.pageHeading}" note="Variable set by c:set in this page only"><c:out value="${pageScope.pageHeading}"/></t:example>
        <t:example code="\${requestScope.searchMessage}" note="Message the servlet stored for this request"><c:out value="${requestScope.searchMessage}"/></t:example>
        <t:example code="\${sessionScope.currentUser.fullName}" note="Logged-in user. The session holds no password hash"><c:out value="${sessionScope.currentUser.fullName}"/></t:example>
        <t:example code="\${applicationScope.applicationInfo.name}" note="Stored once at startup, shared by all users"><c:out value="${applicationScope.applicationInfo.name}"/></t:example>
        <t:example code="\${param.q}" note="First value of a request parameter"><c:out value="${empty param.q ? '(no search word)' : param.q}"/></t:example>
        <t:example code="\${fn:join(paramValues.categories, ', ')}" note="All values of a parameter, as an array"><c:out value="${empty paramValues.categories ? '(none chosen)' : fn:join(paramValues.categories, ', ')}"/></t:example>
        <t:example code="\${header['User-Agent']}" note="First value of a request header. The hyphen requires brackets"><c:out value="${empty header['User-Agent'] ? '(not sent)' : header['User-Agent']}"/></t:example>
        <t:example code="\${fn:join(headerValues['Accept-Language'], ' | ')}" note="All values of a request header, as an array"><c:out value="${empty headerValues['Accept-Language'] ? '(not sent)' : fn:join(headerValues['Accept-Language'], ' | ')}"/></t:example>
        <t:example code="\${cookie.jspDemoLastVisit.value}" note="Your last visit to this page, remembered by the browser"><c:out value="${empty cookie.jspDemoLastVisit ? '(first visit)' : cookie.jspDemoLastVisit.value}"/></t:example>
        <t:example code="\${initParam['library.openingHours']}" note="Context parameter from web.xml"><c:out value="${initParam['library.openingHours']}"/></t:example>
        <t:example code="\${pageContext.request.method}" note="Access to request, response, session and servlet context"><c:out value="${pageContext.request.method}"/></t:example>
        <t:example code="\${pageContext.request.contextPath}" note="Where the application is deployed"><c:out value="${pageContext.request.contextPath}"/></t:example>
    </t:exampleTable>
    <p class="muted">The session id, cookie headers and account details are deliberately not shown: a page must not reveal what could be used to take over a session.</p>

    <h2 class="section__title">Standard actions</h2>
    <div class="demo-list">
        <t:demoPanel title="jsp:useBean, jsp:setProperty and jsp:getProperty with BookBean">
            <jsp:attribute name="code">&lt;jsp:useBean id="suggestion" class="com.bookverse.beans.BookBean" scope="page"/&gt;
&lt;jsp:setProperty name="suggestion" property="title" value="Untitled suggestion"/&gt;
&lt;jsp:setProperty name="suggestion" property="title" param="q"/&gt;
&lt;jsp:setProperty name="suggestion" property="totalCopies" value="2"/&gt;
&lt;c:out value="\${suggestion.title}"/&gt;
&lt;jsp:getProperty name="suggestion" property="totalCopies"/&gt;</jsp:attribute>
            <jsp:body>
                <%-- With param, the title is replaced only if the request contains a value --%>
                <jsp:useBean id="suggestion" class="com.bookverse.beans.BookBean" scope="page"/>
                <jsp:setProperty name="suggestion" property="title" value="Untitled suggestion"/>
                <jsp:setProperty name="suggestion" property="title" param="q"/>
                <jsp:setProperty name="suggestion" property="totalCopies" value="2"/>
                <p>Purchase suggestion: <strong id="suggestion-title"><c:out value="${suggestion.title}"/></strong>,
                    copies: <strong id="suggestion-copies"><jsp:getProperty name="suggestion" property="totalCopies"/></strong></p>
                <p class="muted">The title is the search word above, if there is one. It is written with c:out, because jsp:getProperty does not escape HTML.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="The same actions with MemberBean">
            <jsp:attribute name="code">&lt;jsp:useBean id="reader" class="com.bookverse.beans.MemberBean" scope="request"/&gt;
&lt;jsp:setProperty name="reader" property="fullName" value="\${sessionScope.currentUser.fullName}"/&gt;
&lt;jsp:getProperty name="reader" property="role"/&gt;</jsp:attribute>
            <jsp:body>
                <jsp:useBean id="reader" class="com.bookverse.beans.MemberBean" scope="request"/>
                <jsp:setProperty name="reader" property="fullName" value="${sessionScope.currentUser.fullName}"/>
                <p>Library card for <strong id="reader-name"><c:out value="${reader.fullName}"/></strong>,
                    role of a new bean: <strong id="reader-role"><jsp:getProperty name="reader" property="role"/></strong></p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="jsp:include with jsp:param">
            <jsp:attribute name="code">&lt;c:forEach items="\${featuredBooks}" varStatus="loop"&gt;
    &lt;jsp:include page="/WEB-INF/views/admin/demo/book-line.jsp"&gt;
        &lt;jsp:param name="index" value="\${loop.index}"/&gt;
        &lt;jsp:param name="position" value="\${loop.count}"/&gt;
    &lt;/jsp:include&gt;
&lt;/c:forEach&gt;</jsp:attribute>
            <jsp:body>
                <ul class="item-list" id="included-books">
                    <c:forEach items="${featuredBooks}" varStatus="loop">
                        <jsp:include page="/WEB-INF/views/admin/demo/book-line.jsp">
                            <jsp:param name="index" value="${loop.index}"/>
                            <jsp:param name="position" value="${loop.count}"/>
                        </jsp:include>
                    </c:forEach>
                </ul>
                <p class="muted">The included page runs once per book, each time with other parameters. How this differs from the include directive is shown under <a href="<c:url value='/admin/bean-scope-demo'/>#include">bean scopes</a>.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="jsp:attribute">
            <jsp:attribute name="code">&lt;jsp:setProperty name="suggestion" property="description"&gt;
    &lt;jsp:attribute name="value"&gt;Suggested by \${sessionScope.currentUser.fullName}&lt;/jsp:attribute&gt;
&lt;/jsp:setProperty&gt;

&lt;t:demoPanel title="jsp:attribute"&gt;
    &lt;jsp:attribute name="code"&gt; ...markup of several lines... &lt;/jsp:attribute&gt;
    &lt;jsp:body&gt; ...the result... &lt;/jsp:body&gt;
&lt;/t:demoPanel&gt;</jsp:attribute>
            <jsp:body>
                <jsp:setProperty name="suggestion" property="description">
                    <jsp:attribute name="value">Suggested by ${sessionScope.currentUser.fullName}</jsp:attribute>
                </jsp:setProperty>
                <p id="suggestion-description"><c:out value="${suggestion.description}"/></p>
                <p class="muted">It gives an attribute of the surrounding action a value that is markup or a longer text. The source code box of every example here is passed this way to the custom tag t:demoPanel.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="jsp:forward with jsp:param, compared with a redirect">
            <jsp:attribute name="code">&lt;jsp:forward page="/WEB-INF/views/admin/demo/forward-target.jsp"&gt;
    &lt;jsp:param name="sentBy" value="forward-source.jsp"/&gt;
&lt;/jsp:forward&gt;</jsp:attribute>
            <jsp:body>
                <p>Both ways end at the same page, which shows what arrived.</p>
                <form class="actions" method="post" action="<c:url value='/admin/jsp-demo'/>">
                    <t:csrf/>
                    <a class="button button--secondary" href="<c:url value='/admin/jsp-demo?example=forward'/>">Try the forward</a>
                    <button class="button button--secondary" name="action" value="redirect">Try the redirect</button>
                </form>
            </jsp:body>
        </t:demoPanel>
    </div>
</t:layout>
