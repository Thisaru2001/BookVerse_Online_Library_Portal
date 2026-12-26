package com.bookverse.tags;

import com.bookverse.beans.MemberBean;
import com.bookverse.util.Html;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.DynamicAttributes;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Simple tag {@code <bv:memberGreeting member="...">}: a paragraph that greets a member,
 * followed by the optional body. All other attributes, such as class or id, are dynamic: they
 * are not listed in the TLD and are copied to the paragraph.
 */
public class MemberGreetingTag extends SimpleTagSupport implements DynamicAttributes {

    private final Map<String, Object> htmlAttributes = new LinkedHashMap<>();
    private MemberBean member;

    public void setMember(MemberBean member) {
        this.member = member;
    }

    @Override
    public void setDynamicAttribute(String uri, String localName, Object value) {
        htmlAttributes.put(localName, value);
    }

    @Override
    public void doTag() throws JspException, IOException {
        if (member == null) {
            return;
        }
        JspWriter out = getJspContext().getOut();
        out.print("<p");
        // The names are written in the page's source code; only values may contain user input
        for (Map.Entry<String, Object> attribute : htmlAttributes.entrySet()) {
            out.print(" " + attribute.getKey() + "=\"" + Html.escape(attribute.getValue()) + "\"");
        }
        out.print(">Hello, " + Html.escape(member.getFullName()) + ". ");
        if (getJspBody() != null) {
            getJspBody().invoke(null);
        }
        out.print("</p>");
    }
}
