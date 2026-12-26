<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminCustomTagDemoServlet. Model: featuredBooks, allBooks, categories --%>
<%-- The same library as bv, which web.xml declares for every page. A page chooses the prefix --%>
<%@ taglib prefix="library" uri="https://bookverse.com/tags" %>
<t:layout title="Custom tags" sidebar="true">
    <t:pageHeader title="Custom tags" lead="Each example shows its source code and, below it, the output of the real tag with live data."/>

    <h2>Tag files</h2>
    <div class="demo-list">
        <t:demoPanel title="t:pageHeader and t:welcome">
            <library:sourceCode>
                <t:pageHeader title="Manage books" lead="Optional explanation">
                    <a class="button" href="...">Add a book</a>
                </t:pageHeader>

                <t:welcome name="${sessionScope.currentUser.fullName}">...messages...</t:welcome>
            </library:sourceCode>
            <p>The heading of this page is written by t:pageHeader. t:welcome is the heading of the member dashboard. In both, title or name is a required attribute and the body is optional.</p>
        </t:demoPanel>

        <t:demoPanel title="t:bookCard and t:bookStatus">
            <library:sourceCode>
                <c:forEach var="book" items="${featuredBooks}" end="1">
                    <t:bookCard book="${book}"/>
                </c:forEach>
            </library:sourceCode>
            <div class="book-grid" id="tag-file-cards">
                <c:forEach var="book" items="${featuredBooks}" end="1"><t:bookCard book="${book}"/></c:forEach>
            </div>
            <p class="muted">The attribute has the type BookBean. The card uses t:bookStatus for its badge, so tag files can build on each other.</p>
        </t:demoPanel>

        <t:demoPanel title="t:emptyState">
            <library:sourceCode>
                <t:emptyState title="No books on this shelf" icon="book">
                    <a href="<c:url value='/admin/books?action=new'/>">Add a book</a>
                </t:emptyState>
            </library:sourceCode>
            <t:emptyState title="No books on this shelf" icon="book">
                <a href="<c:url value='/admin/books?action=new'/>">Add a book</a>
            </t:emptyState>
        </t:demoPanel>
    </div>

    <h2 class="section__title">Classic tags (TagSupport)</h2>
    <div class="demo-list">
        <t:demoPanel title="Welcome tag: SKIP_BODY, EVAL_BODY_INCLUDE and EVAL_PAGE">
            <library:sourceCode>
                <library:welcome name="${sessionScope.currentUser.fullName}">You have a name, so this body is shown.</library:welcome>
                <library:welcome name="">This body is skipped.</library:welcome>
            </library:sourceCode>
            <div id="classic-welcome">
                <library:welcome name="${sessionScope.currentUser.fullName}">You have a name, so this body is shown.</library:welcome>
                <library:welcome name="">This body is skipped.</library:welcome>
            </div>
            <p class="muted">doStartTag returns EVAL_BODY_INCLUDE for the first and SKIP_BODY for the second. doEndTag returns EVAL_PAGE, so the page goes on.</p>
        </t:demoPanel>

        <t:demoPanel title="Book status tag: EVAL_BODY_AGAIN">
            <library:sourceCode>
                <library:bookStatus items="${featuredBooks}" var="item" only="AVAILABLE">
                    <li><c:out value="${item.title}"/>: ${bookStatus.label}</li>
                </library:bookStatus>
            </library:sourceCode>
            <ul id="classic-status">
                <library:bookStatus items="${featuredBooks}" var="item" only="AVAILABLE">
                    <li><c:out value="${item.title}"/>: ${bookStatus.label}</li>
                </library:bookStatus>
            </ul>
            <p class="muted">After each pass, doAfterBody returns EVAL_BODY_AGAIN while there is another book, and then SKIP_BODY. var and only are optional attributes.</p>
        </t:demoPanel>

        <t:demoPanel title="Book status tag: SKIP_PAGE">
            <library:sourceCode>
                <library:bookStatus items="${books}" stopWhenEmpty="true">
                    <p><c:out value="${book.title}"/></p>
                </library:bookStatus>
                <p>Please bring your library card to collect these books.</p>
            </library:sourceCode>
            <div class="split">
                <div id="page-evaluated"><h4>With books</h4>
                    <jsp:include page="demo/collection-list.jsp"><jsp:param name="withBooks" value="true"/></jsp:include></div>
                <div id="page-skipped"><h4>Without books</h4>
                    <jsp:include page="demo/collection-list.jsp"><jsp:param name="withBooks" value="false"/></jsp:include></div>
            </div>
            <p class="muted">Without books, doEndTag returns SKIP_PAGE and the last line is missing. It ends the included page only, which is why this page continues.</p>
        </t:demoPanel>

        <t:demoPanel title="Scope tag: the PageContext API">
            <library:sourceCode>
                <c:set var="shelf" value="A3"/>
                <library:scopeOf name="shelf"/>
                <library:scopeOf name="featuredBooks"/>
                <library:scopeOf name="currentUser"/>
                <library:scopeOf name="applicationInfo"/>
                <library:scopeOf name="unknown"/>
            </library:sourceCode>
            <c:set var="shelf" value="A3"/>
            <ul id="page-context">
                <li>shelf: <library:scopeOf name="shelf"/></li>
                <li>featuredBooks: <library:scopeOf name="featuredBooks"/></li>
                <li>currentUser: <library:scopeOf name="currentUser"/></li>
                <li>applicationInfo: <library:scopeOf name="applicationInfo"/></li>
                <li>unknown: <library:scopeOf name="unknown"/></li>
            </ul>
            <p class="muted">The server gives every classic tag the PageContext of the page. This tag calls pageContext.getAttributesScope, which searches the four scopes in this order, and pageContext.getOut. The book status tag also uses setAttribute and removeAttribute.</p>
        </t:demoPanel>
    </div>

    <h2 class="section__title">Simple tags (SimpleTagSupport)</h2>
    <div class="demo-list">
        <t:demoPanel title="Library welcome: getJspContext and getJspBody">
            <library:sourceCode>
                <library:libraryWelcome>We are open ${initParam['library.openingHours']}.</library:libraryWelcome>
            </library:sourceCode>
            <div id="simple-welcome"><library:libraryWelcome>We are open <c:out value="${initParam['library.openingHours']}"/>.</library:libraryWelcome></div>
            <p class="muted">doTag does all the work. It reads the library's name through getJspContext and runs the body with getJspBody().invoke(null).</p>
        </t:demoPanel>

        <t:demoPanel title="Book count: a required attribute">
            <library:sourceCode>
                <library:bookCount value="${allBooks.size()}"/>
                <library:bookCount value="1"/>
                <library:bookCount value="0">The shelf is empty.</library:bookCount>
            </library:sourceCode>
            <ul id="simple-count">
                <li><library:bookCount value="${allBooks.size()}"/></li>
                <li><library:bookCount value="1"/></li>
                <li><library:bookCount value="0">The shelf is empty.</library:bookCount></li>
            </ul>
        </t:demoPanel>

        <t:demoPanel title="Member greeting: dynamic attributes">
            <library:sourceCode>
                <library:memberGreeting member="${sessionScope.currentUser}" id="greeting" class="lead" data-area="admin"/>
            </library:sourceCode>
            <library:memberGreeting member="${sessionScope.currentUser}" id="greeting" class="lead" data-area="admin"/>
            <p class="muted">member is declared in the TLD. id, class and data-area are not: the tag receives them through setDynamicAttribute and copies them to its paragraph.</p>
        </t:demoPanel>

        <section class="card demo">
            <h3>How the two models differ</h3>
            <table class="table">
                <thead><tr><th scope="col">Aspect</th><th scope="col">Classic (TagSupport)</th><th scope="col">Simple (SimpleTagSupport)</th></tr></thead>
                <tbody>
                    <tr><td data-label="Aspect">Methods</td><td data-label="Classic">doStartTag, doAfterBody, doEndTag</td><td data-label="Simple">doTag</td></tr>
                    <tr><td data-label="Aspect">Control</td><td data-label="Classic">Return constants</td><td data-label="Simple">Ordinary Java: call the body, or do not</td></tr>
                    <tr><td data-label="Aspect">Repeating the body</td><td data-label="Classic">EVAL_BODY_AGAIN</td><td data-label="Simple">A loop around getJspBody().invoke</td></tr>
                    <tr><td data-label="Aspect">Ending the page</td><td data-label="Classic">SKIP_PAGE</td><td data-label="Simple">SkipPageException</td></tr>
                    <tr><td data-label="Aspect">Instances</td><td data-label="Classic">May be reused, so state must be reset</td><td data-label="Simple">A new one for each use</td></tr>
                    <tr><td data-label="Aspect">Java code in the body</td><td data-label="Classic">Possible with body content JSP</td><td data-label="Simple">Never</td></tr>
                </tbody>
            </table>
        </section>
    </div>

    <h2 class="section__title">Parent and ancestor tags</h2>
    <div class="demo-list">
        <t:demoPanel title="Category and book: getParent and findAncestorWithClass">
            <library:sourceCode>
                <library:category name="Suggestions">
                    <library:book explain="true">Java Programming</library:book>
                    <c:if test="${true}">
                        <library:book explain="true">Web Components</library:book>
                    </c:if>
                </library:category>
            </library:sourceCode>
            <div id="parent-tags">
                <library:category name="Suggestions">
                    <library:book explain="true">Java Programming</library:book>
                    <c:if test="${true}">
                        <library:book explain="true">Web Components</library:book>
                    </c:if>
                </library:category>
            </div>
            <p class="muted">getParent returns the tag directly around: the category for the first book, c:if for the second. findAncestorWithClass searches further outwards until it finds a CategoryTag, so both books get their number from the category.</p>
        </t:demoPanel>

        <t:demoPanel title="The same tags with books of the catalogue">
            <library:sourceCode>
                <c:forEach var="category" items="${categories}" end="1">
                    <library:category name="${category.name}">
                        <c:forEach var="item" items="${allBooks}">
                            <c:if test="${item.category == category.name}">
                                <library:book><c:out value="${item.title}"/></library:book>
                            </c:if>
                        </c:forEach>
                    </library:category>
                </c:forEach>
            </library:sourceCode>
            <div id="catalogue-tags">
                <c:forEach var="category" items="${categories}" end="1">
                    <library:category name="${category.name}">
                        <c:forEach var="item" items="${allBooks}">
                            <c:if test="${item.category == category.name}">
                                <library:book><c:out value="${item.title}"/></library:book>
                            </c:if>
                        </c:forEach>
                    </library:category>
                </c:forEach>
            </div>
        </t:demoPanel>
    </div>

    <h2 class="section__title">TLD and body content</h2>
    <div class="demo-list">
        <t:demoPanel title="Registration in WEB-INF/tlds/bookverse.tld">
            <library:sourceCode>
                <tag>
                    <name>bookCount</name>
                    <tag-class>com.bookverse.tags.BookCountTag</tag-class>
                    <body-content>scriptless</body-content>
                    <attribute>
                        <name>value</name>
                        <required>true</required>
                        <rtexprvalue>true</rtexprvalue>
                        <type>int</type>
                    </attribute>
                </tag>
            </library:sourceCode>
            <p>The server finds the file by its address, which this page declares with the prefix library:</p>
            <library:sourceCode><%@ taglib prefix="library" uri="https://bookverse.com/tags" %></library:sourceCode>
        </t:demoPanel>

        <section class="card demo">
            <h3>Body content types</h3>
            <table class="table" id="body-content">
                <thead><tr><th scope="col">Type</th><th scope="col">Allowed in the body</th><th scope="col">Example</th><th scope="col">Output</th></tr></thead>
                <tbody>
                    <tr><td class="nowrap" data-label="Type">empty</td><td data-label="Allowed">Nothing</td><td class="nowrap" data-label="Example"><code>currentYear</code></td><td data-label="Output"><library:currentYear/></td></tr>
                    <tr><td class="nowrap" data-label="Type">scriptless</td><td data-label="Allowed">Text, EL and tags, but no Java code</td><td class="nowrap" data-label="Example"><code>bookCount</code></td><td data-label="Output"><library:bookCount value="0">${1 + 1} empty shelves</library:bookCount></td></tr>
                    <tr><td class="nowrap" data-label="Type">tagdependent</td><td data-label="Allowed">Any text. The server does not evaluate it</td><td class="nowrap" data-label="Example"><code>sourceCode</code></td><td data-label="Output"><library:sourceCode>${1 + 1} empty shelves</library:sourceCode></td></tr>
                    <tr><td class="nowrap" data-label="Type">JSP</td><td data-label="Allowed">Everything a page may contain. Classic tags only</td><td class="nowrap" data-label="Example"><code>book</code></td><td data-label="Output"><library:category><library:book>${1 + 1} empty shelves</library:book></library:category></td></tr>
                </tbody>
            </table>
            <p class="muted">JSP would also allow Java code. This application forbids it everywhere in web.xml.</p>
        </section>
    </div>
</t:layout>
