package com.bookverse.tags;

import jakarta.servlet.jsp.tagext.SimpleTagSupport;

import java.io.IOException;
import java.time.Year;

/** Handler of {@code <bv:currentYear/>}: writes the current year (see bookverse.tld). */
public class CurrentYearTag extends SimpleTagSupport {

    @Override
    public void doTag() throws IOException {
        getJspContext().getOut().print(Year.now().getValue());
    }
}
