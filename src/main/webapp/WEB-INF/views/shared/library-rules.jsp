<%@ page contentType="text/html; charset=UTF-8" %>
<%-- Library rules in words, inserted with c:import. Parameter topic: loans or reservations --%>
<c:choose>
    <c:when test="${param.topic == 'loans'}">You can keep a book for ${applicationScope.applicationInfo.loanDays} days. Each day after the due date costs ${applicationScope.applicationInfo.dailyFine}, until you return the book at the library desk.</c:when>
    <c:otherwise>An approved reservation is held for ${applicationScope.applicationInfo.holdDays} days. A closed reservation was either completed when you collected the book, or not collected in time.</c:otherwise>
</c:choose>
