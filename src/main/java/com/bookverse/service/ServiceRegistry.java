package com.bookverse.service;

import com.bookverse.dao.DatabaseConnection;
import com.bookverse.dao.DatabaseInitializer;
import com.bookverse.dao.JdbcExecutor;
import com.bookverse.dao.TransactionManager;
import com.bookverse.repository.BookRepository;
import com.bookverse.repository.BorrowingRepository;
import com.bookverse.repository.CategoryRepository;
import com.bookverse.repository.MemberRepository;
import com.bookverse.repository.ReservationRepository;
import com.bookverse.repository.jdbc.JdbcAnnouncementRepository;
import com.bookverse.repository.jdbc.JdbcBookRepository;
import com.bookverse.repository.jdbc.JdbcBorrowingRepository;
import com.bookverse.repository.jdbc.JdbcCategoryRepository;
import com.bookverse.repository.jdbc.JdbcMemberRepository;
import com.bookverse.repository.jdbc.JdbcReservationRepository;
import com.bookverse.repository.jdbc.JdbcStatisticsRepository;
import com.bookverse.util.AppConfig;
import com.bookverse.util.PasswordHasher;

import java.time.Clock;

/**
 * All services of the application. Servlets find the registry in application scope, under
 * the name of this class.
 */
public record ServiceRegistry(
        PortalInfoService portalInfo,
        AuthenticationService authentication,
        MemberService members,
        CategoryService categories,
        BookService books,
        ReservationService reservations,
        BorrowingService borrowings,
        AnnouncementService announcements,
        StatisticsService statistics) {

    /** Prepares the database and connects services, repositories and configuration. */
    public static ServiceRegistry create(AppConfig config, DatabaseConnection database,
                                         Clock clock) {
        TransactionManager transactions = new TransactionManager(database);
        JdbcExecutor jdbc = new JdbcExecutor(transactions);
        MemberRepository members = new JdbcMemberRepository(jdbc);
        CategoryRepository categories = new JdbcCategoryRepository(jdbc);
        BookRepository books = new JdbcBookRepository(jdbc);
        ReservationRepository reservations = new JdbcReservationRepository(jdbc);
        BorrowingRepository borrowings = new JdbcBorrowingRepository(jdbc);

        PasswordHasher hasher = new PasswordHasher(config.getInt("security.bcrypt.cost"));
        new DatabaseInitializer(transactions, members, hasher).initialize();

        AccessControl access = new AccessControl(members);
        return new ServiceRegistry(
                new PortalInfoService(config, database),
                new AuthenticationService(members, hasher),
                new MemberService(members, hasher, access),
                new CategoryService(categories, access, transactions),
                new BookService(books, categories, reservations, borrowings, access,
                        transactions),
                new ReservationService(reservations, books, access, transactions, clock,
                        config.getInt("library.reservation.holdDays")),
                new BorrowingService(borrowings, books, reservations, members, access,
                        transactions, clock, config.getInt("library.loan.days"),
                        config.getInt("library.loan.maxDays"),
                        config.getDecimal("library.fine.dailyRate")),
                new AnnouncementService(new JdbcAnnouncementRepository(jdbc), access, clock),
                new StatisticsService(new JdbcStatisticsRepository(jdbc), access, clock));
    }
}
