package com.bookverse.listener;

import com.bookverse.util.CsrfToken;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/** Gives every session a CSRF token. Login and logout start new sessions, so also new tokens. */
@WebListener
public class CsrfTokenListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        CsrfToken.create(event.getSession());
    }
}
