<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of AdminAnnouncementServlet. Model: announcement, errors --%>
<c:set var="isNew" value="${announcement.id == 0}"/>
<t:layout title="${isNew ? 'Write an announcement' : 'Edit announcement'}" sidebar="true">
    <t:pageHeader title="${isNew ? 'Write an announcement' : 'Edit announcement'}"/>
    <form class="card form form--wide" method="post" action="<c:url value='/admin/announcements'/>" data-validate>
        <t:csrf/>
        <c:if test="${not isNew}"><input type="hidden" name="id" value="${announcement.id}"></c:if>
        <t:field name="title" label="Title" value="${announcement.title}" required="true" maxlength="200"/>
        <t:field name="category" label="Category" type="select" required="true">
            <c:forEach var="category" items="${AnnouncementCategory.values()}">
                <option value="${category.name()}" ${category.name() == announcement.category ? 'selected' : ''}>${bv:label(category)}</option>
            </c:forEach>
        </t:field>
        <t:field name="content" label="Text" type="textarea" value="${announcement.content}" required="true" maxlength="4000"/>
        <label class="checkbox"><input type="checkbox" name="active" value="true" ${announcement.active ? 'checked' : ''}> Show to all visitors</label>
        <div class="actions">
            <button class="button" name="action" value="${isNew ? 'create' : 'update'}">Save announcement</button>
            <a class="button button--secondary" href="<c:url value='/admin/announcements'/>">Back without saving</a>
        </div>
    </form>
</t:layout>
