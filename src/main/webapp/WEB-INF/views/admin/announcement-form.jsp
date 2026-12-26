<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminAnnouncementServlet. Model: announcement, errors --%>
<c:set var="heading" value="${announcement.id == 0 ? 'Write an announcement' : 'Edit announcement'}"/>
<t:layout title="${heading}">
    <h1>${heading}</h1>
    <form class="card form" method="post" action="<c:url value='/admin/announcements'/>">
        <c:if test="${announcement.id != 0}"><input type="hidden" name="id" value="${announcement.id}"></c:if>
        <t:field name="title" label="Title" value="${announcement.title}" required="true"/>
        <div class="field">
            <label for="content">Content</label>
            <textarea id="content" name="content" rows="6" required><c:out value="${announcement.content}"/></textarea>
            <span class="field__error"><c:out value="${errors.content}"/></span>
        </div>
        <div class="field">
            <label for="category">Category</label>
            <select id="category" name="category">
                <c:forEach var="category" items="${AnnouncementCategory.values()}">
                    <option ${category.name() == announcement.category ? 'selected' : ''}>${category}</option>
                </c:forEach>
            </select>
            <span class="field__error"><c:out value="${errors.category}"/></span>
        </div>
        <label><input type="checkbox" name="active" value="true" ${announcement.active ? 'checked' : ''}> Visible to visitors</label>
        <button name="action" value="${announcement.id == 0 ? 'create' : 'update'}">Save</button>
    </form>
</t:layout>
