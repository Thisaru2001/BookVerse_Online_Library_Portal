<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminJstlDemoServlet. Model: books, members, reservations, booksById; parameters q, copies, redirected --%>
<%-- web.xml already declares the library for every page. It is repeated here to show the declaration --%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:layout title="JSTL Core tags" sidebar="true">
    <t:pageHeader title="JSTL Core tags"/>
    <p>Each example shows its source code and, below it, the result with live data. The library is declared with
        <code>&lt;%@ taglib prefix="c" uri="jakarta.tags.core" %&gt;</code>.</p>
    <c:if test="${param.redirected == 'true'}">
        <p class="alert alert--info" role="status" id="redirected"><t:icon name="check"/>The browser came here through c:redirect.</p>
    </c:if>

    <form class="card toolbar" action="<c:url value='/admin/jstl-demo'/>">
        <div class="toolbar__grow">
            <label for="q">Search word</label>
            <input id="q" name="q" type="search" value="<c:out value='${param.q}'/>">
        </div>
        <div>
            <label for="copies">Copies to order</label>
            <input id="copies" name="copies" value="<c:out value='${param.copies}'/>">
        </div>
        <button class="button">Apply to the examples</button>
        <p class="field__hint">Try a word that no book contains, HTML code, or letters instead of a number.</p>
    </form>

    <div class="demo-list">
        <t:demoPanel title="c:out">
            <jsp:attribute name="code">&lt;c:set var="comment" value="\${empty param.q ? '&lt;b&gt;Great&lt;/b&gt; &amp; useful' : param.q}"/&gt;
&lt;c:out value="\${comment}"/&gt;
&lt;c:out value="\${param.nickname}" default="No nickname"/&gt;</jsp:attribute>
            <jsp:body>
                <c:set var="comment" value="${empty param.q ? '<b>Great</b> & useful' : param.q}"/>
                <p>Escaped: <span id="out-escaped"><c:out value="${comment}"/></span></p>
                <p>With a default: <span id="out-default"><c:out value="${param.nickname}" default="No nickname"/></span></p>
                <p class="muted">HTML in the text is displayed, not executed. All texts from users are written this way.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:set and c:remove">
            <jsp:attribute name="code">&lt;c:set var="shelf" value="A3" scope="request"/&gt;
\${shelf}
&lt;c:remove var="shelf" scope="request"/&gt;
\${empty shelf ? 'removed' : shelf}

&lt;jsp:useBean id="draft" class="com.bookverse.beans.BookBean"/&gt;
&lt;c:set target="\${draft}" property="title" value="New title"/&gt;
\${draft.title}</jsp:attribute>
            <jsp:body>
                <c:set var="shelf" value="A3" scope="request"/>
                <p>Variable after c:set: <strong id="set-value">${shelf}</strong></p>
                <c:remove var="shelf" scope="request"/>
                <p>After c:remove: <strong id="removed-value">${empty shelf ? 'removed' : shelf}</strong></p>
                <jsp:useBean id="draft" class="com.bookverse.beans.BookBean"/>
                <c:set target="${draft}" property="title" value="New title"/>
                <p>Property of a bean: <strong id="set-property">${draft.title}</strong></p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:forEach, c:choose, c:when and c:otherwise with books">
            <jsp:attribute name="code">&lt;c:forEach var="book" items="\${books}" end="4" varStatus="loop"&gt;
    \${loop.count}. &lt;c:out value="\${book.title}"/&gt;
    &lt;c:choose&gt;
        &lt;c:when test="\${book.available}"&gt;Available&lt;/c:when&gt;
        &lt;c:when test="\${book.totalCopies == 0}"&gt;No copies&lt;/c:when&gt;
        &lt;c:otherwise&gt;All lent or held&lt;/c:otherwise&gt;
    &lt;/c:choose&gt;
&lt;/c:forEach&gt;
&lt;c:if test="\${empty books}"&gt;No book contains this word.&lt;/c:if&gt;</jsp:attribute>
            <jsp:body>
                <ul class="item-list" id="book-list">
                    <c:forEach var="book" items="${books}" end="4" varStatus="loop">
                        <li>
                            <span>${loop.count}. <c:out value="${book.title}"/></span>
                            <c:choose>
                                <c:when test="${book.available}"><span class="badge badge--ok">Available</span></c:when>
                                <c:when test="${book.totalCopies == 0}"><span class="badge badge--neutral">No copies</span></c:when>
                                <c:otherwise><span class="badge badge--neutral">All lent or held</span></c:otherwise>
                            </c:choose>
                        </li>
                    </c:forEach>
                </ul>
                <c:if test="${empty books}"><p id="no-books">No book contains this word.</p></c:if>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:forEach and c:if with members">
            <jsp:attribute name="code">&lt;c:forEach var="member" items="\${members}"&gt;
    &lt;c:out value="\${member.fullName}"/&gt;
    &lt;c:if test="\${member.role == UserRole.ADMIN.name()}"&gt;Administrator&lt;/c:if&gt;
    &lt;c:if test="\${not member.active}"&gt;Deactivated&lt;/c:if&gt;
&lt;/c:forEach&gt;</jsp:attribute>
            <jsp:body>
                <ul class="item-list" id="member-list">
                    <c:forEach var="member" items="${members}">
                        <li>
                            <span><c:out value="${member.fullName}"/></span>
                            <c:if test="${member.role == UserRole.ADMIN.name()}"><span class="badge">Administrator</span></c:if>
                            <c:if test="${not member.active}"><span class="badge badge--neutral">Deactivated</span></c:if>
                        </li>
                    </c:forEach>
                </ul>
                <p class="muted">c:if only decides what is displayed. Access is controlled by AuthorizationFilter and checked again in the services.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:forEach with reservations">
            <jsp:attribute name="code">&lt;c:forEach var="reservation" items="\${reservations}" end="4"&gt;
    &lt;c:out value="\${booksById[reservation.bookId].title}"/&gt;
    &lt;t:reservationStatus status="\${reservation.status}"/&gt;
&lt;/c:forEach&gt;
&lt;c:if test="\${empty reservations}"&gt;There are no reservations.&lt;/c:if&gt;</jsp:attribute>
            <jsp:body>
                <ul class="item-list" id="reservation-list">
                    <c:forEach var="reservation" items="${reservations}" end="4">
                        <li><span><c:out value="${booksById[reservation.bookId].title}"/></span> <t:reservationStatus status="${reservation.status}"/></li>
                    </c:forEach>
                </ul>
                <c:if test="${empty reservations}"><p>There are no reservations.</p></c:if>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:catch">
            <jsp:attribute name="code">&lt;c:catch var="numberError"&gt;
    &lt;fmt:parseNumber var="copies" value="\${empty param.copies ? 'three' : param.copies}" integerOnly="true" parseLocale="en"/&gt;
&lt;/c:catch&gt;
&lt;c:choose&gt;
    &lt;c:when test="\${not empty numberError}"&gt;This is not a number.&lt;/c:when&gt;
    &lt;c:otherwise&gt;Order \${copies} copies.&lt;/c:otherwise&gt;
&lt;/c:choose&gt;</jsp:attribute>
            <jsp:body>
                <c:catch var="numberError">
                    <fmt:parseNumber var="copies" value="${empty param.copies ? 'three' : param.copies}" integerOnly="true" parseLocale="en"/>
                </c:catch>
                <p id="catch-result">
                    <c:choose>
                        <c:when test="${not empty numberError}">"<c:out value="${empty param.copies ? 'three' : param.copies}"/>" is not a number. Caught: ${numberError.getClass().simpleName}</c:when>
                        <c:otherwise>Order ${copies} copies.</c:otherwise>
                    </c:choose>
                </p>
                <p class="muted">Without c:catch, the exception would end the page with status 500. In the rest of the application, servlets and services handle errors before a page is shown.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:url and c:param">
            <jsp:attribute name="code">&lt;c:url var="searchUrl" value="/books/search"&gt;
    &lt;c:param name="q" value="\${empty param.q ? 'C# &amp; Java' : param.q}"/&gt;
    &lt;c:param name="available" value="true"/&gt;
&lt;/c:url&gt;
&lt;a href="&lt;c:out value='\${searchUrl}'/&gt;"&gt;Search the catalogue&lt;/a&gt;</jsp:attribute>
            <jsp:body>
                <c:url var="searchUrl" value="/books/search">
                    <c:param name="q" value="${empty param.q ? 'C# & Java' : param.q}"/>
                    <c:param name="available" value="true"/>
                </c:url>
                <p><code id="built-url"><c:out value="${searchUrl}"/></code></p>
                <p><a href="<c:out value='${searchUrl}'/>">Search the catalogue</a></p>
                <p class="muted">c:url adds the context path, and c:param encodes special characters.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:import">
            <jsp:attribute name="code">&lt;c:import var="loanRules" url="/WEB-INF/views/shared/library-rules.jsp"&gt;
    &lt;c:param name="topic" value="loans"/&gt;
&lt;/c:import&gt;
\${loanRules}</jsp:attribute>
            <jsp:body>
                <c:import var="loanRules" url="/WEB-INF/views/shared/library-rules.jsp">
                    <c:param name="topic" value="loans"/>
                </c:import>
                <p id="imported">${loanRules}</p>
                <p class="muted">Unlike jsp:include, it can keep the result in a variable. The pages for loans and reservations use the same file. The address is fixed here: one taken from a request would let visitors read internal pages.</p>
            </jsp:body>
        </t:demoPanel>

        <t:demoPanel title="c:redirect">
            <jsp:attribute name="code">&lt;c:redirect url="/admin/jstl-demo"&gt;
    &lt;c:param name="redirected" value="true"/&gt;
&lt;/c:redirect&gt;</jsp:attribute>
            <jsp:body>
                <form method="post" action="<c:url value='/admin/jstl-demo'/>">
                    <t:csrf/>
                    <button class="button button--secondary" name="action" value="redirect">Try the redirect</button>
                </form>
                <p class="muted">The welcome page index.jsp uses it to lead to /home. Other redirects are decided in servlets.</p>
            </jsp:body>
        </t:demoPanel>
    </div>
</t:layout>
