# BookVerse Online Library Portal

An online library portal built with JSP, Jakarta Servlets, JavaBeans, Expression Language, JSTL,
custom tags and tag files in an MVC architecture. It is an academic project for the
Web Component Development II assessment.

**Status: Phase 01 (foundation and architecture) is complete.** Library features such as the
catalogue, accounts and loans are not implemented yet.

## Technology

| Area | Choice |
| --- | --- |
| Language | Java 17 |
| Web APIs | Jakarta Servlet 6.0, JSP 3.1, EL 5.0, JSTL 3.0 (Jakarta EE 10) |
| Server | Apache Tomcat 10.1 |
| Database | H2 (embedded) through JDBC |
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
Browser -> RequestLoggingFilter -> Servlet (controller)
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

`AppContextListener` creates the shared objects at startup and closes the database at shutdown.

### Packages (`com.bookverse`)

| Package | Responsibility |
| --- | --- |
| `beans` | JavaBeans read by the views |
| `model` | Domain entities (from Phase 02) |
| `controller` | Servlets |
| `service` | Business logic |
| `repository` | Domain-oriented access to entities (from Phase 02) |
| `dao` | JDBC access and the connection pool |
| `filter` | Servlet filters |
| `listener` | Application startup and shutdown |
| `tags` | Java handlers of custom tags |
| `util` | Configuration and helpers |
| `exception` | Application exceptions |

### Web resources (`src/main/webapp`)

| Path | Content |
| --- | --- |
| `index.jsp` | Welcome page, redirects to `/home` |
| `assets/` | CSS, JavaScript and images |
| `WEB-INF/web.xml` | Filter, session, welcome page, error pages, JSP settings, UTF-8 |
| `WEB-INF/views/` | JSP views and error pages |
| `WEB-INF/tags/` | Tag files, such as `layout.tag` |
| `WEB-INF/tlds/` | Tag library descriptor of the Java custom tags |
| `WEB-INF/jspf/` | JSP fragments, such as the shared `taglib` directives |

### Where the assessed technologies are used

| Technology | Example |
| --- | --- |
| Servlet | `HomeServlet` |
| JavaBean and EL | `PortalInfo`, read in `home.jsp` |
| JSTL | `c:out`, `c:choose` and `c:url` in the views, `c:redirect` in `index.jsp` |
| Custom tag (Java and TLD) | `<bv:currentYear/>` in the footer |
| Tag file | `<t:layout>`, the common page layout |

Scriptlets are disabled by `scripting-invalid` in `web.xml`: a JSP that contains one fails to compile.

## Configuration

Settings are in `src/main/resources/application.properties`. A JVM system property with the prefix
`bookverse.` overrides a setting. This example uses a temporary in-memory database:

```powershell
.\mvnw.cmd package cargo:run "-Dcargo.jvmargs=-Dbookverse.db.url=jdbc:h2:mem:demo"
```

- **Database:** stored in `.bookverse` in the user's home directory and created on first start.
- **Logs:** written to the console and to `logs/bookverse.log` in the Tomcat directory. With
  `cargo:run` that is `target/cargo/configurations/tomcat10x/logs`.

## Tests

- **Unit tests** (`*Test`) cover configuration loading and database access.
- **Integration tests** (`*IT`) request the pages of the packaged WAR on a real Tomcat 10.1. They use
  port 18080 and an in-memory database, so they do not touch development data.

## Next: Phase 02

Planned, pending the Phase 02 instructions: the database schema and sample data, the entities, and
the first DAOs, repositories and services.
