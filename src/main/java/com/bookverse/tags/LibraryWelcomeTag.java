package com.bookverse.tags;

import com.bookverse.beans.ApplicationInfo;
import com.bookverse.util.Html;
import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;

/**
 * Simple tag {@code <bv:libraryWelcome>}: welcomes everybody to the library, whose name it
 * reads from the page's scopes. The body is optional and follows the welcome.
 */
public class LibraryWelcomeTag extends SimpleTagSupport {

    @Override
    public void doTag() throws JspException, IOException {
        ApplicationInfo info =
                (ApplicationInfo) getJspContext().findAttribute("applicationInfo");
        if (info == null) {
            throw new JspException("The attribute applicationInfo is missing");
        }
        JspWriter out = getJspContext().getOut();
        out.print("<p class=\"lead\">Welcome to " + Html.escape(info.getName()) + ". ");
        if (getJspBody() != null) {
            getJspBody().invoke(null); // null: writes to the page
        }
        out.print("</p>");
    }
}
