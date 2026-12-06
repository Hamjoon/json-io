package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

class WriteOptionsBuilder_addNotCustomWrittenClass_Test {

    private WriteOptionsBuilder builder;

    /**
     * Simple class used only for testing the “not‑custom‑written” feature.
     */
    private static final class Dummy {
    }

    private static final class Other {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Uses reflection to obtain the size of the internal {@code notCustomWrittenClasses}
     * set from a built {@link WriteOptions} instance.
     */
    private static int getNotCustomWrittenSetSize(WriteOptions opts) throws Exception {
        // The concrete implementation is the private static class DefaultWriteOptions.
        Field f = opts.getClass().getDeclaredField("notCustomWrittenClasses");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) f.get(opts);
        return set.size();
    }

    private static Stream<Class<?>> normalClassesProvider() {
        return Stream.of(String.class, ArrayList.class);
    }

    private static Stream<Class<?>> primitiveAndArrayProvider() {
        return Stream.of(int.class, String[].class);
    }

    @Test
    void testAddNotCustomWrittenClassMakesClassRecognised() {
        // Arrange – add Dummy to the not‑custom‑written list
        builder.addNotCustomWrittenClass(Dummy.class);
        // Act – build the immutable WriteOptions instance
        WriteOptions opts = builder.build();
        // Assert – the class is now reported as not‑custom‑written
        assertTrue(opts.isNotCustomWrittenClass(Dummy.class), "Dummy class should be recognised as not‑custom‑written after addNotCustomWrittenClass");
    }

    @Test
    void testClassNotInListReturnsFalse() {
        // No class has been added to the builder
        WriteOptions opts = builder.build();
        // Verify that a random class is not considered not‑custom‑written
        assertFalse(opts.isNotCustomWrittenClass(Other.class), "Other class should not be recognised as not‑custom‑written when never added");
    }

    @Test
    void testMultipleBuildersAreIndependent() {
        // Builder 1 adds Dummy
        WriteOptionsBuilder builder1 = new WriteOptionsBuilder();
        builder1.addNotCustomWrittenClass(Dummy.class);
        WriteOptions opts1 = builder1.build();
        // Builder 2 does not add anything
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        WriteOptions opts2 = builder2.build();
        // Builder 1's options contain Dummy, Builder 2's options do not
        assertTrue(opts1.isNotCustomWrittenClass(Dummy.class), "Builder 1 should contain Dummy in its not‑custom‑written set");
        assertFalse(opts2.isNotCustomWrittenClass(Dummy.class), "Builder 2 should not contain Dummy – builders must be independent");
    }

    @Test
    void testAddingAfterFirstBuildDoesNotAffectEarlierOptions() {
        // First build – no classes added yet
        WriteOptions first = builder.build();
        // Add a class after the first build
        builder.addNotCustomWrittenClass(Other.class);
        WriteOptions second = builder.build();
        // The first options instance must remain unchanged
        assertFalse(first.isNotCustomWrittenClass(Other.class), "First built options must stay immutable after later modifications");
        // The second options instance must reflect the addition
        assertTrue(second.isNotCustomWrittenClass(Other.class), "Second built options should contain the newly added class");
    }

    @ParameterizedTest(name = "addNotCustomWrittenClass({0}) should be recorded")
    @MethodSource("normalClassesProvider")
    void testAddNotCustomWrittenClassRecordsClass(Class<?> clazz) {
        // Act
        builder.addNotCustomWrittenClass(clazz);
        WriteOptions opts = builder.build();
        // Assert
        assertTrue(opts.isNotCustomWrittenClass(clazz), () -> "Class " + clazz.getName() + " should be recognised as not‑custom‑written");
    }

    @ParameterizedTest(name = "addNotCustomWrittenClass({0}) works for primitive/array")
    @MethodSource("primitiveAndArrayProvider")
    void testAddPrimitiveOrArrayClass(Class<?> clazz) {
        builder.addNotCustomWrittenClass(clazz);
        WriteOptions opts = builder.build();
        assertTrue(opts.isNotCustomWrittenClass(clazz), () -> "Primitive/array class " + clazz.getName() + " should be recorded");
    }

    @Test
    void testDuplicateAdditionDoesNotCreateMultipleEntries() throws Exception {
        // Add the same class twice
        builder.addNotCustomWrittenClass(String.class);
        builder.addNotCustomWrittenClass(String.class);
        WriteOptions opts = builder.build();
        // The class must be reported as present
        assertTrue(opts.isNotCustomWrittenClass(String.class));
        // The underlying set size must be exactly 1 (no duplicate)
        int size = getNotCustomWrittenSetSize(opts);
        assertEquals(1, size, "Adding the same class twice should not increase the size of the not‑custom‑written set");
    }

    @Test
    void testAddNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.addNotCustomWrittenClass(null), "Passing null to addNotCustomWrittenClass should throw NullPointerException");
    }

    @Test
    void testChainingMultipleCallsStoresAllClasses() {
        // Chain two calls
        builder.addNotCustomWrittenClass(LocalDate.class).addNotCustomWrittenClass(LocalDateTime.class);
        WriteOptions opts = builder.build();
        assertAll(() -> assertTrue(opts.isNotCustomWrittenClass(LocalDate.class), "LocalDate should be recorded after chained call"), () -> assertTrue(opts.isNotCustomWrittenClass(LocalDateTime.class), "LocalDateTime should be recorded after chained call"));
    }

    @Test
    void testEarlierBuiltOptionsRemainUnchangedAfterBuilderMutation() {
        // First build – no classes added yet
        WriteOptions first = builder.build();
        // Mutate builder
        builder.addNotCustomWrittenClass(Other.class);
        WriteOptions second = builder.build();
        // First instance must stay unchanged
        assertFalse(first.isNotCustomWrittenClass(Other.class), "First built options must remain immutable after later modifications");
        // Second instance reflects the addition
        assertTrue(second.isNotCustomWrittenClass(Other.class), "Second built options should contain the newly added class");
    }
}
