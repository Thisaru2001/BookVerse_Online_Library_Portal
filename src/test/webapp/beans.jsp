<%@ page contentType="text/plain; charset=UTF-8" %>
<%-- Test page, not part of the WAR: uses every bean through the JSP standard actions --%>
<jsp:useBean id="book" class="com.bookverse.beans.BookBean" scope="request"/>
<jsp:setProperty name="book" property="title" value="Java Programming"/>
<jsp:setProperty name="book" property="totalCopies" value="5"/>
<jsp:setProperty name="book" property="available" value="true"/>
<jsp:setProperty name="book" property="author" param="author"/>
title=<jsp:getProperty name="book" property="title"/>
totalCopies=<jsp:getProperty name="book" property="totalCopies"/>
available=<jsp:getProperty name="book" property="available"/>
author=<jsp:getProperty name="book" property="author"/>
el=${book.title} ${book.available}
errors.isbn=${book.validate().isbn}
<jsp:useBean id="member" class="com.bookverse.beans.MemberBean" scope="request"/>
<jsp:setProperty name="member" property="fullName" value="Nimal Perera"/>
fullName=<jsp:getProperty name="member" property="fullName"/>
role=<jsp:getProperty name="member" property="role"/>
<jsp:useBean id="reservation" class="com.bookverse.beans.ReservationBean" scope="request"/>
<%-- Dates and amounts are not text, so they are passed as typed objects through EL --%>
<jsp:setProperty name="reservation" property="reservationDate" value="${sampleDateTime}"/>
reservationDate=<jsp:getProperty name="reservation" property="reservationDate"/>
<jsp:useBean id="borrowing" class="com.bookverse.beans.BorrowingBean" scope="request"/>
<jsp:setProperty name="borrowing" property="dueDate" value="${sampleDate}"/>
<jsp:setProperty name="borrowing" property="fineAmount" value="${sampleAmount}"/>
dueDate=<jsp:getProperty name="borrowing" property="dueDate"/>
fineAmount=<jsp:getProperty name="borrowing" property="fineAmount"/>
<jsp:useBean id="announcement" class="com.bookverse.beans.AnnouncementBean" scope="request"/>
<jsp:setProperty name="announcement" property="active" value="true"/>
active=<jsp:getProperty name="announcement" property="active"/>
<jsp:useBean id="category" class="com.bookverse.beans.CategoryBean" scope="request"/>
<jsp:setProperty name="category" property="name" value="Science"/>
name=<jsp:getProperty name="category" property="name"/>
