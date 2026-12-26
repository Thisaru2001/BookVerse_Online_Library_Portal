<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminElDemoServlet. Model: book (the first one), books, categories, bookCounts --%>
<t:layout title="EL operators" sidebar="true">
    <t:pageHeader title="EL operators"/>
    <p>Every result is computed from the catalogue. In these examples, <code>book</code> is
        <strong><c:out value="${book.title}"/></strong> and <code>books</code> is the first page of the catalogue.</p>

    <h2>Property access</h2>
    <t:exampleTable>
        <t:example code="\${book.title}" note="Dot: calls book.getTitle()"><c:out value="${book.title}"/></t:example>
        <t:example code="\${book['title']}" note="Brackets: the same property"><c:out value="${book['title']}"/></t:example>
        <c:set var="property" value="author"/>
        <t:example code="\${book[property]}" note="Brackets take a variable. Here, property is 'author'"><c:out value="${book[property]}"/></t:example>
        <t:example code="\${initParam['library.openingHours']}" note="Brackets are needed for names with special characters"><c:out value="${initParam['library.openingHours']}"/></t:example>
    </t:exampleTable>

    <h2>Arithmetic operators</h2>
    <t:exampleTable>
        <t:example code="\${book.totalCopies + 1}" note="Addition: copies after buying one more">${book.totalCopies + 1}</t:example>
        <t:example code="\${book.totalCopies - book.availableCopies}" note="Subtraction: copies lent or held">${book.totalCopies - book.availableCopies}</t:example>
        <t:example code="\${applicationInfo.dailyFine * 3}" note="Multiplication: fine for three days">${applicationInfo.dailyFine * 3}</t:example>
        <t:example code="\${book.totalCopies / 2}" note="Division, also written div. The result has decimals">${book.totalCopies / 2}</t:example>
        <t:example code="\${book.totalCopies % 2}" note="Remainder, also written mod">${book.totalCopies % 2}</t:example>
        <t:example code="\${(1 + 2) * 3}" note="Parentheses go first">${(1 + 2) * 3}</t:example>
    </t:exampleTable>

    <h2>Relational operators</h2>
    <t:exampleTable>
        <t:example code="\${book.availableCopies == book.totalCopies}" note="Equal, or eq: is every copy available?">${book.availableCopies == book.totalCopies}</t:example>
        <t:example code="\${book.category != 'History'}" note="Not equal, or ne. Compares the text, unlike Java">${book.category != 'History'}</t:example>
        <t:example code="\${book.publicationYear < 2000}" note="Less than, or lt">${book.publicationYear < 2000}</t:example>
        <t:example code="\${book.totalCopies > 100}" note="Greater than, or gt">${book.totalCopies > 100}</t:example>
        <t:example code="\${book.availableCopies <= book.totalCopies}" note="Less than or equal, or le">${book.availableCopies <= book.totalCopies}</t:example>
        <t:example code="\${book.totalCopies ge 1}" note="Greater than or equal, here as a word">${book.totalCopies ge 1}</t:example>
    </t:exampleTable>

    <h2>Logical operators</h2>
    <t:exampleTable>
        <t:example code="\${book.available && book.totalCopies > 1}" note="And: both must be true">${book.available && book.totalCopies > 1}</t:example>
        <t:example code="\${empty book.isbn || book.available}" note="Or: at least one must be true">${empty book.isbn || book.available}</t:example>
        <t:example code="\${not book.available}" note="Not, also written !">${not book.available}</t:example>
    </t:exampleTable>

    <h2>Empty and conditional operators</h2>
    <t:exampleTable>
        <t:example code="\${empty book.coverImage}" note="True for null, an empty text and an empty collection">${empty book.coverImage}</t:example>
        <t:example code="\${not empty books}" note="Does the catalogue have books?">${not empty books}</t:example>
        <t:example code="\${book.available ? 'Can be borrowed' : 'Please wait'}" note="Conditional: chooses one of two values">${book.available ? 'Can be borrowed' : 'Please wait'}</t:example>
    </t:exampleTable>

    <h2>Texts and collections</h2>
    <t:exampleTable>
        <t:example code="\${books[0].title}" note="List element by index"><c:out value="${books[0].title}"/></t:example>
        <t:example code="\${bookCounts[categories[0].id]}" note="Map value by key: books in the first category">${empty bookCounts[categories[0].id] ? 0 : bookCounts[categories[0].id]}</t:example>
        <t:example code="\${books.size()}" note="Method call on a list">${books.size()}</t:example>
        <t:example code="\${books.stream().filter(b -> b.available).count()}" note="Collection operation with a lambda">${books.stream().filter(b -> b.available).count()}</t:example>
        <t:example code="\${book.title += ' by ' += book.author}" note="Joins texts. The + operator only adds numbers"><c:out value="${book.title += ' by ' += book.author}"/></t:example>
        <t:example code="\${fn:toUpperCase(book.category)}" note="Function of the JSTL library"><c:out value="${fn:toUpperCase(book.category)}"/></t:example>
        <t:example code="\${fn:length(book.title)}" note="Length of a text or size of a collection">${fn:length(book.title)}</t:example>
    </t:exampleTable>
    <p class="muted">Texts from the database are written with c:out, because EL alone does not escape HTML.</p>
</t:layout>
