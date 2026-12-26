package com.bookverse.tags;

import com.bookverse.util.Html;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.TagSupport;

import java.io.IOException;

/**
 * Classic tag {@code <bv:welcome name="...">}: greets a logged-in user, followed by the body.
 * Without a name, for example for a visitor, it writes nothing and skips the body.
 *
 * <p>doAfterBody is not overridden: the inherited method ends the body after one pass.
 */
public class WelcomeTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    private String name;

    public void setName(String name) {
        this.name = name;
    }

    private boolean hasName() {
        return name != null && !name.isBlank();
    }

    @Override
    public int doStartTag() throws JspException {
        if (!hasName()) {
            return SKIP_BODY;
        }
        write("<p class=\"welcome\">Welcome back, <strong>" + Html.escape(name) + "</strong>. ");
        return EVAL_BODY_INCLUDE;
    }

    @Override
    public int doEndTag() throws JspException {
        if (hasName()) {
            write("</p>");
        }
        return EVAL_PAGE;
    }

    /** Called before the server discards the handler, which it may reuse until then. */
    @Override
    public void release() {
        super.release();
        name = null;
    }

    private void write(String html) throws JspException {
        try {
            pageContext.getOut().print(html);
        } catch (IOException e) {
            throw new JspException("Could not write the welcome message", e);
        }
    }
}
