package com.bookverse.tags;

import com.bookverse.model.AnnouncementCategory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FunctionsTest {

    @Test
    void formatsDates() {
        assertEquals("5 Jan 2026", Functions.date(LocalDate.of(2026, 1, 5)));
        assertEquals("5 Jan 2026", Functions.date(LocalDateTime.of(2026, 1, 5, 9, 7)));
        assertEquals("5 Jan 2026, 09:07", Functions.dateTime(LocalDateTime.of(2026, 1, 5, 9, 7)));
        assertEquals("", Functions.date(null));
        assertEquals("", Functions.dateTime(null));
    }

    @Test
    void turnsConstantsIntoLabels() {
        assertEquals("New arrival", Functions.label(AnnouncementCategory.NEW_ARRIVAL));
        assertEquals("Pending", Functions.label("PENDING"));
        assertEquals("", Functions.label(""));
        assertEquals("", Functions.label(null));
    }
}
