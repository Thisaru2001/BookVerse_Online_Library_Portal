<%@ page contentType="text/html; charset=UTF-8" %>
<%-- View of HomeServlet. Model: statistics, featuredBooks, categories, bookCounts, announcements --%>
<t:layout title="Home">
    <section class="hero">
        <div class="container hero__inner">
            <div>
                <h1>Your library, open around the clock</h1>
                <p class="hero__lead">Search the catalogue, reserve a book online and keep track of your loans in one place.</p>
                <bv:welcome name="${sessionScope.currentUser.fullName}"><a href="<c:url value='/profile'/>">See your profile</a></bv:welcome>
                <form class="hero__search" role="search" action="<c:url value='/books/search'/>">
                    <label class="visually-hidden" for="q">Search by title, author, ISBN or category</label>
                    <input id="q" name="q" type="search" placeholder="Title, author, ISBN or category">
                    <button class="button button--accent"><t:icon name="search"/>Search</button>
                </form>
            </div>
            <div class="hero__covers">
                <c:forEach var="book" items="${featuredBooks}" end="2"><t:cover book="${book}"/></c:forEach>
            </div>
        </div>
    </section>

    <section class="container section" aria-label="The library in figures">
        <div class="stats">
            <t:statCard label="Titles" value="${statistics.books}" icon="book"/>
            <t:statCard label="Copies available now" value="${statistics.availableCopies}" icon="copies"/>
            <t:statCard label="Categories" value="${statistics.categories}" icon="tag"/>
            <t:statCard label="Members" value="${statistics.members}" icon="users"/>
        </div>
    </section>

    <section class="container section">
        <div class="section__head">
            <h2>Featured books</h2>
            <a href="<c:url value='/books'/>">View the whole catalogue</a>
        </div>
        <c:choose>
            <c:when test="${empty featuredBooks}"><t:emptyState title="The catalogue is still empty" icon="book"/></c:when>
            <c:otherwise>
                <div class="book-grid">
                    <c:forEach var="book" items="${featuredBooks}"><t:bookCard book="${book}"/></c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="container section split">
        <div>
            <h2>How the library works</h2>
            <ol class="steps">
                <li><strong>Find a book.</strong> The catalogue shows how many copies are available.</li>
                <li><strong>Reserve it online.</strong> The library checks your request and holds a copy for you.</li>
                <li><strong>Collect and read.</strong> Your loans, due dates and reading history are on your dashboard.</li>
            </ol>
        </div>
        <div>
            <h2>Browse by category</h2>
            <ul class="chips">
                <c:forEach var="category" items="${categories}">
                    <c:url var="link" value="/books/search"><c:param name="category" value="${category.name}"/></c:url>
                    <li><a href="<c:out value='${link}'/>"><c:out value="${category.name}"/> <span>${empty bookCounts[category.id] ? 0 : bookCounts[category.id]}</span></a></li>
                </c:forEach>
            </ul>
        </div>
    </section>

    <c:if test="${not empty announcements}">
        <section class="container section">
            <div class="section__head">
                <h2>Announcements</h2>
                <a href="<c:url value='/announcements'/>">All announcements</a>
            </div>
            <div class="card-grid">
                <c:forEach var="announcement" items="${announcements}" end="2"><t:announcementCard announcement="${announcement}"/></c:forEach>
            </div>
        </section>
    </c:if>
</t:layout>
