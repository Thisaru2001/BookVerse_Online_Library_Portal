# Assessment compliance

An item is marked complete if the code exists and the named automated test passed. The results are in the
[testing report](TESTING_REPORT.md). Paths of pages are relative to `src/main/webapp/WEB-INF/views`, tags to
`src/main/webapp/WEB-INF/tags` and classes to `src/main/java/com/bookverse`. To see a feature, log in as
administrator and open the page in the last column.

## Pages, beans and Expression Language

| Requirement | Implementation | How it works | Test | Status | See |
| --- | --- | --- | --- | --- | --- |
| At least 8 functional JSP pages | 11 portal pages, such as `index.jsp`, `books.jsp`, `book-details.jsp`, `dashboard.jsp`, `my-reservations.jsp`; 9 administration pages, such as `admin/books.jsp`, `admin/borrowings.jsp`; 5 demonstrations | Servlets forward to them with data from the database | `SiteCrawlerWebTest`, `JspCompilationTest` | Complete | Every page |
| At least 2 JavaBeans | `beans/BookBean.java`, `beans/MemberBean.java` and others | Constructor without parameters, private fields, getters and setters, serializable | `BeanConventionsTest` | Complete | `/admin/jsp-demo` |
| EL usage | All pages; scriptlets are disabled in `web.xml` | Pages read beans and maps with `${...}` | `JspDemoWebTest`, `SiteCrawlerWebTest` | Complete | `/admin/el-demo` |
| Dot and collection operators | `admin/el-demo.jsp`, `my-reservations.jsp` | `${book.title}` calls the getter; `${booksById[id].title}` reads a map, list or array | `JspDemoWebTest.evaluatesTheOperators` | Complete | `/admin/el-demo` |
| All 11 EL implicit objects | `admin/jsp-demo.jsp` | pageScope, requestScope, sessionScope, applicationScope, param, paramValues, header, headerValues, cookie, initParam, pageContext | `JspDemoWebTest.showsAllElevenImplicitObjects` | Complete | `/admin/jsp-demo` |
| All four bean scopes | `admin/bean-scope-demo.jsp` | Beans in page, request, session and application scope show when they were created | `JspDemoWebTest.beansLiveAsLongAsTheirScope` | Complete | `/admin/bean-scope-demo` |

## Standard actions

| Requirement | Implementation | How it works | Test | Status | See |
| --- | --- | --- | --- | --- | --- |
| `jsp:useBean` | `admin/jsp-demo.jsp`, `admin/bean-scope-demo.jsp` | Finds a bean in a scope or creates it | `JspDemoWebTest.beansAreCreatedFilledAndRead`, `JspStandardActionsTest` | Complete | `/admin/jsp-demo` |
| `jsp:setProperty` | `admin/jsp-demo.jsp` | Sets a property from a value or a request parameter | Same | Complete | `/admin/jsp-demo` |
| `jsp:getProperty` | `admin/jsp-demo.jsp` | Writes a property, without escaping | Same | Complete | `/admin/jsp-demo` |
| `jsp:include` | `admin/jsp-demo.jsp`, `admin/demo/book-line.jsp` | Runs another page and inserts its output | `JspDemoWebTest.includesAPageWithParameters` | Complete | `/admin/jsp-demo` |
| `jsp:forward` | `admin/demo/forward-source.jsp`, `admin/demo/forward-target.jsp` | Passes the same request on; the address does not change | `JspDemoWebTest.forwardKeepsTheRequestAndRedirectStartsANewOne` | Complete | `/admin/jsp-demo?example=forward` |
| `jsp:param` | `admin/jsp-demo.jsp`, `admin/demo/forward-source.jsp` | Adds a parameter for the included or next page | Same two tests | Complete | `/admin/jsp-demo` |
| `jsp:attribute` | `admin/jsp-demo.jsp`, `demoPanel.tag` | Gives an attribute a value that is markup or a longer text | `JspDemoWebTest.beansAreCreatedFilledAndRead` | Complete | `/admin/jsp-demo` |

## JSTL and custom tags

| Requirement | Implementation | How it works | Test | Status | See |
| --- | --- | --- | --- | --- | --- |
| JSTL Core tags | `admin/jstl-demo.jsp` and all pages | out, set, remove, catch, if, choose, forEach, url, param, import, redirect | `JstlWebTest` | Complete | `/admin/jstl-demo` |
| Custom tags | `tags` package | 10 Java handlers and 3 EL functions with prefix `bv` | `CustomTagTest`, `FunctionsTest` | Complete | `/admin/custom-tag-demo` |
| Tag files | `welcome.tag`, `pageHeader.tag`, `bookCard.tag`, `bookStatus.tag`, `emptyState.tag`, `layout.tag` and others | JSP code with attributes and a body | `CustomTagTest.tagFilesUseAttributesAndBody`, `CustomTagTest.bookTagFilesShowEachStatus` | Complete | `/admin/custom-tag-demo` |
| Classic tag model | `tags/WelcomeTag.java`, `tags/BookStatusTag.java` | doStartTag, doAfterBody and doEndTag return SKIP_BODY, EVAL_BODY_INCLUDE, EVAL_BODY_AGAIN, EVAL_PAGE or SKIP_PAGE | `CustomTagTest.bookStatusTagRepeatsItsBody`, `CustomTagTest.bookStatusTagEndsThePageOnlyWhenAskedTo` | Complete | `/admin/custom-tag-demo` |
| Simple tag model | `tags/LibraryWelcomeTag.java`, `tags/BookCountTag.java`, `tags/MemberGreetingTag.java` | One method doTag; body through getJspBody; dynamic attributes | `CustomTagTest.bookCountUsesSingularPluralAndBody`, `CustomTagTest.memberGreetingAcceptsDynamicAttributes` | Complete | `/admin/custom-tag-demo` |
| TLD configuration | `src/main/webapp/WEB-INF/tlds/bookverse.tld` | Registers names, classes, attributes and body content; checked against the Jakarta schema | `CustomTagTest.tldMatchesTheHandlers` | Complete | `/admin/custom-tag-demo` |
| PageContext API | `tags/ScopeOfTag.java`, `tags/BookStatusTag.java`; EL object `pageContext` | getAttributesScope, setAttribute, removeAttribute, getOut | `CustomTagTest.scopeOfTagSearchesTheScopesInOrder`, `CustomTagWebTest.demoShowsTheOutputOfTheTags` | Complete | `/admin/custom-tag-demo` |
| Parent and ancestor tags | `tags/CategoryTag.java`, `tags/BookTag.java` | getParent returns the next outer tag; findAncestorWithClass searches further | `CustomTagTest.bookFindsItsCategory`, `CustomTagTest.bookOutsideACategoryIsAnError` | Complete | `/admin/custom-tag-demo` |
| JSP content constraints | `bookverse.tld`, `tags/SourceCodeTag.java` | empty, scriptless, tagdependent, JSP | `CustomTagTest.emptyTagsAcceptNoBody`, `CustomTagTest.onlyTheContentTypeJspAcceptsJavaCode`, `CustomTagTest.tagdependentBodyIsNotEvaluated` | Complete | `/admin/custom-tag-demo` |

## Architecture

| Requirement | Implementation | How it works | Test | Status | See |
| --- | --- | --- | --- | --- | --- |
| MVC architecture | `controller`, `service`, `beans`, `views` | Servlets call services and forward to JSP pages | `WorkflowWebTest` | Complete | [Architecture](PROJECT_ARCHITECTURE.md#mvc) |
| Intercepting Filter | `filter` package | Six filter classes, in the order of `web.xml` | `SecurityWebTest`, `AuthenticationWebTest` | Complete | [Architecture](PROJECT_ARCHITECTURE.md#intercepting-filter) |
| Transfer Object | `beans/BookPage.java`, `beans/LibraryStatistics.java` | One object carries related data between layers | `BookServiceTest`, `StatisticsServiceTest` | Complete | [Architecture](PROJECT_ARCHITECTURE.md#transfer-object) |
| Service Locator | `service/ServiceRegistry.java`, `controller/BaseController.java` | Servlets look up the services in application scope; local, without JNDI | All web tests use it | Complete, simple form | [Architecture](PROJECT_ARCHITECTURE.md#service-locator) |
| Front Controller | None | Explained with an example that is not part of the application | None | Not implemented, not required | [Architecture](PROJECT_ARCHITECTURE.md#front-controller-not-implemented) |
| Business Delegate | None | Explained with an example that is not part of the application | None | Not implemented, not required | [Architecture](PROJECT_ARCHITECTURE.md#business-delegate-not-implemented) |

The project brief requires "at least one recognised Java EE Design Pattern (Model-View-Controller is mandatory;
additional patterns are encouraged)". MVC and three more are implemented, so this requirement is met. The practical
examination covers all six: see the [comparison](PROJECT_ARCHITECTURE.md#comparison).
