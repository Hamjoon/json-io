package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;
import java.util.Collections;

class WriteOptionsBuilder_addNonReferenceableClass_Test {

    private WriteOptionsBuilder builder;

    /**
     * import org.junit.jupiter.api.Test;
     * import java.util.List;
     * import java.lang.reflect.Field;
     * import java.sql.Date;
     * import java.time.LocalDateTime;
     * import java.util.HashSet;
     * import java.util.Collections;
     * import java.util.Date;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.time.LocalDate;
     * import java.util.Set;
     *  Holds the mutable set while the builder is being configured.
     */
    private final DefaultWriteOptions mutableOptions = new DefaultWriteOptions();

    /**
     * Internal mutable holder used only by the builder.
     */
    private static class DefaultWriteOptions {

        /**
         * The set of classes that are considered non‑referenceable.
         */
        private final Set<Class<?>> nonRefClasses = new HashSet<>();
    }

    /**
     * Immutable view of the write‑options created by {@link WriteOptionsBuilder}.
     *
     * The test suite accesses the private field {@code nonRefClasses} via
     * reflection, therefore the field name must stay exactly as written.
     */
    class WriteOptions {

        /**
         * Holds the classes that are non‑referenceable.
         */
        private final Set<Class<?>> nonRefClasses;

        /**
         * Package‑private constructor used by the builder.
         *
         * @param classes the classes to store; a defensive copy is made.
         */
        WriteOptions(Set<Class<?>> classes) {
            // Defensive copy – the returned set must not be modifiable from
            // outside the class (the test only reads it via reflection).
            this.nonRefClasses = new HashSet<>(classes);
        }

        /**
         * Checks whether the supplied class is registered as non‑referenceable.
         *
         * @param clazz class to test
         * @return {@code true} if the class is in the non‑referenceable set
         */
        public boolean isNonReferenceableClass(Class<?> clazz) {
            return nonRefClasses.contains(clazz);
        }

        /**
         * (Optional) expose an unmodifiable view – not required for the tests.
         */
        public Set<Class<?>> getNonReferenceableClasses() {
            return Collections.unmodifiableSet(nonRefClasses);
        }
    }

    /**
     * Simple class used for the non‑referenceable test.
     */
    static class DummyClass {
    }

    /**
     * Custom POJO used for the “custom POJO class” test case.
     */
    static class MyPojo {
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Adds a class to the list of non‑referenceable classes.
     *
     * @param clazz the class to add; must not be {@code null}
     * @return this builder (for fluent chaining)
     * @throws IllegalArgumentException if {@code clazz} is {@code null}
     */
//     public WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         if (clazz == null) {
//             throw new IllegalArgumentException("clazz cannot be null");
//         }
//         mutableOptions.nonRefClasses.add(clazz);
//         return this;
//     }

    /**
     * Creates an immutable {@link WriteOptions} object based on the current
     * builder state.
     *
     * @return a new {@code WriteOptions} instance
     */
    public WriteOptions build() {
        // The WriteOptions constructor makes its own defensive copy,
        // so the builder can continue to be used after build().
        return new WriteOptions(mutableOptions.nonRefClasses);
    }

//     @Test
//     void addNonReferenceableClassAddsClass() {
//         builder.addNonReferenceableClass(DummyClass.class);
//         WriteOptions options = builder.build();
//         assertTrue(options.isNonReferenceableClass(DummyClass.class), "DummyClass should be reported as non‑referenceable after being added.");
//     }

    @Test
    void addNonReferenceableClassRejectsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.addNonReferenceableClass(null));
        assertTrue(ex.getMessage().contains("clazz cannot be null"), "Exception message should indicate that the class argument is null.");
    }

    /**
     * Helper to obtain the internal {@code nonRefClasses} set via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonRefSet(WriteOptions options) {
        try {
            Field f = options.getClass().getDeclaredField("nonRefClasses");
            f.setAccessible(true);
            return (Set<Class<?>>) f.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access nonRefClasses set", e);
        }
    }

//     @Test
//     void addNonReferenceableClass_Date_Normal() {
//         WriteOptionsBuilder returned = builder.addNonReferenceableClass(Date.class);
//         WriteOptions options = builder.build();
//         assertSame(builder, returned, "Method should return the same builder instance (fluent).");
//         assertTrue(options.isNonReferenceableClass(Date.class), "Date should be reported as non‑referenceable after addition.");
//         assertEquals(1, getNonRefSet(options).size(), "Set should contain exactly one entry after adding Date.");
//     }

//     @Test
//     void addNonReferenceableClass_Date_DuplicateDoesNotGrowSet() {
//         builder.addNonReferenceableClass(Date.class);
//         // duplicate
//         builder.addNonReferenceableClass(Date.class);
//         WriteOptions options = builder.build();
//         assertTrue(options.isNonReferenceableClass(Date.class));
//         assertEquals(1, getNonRefSet(options).size(), "Adding the same class twice must not increase the set size.");
//     }

//     @Test
//     void addNonReferenceableClass_Integer_NumberSubclass() {
//         builder.addNonReferenceableClass(Integer.class);
//         WriteOptions options = builder.build();
//         assertTrue(options.isNonReferenceableClass(Integer.class), "Integer (Number subclass) should be reported as non‑referenceable.");
//         assertEquals(1, getNonRefSet(options).size(), "Set should contain exactly one entry after adding Integer.");
//     }

//     @Test
//     void addNonReferenceableClass_PrimitiveInt() {
//         builder.addNonReferenceableClass(int.class);
//         WriteOptions options = builder.build();
//         assertTrue(options.isNonReferenceableClass(int.class), "Primitive int should be reported as non‑referenceable.");
//         assertEquals(1, getNonRefSet(options).size(), "Set should contain exactly one entry after adding int.class.");
//     }

//     @Test
//     void addNonReferenceableClass_Interface_List() {
//         builder.addNonReferenceableClass(List.class);
//         WriteOptions options = builder.build();
//         assertTrue(options.isNonReferenceableClass(List.class), "Interface List should be reported as non‑referenceable after explicit addition.");
//         assertEquals(1, getNonRefSet(options).size(), "Set should contain exactly one entry after adding List.class.");
//     }

//     @Test
//     void addNonReferenceableClass_AbstractClass_AbstractList() {
//         builder.addNonReferenceableClass(AbstractList.class);
//         WriteOptions options = builder.build();
//         assertTrue(options.isNonReferenceableClass(AbstractList.class), "Abstract class AbstractList should be reported as non‑referenceable.");
//         assertEquals(1, getNonRefSet(options).size(), "Set should contain exactly one entry after adding AbstractList.class.");
//     }

//     @Test
//     void addNonReferenceableClass_CustomPojo() {
//         builder.addNonReferenceableClass(MyPojo.class);
//         WriteOptions options = builder.build();
//         assertTrue(options.isNonReferenceableClass(MyPojo.class), "Custom POJO should be reported as non‑referenceable after addition.");
//         assertEquals(1, getNonRefSet(options).size(), "Set should contain exactly one entry after adding MyPojo.class.");
//     }

//     @Test
//     void addNonReferenceableClass_FluentChaining_TwoCalls() {
//         WriteOptionsBuilder returned = builder.addNonReferenceableClass(LocalDate.class).addNonReferenceableClass(LocalDateTime.class);
//         assertSame(builder, returned, "Chained calls must return the original builder instance.");
//         WriteOptions options = builder.build();
//         Set<Class<?>> set = getNonRefSet(options);
//         assertTrue(set.contains(LocalDate.class), "LocalDate should be present in the set.");
//         assertTrue(set.contains(LocalDateTime.class), "LocalDateTime should be present in the set.");
//         assertEquals(2, set.size(), "Set size should be 2 after adding two distinct classes via chaining.");
//     }

//     @Test
//     void addNonReferenceableClass_String_DefaultNonReferenceable() {
//         // Verify initial size is zero
//         WriteOptions before = builder.build();
//         assertEquals(0, getNonRefSet(before).size(), "Initially the non‑referenceable set should be empty.");
//         // Add String
//         builder.addNonReferenceableClass(String.class);
//         WriteOptions after = builder.build();
//         assertTrue(after.isNonReferenceableClass(String.class), "String should be reported as non‑referenceable after explicit addition.");
//         assertEquals(1, getNonRefSet(after).size(), "Set size should increase by 1 when String is added for the first time.");
//     }
}