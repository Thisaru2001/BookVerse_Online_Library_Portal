package com.bookverse.tags;

import com.bookverse.util.Html;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Simple tag {@code <bv:sourceCode>}: displays its body as source code. The body content type
 * is tagdependent, so the server passes the text on without evaluating EL or tags in it.
 */
public class SourceCodeTag extends SimpleTagSupport {

    @Override
    public void doTag() throws JspException, IOException {
        StringWriter code = new StringWriter();
        if (getJspBody() != null) {
            getJspBody().invoke(code);
        }
        // The line of the closing tag is removed first, so that it does not affect the indentation
        String text = code.toString().stripTrailing().stripIndent().strip();
        getJspContext().getOut().print("<pre class=\"code\" tabindex=\"0\">"
                + Html.escape(text) + "</pre>");
    }
}
