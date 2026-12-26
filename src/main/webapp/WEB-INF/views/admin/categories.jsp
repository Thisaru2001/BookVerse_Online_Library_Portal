<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminCategoryServlet. Model: category (in the form), categories, bookCounts, errors --%>
<c:set var="isNew" value="${category.id == 0}"/>
<t:layout title="Manage categories" sidebar="true">
    <t:pageHeader title="Manage categories"/>
    <form class="card form" method="post" action="<c:url value='/admin/categories'/>" data-validate>
        <t:csrf/>
        <h2>${isNew ? 'Add a category' : 'Edit category'}</h2>
        <c:if test="${not isNew}"><input type="hidden" name="id" value="${category.id}"></c:if>
        <t:field name="name" label="Name" value="${category.name}" required="true" maxlength="50"/>
        <t:field name="description" label="Description" value="${category.description}" maxlength="255"/>
        <div class="actions">
            <button class="button" name="action" value="${isNew ? 'create' : 'update'}">Save category</button>
            <c:if test="${not isNew}"><a class="button button--secondary" href="<c:url value='/admin/categories'/>">Back without saving</a></c:if>
        </div>
    </form>
    <table class="card table">
        <thead><tr><th scope="col">Name</th><th scope="col">Description</th><th scope="col">Books</th><th scope="col">Actions</th></tr></thead>
        <tbody>
            <c:forEach var="item" items="${categories}">
                <c:set var="count" value="${empty bookCounts[item.id] ? 0 : bookCounts[item.id]}"/>
                <tr>
                    <td data-label="Name"><c:out value="${item.name}"/></td>
                    <td data-label="Description"><c:out value="${item.description}"/></td>
                    <td data-label="Books">${count}</td>
                    <td data-label="Actions">
                        <form class="actions" method="post" action="<c:url value='/admin/categories'/>">
                            <t:csrf/>
                            <a class="button button--secondary button--small" href="<c:url value='/admin/categories?action=edit&amp;id=${item.id}'/>"><t:icon name="edit"/>Edit<span class="visually-hidden"> <c:out value="${item.name}"/></span></a>
                            <input type="hidden" name="id" value="${item.id}">
                            <button class="button button--danger button--small" name="action" value="delete" ${count > 0 ? 'disabled' : ''}
                                    title="${count > 0 ? 'Only empty categories can be deleted' : ''}"
                                    data-confirm="Delete the category <c:out value='${item.name}'/>?"><t:icon name="trash"/>Delete<span class="visually-hidden"> <c:out value="${item.name}"/></span></button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
    <p class="muted">Only categories without books can be deleted.</p>
</t:layout>
