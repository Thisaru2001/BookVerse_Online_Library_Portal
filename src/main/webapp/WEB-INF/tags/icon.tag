<%@ tag description="A decorative icon from assets/images/icons.svg" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="name" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<svg class="icon" aria-hidden="true" focusable="false"><use href="<c:url value='/assets/images/icons.svg'/>#${name}"/></svg>
