package com.bookverse.dao;

import com.bookverse.beans.MemberBean;
import com.bookverse.exception.DataAccessException;
import com.bookverse.model.UserRole;
import com.bookverse.repository.MemberRepository;
import com.bookverse.util.PasswordHasher;
import org.h2.tools.RunScript;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/**
 * Prepares the database at startup: creates missing tables and, in a new database,
 * inserts the sample data and the demonstration accounts.
 */
public final class DatabaseInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseInitializer.class);
    private static final String SCHEMA = "db/schema.sql";
    private static final String SAMPLE_DATA = "db/sample-data.sql";

    // Published in README.md. For local academic use only.
    private static final String DEMO_ADMIN_PASSWORD = "Admin@123";
    private static final String DEMO_MEMBER_PASSWORD = "Member@123";

    private final TransactionManager transactions;
    private final MemberRepository members;
    private final PasswordHasher hasher;

    public DatabaseInitializer(TransactionManager transactions, MemberRepository members,
                               PasswordHasher hasher) {
        this.transactions = transactions;
        this.members = members;
        this.hasher = hasher;
    }

    public void initialize() {
        runScript(SCHEMA);
        // One transaction, so that a failure cannot leave the database half filled
        transactions.runInTransaction(() -> {
            if (members.findAll().isEmpty()) {
                runScript(SAMPLE_DATA);
                addMember("Library Administrator", "admin@bookverse.test",
                        DEMO_ADMIN_PASSWORD, UserRole.ADMIN);
                addMember("Nimal Perera", "nimal@bookverse.test",
                        DEMO_MEMBER_PASSWORD, UserRole.MEMBER);
                addMember("Amara Silva", "amara@bookverse.test",
                        DEMO_MEMBER_PASSWORD, UserRole.MEMBER);
                LOG.info("Sample data and demonstration accounts were created");
            }
        });
    }

    private void addMember(String fullName, String email, String password, UserRole role) {
        MemberBean member = new MemberBean();
        member.setFullName(fullName);
        member.setEmail(email);
        member.setPasswordHash(hasher.hash(password));
        member.setRole(role.name());
        member.setActive(true);
        members.save(member);
    }

    /** Runs a script that is packaged with the application and contains no user input. */
    private void runScript(String resource) {
        transactions.withConnection(connection -> {
            try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
                if (in == null) {
                    throw new DataAccessException("Missing script " + resource, null);
                }
                Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
                RunScript.execute(connection, reader);
                return null;
            } catch (IOException e) {
                throw new DataAccessException("Could not read " + resource, e);
            }
        });
    }
}
