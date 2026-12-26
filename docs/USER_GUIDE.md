# User guide

Start the application as described in the [README](../README.md#build-and-run) and open
<http://localhost:8081/bookverse/>. The demo accounts are listed [there](../README.md#demo-accounts) too.

## Visitors

| Task | Steps |
| --- | --- |
| Find a book | **Books**, then enter a title, author, ISBN or category. The filters for category and availability apply at once |
| See details | Select the title. The badge shows how many copies are available |
| Read announcements | **Announcements** |
| Create an account | **Register**. Name, email and a password with at least 8 characters are required. Then log in |

## Members

After login, the dashboard shows loans, reservations, recently viewed books and announcements.

| Task | Steps |
| --- | --- |
| Reserve a book | Open the book and press **Reserve**. A book without available copies cannot be reserved |
| Follow a reservation | **My reservations**. After approval, a copy is held for 3 days |
| Cancel a reservation | **My reservations**, **Cancel** |
| See loans | **My loans**: due date, status and fine. An overdue book costs 10.00 per day |
| See finished loans | **Reading history** |
| Change details or password | **Profile** |

Reservation status: **Pending** waits for the library, **Approved** is ready to collect, **Cancelled** was withdrawn or
rejected, **Fulfilled** was collected, and **Expired** was not collected in time.

Books are lent and returned at the library desk by an administrator.

## Administrators

| Task | Steps |
| --- | --- |
| Manage books | **Books**: **Add a book**, **Edit**, **Delete**. A book with an active loan or reservation cannot be deleted |
| Manage categories | **Categories**. Only empty ones can be deleted |
| Decide on reservations | **Reservations** or the dashboard: **Approve** or **Reject** |
| Lend a book | **Loans**: choose member, book and due date, at most 60 days ahead, then **Lend book**. An active reservation of the member for this book becomes **Fulfilled** |
| Take a book back | **Loans**, **Return**. The fine is calculated |
| Block an account | **Members**, **Deactivate**. The member is logged out at once |
| Publish an announcement | **Announcements**, **Write an announcement**. Clear the box for publishing to hide it again |

The menu group **JSP demonstrations** contains the academic examples.

## Messages

| Message | Meaning |
| --- | --- |
| Your session has expired | There was no request for 30 minutes. Log in again |
| This form could not be verified | The page was open during a login or logout, or cookies are blocked. Reload it |
| Access denied | The page belongs to the other role |
| Something went wrong | Unexpected error. The reference number helps to find it in the log |
