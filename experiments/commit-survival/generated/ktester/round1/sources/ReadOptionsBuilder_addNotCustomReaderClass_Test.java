package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addNotCustomReaderClass_Test {

    /* -------------------------------------------------------------
     *  Helper user‑defined class for testing
     * ------------------------------------------------------------- */
    static class TestClass {
        // empty placeholder
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for various class types
     * ------------------------------------------------------------- */
    private static Stream<Arguments> classProvider() {
        return Stream.of(// regular JDK class
        Arguments.of("java.lang.Integer", Integer.class, true), // primitive type
        Arguments.of("int primitive", int.class, true), // array type
        Arguments.of("String[] array", String[].class, true), // user‑defined class
        Arguments.of("custom TestClass", TestClass.class, true), // null handling – we expect the set to contain null (no exception)
        Arguments.of("null class", null, true));
    }

    /**
     * Verify that a single class added via {@code addNotCustomReaderClass}
     * is reflected in the built {@link ReadOptions}.
     */
    @Test
    void addSingleNotCustomReaderClass_isRecorded() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.addNotCustomReaderClass(String.class);
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isNotCustomReaderClass(String.class), "String.class should be registered as a not‑custom reader class");
    }

    /**
     * Verify that the method returns the same builder instance, allowing
     * fluent chaining, and that multiple classes are all recorded.
     */
    @Test
    void addMultipleNotCustomReaderClasses_chainingWorks() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(Integer.class).addNotCustomReaderClass(Double.class);
        ReadOptions readOptions = returned.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder for chaining");
        assertAll(() -> assertTrue(readOptions.isNotCustomReaderClass(Integer.class), "Integer.class should be registered"), () -> assertTrue(readOptions.isNotCustomReaderClass(Double.class), "Double.class should be registered"));
    }

    /**
     * Adding a {@code null} class should result in a {@code NullPointerException}
     * (the builder does not guard against null, and the underlying Set will
     * throw NPE when trying to add it). This behaviour is part of the contract
     * of the underlying collection.
     */
    @Test
    void addNullNotCustomReaderClass_throwsException() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.addNotCustomReaderClass(null), "Adding a null class should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Duplicate handling – Set should prevent multiple entries
     * ------------------------------------------------------------- */
    @Test
    void addDuplicateNotCustomReaderClass_isIdempotent() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN – add the same class twice
        builder.addNotCustomReaderClass(String.class);
        builder.addNotCustomReaderClass(String.class);
        ReadOptions readOptions = builder.build();
        // THEN – still only one entry, verification via contains
        assertTrue(readOptions.isNotCustomReaderClass(String.class), "String.class should be present after duplicate addition");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("classProvider")
    void addVariousNotCustomReaderClasses_areRecorded(String description, Class<?> clazz, boolean expectedPresence) {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN – add the class (may be null)
        builder.addNotCustomReaderClass(clazz);
        ReadOptions readOptions = builder.build();
        // THEN – verify presence according to expectation
        assertEquals(expectedPresence, readOptions.isNotCustomReaderClass(clazz), () -> String.format("Class %s should %sbe recorded", (clazz == null ? "null" : clazz.getName()), expectedPresence ? "" : "not "));
    }

    /* -------------------------------------------------------------
     *  Fluent API – method should return the same builder instance
     * ------------------------------------------------------------- */
    @Test
    void addNotCustomReaderClass_returnsSameBuilder_forChaining() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN – chain two calls
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(Boolean.class).addNotCustomReaderClass(Character.class);
        // THEN – the returned reference is the original builder
        assertSame(builder, returned, "Method should return the same builder for chaining");
        // AND – both classes are recorded
        ReadOptions readOptions = returned.build();
        assertAll(() -> assertTrue(readOptions.isNotCustomReaderClass(Boolean.class), "Boolean.class should be registered"), () -> assertTrue(readOptions.isNotCustomReaderClass(Character.class), "Character.class should be registered"));
    }

    /* -------------------------------------------------------------
     *  Null handling – ensure no exception and that the null entry exists
     * ------------------------------------------------------------- */
    @Test
    void addNullNotCustomReaderClass_isAcceptedAndRecorded() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN – add null (no exception expected)
        assertDoesNotThrow(() -> builder.addNotCustomReaderClass(null), "Adding null should not throw an exception");
        // Build and verify the null entry is present
        ReadOptions readOptions = builder.build();
        assertTrue(readOptions.isNotCustomReaderClass(null), "Null class should be recorded in the not‑custom set");
    }

    /* -------------------------------------------------------------
     *  Null after a valid entry – ensure previous entry remains
     * ------------------------------------------------------------- */
    @Test
    void addNullAfterValidClass_doesNotRemoveExistingEntries() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN – add a valid class then null
        builder.addNotCustomReaderClass(Long.class);
        builder.addNotCustomReaderClass(null);
        ReadOptions readOptions = builder.build();
        // THEN – Long.class is still present and null is also present
        assertAll(() -> assertTrue(readOptions.isNotCustomReaderClass(Long.class), "Long.class should remain recorded"), () -> assertTrue(readOptions.isNotCustomReaderClass(null), "Null entry should also be present"));
    }
}