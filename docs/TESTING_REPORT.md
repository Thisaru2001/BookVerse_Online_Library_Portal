# Testing report

Results of 27 December 2026. Maven ran on JDK 21 under Windows 11 and compiled for Java 17. The numbers are from
Maven's result files, `target/surefire-reports` and `target/failsafe-reports`.

## Summary

| Command | Purpose | Result |
| --- | --- | --- |
| `mvnw clean test` | Unit, repository, service, web and security tests | 305 tests passed, BUILD SUCCESS |
| `mvnw clean package` | The same tests, then the WAR | BUILD SUCCESS, `bookverse.war` created |
| `mvnw clean verify` | All tests, including 9 on the packaged WAR in Tomcat 10.1 | 314 tests passed, BUILD SUCCESS |

Failures: 0. Skipped: 0.

## How the tests work

| Level | Environment | Database |
| --- | --- | --- |
| Unit | No server; tests of tags and beans use Tomcat's JSP engine | None |
| Repository, service | No server; a clock that the test can move | New in-memory database for each test |
| Web, security | Complete application in an embedded Tomcat, real HTTP requests | In-memory database for each run |
| Integration | Packaged WAR in a separate Tomcat 10.1, port 18080 | In-memory database |

No test uses the database of the running application. There are no tests of a servlet with simulated requests: the web
tests cover the controllers together with filters and pages.

## Automated tests

| Level | Class | Covers | Tests | Failed | Skipped |
| --- | --- | --- | --- | --- | --- |
| Unit | `BeanConventionsTest` | Bean conventions, equality, serialization | 47 | 0 | 0 |
| Unit | `BeanValidationTest` | Validation rules of the beans | 34 | 0 | 0 |
| Unit | `JspStandardActionsTest` | Beans with JSP standard actions | 1 | 0 | 0 |
| Unit | `EnumValuesTest` | Enums | 6 | 0 | 0 |
| Unit | `AppConfigTest` | Settings | 4 | 0 | 0 |
| Unit | `SafeRedirectTest` | Redirect targets stay in the application | 15 | 0 | 0 |
| Unit | `FunctionsTest` | EL functions | 2 | 0 | 0 |
| Unit | `CustomTagTest` | Every custom tag on small pages, also wrong uses | 31 | 0 | 0 |
| Repository | `DatabaseConnectionTest` | Connections | 2 | 0 | 0 |
| Repository | `DatabaseInitializerTest` | Schema, sample data, restart, upgrade, rollback | 7 | 0 | 0 |
| Repository | `RepositoryCrudTest` | Reading and writing each table | 7 | 0 | 0 |
| Service | `BookServiceTest` | Books, search, categories | 12 | 0 | 0 |
| Service | `CirculationTest` | Reservations, loans, fines, parallel requests | 19 | 0 | 0 |
| Service | `MemberServiceTest` | Accounts, login, permissions | 9 | 0 | 0 |
| Service | `StatisticsServiceTest` | Figures and recent activities | 2 | 0 | 0 |
| Web | `AdminWebTest` | Administration | 10 | 0 | 0 |
| Web | `MemberWebTest` | Catalogue, search, reservations, loans | 12 | 0 | 0 |
| Web | `ProfileWebTest` | Profile and password | 4 | 0 | 0 |
| Web | `JspDemoWebTest` | EL, standard actions, bean scopes | 10 | 0 | 0 |
| Web | `JstlWebTest` | JSTL Core tags | 11 | 0 | 0 |
| Web | `CustomTagWebTest` | Custom tags in the portal | 3 | 0 | 0 |
| Web | `JspCompilationTest` | Compiles all 38 JSP files | 1 | 0 | 0 |
| Web | `SiteCrawlerWebTest` | Follows every link in each role | 3 | 0 | 0 |
| Web | `WorkflowWebTest` | The seven workflows below | 7 | 0 | 0 |
| Security | `AuthenticationWebTest` | Registration, login, logout, roles | 24 | 0 | 0 |
| Security | `SecurityWebTest` | CSRF, injection, sessions, headers, error pages, log | 22 | 0 | 0 |
| Integration | `PortalIT` | The packaged WAR on Tomcat 10.1 | 9 | 0 | 0 |
| | **Total** | | **314** | **0** | **0** |

## Workflows

Each workflow is one test in `WorkflowWebTest`. It sends the requests of a browser and then reads the database
directly.

| Workflow | Checked | Result |
| --- | --- | --- |
| 1. Registration | Form, account created, password stored as BCrypt hash, second registration with the same email refused, login | Passed |
| 2. Login | Wrong password refused, new session id, dashboard, logout, old session id no longer valid | Passed |
| 3. Books | Catalogue, search, category filter, details, add, edit, delete, book without copies cannot be reserved | Passed |
| 4. Reservation | Reserve, second reservation refused, approval holds the copy, others refused, cancel, reject, `FULFILLED` after collection | Passed |
| 5. Borrowing | Lend, copies updated, current loans, fine of 20.00 after two days, return, copies restored | Passed |
| 6. Announcements | Create, visible to a member, update, deactivate | Passed |
| 7. Authorization | Member gets 403 on seven administration pages, visitor is sent to the login, administrator is admitted; a forbidden deletion changes nothing | Passed |

Special cases, such as parallel requests or a book that cannot be deleted, are in `CirculationTest`,
`MemberWebTest` and `AdminWebTest`.

## Browser checks

Before this release, scripts controlled Chrome against the WAR on a separate Tomcat 10.1.63. All 140 checks passed:

- Layout of the pages at widths of 360, 820 and 1280 pixels: nothing wider than the window.
- Menu, search filters, messages, confirmation dialogs, book covers and form validation.
- Login, reservation, cancellation and lending with the mouse actions of a user.
- No errors in the browser console.

These scripts are not part of the project. The Maven tests do not cover layout or JavaScript.

## Deployment

- `JspCompilationTest` compiles every JSP, including pages that no other test opens.
- `PortalIT` checks that the WAR contains JSTL, but not the Servlet, JSP and EL APIs that Tomcat provides.
- Tomcat 10.1.63 started and stopped the application without errors in its logs, also with a database file of the
  version before `FULFILLED`.

## Not tested

- Running on JDK 17 itself: the code is compiled for Java 17, but only JDK 21 was available.
- Firefox, Safari and real phones.
- HTTPS with a real certificate, and load by many users.

## Repeating the tests

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd test "-Dtest=WorkflowWebTest"
```
