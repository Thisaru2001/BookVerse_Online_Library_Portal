<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminCategoryServlet. Model: category (in the form), categories, errors --%>
<t:layout title="Manage categories">
    <h1>Manage categories</h1>
    <form class="card form" method="post" action="<c:url value='/admin/categories'/>">
        <h2>${category.id == 0 ? 'Add a category' : 'Edit category'}</h2>
        <c:if test="${category.id != 0}"><input type="hidden" name="id" value="${category.id}"></c:if>
        <t:field name="name" label="Name" value="${category.name}" required="true"/>
        <t:field name="description" label="Description" value="${category.description}"/>
        <button name="action" value="${category.id == 0 ? 'create' : 'update'}">Save</button>
    </form>
    <table>
        <thead><tr><th>Name</th><th>Description</th><th>Actions</th></tr></thead>
        <tbody>
            <c:forEach var="item" items="${categories}">
                <tr>
                    <td><c:out value="${item.name}"/></td>
                    <td><c:out value="${item.description}"/></td>
                    <td>
                        <a href="<c:url value='/admin/categories?action=edit&amp;id=${item.id}'/>">Edit</a>
                        <form method="post" action="<c:url value='/admin/categories'/>">
                            <input type="hidden" name="id" value="${item.id}">
                            <button name="action" value="delete">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</t:layout>
