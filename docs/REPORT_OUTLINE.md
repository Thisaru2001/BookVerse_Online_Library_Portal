# Report outline

An outline for the assessment report. Each chapter lists what to write and where the facts are. Items in *italics* have
to be added by the author.

## 1. Cover page

*Title, module (Web Component Development II), student name and number, institute, lecturer, date.*

## 2. Introduction

- Purpose: an online portal for a library, with members and administrators.
- Scope: catalogue, reservations, loans, announcements, accounts.
- Technologies: see [README](../README.md#technology).
- *Personal motivation and learning goals.*

## 3. Requirements analysis

- Users: visitor, member, administrator, with their tasks from the [user guide](USER_GUIDE.md).
- Functional requirements: the seven workflows in the [testing report](TESTING_REPORT.md#workflows).
- Rules: copies, reservations, fines and permissions in the [database design](DATABASE_DESIGN.md#library-rules).
- Other requirements: security, responsive pages, no scriptlets.

## 4. Application planning

- The ten phases: foundation, model, database and services, controllers, pages, EL and standard actions, JSTL, custom
  tags, security, final integration. The Git history shows them.
- *Time plan and how it compared with reality.*

## 5. System architecture

- Layers and request flow: [project architecture](PROJECT_ARCHITECTURE.md).
- Entity diagram: [database design](DATABASE_DESIGN.md#entities).
- Example to explain: a member reserves a book, from the button to the database and back.

## 6. JSP application structure

- Views below `WEB-INF`, common layout, fragments, error pages.
- Life cycle of a JSP: translation, compilation, `jspInit`, `_jspService`, `jspDestroy`.
- Include directive compared with `jsp:include`.

## 7. Expression Language

- Dot and bracket operators, the other operators, the 11 implicit objects, with results from `/admin/jsp-demo` and
  `/admin/el-demo`.

## 8. JavaBeans

- Conventions: constructor without parameters, private fields, getters and setters, `Serializable`.
- Explain `BookBean` and `MemberBean`. Four scopes with `/admin/bean-scope-demo`.

## 9. JSP standard actions

- `useBean`, `setProperty`, `getProperty`, `include`, `forward`, `param`, `attribute`.
- Forward compared with redirect.

## 10. JSTL

- The Core tags in use, escaping with `c:out`, addresses with `c:url`. Source: `/admin/jstl-demo`.

## 11. Custom tags and tag files

- Tag files, classic and simple handlers with their life cycles, TLD, parent and ancestor tags, body content types,
  PageContext. Source: `/admin/custom-tag-demo` and the [technical documentation](TECHNICAL_IMPLEMENTATION.md#custom-tags).

## 12. Design pattern implementation

- Implemented: MVC, Intercepting Filter, Transfer Object, Service Locator in a simple form.
- Discussed only: Front Controller, Business Delegate. Say clearly that they are not in the code, and why.
- Source: [design patterns](PROJECT_ARCHITECTURE.md#design-patterns).

## 13. Testing and evaluation

- Levels, workflows and results: [testing report](TESTING_REPORT.md). Run the tests again before submission and use
  those results.
- *Own evaluation: what works well, what was difficult.*

## 14. Future improvements

- Block repeated failed logins; email notifications; password reset.
- A separate status for collected reservations, which are now closed as `EXPIRED`.
- A database server and a migration tool for more than one application instance.

## 15. Conclusion

- *Summary of what was achieved and learned, compared with the requirements of chapter 3.*

## 16. Appendices

- A: [assessment compliance](ASSESSMENT_COMPLIANCE.md)
- B: [routes](PROJECT_ARCHITECTURE.md#routes)
- C: Source code of one example per technology
- D: Installation guide from the README
- E: *Screenshots taken by the author.* Suggested: home page, catalogue, book details, member dashboard, reservations,
  administration dashboard, loans, each demonstration page, a validation error, a page on a phone, the test result in
  the terminal
- F: *References*
