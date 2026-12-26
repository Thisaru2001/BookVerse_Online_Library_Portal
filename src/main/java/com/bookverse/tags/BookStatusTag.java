package com.bookverse.tags;

import com.bookverse.beans.BookBean;
import com.bookverse.model.BookStatus;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.PageContext;
import jakarta.servlet.jsp.tagext.TagSupport;

import java.util.Collection;
import java.util.Iterator;

/**
 * Classic tag {@code <bv:bookStatus items="...">}: repeats its body for each book. In the
 * body, the book is available as {@code book} (or as named by {@code var}) and its
 * {@link BookStatus} as {@code bookStatus}.
 *
 * <p>Optional attributes: {@code only} selects the books with one status;
 * {@code stopWhenEmpty} ends the page after the tag if there was no book.
 */
public class BookStatusTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    private static final String STATUS = "bookStatus";

    private transient Collection<BookBean> items;
    private String var = "book";
    private String only;
    private boolean stopWhenEmpty;

    // State of one use of the tag. Reset in doStartTag, because the server reuses handlers
    private transient Iterator<BookBean> remaining;
    private boolean found;

    public void setItems(Collection<BookBean> items) {
        this.items = items;
    }

    public void setVar(String var) {
        this.var = var;
    }

    public void setOnly(String only) {
        this.only = only;
    }

    public void setStopWhenEmpty(boolean stopWhenEmpty) {
        this.stopWhenEmpty = stopWhenEmpty;
    }

    @Override
    public int doStartTag() throws JspException {
        BookStatus wanted = wantedStatus();
        remaining = items == null ? null : items.stream()
                .filter(book -> wanted == null || statusOf(book) == wanted).iterator();
        found = provideNextBook();
        return found ? EVAL_BODY_INCLUDE : SKIP_BODY;
    }

    /** Called after each pass through the body; decides whether there is another one. */
    @Override
    public int doAfterBody() {
        return provideNextBook() ? EVAL_BODY_AGAIN : SKIP_BODY;
    }

    @Override
    public int doEndTag() {
        if (found) {
            // With a scope: without one, attributes of all scopes would be removed
            pageContext.removeAttribute(var, PageContext.PAGE_SCOPE);
            pageContext.removeAttribute(STATUS, PageContext.PAGE_SCOPE);
        }
        return stopWhenEmpty && !found ? SKIP_PAGE : EVAL_PAGE;
    }

    @Override
    public void release() {
        super.release();
        items = null;
        var = "book";
        only = null;
        stopWhenEmpty = false;
        remaining = null;
    }

    private boolean provideNextBook() {
        if (remaining == null || !remaining.hasNext()) {
            return false;
        }
        BookBean book = remaining.next();
        pageContext.setAttribute(var, book);
        pageContext.setAttribute(STATUS, statusOf(book));
        return true;
    }

    private static BookStatus statusOf(BookBean book) {
        return BookStatus.of(book.getTotalCopies(), book.isAvailable());
    }

    private BookStatus wantedStatus() throws JspException {
        if (only == null || only.isEmpty()) {
            return null;
        }
        try {
            return BookStatus.valueOf(only);
        } catch (IllegalArgumentException e) {
            throw new JspException("Attribute only must be the name of a BookStatus", e);
        }
    }
}
