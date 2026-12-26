<%@ tag description="Reusable card of an announcement" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="announcement" required="true" type="com.bookverse.beans.AnnouncementBean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bv" uri="https://bookverse.com/tags" %>
<article class="card announcement">
    <p class="eyebrow">${bv:label(announcement.category)}</p>
    <h3><c:out value="${announcement.title}"/></h3>
    <p class="announcement__text"><c:out value="${announcement.content}"/></p>
    <p class="muted"><time datetime="${announcement.publishedAt}">${bv:date(announcement.publishedAt)}</time></p>
</article>
