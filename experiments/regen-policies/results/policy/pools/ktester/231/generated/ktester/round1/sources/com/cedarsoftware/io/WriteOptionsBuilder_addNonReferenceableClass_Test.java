package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Date;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.stream.Stream;

class WriteOptionsBuilder_addNonReferenceableClass_Test {

    /**
     * Simple class used for duplicate‑addition testing.
     */
    static class TestClass {
        // no fields needed
    }

    /**
     * Provides a variety of classes that should become non‑referenceable after the call.
     *
     * <p>Includes:
     * <ul>
     *   <li>A regular collection class (ArrayList)</li>
     *   <li>A time class (ZonedDateTime)</li>
     *   <li>A primitive type (int.class)</li>
     *   <li>String (already non‑referenceable by default)</li>
     *   <li>Number subclass (BigDecimal)</li>
     *   <li>Enum type (TestEnum)</li>
     *   <li>Date subclass (java.sql.Date)</li>
     * </ul>
     */
//     private static Stream<Arguments> provideClassesForEffectiveAddition() {
//         return Stream.of(// collection
//         Arguments.of(ArrayList.class), // time class
//         Arguments.of(ZonedDateTime.class), // primitive type
//         Arguments.of(int.class), // default non‑referenceable
//         Arguments.of(String.class), // Number subclass
//         Arguments.of(java.math.BigDecimal.class), // Enum
//         Arguments.of(TestEnum.class), // java.sql.Date extends java.util.Date
//         Arguments.of(Date.class));
//     }

    /**
     * Verify that a class added via {@code addNonReferenceableClass} is reported as
     * non‑referenceable by the resulting {@link WriteOptions}.
     */
    @Test
    void testAddNonReferenceableClassIsEffective() {
        // Choose a class that is *not* in the default non‑referenceable set
        Class<?> target = java.util.ArrayList.class;
        // Before adding, the default options should treat the class as referenceable
        WriteOptions before = new WriteOptionsBuilder().build();
        assertFalse(before.isNonReferenceableClass(target), "ArrayList should be referenceable before it is added");
        // Add the class and build a new options instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addNonReferenceableClass(target);
        WriteOptions after = builder.build();
        // The class must now be considered non‑referenceable
        assertTrue(after.isNonReferenceableClass(target), "ArrayList should be non‑referenceable after being added");
    }

    /**
     * Verify that the builder returns itself (fluent API) when {@code addNonReferenceableClass}
     * is called.
     */
    @Test
    void testAddNonReferenceableClassReturnsBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame(builder, returned, "addNonReferenceableClass should return the same builder instance");
    }

    /**
     * Verify that passing {@code null} to {@code addNonReferenceableClass} results in an
     * {@link IllegalArgumentException} (the behaviour of {@code Convention.throwIfNull}).
     */
    @Test
    void testAddNonReferenceableClassNullArgument() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.addNonReferenceableClass(null), "addNonReferenceableClass(null) should throw IllegalArgumentException");
    }

    /**
     * Adding the same class twice must not throw and must still return the original builder.
     * The underlying {@code Set} simply ignores duplicates.
     */
    @Test
    void testAddNonReferenceableClassDuplicateAddition() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // First addition
        WriteOptionsBuilder firstReturn = builder.addNonReferenceableClass(TestClass.class);
        assertSame(builder, firstReturn, "First call should return the same builder");
        // Second addition of the same class
        WriteOptionsBuilder secondReturn = builder.addNonReferenceableClass(TestClass.class);
        assertSame(builder, secondReturn, "Second call (duplicate) should also return the same builder");
        // Build and verify the class is still reported as non‑referenceable
        WriteOptions options = builder.build();
        assertTrue(options.isNonReferenceableClass(TestClass.class), "TestClass should be non‑referenceable after duplicate addition");
    }
}