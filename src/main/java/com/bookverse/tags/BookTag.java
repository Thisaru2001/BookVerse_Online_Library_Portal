package com.bookverse.tags;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspTagException;
import jakarta.servlet.jsp.tagext.JspTag;
import jakarta.servlet.jsp.tagext.TagAdapter;
import jakarta.servlet.jsp.tagext.TagSupport;

import java.io.IOException;

/**
 * Classic tag {@code <bv:book>}: an entry of the surrounding {@link CategoryTag}. With
 * {@code explain="true"} it also names its direct parent, to show the difference between
 * getParent and findAncestorWithClass.
 */
public class BookTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    private boolean explain;

    public void setExplain(boolean explain) {
        this.explain = explain;
    }

    @Override
    public int doStartTag() throws JspException {
        // Searches outwards through all surrounding tags, so c:if or c:forEach may be between
        CategoryTag category = (CategoryTag) findAncestorWithClass(this, CategoryTag.class);
        if (category == null) {
            throw new JspTagException("The book tag must be inside a category tag");
        }
        write("<li>" + category.addBook() + ". ");
        return EVAL_BODY_INCLUDE;
    }

    @Override
    public int doEndTag() throws JspException {
        write(explain ? " <span class=\"muted\">(direct parent: " + parentName()
                + ")</span></li>" : "</li>");
        return EVAL_PAGE;
    }

    @Override
    public void release() {
        super.release();
        explain = false;
    }

    private String parentName() {
        JspTag parent = getParent();
        // The server wraps a simple tag, because getParent can only return classic tags
        if (parent instanceof TagAdapter adapter) {
            parent = adapter.getAdaptee();
        }
        return parent.getClass().getSimpleName();
    }

    private void write(String html) throws JspException {
        try {
            pageContext.getOut().print(html);
        } catch (IOException e) {
            throw new JspException("Could not write the book", e);
        }
    }
}
