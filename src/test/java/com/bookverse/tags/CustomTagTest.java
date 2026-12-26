package com.bookverse.tags;

import com.bookverse.beans.ApplicationInfo;
import com.bookverse.beans.BookBean;
import com.bookverse.beans.MemberBean;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;
import jakarta.servlet.jsp.tagext.Tag;
import jakarta.servlet.jsp.tagext.TagSupport;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Year;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Compiles small pages that use the application's own TLD and tag files in Tomcat's JSP
 * engine. Unlike the application, this server permits scriptlets, so that the difference
 * between the body content types JSP and scriptless can be tested.
 */
class CustomTagTest {

    private static final Path WEB_INF = Path.of("src/main/webapp/WEB-INF");

    @TempDir
    static Path directory;
    private static Path webapp;
    private static Tomcat tomcat;
    private static int pages;

    private record Result(int status, String body) {
    }

    @BeforeAll
    static void startServer() throws Exception {
        webapp = Files.createDirectories(directory.resolve("webapp"));
        for (String folder : List.of("tags", "tlds")) {
            Path target = Files.createDirectories(webapp.resolve("WEB-INF").resolve(folder));
            try (Stream<Path> files = Files.list(WEB_INF.resolve(folder))) {
                for (Path file : files.toList()) {
                    // The layout needs the header and other fragments of the application
                    if (!file.endsWith("layout.tag")) {
                        Files.copy(file, target.resolve(file.getFileName()));
                    }
                }
            }
        }
        tomcat = new Tomcat();
        tomcat.setBaseDir(directory.resolve("tomcat").toString());
        tomcat.setPort(0); // Any free port
        tomcat.getConnector();
        Context context = tomcat.addWebapp("", webapp.toString());
        context.setTldValidation(true);
        tomcat.start();

        ApplicationInfo info = new ApplicationInfo();
        info.setName("Library <One>");
        MemberBean member = new MemberBean();
        member.setFullName("Nimal <b>");
        context.getServletContext().setAttribute("applicationInfo", info);
        context.getServletContext().setAttribute("member", member);
        context.getServletContext().setAttribute("books",
                List.of(book("One", 2, 1), book("Two", 1, 0), book("Three", 0, 0)));
        context.getServletContext().setAttribute("noBooks", List.of());
    }

    @AfterAll
    static void stopServer() throws Exception {
        tomcat.stop();
        tomcat.destroy();
    }

    private static BookBean book(String title, int total, int available) {
        BookBean book = new BookBean();
        book.setId(total + 1);
        book.setTitle(title);
        book.setAuthor("Author");
        book.setCategory("Category");
        book.setTotalCopies(total);
        book.setAvailableCopies(available);
        book.setAvailable(available > 0);
        return book;
    }

    /** Requests a page with this content; status 500 means that it does not compile or run. */
    private static Result request(String content) throws IOException, InterruptedException {
        String name = "page" + ++pages + ".jsp";
        Files.writeString(webapp.resolve(name), """
                <%@ page contentType="text/plain; charset=UTF-8" session="false" %>
                <%@ taglib prefix="c" uri="jakarta.tags.core" %>
                <%@ taglib prefix="library" uri="https://bookverse.com/tags" %>
                <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
                """ + content);
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://localhost:"
                                + tomcat.getConnector().getLocalPort() + "/" + name))
                        .timeout(Duration.ofSeconds(30)).build(),
                HttpResponse.BodyHandlers.ofString());
        return new Result(response.statusCode(), response.body());
    }

    /** Returns the output with all white space reduced to single spaces. */
    private static String render(String content) throws Exception {
        Result result = request(content);
        assertEquals(200, result.status(), result.body());
        return result.body().replaceAll("\\s+", " ").strip();
    }

    private static void assertFails(String content, String reason) throws Exception {
        Result result = request(content);
        assertEquals(500, result.status(), content);
        assertTrue(result.body().contains(reason), result.body());
    }

    // ----- Classic tags

    @Test
    void welcomeTagShowsOrSkipsItsBody() throws Exception {
        assertEquals("<p class=\"welcome\">Welcome back, <strong>A &amp; B</strong>. body</p>",
                render("<library:welcome name=\"A & B\">body</library:welcome>"));
        assertEquals("before after",
                render("before <library:welcome name=\"\">body</library:welcome> after"));
        assertEquals(Tag.SKIP_BODY, new WelcomeTag().doStartTag());
        assertEquals(Tag.EVAL_PAGE, new WelcomeTag().doEndTag());
    }

    @Test
    void bookStatusTagRepeatsItsBody() throws Exception {
        assertEquals("[One Available] [Two Not available] [Three No copies in the library] end",
                render("<library:bookStatus items=\"${books}\">"
                        + "[${book.title} ${bookStatus.label}] </library:bookStatus>end"));
        assertEquals("One|end", render("<library:bookStatus items=\"${books}\" var=\"b\""
                + " only=\"AVAILABLE\">${b.title}|</library:bookStatus>end${b}${bookStatus}"));
        assertFails("<library:bookStatus items=\"${books}\" only=\"LOST\">x</library:bookStatus>",
                "must be the name of a BookStatus");
    }

    @Test
    void bookStatusTagEndsThePageOnlyWhenAskedTo() throws Exception {
        String rest = "\">${book.title},</library:bookStatus>rest";
        assertEquals("", render("<library:bookStatus items=\"${noBooks}\" stopWhenEmpty=\"true" + rest));
        assertEquals("rest", render("<library:bookStatus items=\"${noBooks}\" stopWhenEmpty=\"false" + rest));
        assertEquals("One,Two,Three,rest",
                render("<library:bookStatus items=\"${books}\" stopWhenEmpty=\"true" + rest));

        BookStatusTag tag = new BookStatusTag();
        tag.setItems(null);
        assertEquals(Tag.SKIP_BODY, tag.doStartTag());
        assertEquals(Tag.EVAL_PAGE, tag.doEndTag());
        tag.setStopWhenEmpty(true);
        assertEquals(Tag.SKIP_PAGE, tag.doEndTag());
    }

    @Test
    void handlersKeepNoStateBetweenUses() throws Exception {
        String list = "<library:category><library:book>x</library:book></library:category>";
        String output = render(list + list);
        assertEquals(2, output.split("Books in this category: 1<", -1).length - 1, output);
        assertEquals("One, One,", render("<c:forEach begin=\"1\" end=\"2\"><library:bookStatus"
                + " items=\"${books}\" only=\"AVAILABLE\">${book.title}, </library:bookStatus>"
                + "</c:forEach>"));
    }

    @Test
    void scopeOfTagSearchesTheScopesInOrder() throws Exception {
        String tag = "<library:scopeOf name=\"%s\"/> ";
        assertEquals("page request application none", render(
                "<c:set var=\"a\" value=\"1\"/><c:set var=\"a\" value=\"1\" scope=\"request\"/>"
                        + "<c:set var=\"b\" value=\"1\" scope=\"request\"/>"
                        + tag.formatted("a") + tag.formatted("b")
                        + tag.formatted("books") + tag.formatted("missing")));
    }

    // ----- Parent and ancestor

    @Test
    void bookFindsItsCategory() throws Exception {
        String output = render("<library:category name=\"A & B\">"
                + "<library:book explain=\"true\">first</library:book>"
                + "<c:if test=\"${true}\"><library:book explain=\"true\">second</library:book></c:if>"
                + "<library:book>third</library:book></library:category>");
        assertTrue(output.contains("<h4>A &amp; B</h4>"), output);
        assertTrue(output.contains("1. first <span class=\"muted\">(direct parent: CategoryTag)"), output);
        assertTrue(output.contains("2. second <span class=\"muted\">(direct parent: IfTag)"), output);
        assertTrue(output.contains("<li>3. third</li>"), output);
        assertTrue(output.contains("Books in this category: 3"), output);
    }

    @Test
    void bookFindsTheNearestCategoryAlsoThroughSimpleTags() throws Exception {
        String output = render("<library:category name=\"Outer\"><library:book>a</library:book>"
                + "<library:category name=\"Inner\"><library:bookCount value=\"0\">"
                + "<library:book explain=\"true\">b</library:book></library:bookCount>"
                + "</library:category></library:category>");
        assertTrue(output.contains("1. b <span class=\"muted\">(direct parent: BookCountTag)"), output);
    }

    @Test
    void bookOutsideACategoryIsAnError() throws Exception {
        assertFails("<library:book>lost</library:book>", "must be inside a category tag");
    }

    // ----- Simple tags

    @Test
    void libraryWelcomeReadsTheNameFromTheContext() throws Exception {
        assertEquals("<p class=\"lead\">Welcome to Library &lt;One&gt;. </p>",
                render("<library:libraryWelcome/>"));
        assertEquals("<p class=\"lead\">Welcome to Library &lt;One&gt;. 3 books</p>", render(
                "<library:libraryWelcome>${books.size()} books</library:libraryWelcome>"));
    }

    @Test
    void bookCountUsesSingularPluralAndBody() throws Exception {
        assertEquals("0 books, 1 book, 2 books, none, 5 books", render(
                "<library:bookCount value=\"0\"/>, <library:bookCount value=\"1\"/>, "
                        + "<library:bookCount value=\"${1 + 1}\"/>, "
                        + "<library:bookCount value=\"0\">none</library:bookCount>, "
                        + "<library:bookCount value=\"5\">none</library:bookCount>"));
    }

    @Test
    void memberGreetingAcceptsDynamicAttributes() throws Exception {
        assertEquals("<p class=\"lead\" data-area=\"a &lt; &#034;b\">Hello, Nimal &lt;b&gt;. Hi</p>",
                render("<library:memberGreeting member=\"${member}\" class=\"lead\""
                        + " data-area=\"${'a < \\\"b'}\">Hi</library:memberGreeting>"));
        assertEquals("end", render("<library:memberGreeting member=\"${null}\"/>end"));
    }

    // ----- Tag files

    @Test
    void tagFilesUseAttributesAndBody() throws Exception {
        assertEquals("<h1>Welcome, A&amp;B</h1> body",
                render("<t:welcome name=\"A&B\">body</t:welcome>"));
        String header = render("<t:pageHeader title=\"Title\" lead=\"Lead\">button</t:pageHeader>");
        assertTrue(header.contains("<h1>Title</h1> button </div>"), header);
        assertTrue(header.contains("<p class=\"muted\">Lead</p>"), header);
        assertFalse(render("<t:pageHeader title=\"Title\"/>").contains("muted"));
        String empty = render("<t:emptyState title=\"Nothing\">next step</t:emptyState>");
        assertTrue(empty.contains("#inbox") && empty.contains(">Nothing</p> next step"), empty);
        assertTrue(render("<t:emptyState title=\"Nothing\" icon=\"book\"/>").contains("#book"));
    }

    @Test
    void bookTagFilesShowEachStatus() throws Exception {
        String badges = render("<c:forEach var=\"b\" items=\"${books}\">"
                + "<t:bookStatus book=\"${b}\"/></c:forEach>");
        assertTrue(badges.contains("badge--ok\">Available: 1 of 2<"), badges);
        assertTrue(badges.contains("badge--neutral\">Not available: 0 of 1<"), badges);
        assertTrue(badges.contains("badge--neutral\">No copies in the library<"), badges);
        String card = render("<t:bookCard book=\"${books[0]}\"/>");
        assertTrue(card.contains("/books/details?id=3\">One</a>")
                && card.contains("Available: 1 of 2"), card);
    }

    // ----- Attributes

    @ParameterizedTest
    @ValueSource(strings = {
            "<library:welcome>x</library:welcome>", "<library:bookStatus>x</library:bookStatus>",
            "<library:bookCount/>", "<library:memberGreeting/>",
            "<t:welcome/>", "<t:pageHeader/>", "<t:emptyState/>", "<t:bookCard/>", "<t:bookStatus/>"})
    void missingRequiredAttributeDoesNotCompile(String tag) throws Exception {
        assertFails(tag, "mandatory");
    }

    @ParameterizedTest
    @ValueSource(strings = {"<library:bookCount value=\"1\" colour=\"red\"/>",
            "<library:category colour=\"red\"/>", "<t:welcome name=\"x\" colour=\"red\"/>"})
    void unknownAttributeDoesNotCompile(String tag) throws Exception {
        assertFails(tag, "colour");
    }

    // ----- Body content

    @Test
    void emptyTagsAcceptNoBody() throws Exception {
        assertEquals(String.valueOf(Year.now().getValue()), render("<library:currentYear/>"));
        assertFails("<library:currentYear>x</library:currentYear>", "must be empty");
        assertFails("<t:bookStatus book=\"${books[0]}\">x</t:bookStatus>", "must be empty");
    }

    @Test
    void onlyTheContentTypeJspAcceptsJavaCode() throws Exception {
        assertTrue(render("<library:category><library:book><%= 1 + 1 %></library:book>"
                + "</library:category>").contains("1. 2</li>"));
        assertEquals("2", render("<library:bookCount value=\"0\">${1 + 1}</library:bookCount>"));
        assertFails("<library:bookCount value=\"0\"><%= 1 + 1 %></library:bookCount>",
                "Scripting elements");
        assertFails("<t:welcome name=\"x\"><%= 1 + 1 %></t:welcome>", "Scripting elements");
    }

    @Test
    void tagdependentBodyIsNotEvaluated() throws Exception {
        assertEquals("<pre class=\"code\" tabindex=\"0\">&lt;c:if test=&#034;${1 + 1}&#034;&gt;"
                        + "&lt;%= 1 %&gt;&lt;/c:if&gt;</pre>",
                render("<library:sourceCode> <c:if test=\"${1 + 1}\"><%= 1 %></c:if> "
                        + "</library:sourceCode>"));
    }

    @Test
    void sourceCodeKeepsTheRelativeIndentation() throws Exception {
        String output = request("""
                <div>
                    <library:sourceCode>
                        <p>
                            text
                        </p>
                    </library:sourceCode>
                </div>
                """).body().replace("\r", "");
        assertTrue(output.contains(">&lt;p&gt;\n    text\n&lt;/p&gt;</pre>"), output);
    }

    // ----- TLD

    @Test
    void tldMatchesTheHandlers() throws Exception {
        Element tld = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(WEB_INF.resolve("tlds/bookverse.tld").toFile()).getDocumentElement();
        assertEquals("3.1", tld.getAttribute("version"));
        assertEquals("https://jakarta.ee/xml/ns/jakartaee", tld.getAttribute("xmlns"));

        NodeList tags = tld.getElementsByTagName("tag");
        assertEquals(10, tags.getLength());
        for (int i = 0; i < tags.getLength(); i++) {
            Element tag = (Element) tags.item(i);
            Class<?> handler = Class.forName(text(tag, "tag-class"));
            boolean classic = TagSupport.class.isAssignableFrom(handler);
            assertTrue(classic || SimpleTagSupport.class.isAssignableFrom(handler));
            // JSP is not permitted for simple tags
            Set<String> permitted = classic ? Set.of("empty", "scriptless", "tagdependent", "JSP")
                    : Set.of("empty", "scriptless", "tagdependent");
            assertTrue(permitted.contains(text(tag, "body-content")), handler.getName());

            NodeList attributes = tag.getElementsByTagName("attribute");
            for (int j = 0; j < attributes.getLength(); j++) {
                Element attribute = (Element) attributes.item(j);
                String name = text(attribute, "name");
                String setter = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
                String type = text(attribute, "type");
                assertTrue(Stream.of(handler.getMethods()).anyMatch(method ->
                        method.getName().equals(setter)
                                && method.getParameterTypes()[0].getName().equals(type)),
                        handler.getSimpleName() + "." + setter + "(" + type + ")");
            }
        }
    }

    private static String text(Element parent, String child) {
        return parent.getElementsByTagName(child).item(0).getTextContent();
    }

    @Test
    void unknownStatusIsReportedAsJspException() {
        BookStatusTag tag = new BookStatusTag();
        tag.setItems(List.of());
        tag.setOnly("LOST");
        assertThrows(JspException.class, tag::doStartTag);
    }
}
