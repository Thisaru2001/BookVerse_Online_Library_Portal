package com.bookverse.repository;

import com.bookverse.TestPortal;
import com.bookverse.beans.AnnouncementBean;
import com.bookverse.beans.BookBean;
import com.bookverse.beans.BorrowingBean;
import com.bookverse.beans.CategoryBean;
import com.bookverse.beans.MemberBean;
import com.bookverse.beans.ReservationBean;
import com.bookverse.model.BorrowingStatus;
import com.bookverse.model.ReservationStatus;
import com.bookverse.model.UserRole;
import com.bookverse.repository.jdbc.JdbcAnnouncementRepository;
import com.bookverse.repository.jdbc.JdbcBookRepository;
import com.bookverse.repository.jdbc.JdbcBorrowingRepository;
import com.bookverse.repository.jdbc.JdbcCategoryRepository;
import com.bookverse.repository.jdbc.JdbcMemberRepository;
import com.bookverse.repository.jdbc.JdbcReservationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that every property of every bean is written to and read from its own column. */
class RepositoryCrudTest {

    private TestPortal portal;

    @BeforeEach
    void open() {
        portal = new TestPortal();
    }

    @AfterEach
    void close() {
        portal.close();
    }

    /** Saves, reads, updates and deletes a bean; the changes are applied between both. */
    private static <T> void checkCrud(CrudRepository<T> repository, T bean, Runnable changes,
                                      Set<String> notCompared) throws Exception {
        int before = repository.findAll().size();
        repository.save(bean);
        int id = (int) bean.getClass().getMethod("getId").invoke(bean);
        assertTrue(id > 0);
        assertSameProperties(bean, repository.findById(id).orElseThrow(), notCompared);
        assertEquals(before + 1, repository.findAll().size());

        changes.run();
        assertTrue(repository.update(bean));
        assertSameProperties(bean, repository.findById(id).orElseThrow(), notCompared);

        assertTrue(repository.delete(id));
        assertTrue(repository.findById(id).isEmpty());
        assertFalse(repository.update(bean));
        assertFalse(repository.delete(id));
    }

    private static void assertSameProperties(Object expected, Object actual, Set<String> ignored)
            throws Exception {
        for (PropertyDescriptor property : Introspector.getBeanInfo(
                expected.getClass(), Object.class).getPropertyDescriptors()) {
            if (!ignored.contains(property.getName())) {
                assertEquals(property.getReadMethod().invoke(expected),
                        property.getReadMethod().invoke(actual), property.getName());
            }
        }
    }

    @Test
    void members() throws Exception {
        MemberBean member = new MemberBean();
        member.setFullName("Kamal");
        member.setEmail("kamal@example.com");
        member.setPasswordHash("hash");
        member.setPhone("0771234567");
        member.setAddress("Colombo");
        member.setActive(true);

        // The creation time is set by the database
        checkCrud(new JdbcMemberRepository(portal.jdbc), member, () -> {
            member.setFullName("Kamala");
            member.setEmail("kamala@example.com");
            member.setPhone(null);
            member.setAddress("Kandy");
            member.setRole(UserRole.ADMIN.name());
            member.setActive(false);
        }, Set.of("createdAt"));
    }

    @Test
    void updatingAMemberKeepsThePassword() {
        MemberRepository members = new JdbcMemberRepository(portal.jdbc);
        MemberBean member = members.findByEmail("NIMAL@bookverse.test").orElseThrow();
        String hash = member.getPasswordHash();

        member.setPasswordHash(null);
        assertTrue(members.update(member));

        assertEquals(hash, members.findById(member.getId()).orElseThrow().getPasswordHash());
    }

    @Test
    void categories() throws Exception {
        CategoryBean category = new CategoryBean();
        category.setName("Poetry");
        category.setDescription("Verse");

        checkCrud(new JdbcCategoryRepository(portal.jdbc), category, () -> {
            category.setName("Poems");
            category.setDescription(null);
        }, Set.of());
    }

    @Test
    void books() throws Exception {
        BookBean book = new BookBean();
        book.setIsbn("080442957X");
        book.setTitle("Title");
        book.setAuthor("Author");
        book.setPublisher("Publisher");
        book.setDescription("Description");
        book.setCategory("Science");
        book.setPublicationYear(2001);
        book.setTotalCopies(5);
        book.setAvailableCopies(3);
        book.setAvailable(true);
        book.setCoverImage("cover.png");

        checkCrud(new JdbcBookRepository(portal.jdbc), book, () -> {
            book.setIsbn("9780306406157");
            book.setTitle("New Title");
            book.setAuthor("New Author");
            book.setPublisher(null);
            book.setDescription(null);
            book.setCategory("History");
            book.setPublicationYear(2002);
            book.setTotalCopies(6);
            book.setAvailableCopies(0);
            book.setAvailable(false);
            book.setCoverImage(null);
        }, Set.of());
    }

    @Test
    void reservations() throws Exception {
        LocalDateTime time = LocalDateTime.of(2026, 1, 15, 10, 30);
        ReservationBean reservation = new ReservationBean();
        reservation.setMemberId(portal.nimal().getId());
        reservation.setBookId(1);
        reservation.setReservationDate(time);

        checkCrud(new JdbcReservationRepository(portal.jdbc), reservation, () -> {
            reservation.setMemberId(portal.amara().getId());
            reservation.setBookId(2);
            reservation.setReservationDate(time.plusDays(1));
            reservation.setExpiryDate(time.plusDays(4));
            reservation.setStatus(ReservationStatus.APPROVED.name());
        }, Set.of());
    }

    @Test
    void borrowings() throws Exception {
        LocalDate day = LocalDate.of(2026, 1, 15);
        BorrowingBean borrowing = new BorrowingBean();
        borrowing.setMemberId(portal.nimal().getId());
        borrowing.setBookId(1);
        borrowing.setBorrowDate(day);
        borrowing.setDueDate(day.plusDays(14));
        borrowing.setFineAmount(new BigDecimal("0.00"));

        checkCrud(new JdbcBorrowingRepository(portal.jdbc), borrowing, () -> {
            borrowing.setMemberId(portal.amara().getId());
            borrowing.setBookId(2);
            borrowing.setBorrowDate(day.plusDays(1));
            borrowing.setDueDate(day.plusDays(2));
            borrowing.setReturnDate(day.plusDays(5));
            borrowing.setStatus(BorrowingStatus.RETURNED.name());
            borrowing.setFineAmount(new BigDecimal("30.50"));
        }, Set.of());
    }

    @Test
    void announcements() throws Exception {
        AnnouncementBean announcement = new AnnouncementBean();
        announcement.setTitle("Title");
        announcement.setContent("Content");

        checkCrud(new JdbcAnnouncementRepository(portal.jdbc), announcement, () -> {
            announcement.setTitle("New Title");
            announcement.setContent("New Content");
            announcement.setCategory("EVENT");
            announcement.setPublishedAt(LocalDateTime.of(2026, 1, 15, 10, 30));
            announcement.setActive(true);
        }, Set.of());
    }
}
