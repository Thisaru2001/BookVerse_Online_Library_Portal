# Database design

BookVerse uses the embedded database H2 through JDBC. The schema is in `src/main/resources/db/schema.sql`, the sample
data in `sample-data.sql`.

## Entities

```mermaid
erDiagram
    CATEGORIES ||--o{ BOOKS : contains
    MEMBERS ||--o{ RESERVATIONS : makes
    BOOKS ||--o{ RESERVATIONS : "is reserved in"
    MEMBERS ||--o{ BORROWINGS : has
    BOOKS ||--o{ BORROWINGS : "is lent in"
    ANNOUNCEMENTS
```

All tables have an `id` that the database generates, and the columns `created_at` and `updated_at`.

| Table | Main columns | Rules enforced by the database |
| --- | --- | --- |
| `members` | `full_name`, `email`, `password_hash`, `phone`, `address`, `role`, `active` | Unique email in lower case; role is `MEMBER` or `ADMIN` |
| `categories` | `name`, `description` | Unique name |
| `books` | `isbn`, `title`, `author`, `publisher`, `description`, `category_id`, `publication_year`, `total_copies`, `available_copies`, `cover_image` | Unique ISBN; existing category; available copies between 0 and total |
| `reservations` | `member_id`, `book_id`, `reservation_date`, `status`, `expiry_date` | Existing member and book; known status; expiry after the reservation |
| `borrowings` | `member_id`, `book_id`, `borrow_date`, `due_date`, `return_date`, `status`, `fine_amount` | Existing member and book; dates in order; return date exactly when `RETURNED`; no negative fine |
| `announcements` | `title`, `content`, `category`, `published_at`, `active` | Known category |

- **Normalization:** each fact is stored once. The category of a book is a reference, for example.
- **Exception:** `available_copies` could be calculated from loans and reservations. It is stored because the
  catalogue needs it for every book. Changes happen in the same transaction as the loan or reservation.
- **Indexes:** H2 indexes keys and unique columns itself. Further indexes support search by title and author, and the
  selection of reservations, loans and announcements by status.

## Initialization

`DatabaseInitializer` runs at every start:

1. `schema.sql` creates tables that do not exist yet.
2. If there are no members, `sample-data.sql` adds 6 categories, 18 books and announcements, and the initializer adds
   three demo accounts with hashed passwords. This is one transaction, so a failure leaves no partial data.

The file is `.bookverse/bookverse.mv.db` in the user's home directory. To start afresh, stop the application and
delete that folder.

**Upgrade:** `schema.sql` also adapts databases of the version before `FULFILLED`. It replaces the check of the status
and changes collected reservations from `EXPIRED` to `FULFILLED`. They are recognised by the loan that was created in
the same transaction. Other changes of the schema need such a statement too, because there is no migration tool.

## Access

| Class | Task |
| --- | --- |
| `DatabaseConnection` | Connection pool |
| `JdbcExecutor` | Runs prepared statements; user input is always a parameter |
| `TransactionManager` | Commits, or rolls back after an exception |
| `Jdbc*Repository` | SQL of one table, conversion between rows and beans |

**Simultaneous requests:** loans, reservations and returns first lock the row of the book with `SELECT ... FOR
UPDATE`. Two members who want the last copy are served one after the other, and the second gets a message.
`CirculationTest` checks this with parallel threads.

## Library rules

- **Copies:** a loan takes one available copy and a return gives it back. An approved reservation also
  takes one, until the book is collected or the reservation is cancelled or expires.
- **Reservations:** see the statuses below. An approved one is held for 3 days (`library.reservation.holdDays`).
- **Loans:** they last 14 days unless the administrator chooses another due date, from tomorrow to 60 days ahead.
  `library.loan.days` and `library.loan.maxDays` are the settings. `BorrowingService` checks every loan, and the
  application does not start if the usual loan is longer than the longest one.
- **Fines:** every day after the due date costs the daily rate. The fine is stored on return.
- **Permissions:** administrators manage books, categories and announcements, approve reservations and
  record returns. Members see and change only their own records.
- **Deleting books:** not possible while a loan or reservation is active. Otherwise the book's closed
  loans and reservations are deleted with it.

### Reservation statuses

| Status | Meaning | May become |
| --- | --- | --- |
| `PENDING` | Waits for a decision | `APPROVED`, `CANCELLED`, `FULFILLED` |
| `APPROVED` | A copy is held until the deadline | `FULFILLED`, `CANCELLED`, `EXPIRED` |
| `FULFILLED` | The member collected the book: a loan was recorded | Final |
| `CANCELLED` | Withdrawn by the member or rejected by the library | Final |
| `EXPIRED` | Approved, but not collected before the deadline | Final |

`ReservationStatus.canChangeTo` contains these rules. A pending reservation is fulfilled without approval if the
member gets the book at the desk before a decision was made.

## Model layer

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
