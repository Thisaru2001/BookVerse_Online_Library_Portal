# Project architecture

## Overview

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
[Request flow](#request-flow) for examples.

`AppContextListener` prepares the database at startup, publishes all services in application scope as one
`ServiceRegistry`, and closes the database at shutdown. Every 10 minutes it also marks late loans as
overdue and expires approved reservations that were not collected.

## Project structure

```text
BookVerse_Online_Library_Portal
|-- pom.xml                      Build, dependencies, Tomcat for tests and local use
|-- mvnw, mvnw.cmd, .mvn/        Maven Wrapper
|-- README.md
|-- docs/                        Documentation
`-- src
    |-- main
    |   |-- java/com/bookverse
    |   |   |-- beans            JavaBeans
    |   |   |-- controller       Servlets
    |   |   |-- dao              Connections, transactions, database initialization
    |   |   |-- exception        Application exceptions
    |   |   |-- filter           Servlet filters
    |   |   |-- listener         Startup, shutdown, new sessions
    |   |   |-- model            Enums
    |   |   |-- repository       Interfaces; SQL in repository.jdbc
    |   |   |-- service          Business rules
    |   |   |-- tags             Tag handlers and EL functions
    |   |   `-- util             Helpers
    |   |-- resources            application.properties, logback.xml, db/*.sql
    |   `-- webapp
    |       |-- index.jsp        Redirects to /home
    |       |-- assets           CSS, JavaScript, images
    |       `-- WEB-INF
    |           |-- web.xml      Filters, session, error pages, JSP settings
    |           |-- jspf         Page fragments
    |           |-- tags         Tag files
    |           |-- tlds         bookverse.tld
    |           `-- views        JSP pages, with admin, error and shared
    `-- test                     Tests, same packages as main
```

## Packages (`com.bookverse`)

| Package | Responsibility |
| --- | --- |
| `beans` | JavaBeans that carry data between the layers and the views |
| `model` | Enums for roles, statuses, announcement categories and activity types |
| `controller` | Servlets, one per route, based on `BaseController` |
| `service` | Business rules, access checks and transaction boundaries |
| `repository` | Interfaces for storing beans; the SQL is in `repository.jdbc` |
| `dao` | Connection pool, prepared statements, transactions, database initialization |
| `filter` | Encoding, logging, security headers, login, roles and CSRF tokens. See [Security](TECHNICAL_IMPLEMENTATION.md#security) |
| `listener` | Application startup and shutdown; CSRF token of new sessions |
| `tags` | Java handlers of custom tags and EL functions |
| `util` | Configuration, validation, password hashing, session and redirect helpers |
| `exception` | Application exceptions |

## User interface

- **Layout:** every view uses `<t:layout>`, which adds the header, messages and footer. With
  `sidebar="true"` it also shows the menu of the user's role.
- **Components:** tag files such as `bookCard`, `field`, `statCard`, `statusBadge`, `emptyState` and
  `pagination`. Colours and spacing are variables at the top of `assets/css/main.css`.
- **Covers:** a book without a cover image, or whose image cannot be loaded, gets a cover drawn from its
  title and author.
- **JavaScript** (`assets/js/main.js`) adds the mobile menu, immediate search filters, validation messages,
  confirmation dialogs and closable messages. Everything else works without it, because the server
  validates all input. Confirmation dialogs are the exception: without JavaScript there is none.

## Request flow

### Layers

| Step | Layer | Responsibility | Must not |
| --- | --- | --- | --- |
| 1 | Filter | Logs the request; checks login, role and CSRF token | Contain library rules |
| 2 | Controller (servlet) | Reads parameters, calls services, selects a view or redirect | Contain rules or SQL |
| 3 | Service | Library rules, permissions, validation, transactions | Know about HTTP or SQL |
| 4 | Repository | SQL, conversion between rows and JavaBeans | Contain rules |
| 5 | View (JSP) | Displays the JavaBeans in the request | Call services or the database |

### Example 1: showing a page

A member opens `GET /reservations`.

1. `CharacterEncodingFilter`, `LoggingFilter` and `SecurityHeadersFilter` prepare the request and response.
2. `AuthenticationFilter` reads the user from the session and reloads the account. Visitors are redirected to
   `/login?next=...`. `AuthorizationFilter` answers other roles with status 403.
3. `ReservationServlet.doGet` calls `ReservationService.getReservationsByMember`.
4. The service checks that the user may see these records and calls `ReservationRepository`.
5. The repository runs a prepared statement and returns a list of `ReservationBean`.
6. The servlet stores the list as a request attribute and forwards to `/WEB-INF/views/my-reservations.jsp`.
7. The JSP displays the list with EL and JSTL.

### Example 2: submitting a form

The member presses Reserve, which sends `POST /reservations` with `action=create` and `bookId`.

1. The filters run as above. `CsrfFilter` also compares the hidden field `csrfToken` with the session.
2. `ReservationServlet.doPost` checks that `bookId` is a positive number and calls
   `ReservationService.reserve`. A malformed id gives status 400.
3. The service opens a transaction, locks the book, checks the rules and saves the reservation. If
   anything fails, the transaction is rolled back.
4. The servlet stores a message in the session and **redirects** to `/reservations`
   (Post/Redirect/Get), so that reloading the page cannot submit the form twice.
5. The browser requests `GET /reservations`, which shows the message once.

### How errors reach the user

| Situation | Exception | Result |
| --- | --- | --- |
| Malformed id or unknown action | `BadRequestException` | Status 400, error page |
| Not permitted | `AccessDeniedException` | Status 403, error page |
| Form without valid CSRF token | None, `CsrfFilter` answers | Status 403, error page; login page if the session has expired |
| Record does not exist | `NotFoundException` | Status 404, error page |
| Invalid form field | `ValidationException` | Status 400, form with messages and the entered values |
| Library rule violated | `BusinessRuleException` | Message on the form or on the next page |
| Anything unexpected | Any other | Status 500, error page; details only in the log |

`BaseController` translates the first three for all servlets.

## Routes

Views are relative to `/WEB-INF/views/`. All services use the repositories of the same name, plus the
ones of related records.

### Public

| Route | Method | Controller | Service | View or redirect |
| --- | --- | --- | --- | --- |
| `/home` | GET | `HomeServlet` | `StatisticsService`, `BookService`, `CategoryService`, `AnnouncementService` | `index.jsp` |
| `/login` | GET | `LoginServlet` | | `login.jsp` |
| `/login` | POST | `LoginServlet` | `AuthenticationService` | Requested page or dashboard |
| `/register` | GET | `RegisterServlet` | | `register.jsp` |
| `/register` | POST | `RegisterServlet` | `MemberService` | `/login` |
| `/logout` | POST | `LogoutServlet` | | `/home` |
| `/books` | GET | `BookServlet` | `BookService`, `CategoryService` | `books.jsp` |
| `/books/search` | GET | `SearchBookServlet` | `BookService`, `CategoryService` | `books.jsp` |
| `/books/details` | GET | `BookDetailsServlet` | `BookService`, `ReservationService` | `book-details.jsp` |
| `/announcements` | GET | `AnnouncementServlet` | `AnnouncementService` | `announcements.jsp` |

`/books/search` accepts `q` (title, author, ISBN or category), `category`, `available=true` and
`page`. A page has 12 books.

### Members only

| Route | Method | Controller | Service | View or redirect |
| --- | --- | --- | --- | --- |
| `/dashboard` | GET | `DashboardServlet` | `BorrowingService`, `ReservationService`, `BookService`, `AnnouncementService` | `dashboard.jsp` |
| `/reservations` | GET | `ReservationServlet` | `ReservationService`, `BookService` | `my-reservations.jsp` |
| `/reservations` | POST `create`, `cancel` | `ReservationServlet` | `ReservationService` | `/reservations` |
| `/borrowings` | GET | `BorrowingServlet` | `BorrowingService`, `BookService` | `my-borrowings.jsp` |
| `/reading-history` | GET | `ReadingHistoryServlet` | `BorrowingService`, `BookService` | `reading-history.jsp` |

### All logged-in users

| Route | Method | Controller | Service | View or redirect |
| --- | --- | --- | --- | --- |
| `/profile` | GET | `ProfileServlet` | `MemberService` | `profile.jsp` |
| `/profile` | POST `update`, `password` | `ProfileServlet` | `MemberService` | `/profile` |

### Administrators only

After a successful POST, each controller redirects to its own route.

| Route | GET | POST actions | Controller | Service | Views |
| --- | --- | --- | --- | --- | --- |
| `/admin/dashboard` | Figures | | `AdminDashboardServlet` | `StatisticsService`, `PortalInfoService`, `ReservationService`, `MemberService`, `BookService` | `admin/dashboard.jsp` |
| `/admin/books` | List with `q` and `page`, `action=new`, `action=edit&id=` | `create`, `update`, `delete` | `AdminBookServlet` | `BookService`, `CategoryService` | `admin/books.jsp`, `admin/book-form.jsp` |
| `/admin/categories` | List, `action=edit&id=` | `create`, `update`, `delete` | `AdminCategoryServlet` | `CategoryService` | `admin/categories.jsp` |
| `/admin/members` | List | `activate`, `deactivate` | `AdminMemberServlet` | `MemberService` | `admin/members.jsp` |
| `/admin/reservations` | List, `pending=true` | `approve`, `reject` | `AdminReservationServlet` | `ReservationService`, `BookService`, `MemberService` | `admin/reservations.jsp` |
| `/admin/borrowings` | List, `overdue=true` | `borrow`, `return` | `AdminBorrowingServlet` | `BorrowingService`, `BookService`, `MemberService` | `admin/borrowings.jsp` |
| `/admin/announcements` | List, `action=new`, `action=edit&id=` | `create`, `update`, `delete` | `AdminAnnouncementServlet` | `AnnouncementService` | `admin/announcements.jsp`, `admin/announcement-form.jsp` |
| `/admin/jsp-demo` | Demonstration, `example=forward`, `example=result` | `redirect` | `AdminJspDemoServlet` | `BookService`, `CategoryService` | `admin/jsp-demo.jsp`, `admin/demo/*.jsp` |
| `/admin/el-demo` | Demonstration | | `AdminElDemoServlet` | `BookService`, `CategoryService` | `admin/el-demo.jsp` |
| `/admin/bean-scope-demo` | Demonstration | | `AdminBeanScopeDemoServlet` | `BookService` | `admin/bean-scope-demo.jsp` |
| `/admin/jstl-demo` | Demonstration, `q=`, `copies=` | `redirect` | `AdminJstlDemoServlet` | `BookService`, `MemberService`, `ReservationService` | `admin/jstl-demo.jsp`, `admin/demo/jstl-redirect.jsp` |
| `/admin/custom-tag-demo` | Demonstration | | `AdminCustomTagDemoServlet` | `BookService`, `CategoryService` | `admin/custom-tag-demo.jsp` |

## Design patterns

The project brief asks for "at least one recognised Java EE Design Pattern (Model-View-Controller is mandatory;
additional patterns are encouraged)". BookVerse implements four of the six patterns of the unit. The other two are not
required and would add classes without a benefit here, so they are explained with an example instead.

"Implemented" means that the code named here has this structure.

| Pattern | Status | Code |
| --- | --- | --- |
| MVC | Implemented | `controller`, `beans` and `service`, `WEB-INF/views` |
| Intercepting Filter | Implemented | `filter` package, `web.xml` |
| Transfer Object | Implemented | `beans` package |
| Service Locator | Implemented in a simple form | `ServiceRegistry`, `BaseController.init` |
| Front Controller | Not implemented | Compare `BaseController` |
| Business Delegate | Not implemented | Compare the `service` package |

### MVC

- **Model:** the JavaBeans carry the data, and the services contain the rules.
- **View:** JSP files below `WEB-INF/views`. They display beans and contain no Java code: `scripting-invalid` in
  `web.xml` makes a page with a scriptlet fail to compile.
- **Controller:** servlets such as `ReservationServlet`. They read the request, call a service and select a view.

A JSP never calls a service, and a service knows nothing about HTTP.

### Intercepting Filter

Filters run before the servlet and each does one task: encoding, logging, security headers, login, role, CSRF token.
A filter either passes the request on or answers it. `web.xml` defines the order, so a filter can be added or removed
without a change to a servlet.

### Transfer Object

The beans carry data between the layers in one object. They are serializable and have no database access.

- `BookPage` groups a page of search results with its page numbers. `LibraryStatistics` groups all figures of the
  home page, so one service call is enough.
- `MemberBean` leaves the service layer without the password hash (`MemberService.withoutPasswordHash`).

The original pattern reduced remote calls between machines. Here all layers run in one process, so the benefit is a
clear interface between them.

### Service Locator

`AppContextListener` creates one `ServiceRegistry` at startup and stores it in application scope.
`BaseController.init` looks it up by name and gives every servlet access through `services()`.
`AuthenticationFilter` does the same.

It is simpler than the pattern in Java EE literature: there is no JNDI lookup and no cache of remote objects, because
all services are local. The services themselves do not use the registry. They receive what they need in their
constructor, so tests can create them without a server.

### Front Controller (not implemented)

With this pattern, one servlet receives every request and dispatches it to a handler, as the `DispatcherServlet` of
Spring MVC does.

BookVerse has one servlet per route instead (the Page Controller pattern). `BaseController` is a common superclass
with shared code for errors and views, but it is not a single entry point: the server selects the servlet from its
`@WebServlet` address.

**Why not here:** the tasks that a front controller usually centralizes are already in one place. Filters handle login,
roles, CSRF and logging, `BaseController` handles errors, and the servlet container handles routing.

This example is **not part of the application**. It shows what the pattern would look like:

```java
@WebServlet("/app/*")
public class FrontController extends HttpServlet {

    interface Command {
        /** Does the work and returns the name of the view. */
        String execute(HttpServletRequest request);
    }

    private final Map<String, Command> commands = Map.of(
            "/books", new ListBooksCommand(),
            "/announcements", new ListAnnouncementsCommand());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Command command = commands.get(request.getPathInfo());
        if (command == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String view = command.execute(request);
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }
}
```

### Business Delegate (not implemented)

A business delegate is an object in the presentation layer that hides how a remote service is found and called, and
translates its technical exceptions.

**Why not here:** BookVerse servlets call services in the same process. There is no remote access to hide, so a
delegate would only pass calls on. The services already translate technical problems to exceptions such as
`NotFoundException`.

This example is **not part of the application**. It assumes that reservations run on another server:

```java
public class ReservationDelegate {

    private final RemoteReservationService service = ServiceLocator.find(RemoteReservationService.class);

    public void reserve(int memberId, int bookId) {
        try {
            service.reserve(memberId, bookId);
        } catch (RemoteException e) {
            // The servlet needs no knowledge of remote calls
            throw new BusinessRuleException("Reservations are not available at the moment");
        }
    }
}
```

### Comparison

| Pattern | Advantages | Disadvantages | Use it when |
| --- | --- | --- | --- |
| MVC | Pages, rules and request handling can change separately; rules can be tested without a server | More classes than a single JSP | The application has more than a few pages |
| Front Controller | One place for routing and common tasks | Own dispatcher to maintain; a mistake there affects every page | Many routes share the same steps, or a framework provides it |
| Intercepting Filter | Tasks can be combined and reordered without changing servlets | The order matters; it is not visible in the servlet | The same check applies to many addresses |
| Business Delegate | Pages do not depend on the technology of remote services | An additional layer; useless for local calls | Services run on another server |
| Service Locator | One place to find services; clients need no creation code | Dependencies are hidden; a missing service is noticed only at runtime | Objects are created by the container, like servlets, and cannot receive dependencies |
| Transfer Object | One call instead of many; clear interface between layers | Objects must be kept in step with the data | Layers exchange groups of related values |

**Front Controller and Intercepting Filter:** both handle tasks common to many requests. A filter works before and
after the target and does not choose it. A front controller chooses the target.

**Service Locator and Business Delegate:** a locator finds a service, a delegate calls it for the client. A delegate
often uses a locator.

### Other patterns in the code

| Pattern | Code |
| --- | --- |
| Repository | Interfaces in `repository`, SQL in `repository.jdbc`. Services do not know the database |
| Service Layer | `service`: rules, permissions and transaction boundaries |
| Composite View | `layout.tag` assembles every page from header, menu, content and footer |
