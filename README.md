# BookVerse Online Library Portal

An online library portal built with JSP, Jakarta Servlets, JavaBeans, Expression Language, JSTL,
custom tags and tag files in an MVC architecture. It is an academic project for the
Web Component Development II assessment.

**Status: Phases 01 to 05 are complete** (foundation, model layer, database and services, controllers,
user interface).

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
Browser -> Filters (logging, role) -> Servlet (controller)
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
| `filter` | Request logging and role-based access control |
| `listener` | Application startup and shutdown |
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
| `WEB-INF/web.xml` | Filter, session, welcome page, error pages, JSP settings, UTF-8 |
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
| JSTL | `c:out`, `c:choose` and `c:url` in the views, `c:redirect` in `index.jsp` |
| Custom tag (Java and TLD) | `<bv:currentYear/>` in the footer |
| EL function (Java and TLD) | `${bv:date(borrowing.dueDate)}`, because JSTL cannot format `java.time` dates |
| Tag file | `<t:layout>`, the common page layout, and `<t:bookCard>`, a book in a list |

Scriptlets are disabled by `scripting-invalid` in `web.xml`: a JSP that contains one fails to compile.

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
- **Library rules:** loan period, reservation period and daily fine are the `library.*` settings.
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
- **Integration tests** (`*IT`) request the pages of the packaged WAR on a real Tomcat 10.1. They use
  port 18080 and an in-memory database, so they do not touch development data.

## Next: Phase 06

Pending its instructions.
