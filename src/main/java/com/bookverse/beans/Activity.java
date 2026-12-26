package com.bookverse.beans;

import com.bookverse.model.ActivityType;

import java.io.Serializable;
import java.time.LocalDateTime;

/** An event in the library, such as a loan. There is no book title for a registration. */
public class Activity implements Serializable {

    private static final long serialVersionUID = 1L;

    private ActivityType type;
    private String memberName;
    private String bookTitle;
    private LocalDateTime time;

    public Activity() {
        // Required by the JavaBeans specification
    }

    public ActivityType getType() {
        return type;
    }

    public void setType(ActivityType type) {
        this.type = type;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }
}
