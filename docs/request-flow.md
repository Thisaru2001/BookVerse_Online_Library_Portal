# MVC request flow

This document shows how a request moves through the application and which classes serve each route.

## Layers

| Step | Layer | Responsibility | Must not |
| --- | --- | --- | --- |
| 1 | Filter | Logs the request; checks login and role | Contain library rules |
| 2 | Controller (servlet) | Reads parameters, calls services, selects a view or redirect | Contain rules or SQL |
| 3 | Service | Library rules, permissions, validation, transactions | Know about HTTP or SQL |
| 4 | Repository | SQL, conversion between rows and JavaBeans | Contain rules |
| 5 | View (JSP) | Displays the JavaBeans in the request | Call services or the database |

## Example 1: showing a page

A member opens `GET /reservations`.

1. `RequestLoggingFilter` starts timing the request.
2. `RoleFilter` (declared as `MemberAreaFilter`) reads the user from the session and reloads the account.
   Visitors are redirected to `/login?next=...`. Other roles get status 403.
3. `ReservationServlet.doGet` calls `ReservationService.getReservationsByMember`.
4. The service checks that the user may see these records and calls `ReservationRepository`.
5. The repository runs a prepared statement and returns a list of `ReservationBean`.
6. The servlet stores the list as a request attribute and forwards to `/WEB-INF/views/my-reservations.jsp`.
7. The JSP displays the list with EL and JSTL.

## Example 2: submitting a form

The member presses Reserve, which sends `POST /reservations` with `action=create` and `bookId`.

1. The filters run as above.
2. `ReservationServlet.doPost` checks that `bookId` is a positive number and calls
   `ReservationService.reserve`. A malformed id gives status 400.
3. The service opens a transaction, locks the book, checks the rules and saves the reservation. If
   anything fails, the transaction is rolled back.
4. The servlet stores a message in the session and **redirects** to `/reservations`
   (Post/Redirect/Get), so that reloading the page cannot submit the form twice.
5. The browser requests `GET /reservations`, which shows the message once.

## How errors reach the user

| Situation | Exception | Result |
| --- | --- | --- |
| Malformed id or unknown action | `BadRequestException` | Status 400, error page |
| Not permitted | `AccessDeniedException` | Status 403, error page |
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

## Security

- **Two checks:** `RoleFilter` protects the routes with the roles configured in `web.xml`, and the services check permissions again.
- **Current rights:** the account is reloaded on every protected request, so a deactivated member is
  logged out at once.
- **Session:** login starts a new session, which prevents session fixation. The cookie is `HttpOnly`
  and `SameSite=Lax`, so browsers do not send it with forms submitted by other sites. Tomcat also marks
  it `Secure` when the application runs over HTTPS.
- **Redirects:** the `next` parameter of the login is followed only if `SafeRedirect` recognizes it as a
  path inside this application.
- **Output:** pages write user input with `<c:out>`, which escapes HTML.
