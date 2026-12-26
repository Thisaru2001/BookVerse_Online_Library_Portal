package com.bookverse.tags;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;

/**
 * Simple tag {@code <bv:bookCount value="...">}: writes "1 book" or "5 books". For 0 books it
 * writes its body instead, if there is one.
 */
public class BookCountTag extends SimpleTagSupport {

    private int value;

    public void setValue(int value) {
        this.value = value;
    }

    @Override
    public void doTag() throws JspException, IOException {
        if (value == 0 && getJspBody() != null) {
            getJspBody().invoke(null);
        } else {
            getJspContext().getOut().print(value + (value == 1 ? " book" : " books"));
        }
    }
}
