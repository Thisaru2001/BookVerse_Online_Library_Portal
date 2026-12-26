<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminBookServlet. Model: book, categories, errors --%>
<c:set var="isNew" value="${book.id == 0}"/>
<t:layout title="${isNew ? 'Add a book' : 'Edit book'}" sidebar="true">
    <t:pageHeader title="${isNew ? 'Add a book' : 'Edit book'}"/>
    <form class="card form form--wide" method="post" action="<c:url value='/admin/books'/>" data-validate>
        <t:csrf/>
        <c:if test="${not isNew}"><input type="hidden" name="id" value="${book.id}"></c:if>
        <t:field name="title" label="Title" value="${book.title}" required="true" maxlength="200"/>
        <t:field name="author" label="Author" value="${book.author}" required="true" maxlength="200" hint="Separate several authors with commas"/>
        <div class="form__row">
            <t:field name="isbn" label="ISBN" value="${book.isbn}" required="true" maxlength="17" hint="10 or 13 digits, hyphens allowed"/>
            <t:field name="category" label="Category" type="select" required="true">
                <option value="">Choose a category</option>
                <c:forEach var="category" items="${categories}">
                    <option ${category.name == book.category ? 'selected' : ''}><c:out value="${category.name}"/></option>
                </c:forEach>
            </t:field>
        </div>
        <div class="form__row">
            <t:field name="publicationYear" label="Year of publication" type="number" min="1000" value="${book.publicationYear == 0 ? '' : book.publicationYear}" required="true"/>
            <t:field name="totalCopies" label="Copies owned" type="number" min="0" max="1000" value="${isNew and book.totalCopies == 0 ? '' : book.totalCopies}" required="true"/>
        </div>
        <t:field name="publisher" label="Publisher" value="${book.publisher}" maxlength="100"/>
        <t:field name="coverImage" label="Cover image" value="${book.coverImage}" maxlength="255" hint="Address that starts with https://. Without one, a cover is drawn from title and author."/>
        <t:field name="description" label="Description" type="textarea" value="${book.description}" maxlength="2000"/>
        <div class="actions">
            <button class="button" name="action" value="${isNew ? 'create' : 'update'}">Save book</button>
            <a class="button button--secondary" href="<c:url value='/admin/books'/>">Back without saving</a>
        </div>
    </form>
</t:layout>
