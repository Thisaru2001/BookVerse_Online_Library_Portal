# BookVerse Online Library Portal

An online library portal built with JSP, Jakarta Servlets, JavaBeans, Expression Language, JSTL,
custom tags and tag files in an MVC architecture. It is an academic project for the
Web Component Development II assessment.

**Status: Phases 01 to 09 are complete** (foundation, model layer, database and services, controllers,
user interface, Expression Language and standard actions, JSTL Core tags, custom
tags, security).

## Technology

| Area | Choice |
| --- | --- |
| Language | Java 17 |
| Web APIs | Jakarta Servlet 6.0, JSP 3.1, EL 5.0, JSTL 3.0 (Jakarta EE 10) |
| Server | Apache Tomcat 10.1 |
| Database | H2 (embedded) through JDBC |
| Passwords | BCrypt |
| Logging | SLF4J and Logback |
| Tests | JUnit 5 |
| Build | Maven, WAR packaging |

## Requirements

- JDK 17 or newer, with `JAVA_HOME` pointing to it. The build always targets Java 17.
- Internet access for the first build.

Maven and Tomcat do not need to be installed: the Maven Wrapper (`mvnw`) downloads Maven, and the
Cargo plugin downloads Tomcat 10.1.

## Build and run

Windows PowerShell commands are shown. On Linux or macOS use `sh mvnw` instead of `.\mvnw.cmd`.

| Task | Command |
| --- | --- |
| Build the WAR and run the unit tests | `.\mvnw.cmd clean package` |
| Also run the integration tests on Tomcat | `.\mvnw.cmd clean verify` |
| Run the application | `.\mvnw.cmd package cargo:run` |

Then open <http://localhost:8081/bookverse/>. Press `Ctrl+C` to stop the server.

The default port is 8081 because 8080 is often taken, for example by an Oracle database. To use
another one, quote the option in PowerShell: `.\mvnw.cmd package cargo:run "-Dtomcat.port=9090"`.

### Deploying to an existing Tomcat 10.1

Copy `target/bookverse.war` to Tomcat's `webapps` directory and start Tomcat. The application is
served at `/bookverse`. Tomcat 9 and older cannot run it, because they use the `javax.*` APIs.

### IntelliJ IDEA

Open the folder that contains `pom.xml` and select a JDK 17 or newer as the project SDK. The
commands above work in the built-in terminal.

## Architecture

```text
Browser -> Filters (security, log) -> Servlet (controller)
                                      | calls
                                      v
                                   Service -> Repository -> DAO -> H2
                                      | returns a JavaBean
                                      v
                                   JSP view (EL, JSTL, custom tags) -> Browser
```

1. A servlet receives the request and calls a service.
2. The service returns a JavaBean, which the servlet stores as a request attribute.
3. The servlet forwards to a JSP below `WEB-INF/views`, which browsers cannot open directly.

After a successful form submission the servlet redirects instead (Post/Redirect/Get). See
[docs/request-flow.md](docs/request-flow.md) for all routes and for examples of the complete flow.

`AppContextListener` prepares the database at startup, publishes all services in application scope as one
`ServiceRegistry`, and closes the database at shutdown. Every 10 minutes it also marks late loans as
overdue and expires approved reservations that were not collected.

### Packages (`com.bookverse`)

| Package | Responsibility |
| --- | --- |
| `beans` | JavaBeans that carry data between the layers and the views |
| `model` | Enums for roles, statuses, announcement categories and activity types |
| `controller` | Servlets, one per route, based on `BaseController` |
| `service` | Business rules, access checks and transaction boundaries |
| `repository` | Interfaces for storing beans; the SQL is in `repository.jdbc` |
| `dao` | Connection pool, prepared statements, transactions, database initialization |
| `filter` | Encoding, logging, security headers, login, roles and CSRF tokens. See [Security](#security) |
| `listener` | Application startup and shutdown; CSRF token of new sessions |
| `tags` | Java handlers of custom tags and EL functions |
| `util` | Configuration, validation, password hashing, session and redirect helpers |
| `exception` | Application exceptions |

### Model layer

| Bean | Represents | Enum used |
| --- | --- | --- |
| `BookBean` | A title with its copy counts | |
| `MemberBean` | A member or administrator | `UserRole` |
| `ReservationBean` | A request to hold a book | `ReservationStatus` |
| `BorrowingBean` | The loan of one copy | `BorrowingStatus` |
| `AnnouncementBean` | A notice to visitors | `AnnouncementCategory` |
| `CategoryBean` | A subject area of books | |

- **Validation:** setters accept any value. `validate()` returns messages by property name, which a
  page can show with `${errors.title}`. An empty map means the bean is valid.
- **Equality:** saved beans are equal when their ids match. A bean with id 0 equals only itself.
- **Text and enums:** roles, statuses and announcement categories are stored as the enum constant's
  name, for example `UserRole.ADMIN.name()`.

The beans work with the JSP standard actions:

```jsp
<jsp:useBean id="book" class="com.bookverse.beans.BookBean" scope="request"/>
<jsp:setProperty name="book" property="title" value="Java Programming"/>
<jsp:getProperty name="book" property="title"/>
```

`jsp:setProperty` converts text to numbers and booleans, but not to dates or `BigDecimal`. Pass those
as objects, for example `value="${dueDate}"`. `jsp:getProperty` does not escape HTML, so use
`<c:out>` for text entered by users.

### Database

The schema is in `src/main/resources/db/schema.sql`. All tables have creation and update timestamps.

| Table | Content | References |
| --- | --- | --- |
| `members` | Accounts; unique email | |
| `categories` | Subject areas; unique name | |
| `books` | Titles and copy counts; unique ISBN | `categories` |
| `reservations` | Requests to hold a book | `members`, `books` |
| `borrowings` | Loans and fines | `members`, `books` |
| `announcements` | Notices to visitors | |

### Library rules

- **Copies:** a loan takes one available copy and a return gives it back. An approved reservation also
  takes one, until the book is collected or the reservation is cancelled or expires.
- **Reservations:** they start as `PENDING` and may become `APPROVED`, `CANCELLED` or `EXPIRED`. An
  approved one is held for 3 days. Borrowing the book completes the reservation as `EXPIRED`.
- **Fines:** every day after the due date costs the daily rate. The fine is stored on return.
- **Permissions:** administrators manage books, categories and announcements, approve reservations and
  record returns. Members see and change only their own records.
- **Deleting books:** not possible while a loan or reservation is active. Otherwise the book's closed
  loans and reservations are deleted with it.

### Web resources (`src/main/webapp`)

| Path | Content |
| --- | --- |
| `index.jsp` | Welcome page, redirects to `/home` |
| `assets/` | CSS, JavaScript and images |
| `WEB-INF/web.xml` | Filters, session, welcome page, error pages, JSP settings, UTF-8 |
| `WEB-INF/views/` | JSP views and error pages |
| `WEB-INF/tags/` | Tag files: page layout and reusable components |
| `WEB-INF/tlds/` | Tag library descriptor of the Java custom tags and functions |
| `WEB-INF/jspf/` | Fragments: header, sidebar, messages, footer, confirmation dialog, `taglib` directives |

### User interface

- **Layout:** every view uses `<t:layout>`, which adds the header, messages and footer. With
  `sidebar="true"` it also shows the menu of the user's role.
- **Components:** tag files such as `bookCard`, `field`, `statCard`, `statusBadge`, `emptyState` and
  `pagination`. Colours and spacing are variables at the top of `assets/css/main.css`.
- **Covers:** a book without a cover image, or whose image cannot be loaded, gets a cover drawn from its
  title and author.
- **JavaScript** (`assets/js/main.js`) adds the mobile menu, immediate search filters, validation messages,
  confirmation dialogs and closable messages. Everything else works without it, because the server
  validates all input. Confirmation dialogs are the exception: without JavaScript there is none.
- **Reservation status:** `EXPIRED` is shown as "Closed", because it also ends a reservation whose book was
  collected.

### Where the assessed technologies are used

| Technology | Example |
| --- | --- |
| Servlet | `ReservationServlet` and the other controllers |
| JavaBean and EL | `BookBean`, read in `book-details.jsp` |
| JSTL | See [JSTL Core tags](#jstl-core-tags) |
| Custom tag (Java and TLD) | `<bv:bookCount>` in the catalogue. See [Custom tags](#custom-tags) |
| EL function (Java and TLD) | `${bv:date(borrowing.dueDate)}`, because JSTL cannot format `java.time` dates |
| Tag file | `<t:layout>`, the common page layout, and `<t:bookCard>`, a book in a list |

Scriptlets are disabled by `scripting-invalid` in `web.xml`: a JSP that contains one fails to compile.

## Expression Language and JSP standard actions

Three pages for administrators demonstrate these features with live data. Log in as administrator and
use the links under "JSP demonstrations" in the side menu.

| Page | Controller | Shows |
| --- | --- | --- |
| `/admin/jsp-demo` | `AdminJspDemoServlet` | The 11 implicit objects and the seven standard actions |
| `/admin/el-demo` | `AdminElDemoServlet` | Property access, operators, texts and collections |
| `/admin/bean-scope-demo` | `AdminBeanScopeDemoServlet` | The four bean scopes; include directive and `jsp:include` |

The expected outputs below are for the demo data and the administrator account.

### EL implicit objects

| Object | Contains | Example | Expected output |
| --- | --- | --- | --- |
| `pageScope` | Attributes of the current page | `${pageScope.pageHeading}` | `Implicit objects` |
| `requestScope` | Attributes of the current request | `${requestScope.searchMessage}` | `No search yet`, or `Books found: 6` |
| `sessionScope` | Attributes of the user's session | `${sessionScope.currentUser.fullName}` | `Library Administrator` |
| `applicationScope` | Attributes shared by all users | `${applicationScope.applicationInfo.name}` | `BookVerse Online Library Portal` |
| `param` | First value of each request parameter | `${param.q}` | `java` for `?q=java` |
| `paramValues` | All values of each parameter | `${fn:join(paramValues.categories, ', ')}` | `Fantasy, Fiction` if both are chosen |
| `header` | First value of each request header | `${header['User-Agent']}` | `Mozilla/5.0 ...` |
| `headerValues` | All values of each header | `${fn:join(headerValues['Accept-Language'], ' \| ')}` | `en-US,en;q=0.9` |
| `cookie` | Cookies sent by the browser | `${cookie.jspDemoLastVisit.value}` | `2026-01-15T10:30:00`; nothing on the first visit |
| `initParam` | Context parameters of `web.xml` | `${initParam['library.openingHours']}` | `Monday to Friday, 9:00 to 17:00` |
| `pageContext` | Request, response, session and servlet context | `${pageContext.request.method}` | `GET` |

An expression without a scope, such as `${book}`, searches page, request, session and application scope
in this order. EL does not escape HTML, so the pages write texts with `<c:out>`. They never show the
session id, cookie headers, email addresses or password hashes.

### EL operators

The examples use a book with the title `!Demo` in the category `Science`, published in 1999, with 3 of 3
copies available and no cover image. `JspDemoWebTest` creates it and checks these results.

| Kind | Operators | Example | Expected output |
| --- | --- | --- | --- |
| Property access | `.` | `${book.title}` | `!Demo` |
| Property access | `[]` | `${book['title']}` | `!Demo` |
| Arithmetic | `+` `-` `*` | `${book.totalCopies + 1}` | `4` |
| Arithmetic | `/` or `div` | `${book.totalCopies / 2}` | `1.5` |
| Arithmetic | `%` or `mod` | `${book.totalCopies % 2}` | `1` |
| Relational | `==` `!=` or `eq` `ne` | `${book.category != 'History'}` | `true` |
| Relational | `<` `>` `<=` `>=` or `lt` `gt` `le` `ge` | `${book.publicationYear < 2000}` | `true` |
| Logical | `&&` `\|\|` `!` or `and` `or` `not` | `${not book.available}` | `false` |
| Empty | `empty` | `${empty book.coverImage}` | `true` |
| Conditional | `? :` | `${book.available ? 'Can be borrowed' : 'Please wait'}` | `Can be borrowed` |
| Joining texts | `+=` | `${book.title += ' by ' += book.author}` | `!Demo by` and the author |
| List element | `[]` | `${books[0].title}` | `!Demo` |
| Map value | `[]` | `${bookCounts[categories[0].id]}` | Number of books in the first category |

Brackets are needed when a name is in a variable (`${book[property]}`) or contains special characters
(`${header['User-Agent']}`).

### Standard actions

| Action | Purpose | Used in |
| --- | --- | --- |
| `jsp:useBean` | Finds a bean in a scope, or creates it | `admin/jsp-demo.jsp`, `admin/bean-scope-demo.jsp` |
| `jsp:setProperty` | Sets a property from a value or a request parameter | The same pages |
| `jsp:getProperty` | Writes a property, without escaping HTML | The same pages |
| `jsp:include` | Runs another page and inserts its output | `admin/jsp-demo.jsp`, including `admin/demo/book-line.jsp` |
| `jsp:forward` | Passes the request on to another page | `admin/demo/forward-source.jsp` |
| `jsp:param` | Adds a parameter to an include or forward | The two pages above |
| `jsp:attribute` | Gives an attribute of the surrounding action a longer value | `admin/jsp-demo.jsp`, for `jsp:setProperty` and the custom tag `t:demoPanel` |

```jsp
<jsp:useBean id="suggestion" class="com.bookverse.beans.BookBean" scope="page"/>
<jsp:setProperty name="suggestion" property="title" value="Untitled suggestion"/>
<jsp:setProperty name="suggestion" property="title" param="q"/>
<jsp:setProperty name="suggestion" property="totalCopies" value="2"/>
<jsp:setProperty name="suggestion" property="description">
    <jsp:attribute name="value">Suggested by ${sessionScope.currentUser.fullName}</jsp:attribute>
</jsp:setProperty>
<c:out value="${suggestion.title}"/>, <jsp:getProperty name="suggestion" property="totalCopies"/>,
<c:out value="${suggestion.description}"/>
```

Expected output of the last two lines: `Untitled suggestion, 2, Suggested by Library Administrator`. With
`?q=Dune`, the title is `Dune`.

The application avoids `property="*"`, which copies every parameter with a matching name. A visitor could
set properties that the form does not offer, such as the role of a member.

### Bean scopes

| Scope | Lifetime | Example | Suitable for |
| --- | --- | --- | --- |
| `page` | The current JSP page | `pageBook` | Intermediate values of one page |
| `request` | One request with its forwards and includes | `requestBook` | Data a servlet passes to its view |
| `session` | One user, from login to logout | `sessionReader` | The logged-in user |
| `application` | All users, while the application runs | `applicationInfo` | Library rules; never data of members |

```jsp
<jsp:useBean id="sessionReader" class="com.bookverse.beans.MemberBean" scope="session">
    <jsp:setProperty name="sessionReader" property="createdAt" value="${now}"/>
</jsp:useBean>
${sessionScope.sessionReader.createdAt}
```

Expected output: the time of the first visit in this session. Reloading does not change it, because the
body of `jsp:useBean` runs only when the bean is created. Another user gets another bean.

`applicationInfo` is created by `AppContextListener`. The footer and the pages for loans and reservations
use it as well.

### Include directive or `jsp:include`

| | `<%@ include file="..." %>` | `<jsp:include page="..."/>` |
| --- | --- | --- |
| When | Once, when the page is compiled | On every request |
| What | The source code is copied into the page | The other page runs, its output is inserted |
| Page scope | Shared | Separate |
| Parameters, path chosen at runtime | No | Yes |
| Used for | Header, sidebar, messages, footer | One line per book in `/admin/jsp-demo` |

`/admin/bean-scope-demo` includes `scope-probe.jsp` in both ways. Expected output of its first line:

```text
Include directive:  Page scope: visible
jsp:include:        Page scope: not visible
```

### Forward or redirect

| | Forward | Redirect |
| --- | --- | --- |
| Performed by | The server | The browser, which sends a second request |
| Address in the browser | Unchanged | The new one |
| Request attributes | Kept | Lost |
| Target | A page or servlet of this application, also below `WEB-INF` | Any address |
| Used for | Showing the view of a servlet | After a successful form submission |

```jsp
<jsp:forward page="/WEB-INF/views/admin/demo/forward-target.jsp">
    <jsp:param name="sentBy" value="forward-source.jsp"/>
</jsp:forward>
```

Expected output of `forward-target.jsp`, reached by the buttons on `/admin/jsp-demo`:

| Expression | After the forward | After the redirect |
| --- | --- | --- |
| `${param.sentBy}` | `forward-source.jsp` | `(empty)` |
| `${requestScope.servletNote}` | `Set by the servlet in request scope` | `(empty)` |
| `${pageScope.pageNote}` | `(empty)` | `(empty)` |

## JSTL Core tags

`/admin/jstl-demo` (`AdminJstlDemoServlet`) shows the source code and the live result of every tag below.
All pages use the Jakarta version of the library, which matches Tomcat 10.1:

```jsp
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
```

`WEB-INF/jspf/taglibs.jspf` contains this line and `web.xml` includes it before every page. Tag files
declare the library themselves.

| Tag | Purpose | Used in the portal |
| --- | --- | --- |
| `c:out` | Writes a text with HTML escaped | All texts entered by users, such as titles and names |
| `c:set` | Creates a variable or sets a bean property | `isNew` in `admin/book-form.jsp` |
| `c:remove` | Deletes a variable | `bookTitle` after its loop in `admin/dashboard.jsp` |
| `c:if` | Shows its content under one condition | Overdue warning in `dashboard.jsp`, empty catalogue in `books.jsp` |
| `c:choose`, `c:when`, `c:otherwise` | Chooses one of several contents | Availability of a book in `bookStatus.tag` |
| `c:forEach` | Repeats its content for each element | Books, members, reservations and loans |
| `c:catch` | Stores an exception in a variable | Demonstration only |
| `c:url` | Adds the context path to an address | All links and form targets |
| `c:param` | Adds an encoded parameter | Page links in `pagination.tag` |
| `c:import` | Inserts the output of another page | Library rules in `my-borrowings.jsp` and `my-reservations.jsp` |
| `c:redirect` | Sends the browser to another address | `index.jsp`, which leads to `/home` |

**Escaping.** Expected output in the browser: `<b>Great</b> & useful`, as text and not in bold.

```jsp
<c:set var="comment" value="<b>Great</b> & useful"/>
<c:out value="${comment}"/>
```

**Lists and conditions.** Expected output: one line per book, such as `1. 1984 Available`, or the message if
nothing was found.

```jsp
<c:forEach var="book" items="${books}" varStatus="loop">
    ${loop.count}. <c:out value="${book.title}"/>
    <c:choose>
        <c:when test="${book.available}">Available</c:when>
        <c:when test="${book.totalCopies == 0}">No copies</c:when>
        <c:otherwise>All lent or held</c:otherwise>
    </c:choose>
</c:forEach>
<c:if test="${empty books}">No book contains this word.</c:if>
```

**Addresses.** Expected output: `/bookverse/books/search?q=C%23+%26+Java`

```jsp
<c:url var="searchUrl" value="/books/search">
    <c:param name="q" value="C# & Java"/>
</c:url>
<c:out value="${searchUrl}"/>
```

**Errors.** Expected output: `This is not a number.`

```jsp
<c:catch var="numberError">
    <fmt:parseNumber var="copies" value="three" parseLocale="en"/>
</c:catch>
<c:if test="${not empty numberError}">This is not a number.</c:if>
```

**Import.** Expected output: `You can keep a book for 14 days. ...`

```jsp
<c:import url="/WEB-INF/views/shared/library-rules.jsp">
    <c:param name="topic" value="loans"/>
</c:import>
```

Limits that the project keeps:

- JSTL decides what a page displays, never what a user may do. `AuthorizationFilter` and the services check
  permissions, even if a button is hidden.
- Library rules stay in the services. For example, the servlet and not the page counts overdue loans.
- `c:catch` does not replace validation, which happens before a page is shown.
- The address of `c:import` is always fixed. One taken from a request would let visitors read internal pages.

## Custom tags

`/admin/custom-tag-demo` (`AdminCustomTagDemoServlet`) shows source code and live output of the tags
below. There are three ways to write a custom tag:

| | Tag file | Classic tag | Simple tag |
| --- | --- | --- | --- |
| Written as | JSP code in `WEB-INF/tags` | Java class extending `TagSupport` | Java class extending `SimpleTagSupport` |
| Best for | Reusable HTML | Fine control of body and page | Logic with little HTML |
| Needs a TLD entry | No | Yes | Yes |
| In this project | `bookCard`, `welcome` and others | `WelcomeTag`, `BookStatusTag`, `CategoryTag`, `BookTag` | `LibraryWelcomeTag`, `BookCountTag`, `MemberGreetingTag`, `SourceCodeTag`, `CurrentYearTag` |

### Tag files

The name of the file is the name of the tag. `body-content` tells what the body may contain, and
`<jsp:doBody/>` inserts it. Attributes are read with EL.

```jsp
<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="name" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<h1>Welcome, <c:out value="${name}"/></h1>
<jsp:doBody/>
```

```jsp
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<t:welcome name="Nimal">You have a message.</t:welcome>
```

Expected output: `<h1>Welcome, Nimal</h1> You have a message.`

| Tag file | Attributes | Body | Used in |
| --- | --- | --- | --- |
| `welcome.tag` | `name` | Messages for the user | Member dashboard |
| `pageHeader.tag` | `title`, optional `lead` | Buttons next to the heading | Most pages |
| `bookStatus.tag` | `book` | `empty` | Book cards, book details, book tables |
| `bookCard.tag` | `book` | `empty` | Home page, catalogue, dashboard |
| `emptyState.tag` | `title`, optional `icon` | Next step | All lists |

### Life cycle of a classic tag

The server calls the methods of the handler in this order:

1. `setPageContext`, `setParent`, then a setter for each attribute.
2. `doStartTag`, at the opening tag.
3. The body, if `doStartTag` allows it, and `doAfterBody` after each pass.
4. `doEndTag`, at the closing tag.
5. `release`, when the server discards the handler. Until then it may reuse it, so `doStartTag` must reset
   the state of the previous use.

| Constant | Returned by | Meaning | Example |
| --- | --- | --- | --- |
| `SKIP_BODY` | `doStartTag`, `doAfterBody` | Do not process the body (again) | `WelcomeTag` without a name |
| `EVAL_BODY_INCLUDE` | `doStartTag` | Process the body | `WelcomeTag` with a name |
| `EVAL_BODY_AGAIN` | `doAfterBody` | Process the body once more | `BookStatusTag`, for each further book |
| `EVAL_PAGE` | `doEndTag` | Continue with the page | All, normally |
| `SKIP_PAGE` | `doEndTag` | Do not process the rest of the page | `BookStatusTag` with `stopWhenEmpty` |

`TagSupport` has defaults for all methods, so a class overrides only what it needs. `WelcomeTag` has no
`doAfterBody`, because the default ends the body after one pass.

```jsp
<bv:bookStatus items="${books}" only="AVAILABLE">
    <c:out value="${book.title}"/>: ${bookStatus.label}
</bv:bookStatus>
```

Expected output: one line for each available book, such as `The Hobbit: Available`.

### Life cycle of a simple tag

1. The server creates a new handler for every use, so no state can remain from an earlier one.
2. `setJspContext`, `setParent` if there is a surrounding tag, a setter for each attribute, and
   `setJspBody` if there is a body.
3. `doTag`, which does everything. `getJspContext()` gives access to the output and the scopes.
   `getJspBody().invoke(null)` writes the body, as often as the tag calls it.

There are no return constants. A simple tag ends the page by throwing `SkipPageException`.

`MemberGreetingTag` also implements `DynamicAttributes`. It accepts attributes that the TLD does not list:

```jsp
<bv:memberGreeting member="${sessionScope.currentUser}" class="lead" id="greeting"/>
```

Expected output: `<p class="lead" id="greeting">Hello, Library Administrator. </p>`

### Tag library descriptor

`WEB-INF/tlds/bookverse.tld` registers the Java handlers. It uses the schema `web-jsptaglibrary_3_1.xsd` of
Jakarta EE 10, and the tests validate it against this schema.

```xml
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
```

- A page that omits a required attribute, or uses an unknown one, does not compile.
- `rtexprvalue` permits an expression such as `${bookPage.totalBooks}` as value.
- `dynamic-attributes` permits attributes that are not listed.
- A page declares the library with its `uri`. The prefix is free: the portal uses `bv`, and the
  demonstration uses `library`.

### Parent and ancestor tags

```jsp
<library:category name="Suggestions">
    <library:book explain="true">Java Programming</library:book>
    <c:if test="${true}">
        <library:book explain="true">Web Components</library:book>
    </c:if>
</library:category>
```

Expected output:

```text
Suggestions
1. Java Programming (direct parent: CategoryTag)
2. Web Components (direct parent: IfTag)
Books in this category: 2
```

- The server tells every handler its surrounding tag with `setParent`. `getParent()` returns it.
- `findAncestorWithClass(this, CategoryTag.class)` follows the parents outwards until it finds a handler of
  this class, or returns null. `BookTag` uses it, so other tags may stand between book and category. It
  reports an error if there is no category.
- `getParent()` can only return classic tags. The server wraps a simple tag in a `TagAdapter`, and
  `getAdaptee()` returns the original.

### Body content types

| Type | Permitted in the body | Tag files | Simple tags | Classic tags | Example |
| --- | --- | --- | --- | --- | --- |
| `empty` | Nothing | Yes | Yes | Yes | `currentYear`, `bookCard.tag` |
| `scriptless` | Text, EL and tags, no Java code | Yes | Yes | Yes | `bookCount`, `welcome.tag` |
| `tagdependent` | Any text, which the server does not evaluate | Yes | Yes | Yes | `sourceCode` |
| `JSP` | Everything a page may contain | No | No | Yes | `welcome`, `category`, `book` |

With `${1 + 1}` as body, `scriptless` and `JSP` give `2`, while `tagdependent` gives `${1 + 1}`. Java code
would be possible with `JSP`, but `web.xml` forbids it in the whole application.

## Security

### Filters

The filters are declared in `web.xml`, because only this file guarantees their order.

| Order | Filter | Routes | Task |
| --- | --- | --- | --- |
| 1 | `CharacterEncodingFilter` | All | Reads form data as UTF-8, before anything reads a parameter |
| 2 | `LoggingFilter` | All | Gives the request an id; logs its outcome and unexpected errors |
| 3 | `SecurityHeadersFilter` | All, and error pages | Adds the security headers |
| 4 | `AuthenticationFilter` | Member area, `/profile`, `/admin/*` | Sends visitors to the login; reloads the account |
| 5 | `AuthorizationFilter` | Member area for `MEMBER`, `/admin/*` for `ADMIN` | Status 403 for other roles |
| 6 | `CsrfFilter` | All | Rejects forms without the token of the session |

`/home`, `/books`, `/announcements`, `/login`, `/register` and `/assets/*` are public. Their GET requests pass
filters 1, 2, 3 and 6 only, which never ask for a login.

### Accounts and sessions

- **Passwords** are stored as BCrypt hashes with a random salt. They need at least 8 characters and at most 72
  bytes, the limit of BCrypt. No page, log or session contains a hash.
- **Failed logins** always show the same message and take the same time, whether the email or the password was
  wrong.
- **Session fixation:** login discards the old session and starts a new one.
- **Stolen sessions:** the id is only in a cookie, never in an address. The cookie is `HttpOnly` and
  `SameSite=Lax`. Changing the password also changes the session id.
- **End of a session:** at logout, after 30 minutes without a request (`session-timeout` in `web.xml`), or at once
  when an administrator deactivates the account.

### Protection against attacks

| Attack | Protection |
| --- | --- |
| SQL injection | `JdbcExecutor` runs prepared statements only; user input is always a parameter |
| Cross-site scripting | `<c:out>` in pages and `Html.escape` in tag handlers. The Content-Security-Policy also blocks scripts that are not files of this site |
| Cross-site request forgery | Every form with method POST contains `<t:csrf/>`, and `CsrfFilter` checks the token. Every session has its own |
| Unauthorized access | Filters check login and role, and the services check again. Hidden buttons are only a convenience |
| Access to records of others | The member comes from the session. Services check the owner of a record before using its id |
| Open redirects | After login, `SafeRedirect` accepts only paths inside this application |
| Clickjacking | `frame-ancestors 'none'` and `X-Frame-Options: DENY` |

A new form needs the token directly after its start tag:

```jsp
<form method="post" action="<c:url value='/reservations'/>">
    <t:csrf/>
    ...
</form>
```

### Validation

The server checks all input. The checks in the browser only save the user a round trip.

| Form | Rules |
| --- | --- |
| Registration | Name with letters, valid and unused email, password length, equal repetition, optional phone with 7 to 15 digits |
| Book | ISBN with 10 or 13 digits that is not in use, title, author, existing category, year from 1000 to next year, 0 to 1000 copies |
| Reservation | Existing book with an available copy, no other active reservation of the member for it |
| Loan | Active member, existing book with an available or held copy, due date from tomorrow to 60 days ahead (`library.loan.maxDays`) |

### HTTPS

`security.https` is `false` by default, so that the portal works with plain HTTP on a local computer. Tomcat then
marks the session cookie `Secure` only for requests that arrive over HTTPS.

Set it to `true` where the portal is reachable over HTTPS only, for example behind a proxy:

```text
-Dbookverse.security.https=true
```

Cookies are then always `Secure`, and `Strict-Transport-Security` tells browsers to use HTTPS for a year. With plain
HTTP, nobody could log in with this setting.

### Errors and logs

- There are pages for the statuses 400, 403, 404 and 500, and one for all others. They never show exceptions.
- The page for status 500 shows a reference. Search the log for it to find the request and its stack trace.
- Log entries have key-value pairs, for example:

```text
2026-01-15 10:30:00.123 WARN  [3f9a1c2e] com.bookverse.filter.AuthorizationFilter - Access denied userId="2" path="/bookverse/admin/books"
```

- Failed logins, denied access and rejected forms are logged. Parameters are not, because they contain passwords
  and personal data.

### Known limits

- Repeated failed logins are logged but not slowed down or blocked.
- Changing the password does not end sessions that the same user started in other browsers.
- Registration tells whether an email is already registered, because the form has to explain the problem.
- The demo accounts have public passwords. Do not use them on a public server.

## Demo accounts

These accounts are created with a new database, **for local academic testing only**. Never deploy the
application publicly with them.

| Role | Email | Password |
| --- | --- | --- |
| Administrator | `admin@bookverse.test` | `Admin@123` |
| Member | `nimal@bookverse.test` | `Member@123` |
| Member | `amara@bookverse.test` | `Member@123` |

Log in at `/login`. New members can register at `/register`.

## Configuration

Settings are in `src/main/resources/application.properties`. A JVM system property with the prefix
`bookverse.` overrides a setting. This example uses a temporary in-memory database:

```powershell
.\mvnw.cmd package cargo:run "-Dcargo.jvmargs=-Dbookverse.db.url=jdbc:h2:mem:demo"
```

- **Database:** stored in `.bookverse` in the user's home directory and created on first start. Only one
  running application can use it at a time. To start afresh, stop the application and delete the folder.
- **HTTPS:** see [Security](#https).
- **Library rules:** loan period, longest loan, reservation period and daily fine are the `library.*` settings.
- **Logs:** written to the console and to `logs/bookverse.log` in the Tomcat directory. With
  `cargo:run` that is `target/cargo/configurations/tomcat10x/logs`.

## Tests

- **Unit tests** (`*Test`) cover the beans, database, repositories and business rules. Each database test
  has its own in-memory database. `JspStandardActionsTest` runs `src/test/webapp/beans.jsp` in Tomcat's
  JSP engine.
- **Web tests** (`*WebTest`) send requests to the complete application in an embedded Tomcat: login,
  registration, access control, search, reservations, loans, administration and invalid requests.
  `SiteCrawlerWebTest` follows every link as visitor, member and administrator, and checks each page for
  broken links, missing files, unlabelled fields and buttons without a function.
  `JspDemoWebTest` checks the results on the demonstration pages, including that users do not see each
  other's session beans. `JstlWebTest` does the same for the JSTL tags, on the demonstration page and in
  the portal. `CustomTagTest` compiles small pages with every custom tag, including wrong uses that must
  not compile. `SecurityWebTest` attacks the application: forged forms, SQL and script injection, expired and
  stolen sessions, ids of other members. It also checks headers, error pages and the content of the log.
- **Integration tests** (`*IT`) request the pages of the packaged WAR on a real Tomcat 10.1. They use
  port 18080 and an in-memory database, so they do not touch development data.

## Next: Phase 10

Pending its instructions.
