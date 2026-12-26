package com.bookverse.tags;

import com.bookverse.util.Html;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.TagSupport;

import java.io.IOException;

/**
 * Classic tag {@code <bv:category name="...">}: a list of books. The {@link BookTag}s in its
 * body find this handler and ask it for their number.
 */
public class CategoryTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    private String name;
    private int books;

    public void setName(String name) {
        this.name = name;
    }

    /** Called by a book in the body; returns its position in the list. */
    int addBook() {
        return ++books;
    }

    @Override
    public int doStartTag() throws JspException {
        books = 0;
        write("<div class=\"category\">"
                + (name == null ? "" : "<h4>" + Html.escape(name) + "</h4>") + "<ul>");
        return EVAL_BODY_INCLUDE;
    }

    @Override
    public int doEndTag() throws JspException {
        // The body has been processed, so all books have registered
        write("</ul><p class=\"muted\">Books in this category: " + books + "</p></div>");
        return EVAL_PAGE;
    }

    @Override
    public void release() {
        super.release();
        name = null;
    }

    private void write(String html) throws JspException {
        try {
            pageContext.getOut().print(html);
        } catch (IOException e) {
            throw new JspException("Could not write the category", e);
        }
    }
}
