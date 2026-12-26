package com.bookverse.beans;

import java.io.Serializable;

/**
 * JavaBean describing the running portal, read by JSP pages through EL
 * (for example <code>${portalInfo.version}</code>).
 *
 * <p>Follows the JavaBeans conventions: public no-argument constructor,
 * private fields, getters and setters, and {@link Serializable}.
 */
public class PortalInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String version;
    private boolean databaseAvailable;

    public PortalInfo() {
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

    public boolean isDatabaseAvailable() {
        return databaseAvailable;
    }

    public void setDatabaseAvailable(boolean databaseAvailable) {
        this.databaseAvailable = databaseAvailable;
    }
}
