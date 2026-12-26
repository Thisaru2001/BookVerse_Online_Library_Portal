package com.bookverse.beans;

import java.io.Serializable;

/** A message that survives one redirect, to report the result of a submitted form. */
public class FlashMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String text;
    private boolean error;

    public FlashMessage() {
        // Required by the JavaBeans specification
    }

    public FlashMessage(String text, boolean error) {
        this.text = text;
        this.error = error;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isError() {
        return error;
    }

    public void setError(boolean error) {
        this.error = error;
    }
}
