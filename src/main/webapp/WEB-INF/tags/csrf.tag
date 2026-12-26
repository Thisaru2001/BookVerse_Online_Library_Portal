<%@ tag description="Hidden field with the CSRF token. Required in every form with method post" pageEncoding="UTF-8" body-content="empty" %>
<input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
