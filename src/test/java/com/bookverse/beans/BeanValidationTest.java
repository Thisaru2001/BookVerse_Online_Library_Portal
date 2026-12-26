package com.bookverse.beans;

import com.bookverse.model.BorrowingStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BeanValidationTest {

    private static final LocalDate DAY = LocalDate.of(2026, 1, 15);
    private static final LocalDateTime TIME = DAY.atTime(10, 30);

    private static BookBean validBook() {
        BookBean book = new BookBean();
        book.setIsbn("978-0-13-468599-1");
        book.setTitle("Effective Java");
        book.setAuthor("Joshua Bloch");
        book.setCategory("Programming");
        book.setPublicationYear(2018);
        book.setTotalCopies(3);
        book.setAvailableCopies(1);
        book.setAvailable(true);
        return book;
    }

    private static MemberBean validMember() {
        MemberBean member = new MemberBean();
        member.setFullName("Nimal Perera");
        member.setEmail("nimal@example.com");
        member.setPasswordHash("hash");
        return member;
    }

    private static ReservationBean validReservation() {
        ReservationBean reservation = new ReservationBean();
        reservation.setMemberId(1);
        reservation.setBookId(2);
        reservation.setReservationDate(TIME);
        return reservation;
    }

    private static BorrowingBean validBorrowing() {
        BorrowingBean borrowing = new BorrowingBean();
        borrowing.setMemberId(1);
        borrowing.setBookId(2);
        borrowing.setBorrowDate(DAY);
        borrowing.setDueDate(DAY.plusDays(14));
        return borrowing;
    }

    private static void assertInvalid(Map<String, String> errors, String... properties) {
        assertEquals(Set.of(properties), errors.keySet());
    }

    @Test
    void completeBeansAreValid() {
        AnnouncementBean announcement = new AnnouncementBean();
        announcement.setTitle("Opening hours");
        announcement.setContent("Open on Sunday.");
        CategoryBean category = new CategoryBean();
        category.setName("Science");

        assertInvalid(validBook().validate());
        assertInvalid(validMember().validate());
        assertInvalid(validReservation().validate());
        assertInvalid(validBorrowing().validate());
        assertInvalid(announcement.validate());
        assertInvalid(category.validate());
    }

    @Test
    void emptyBeansReportTheirRequiredFields() {
        assertInvalid(new BookBean().validate(),
                "isbn", "title", "author", "category", "publicationYear");
        assertInvalid(new MemberBean().validate(), "fullName", "email", "passwordHash");
        assertInvalid(new ReservationBean().validate(), "memberId", "bookId", "reservationDate");
        assertInvalid(new BorrowingBean().validate(),
                "memberId", "bookId", "borrowDate", "dueDate");
        assertInvalid(new AnnouncementBean().validate(), "title", "content");
        assertInvalid(new CategoryBean().validate(), "name");
    }

    @Test
    void blankTextCountsAsMissing() {
        BookBean book = validBook();
        book.setTitle("   ");

        assertEquals(Map.of("title", "is required"), book.validate());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0306406152", "0-8044-2957-X", "9780134685991"})
    void acceptsIsbnFormats(String isbn) {
        BookBean book = validBook();
        book.setIsbn(isbn);

        assertInvalid(book.validate());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "97801346859912", "978013468599X", "abcdefghij"})
    void rejectsMalformedIsbn(String isbn) {
        BookBean book = validBook();
        book.setIsbn(isbn);

        assertInvalid(book.validate(), "isbn");
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://example.com/a.png", "/assets/images/logo.svg"})
    void acceptsCoverImageAddresses(String address) {
        BookBean book = validBook();
        book.setCoverImage(address);

        assertInvalid(book.validate());
    }

    @ParameterizedTest
    @ValueSource(strings = {"cover.png", "javascript:alert(1)", "http://example.com/a.png",
            "//example.com/a.png", "https://", "/a b.png"})
    void rejectsOtherCoverImages(String address) {
        BookBean book = validBook();
        book.setCoverImage(address);

        assertInvalid(book.validate(), "coverImage");
    }

    @Test
    void checksPublicationYearRange() {
        BookBean book = validBook();

        book.setPublicationYear(Year.now().getValue() + 1);
        assertInvalid(book.validate());
        book.setPublicationYear(Year.now().getValue() + 2);
        assertInvalid(book.validate(), "publicationYear");
        book.setPublicationYear(999);
        assertInvalid(book.validate(), "publicationYear");
    }

    @Test
    void checksCopyCounts() {
        BookBean book = validBook();

        book.setAvailableCopies(4);
        assertInvalid(book.validate(), "availableCopies");
        book.setAvailableCopies(0);
        assertInvalid(book.validate(), "available");
        book.setAvailable(false);
        assertInvalid(book.validate());
        book.setTotalCopies(-1);
        assertInvalid(book.validate(), "totalCopies", "availableCopies");
    }

    @ParameterizedTest
    @ValueSource(strings = {"nimal", "nimal@", "@example.com", "nimal@example", "a b@example.com",
            "nimal@example..com"})
    void rejectsMalformedEmail(String email) {
        MemberBean member = validMember();
        member.setEmail(email);

        assertInvalid(member.validate(), "email");
    }

    @Test
    void checksOptionalPhoneOnlyWhenGiven() {
        MemberBean member = validMember();

        member.setPhone("");
        assertInvalid(member.validate());
        member.setPhone("+94 77 123 4567");
        assertInvalid(member.validate());
        for (String invalid : List.of("call me", "-------", "12345", "1234567890123456")) {
            member.setPhone(invalid);
            assertInvalid(member.validate(), "phone");
        }
    }

    @Test
    void checksNameAndCopyCount() {
        MemberBean member = validMember();
        member.setFullName("12345");
        assertInvalid(member.validate(), "fullName");
        member.setFullName("\u0db1\u0dd2\u0db8\u0dbd\u0dca"); // Any script, here Sinhala
        assertInvalid(member.validate());

        BookBean book = validBook();
        book.setTotalCopies(1001);
        assertInvalid(book.validate(), "totalCopies");
    }

    @Test
    void rejectsValuesOutsideTheEnums() {
        MemberBean member = validMember();
        member.setRole("admin");
        ReservationBean reservation = validReservation();
        reservation.setStatus(null);
        BorrowingBean borrowing = validBorrowing();
        borrowing.setStatus("LOST");
        AnnouncementBean announcement = new AnnouncementBean();
        announcement.setTitle("Title");
        announcement.setContent("Content");
        announcement.setCategory("OTHER");

        assertEquals(Map.of("role", "must be one of [MEMBER, ADMIN]"), member.validate());
        assertInvalid(reservation.validate(), "status");
        assertInvalid(borrowing.validate(), "status");
        assertInvalid(announcement.validate(), "category");
    }

    @Test
    void reservationMustExpireAfterItWasMade() {
        ReservationBean reservation = validReservation();

        reservation.setExpiryDate(TIME.plusDays(3));
        assertInvalid(reservation.validate());
        reservation.setExpiryDate(TIME);
        assertInvalid(reservation.validate(), "expiryDate");
    }

    @Test
    void borrowingDatesMustBeInOrder() {
        BorrowingBean borrowing = validBorrowing();
        borrowing.setStatus(BorrowingStatus.RETURNED.name());
        borrowing.setReturnDate(DAY.minusDays(1));
        borrowing.setDueDate(DAY.minusDays(1));

        assertInvalid(borrowing.validate(), "dueDate", "returnDate");
    }

    @Test
    void returnDateMustMatchStatus() {
        BorrowingBean borrowing = validBorrowing();

        borrowing.setReturnDate(DAY);
        assertInvalid(borrowing.validate(), "returnDate");
        borrowing.setStatus(BorrowingStatus.RETURNED.name());
        assertInvalid(borrowing.validate());
        borrowing.setReturnDate(null);
        assertInvalid(borrowing.validate(), "returnDate");
    }

    @Test
    void fineMustBePresentAndNotNegative() {
        BorrowingBean borrowing = validBorrowing();

        borrowing.setFineAmount(new BigDecimal("-0.01"));
        assertInvalid(borrowing.validate(), "fineAmount");
        borrowing.setFineAmount(null);
        assertInvalid(borrowing.validate(), "fineAmount");
    }

    @Test
    void errorsAreReadOnly() {
        Map<String, String> errors = new CategoryBean().validate();

        assertThrows(UnsupportedOperationException.class, errors::clear);
    }
}
