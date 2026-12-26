package com.bookverse.beans;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Facts about the portal that are the same for every user. AppContextListener stores one
 * instance in application scope; it is filled before the first request and then only read.
 */
public class ApplicationInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String version;
    private int loanDays;
    private int maxLoanDays;
    private int holdDays;
    private BigDecimal dailyFine;
    private LocalDateTime startedAt;

    public ApplicationInfo() {
        // Required by the JavaBeans specification
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    /** Days until a borrowed book is due. */
    public int getLoanDays() {
        return loanDays;
    }

    public void setLoanDays(int loanDays) {
        this.loanDays = loanDays;
    }

    /** Longest loan that an administrator may grant, in days. */
    public int getMaxLoanDays() {
        return maxLoanDays;
    }

    public void setMaxLoanDays(int maxLoanDays) {
        this.maxLoanDays = maxLoanDays;
    }

    /** Days for which an approved reservation is held. */
    public int getHoldDays() {
        return holdDays;
    }

    public void setHoldDays(int holdDays) {
        this.holdDays = holdDays;
    }

    /** Fine for each day after the due date. */
    public BigDecimal getDailyFine() {
        return dailyFine;
    }

    public void setDailyFine(BigDecimal dailyFine) {
        this.dailyFine = dailyFine;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
}
