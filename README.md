# BookVerse Online Library Portal

An online library portal built with JSP, Jakarta Servlets, JavaBeans, Expression Language, JSTL,
custom tags and tag files in an MVC architecture. It is an academic project for the
Web Component Development II assessment.

## Features

- **Visitors:** home page, catalogue with search and filters, book details, announcements, registration.
- **Members:** dashboard, reservations, loans with due dates and fines, reading history, profile and password.
- **Administrators:** dashboard, books, categories, members, reservations, loans, announcements.
- **JSP demonstrations:** EL, standard actions, bean scopes, JSTL and custom tags with source code and live output,
  below `/admin`.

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
| Build the WAR and run the unit and web tests | `.\mvnw.cmd clean package` |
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
- **HTTPS:** see [HTTPS](docs/TECHNICAL_IMPLEMENTATION.md#https).
- **Library rules:** loan period, longest loan, reservation period and daily fine are the `library.*` settings.
  The longest loan (`library.loan.maxDays`, 60) must not be shorter than the usual one (`library.loan.days`, 14).
- **Logs:** written to the console and to `logs/bookverse.log` in the Tomcat directory. With
  `cargo:run` that is `target/cargo/configurations/tomcat10x/logs`.

## Architecture in brief

```text
Browser -> Filters -> Servlet -> Service -> Repository -> H2
                         |
                         `-> JSP view (EL, JSTL, custom tags) -> Browser
```

Servlets read requests, services contain the rules, repositories contain the SQL, and JSP pages only display data. See
the [project architecture](docs/PROJECT_ARCHITECTURE.md).

## Documentation

| Document | Content |
| --- | --- |
| [User guide](docs/USER_GUIDE.md) | Tasks of visitors, members and administrators |
| [Project architecture](docs/PROJECT_ARCHITECTURE.md) | Layers, folders, request flow, [routes](docs/PROJECT_ARCHITECTURE.md#routes), design patterns |
| [Database design](docs/DATABASE_DESIGN.md) | Tables, initialization, transactions, library rules |
| [Technical implementation](docs/TECHNICAL_IMPLEMENTATION.md) | EL, standard actions, JSTL, custom tags, security |
| [Assessment compliance](docs/ASSESSMENT_COMPLIANCE.md) | Each requirement with code and test |
| [Testing report](docs/TESTING_REPORT.md) | Tests and results |
| [Report outline](docs/REPORT_OUTLINE.md) | Chapters of the assessment report |

## Tests

| Tests | Command |
| --- | --- |
| Unit, repository, service and web tests | `.\mvnw.cmd clean test` |
| All, with integration tests of the WAR on Tomcat 10.1 | `.\mvnw.cmd clean verify` |

All tests use in-memory databases and never touch your data. The integration tests use port 18080. See the
[testing report](docs/TESTING_REPORT.md).

## Known limitations

- Repeated failed logins are logged but not slowed down or blocked.
- Changing the password does not end sessions that the same user started in other browsers.
- Registration tells whether an email is already registered, because the form has to explain the problem.
- The demo accounts have public passwords. Do not use them on a public server.
- The embedded database can be used by one running application at a time, and there is no migration tool for changes
  to the schema.
- There are no emails, so members see decisions about reservations only in the portal.
- The Front Controller and Business Delegate patterns are documented but not implemented, because the brief does not
  require them. See [design patterns](docs/PROJECT_ARCHITECTURE.md#design-patterns).
