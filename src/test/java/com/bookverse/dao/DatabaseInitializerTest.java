package com.bookverse.dao;

import com.bookverse.TestPortal;
import com.bookverse.beans.BookBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.exception.DataAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseInitializerTest {

    @Test
    void createsTablesAndSampleData() {
        try (TestPortal portal = new TestPortal()) {
            List<String> tables = portal.jdbc.query(
                    "SELECT table_name FROM information_schema.tables WHERE table_schema = 'PUBLIC'",
                    row -> row.getString(1));

            assertEquals(Set.of("MEMBERS", "BOOKS", "CATEGORIES", "RESERVATIONS", "BORROWINGS",
                    "ANNOUNCEMENTS"), Set.copyOf(tables));
            assertEquals(6, portal.services.categories().getAllCategories().size());
            assertEquals(18, portal.services.books().getAllBooks().size());
            assertEquals(3, portal.services.announcements().getActiveAnnouncements().size());
            assertEquals("ADMIN", portal.admin().getRole());
            assertEquals("MEMBER", portal.nimal().getRole());
            assertEquals("MEMBER", portal.amara().getRole());
        }
    }

    @Test
    void sampleBooksAreValidAndHaveRealIsbns() {
        try (TestPortal portal = new TestPortal()) {
            for (BookBean book : portal.services.books().getAllBooks()) {
                assertEquals(Map.of(), book.validate(), book.toString());
                assertTrue(hasValidCheckDigit(book.getIsbn()), book.toString());
            }
        }
    }

    private static boolean hasValidCheckDigit(String isbn13) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            sum += (isbn13.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }

    @Test
    void storesPasswordsOnlyAsBcryptHashes() {
        try (TestPortal portal = new TestPortal()) {
            List<String> hashes = portal.jdbc.query("SELECT password_hash FROM members",
                    row -> row.getString(1));

            assertEquals(3, Set.copyOf(hashes).size(), "each hash has its own salt");
            hashes.forEach(hash -> assertTrue(hash.matches("\\$2a\\$04\\$.{53}")));
        }
    }

    @Test
    void dataSurvivesRestartAndIsNotInsertedTwice(@TempDir Path directory) {
        String url = "jdbc:h2:file:" + directory.resolve("library").toAbsolutePath()
                + ";DB_CLOSE_ON_EXIT=FALSE";
        try (TestPortal first = new TestPortal(url)) {
            first.services.members().register(newMember(), "long-enough");
        }

        try (TestPortal second = new TestPortal(url)) {
            assertTrue(second.services.authentication()
                    .authenticate("new@example.com", "long-enough").isPresent());
            assertEquals(4, second.services.members().getAllMembers(second.admin()).size());
            assertEquals(18, second.services.books().getAllBooks().size());
        }
    }

    private static MemberBean newMember() {
        MemberBean member = new MemberBean();
        member.setFullName("New Member");
        member.setEmail("new@example.com");
        return member;
    }

    @Test
    void failedTransactionIsRolledBack() {
        try (TestPortal portal = new TestPortal()) {
            assertThrows(IllegalStateException.class, () -> portal.transactions.runInTransaction(() -> {
                portal.jdbc.update("DELETE FROM announcements");
                throw new IllegalStateException("failure after the first change");
            }));

            assertEquals(3, portal.services.announcements().getActiveAnnouncements().size());
            // The connection must be usable, and commit by itself, after the rollback
            portal.jdbc.update("DELETE FROM announcements");
            assertEquals(0, portal.services.announcements().getActiveAnnouncements().size());
        }
    }

    @Test
    void databaseItselfRejectsInconsistentData() {
        try (TestPortal portal = new TestPortal()) {
            for (String sql : List.of(
                    "UPDATE books SET available_copies = total_copies + 1",
                    "UPDATE books SET category_id = 999",
                    "UPDATE members SET role = 'OWNER'",
                    "UPDATE members SET email = 'same@example.com'",
                    "UPDATE members SET email = UPPER(email)")) {
                assertThrows(DataAccessException.class, () -> portal.jdbc.update(sql), sql);
            }
        }
    }
}
