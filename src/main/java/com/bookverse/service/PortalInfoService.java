package com.bookverse.service;

import com.bookverse.beans.PortalInfo;
import com.bookverse.dao.DatabaseConnection;
import com.bookverse.util.AppConfig;

/** Assembles the technical information shown on the administration dashboard. */
public class PortalInfoService {

    private final AppConfig config;
    private final DatabaseConnection database;

    public PortalInfoService(AppConfig config, DatabaseConnection database) {
        this.config = config;
        this.database = database;
    }

    public PortalInfo getPortalInfo() {
        PortalInfo info = new PortalInfo();
        info.setName(config.get("app.name"));
        info.setVersion(config.get("app.version"));
        info.setDatabaseAvailable(database.isAvailable());
        return info;
    }
}
