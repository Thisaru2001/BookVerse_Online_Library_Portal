package com.bookverse.tags;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.PageContext;
import jakarta.servlet.jsp.tagext.TagSupport;

import java.io.IOException;

/**
 * Classic tag {@code <bv:scopeOf name="..."/>}: writes the scope in which an attribute is
 * found, or "none". Demonstrates how the PageContext searches the scopes, as EL does.
 */
public class ScopeOfTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    private String name;

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int doStartTag() throws JspException {
        // Searches page, request, session and application scope, in this order; 0 if not found
        String scope = switch (pageContext.getAttributesScope(name)) {
            case PageContext.PAGE_SCOPE -> "page";
            case PageContext.REQUEST_SCOPE -> "request";
            case PageContext.SESSION_SCOPE -> "session";
            case PageContext.APPLICATION_SCOPE -> "application";
            default -> "none";
        };
        try {
            pageContext.getOut().print(scope);
        } catch (IOException e) {
            throw new JspException("Could not write the scope", e);
        }
        return SKIP_BODY;
    }

    @Override
    public void release() {
        super.release();
        name = null;
    }
}
