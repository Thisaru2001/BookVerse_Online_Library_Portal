package com.bookverse.beans;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks what all beans share, through the introspection that JSP containers use too. */
class BeanConventionsTest {

    private static final Map<Class<?>, Object> SAMPLES = Map.of(
            int.class, 7,
            boolean.class, true,
            String.class, "sample",
            BigDecimal.class, new BigDecimal("12.50"),
            LocalDate.class, LocalDate.of(2026, 1, 15),
            LocalDateTime.class, LocalDateTime.of(2026, 1, 15, 10, 30));

    record Expected(Class<?> bean, Map<String, Class<?>> properties) {
        @Override
        public String toString() {
            return bean.getSimpleName();
        }
    }

    static Stream<Expected> beans() {
        return Stream.of(
                new Expected(BookBean.class, Map.ofEntries(
                        Map.entry("id", int.class), Map.entry("isbn", String.class),
                        Map.entry("title", String.class), Map.entry("author", String.class),
                        Map.entry("publisher", String.class),
                        Map.entry("description", String.class),
                        Map.entry("category", String.class),
                        Map.entry("publicationYear", int.class),
                        Map.entry("totalCopies", int.class),
                        Map.entry("availableCopies", int.class),
                        Map.entry("coverImage", String.class),
                        Map.entry("available", boolean.class))),
                new Expected(MemberBean.class, Map.of(
                        "id", int.class, "fullName", String.class, "email", String.class,
                        "passwordHash", String.class, "phone", String.class,
                        "address", String.class, "role", String.class,
                        "active", boolean.class, "createdAt", LocalDateTime.class)),
                new Expected(ReservationBean.class, Map.of(
                        "id", int.class, "memberId", int.class, "bookId", int.class,
                        "reservationDate", LocalDateTime.class, "status", String.class,
                        "expiryDate", LocalDateTime.class)),
                new Expected(BorrowingBean.class, Map.of(
                        "id", int.class, "memberId", int.class, "bookId", int.class,
                        "borrowDate", LocalDate.class, "dueDate", LocalDate.class,
                        "returnDate", LocalDate.class, "status", String.class,
                        "fineAmount", BigDecimal.class)),
                new Expected(AnnouncementBean.class, Map.of(
                        "id", int.class, "title", String.class, "content", String.class,
                        "category", String.class, "publishedAt", LocalDateTime.class,
                        "active", boolean.class)),
                new Expected(CategoryBean.class, Map.of(
                        "id", int.class, "name", String.class, "description", String.class)));
    }

    private static PropertyDescriptor[] propertiesOf(Class<?> type) throws Exception {
        // Object.class as stop class leaves out the "class" property
        return Introspector.getBeanInfo(type, Object.class).getPropertyDescriptors();
    }

    private static Object newBean(Class<?> type) throws Exception {
        return type.getConstructor().newInstance();
    }

    private static Object newBean(Class<?> type, int id) throws Exception {
        Object bean = newBean(type);
        type.getMethod("setId", int.class).invoke(bean, id);
        return bean;
    }

    @ParameterizedTest
    @MethodSource("beans")
    void exposesExactlyTheSpecifiedProperties(Expected expected) throws Exception {
        Map<String, Class<?>> actual = new TreeMap<>();
        for (PropertyDescriptor property : propertiesOf(expected.bean())) {
            assertNotNull(property.getReadMethod(), property.getName() + " has no getter");
            assertNotNull(property.getWriteMethod(), property.getName() + " has no setter");
            actual.put(property.getName(), property.getPropertyType());
        }
        assertEquals(new TreeMap<>(expected.properties()), actual);
    }

    @ParameterizedTest
    @MethodSource("beans")
    void gettersReturnWhatSettersStored(Expected expected) throws Exception {
        for (PropertyDescriptor property : propertiesOf(expected.bean())) {
            // A fresh bean per property reveals a setter that writes to the wrong field
            Object bean = newBean(expected.bean());
            Object sample = SAMPLES.get(property.getPropertyType());
            assertNotEquals(sample, property.getReadMethod().invoke(bean), property.getName());

            property.getWriteMethod().invoke(bean, sample);

            assertEquals(sample, property.getReadMethod().invoke(bean), property.getName());
        }
    }

    @ParameterizedTest
    @MethodSource("beans")
    void instanceFieldsArePrivate(Expected expected) {
        Stream.of(expected.bean().getDeclaredFields())
                .filter(field -> !field.isSynthetic())
                .forEach(field -> assertTrue(Modifier.isPrivate(field.getModifiers()),
                        field.getName()));
    }

    @ParameterizedTest
    @MethodSource("beans")
    void savedBeansAreEqualById(Expected expected) throws Exception {
        Object bean = newBean(expected.bean(), 1);
        Object sameId = newBean(expected.bean(), 1);

        assertEquals(bean, sameId);
        assertEquals(bean.hashCode(), sameId.hashCode());
        assertNotEquals(bean, newBean(expected.bean(), 2));
        assertNotEquals(bean, new Object());
        assertNotEquals(null, bean);
    }

    @ParameterizedTest
    @MethodSource("beans")
    void unsavedBeanEqualsOnlyItself(Expected expected) throws Exception {
        Object bean = newBean(expected.bean());

        assertEquals(bean, bean);
        assertNotEquals(bean, newBean(expected.bean()));
    }

    @ParameterizedTest
    @MethodSource("beans")
    void survivesSerialization(Expected expected) throws Exception {
        Object bean = newBean(expected.bean());
        for (PropertyDescriptor property : propertiesOf(expected.bean())) {
            property.getWriteMethod().invoke(bean, SAMPLES.get(property.getPropertyType()));
        }

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(bean);
        }
        Object copy;
        try (ObjectInputStream in = new ObjectInputStream(
                new ByteArrayInputStream(bytes.toByteArray()))) {
            copy = in.readObject();
        }

        for (PropertyDescriptor property : propertiesOf(expected.bean())) {
            assertEquals(property.getReadMethod().invoke(bean),
                    property.getReadMethod().invoke(copy), property.getName());
        }
    }

    @ParameterizedTest
    @MethodSource("beans")
    void toStringNamesTheBeanAndItsId(Expected expected) throws Exception {
        assertTrue(newBean(expected.bean(), 42).toString()
                .startsWith(expected.bean().getSimpleName() + "{id=42"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"secret-hash", "nimal@example.com", "0771234567", "1 Main Street"})
    void memberToStringHidesSensitiveData(String sensitive) {
        MemberBean member = new MemberBean();
        member.setPasswordHash("secret-hash");
        member.setEmail("nimal@example.com");
        member.setPhone("0771234567");
        member.setAddress("1 Main Street");

        assertTrue(!member.toString().contains(sensitive), member.toString());
    }

    @Test
    void newBeansStartInTheirInitialState() {
        assertEquals("MEMBER", new MemberBean().getRole());
        assertEquals("PENDING", new ReservationBean().getStatus());
        assertEquals("BORROWED", new BorrowingBean().getStatus());
        assertEquals(BigDecimal.ZERO, new BorrowingBean().getFineAmount());
        assertEquals("GENERAL", new AnnouncementBean().getCategory());
    }
}
