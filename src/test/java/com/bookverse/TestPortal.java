package com.bookverse;

import com.bookverse.beans.BookBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.dao.DatabaseConnection;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.dao.TransactionManager;
import com.bookverse.service.ServiceRegistry;
import com.bookverse.util.AppConfig;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

/** The complete service layer on an isolated database, with a clock that tests can move. */
public final class TestPortal implements AutoCloseable {

    public static final String ADMIN_EMAIL = "admin@bookverse.test";
    public static final String ADMIN_PASSWORD = "Admin@123";
    public static final String MEMBER_PASSWORD = "Member@123";

    public final MovableClock clock = new MovableClock();
    public final DatabaseConnection database;
    public final TransactionManager transactions;
    public final JdbcExecutor jdbc;
    public final ServiceRegistry services;

    /** Uses a new in-memory database, which no other test can see. */
    public TestPortal() {
        this("jdbc:h2:mem:" + UUID.randomUUID());
    }

    public TestPortal(String url) {
        this(url, 60);
    }

    public TestPortal(String url, int maxLoanDays) {
        Map<String, String> overrides = Map.of(
                "bookverse.db.url", url,
                "bookverse.security.bcrypt.cost", "4", // The minimum, to keep tests fast
                "bookverse.library.loan.days", "14",
                "bookverse.library.loan.maxDays", String.valueOf(maxLoanDays),
                "bookverse.library.reservation.holdDays", "3",
                "bookverse.library.fine.dailyRate", "10.00");
        overrides.forEach(System::setProperty);
        try {
            AppConfig config = AppConfig.load();
            database = new DatabaseConnection(config);
            transactions = new TransactionManager(database);
            jdbc = new JdbcExecutor(transactions);
            services = ServiceRegistry.create(config, database, clock);
        } finally {
            overrides.keySet().forEach(System::clearProperty);
        }
    }

    public MemberBean admin() {
        return services.authentication().authenticate(ADMIN_EMAIL, ADMIN_PASSWORD).orElseThrow();
    }

    public MemberBean nimal() {
        return demoMember("nimal@bookverse.test");
    }

    public MemberBean amara() {
        return demoMember("amara@bookverse.test");
    }

    private MemberBean demoMember(String email) {
        return services.authentication().authenticate(email, MEMBER_PASSWORD).orElseThrow();
    }

    /** Adds a book with the given number of copies. */
    public BookBean addBook(String isbn, int copies) {
        BookBean book = new BookBean();
        book.setIsbn(isbn);
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setCategory("Science");
        book.setPublicationYear(2020);
        book.setTotalCopies(copies);
        return services.books().addBook(admin(), book);
    }

    public int availableCopies(int bookId) {
        return services.books().getBook(bookId).getAvailableCopies();
    }

    @Override
    public void close() {
        database.close();
    }

    public static final class MovableClock extends Clock {

        private Instant now = Instant.parse("2026-01-15T10:00:00Z");

        public void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }
    }
}
