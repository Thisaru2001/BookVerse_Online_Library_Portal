<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminBookServlet. Model: book, categories, errors --%>
<c:set var="heading" value="${book.id == 0 ? 'Add a book' : 'Edit book'}"/>
<t:layout title="${heading}">
    <h1>${heading}</h1>
    <form class="card form" method="post" action="<c:url value='/admin/books'/>">
        <c:if test="${book.id != 0}"><input type="hidden" name="id" value="${book.id}"></c:if>
        <t:field name="isbn" label="ISBN" value="${book.isbn}" required="true"/>
        <t:field name="title" label="Title" value="${book.title}" required="true"/>
        <t:field name="author" label="Author" value="${book.author}" required="true"/>
        <t:field name="publisher" label="Publisher" value="${book.publisher}"/>
        <t:field name="description" label="Description" value="${book.description}"/>
        <div class="field">
            <label for="category">Category</label>
            <select id="category" name="category">
                <c:forEach var="category" items="${categories}">
                    <option ${category.name == book.category ? 'selected' : ''}><c:out value="${category.name}"/></option>
                </c:forEach>
            </select>
            <span class="field__error"><c:out value="${errors.category}"/></span>
        </div>
        <t:field name="publicationYear" label="Year" type="number" value="${book.publicationYear}" required="true"/>
        <t:field name="totalCopies" label="Copies" type="number" value="${book.totalCopies}" required="true"/>
        <t:field name="coverImage" label="Cover image path" value="${book.coverImage}"/>
        <button name="action" value="${book.id == 0 ? 'create' : 'update'}">Save</button>
    </form>
</t:layout>
