package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNotCustomWrittenClass_Test {

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of(String.class, "String.class should be present after addition"), Arguments.of(null, "null should be accepted and reported as not‑custom‑written"), Arguments.of(int.class, "Primitive type int.class should be accepted"), Arguments.of(List.class, "Interface List.class should be accepted"), Arguments.of(java.time.DayOfWeek.class, "Enum DayOfWeek should be accepted"));
    }

    @Test
    void addNotCustomWrittenClassAddsClassToOptions() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        builder.addNotCustomWrittenClass(Integer.class);
        WriteOptions options = builder.build();
        // THEN
        assertTrue(options.isNotCustomWrittenClass(Integer.class), "The class added via addNotCustomWrittenClass should be reported as not‑custom‑written");
    }

    @Test
    void addNotCustomWrittenClassReturnsSameBuilder() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Double.class);
        // THEN
        assertSame(builder, returned, "addNotCustomWrittenClass should return the same builder instance for fluent chaining");
    }

    @Test
    void multipleAddNotCustomWrittenClassCallsAccumulateClasses() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        builder.addNotCustomWrittenClass(String.class).addNotCustomWrittenClass(Long.class);
        WriteOptions options = builder.build();
        // THEN
        assertAll(() -> assertTrue(options.isNotCustomWrittenClass(String.class), "String.class should be present after first call"), () -> assertTrue(options.isNotCustomWrittenClass(Long.class), "Long.class should be present after second call"));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the “normal” cases.
     *  Each case checks:
     *   – the builder instance is returned (fluent API)
     *   – the class (or null) is reported as not‑custom‑written
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: addNotCustomWrittenClass({0})")
    @MethodSource("normalCasesProvider")
    void addNotCustomWrittenClassAddsClassAndReturnsBuilder(Class<?> clazz, String description) {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(clazz);
        WriteOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method must return the same builder instance for fluent chaining");
        assertTrue(options.isNotCustomWrittenClass(clazz), description);
    }

    /* --------------------------------------------------------------
     *  Duplicate addition – same class twice.
     *  The underlying set must contain only one entry.
     * -------------------------------------------------------------- */
    @Test
    void duplicateClassAdditionIsIdempotent() throws Exception {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN – add the same class twice
        builder.addNotCustomWrittenClass(String.class);
        builder.addNotCustomWrittenClass(String.class);
        WriteOptions options = builder.build();
        // THEN – class is present
        assertTrue(options.isNotCustomWrittenClass(String.class), "String.class must be reported as not‑custom‑written after duplicate addition");
        // AND – the internal set size is exactly 1
        Set<Class<?>> set = extractNotCustomWrittenSet(options);
        assertEquals(1, set.size(), "Internal not‑custom‑written set should contain only one entry after duplicate addition");
    }

    /* --------------------------------------------------------------
     *  Duplicate addition – null twice.
     * -------------------------------------------------------------- */
    @Test
    void duplicateNullAdditionIsIdempotent() throws Exception {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN – add null twice
        builder.addNotCustomWrittenClass(null);
        builder.addNotCustomWrittenClass(null);
        WriteOptions options = builder.build();
        // THEN – null is reported as present
        assertTrue(options.isNotCustomWrittenClass(null), "null must be reported as not‑custom‑written after duplicate addition");
        // AND – set size must be 1 (null only once)
        Set<Class<?>> set = extractNotCustomWrittenSet(options);
        assertEquals(1, set.size(), "Internal set should contain exactly one null entry after duplicate null addition");
    }

    /* --------------------------------------------------------------
     *  Multiple distinct additions – accumulation.
     * -------------------------------------------------------------- */
    @Test
    void multipleDistinctAdditionsAccumulate() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN – chain two different classes
        builder.addNotCustomWrittenClass(LinkedList.class).addNotCustomWrittenClass(Queue.class);
        WriteOptions options = builder.build();
        // THEN – both classes are reported as not‑custom‑written
        assertAll(() -> assertTrue(options.isNotCustomWrittenClass(LinkedList.class), "LinkedList.class must be present after first addition"), () -> assertTrue(options.isNotCustomWrittenClass(Queue.class), "Queue.class must be present after second addition"));
    }

    /* --------------------------------------------------------------
     *  Negative verification – ensure only the supplied class is stored.
     * -------------------------------------------------------------- */
    @Test
    void addingOneClassDoesNotAddOthers() {
        // GIVEN
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // WHEN
        builder.addNotCustomWrittenClass(Stack.class);
        WriteOptions options = builder.build();
        // THEN – Stack is present, Vector is not
        assertAll(() -> assertTrue(options.isNotCustomWrittenClass(Stack.class), "Stack.class should be recorded as not‑custom‑written"), () -> assertFalse(options.isNotCustomWrittenClass(Vector.class), "Vector.class must NOT be present when only Stack was added"));
    }

    /* --------------------------------------------------------------
     *  Helper – use reflection to read the private Set<Class<?>> stored in
     *  DefaultWriteOptions.  This is safe because the test only needs to
     *  verify internal size for idempotence scenarios.
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> extractNotCustomWrittenSet(WriteOptions options) throws Exception {
        // The concrete implementation is WriteOptionsBuilder.DefaultWriteOptions
        Class<?> implClass = options.getClass();
        Field field = implClass.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
