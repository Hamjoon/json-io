package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

class WriteOptionsBuilder_addNonReferenceableClass_Test {

    private WriteOptionsBuilder builder;

    /**
     * Holds the mutable options while the builder is being used.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Simple mutable holder used by the builder.
     */
    static class DefaultWriteOptions {

        /**
         * Set of classes that are treated as non‑referenceable.
         */
        final Set<Class<?>> nonRefClasses = new HashSet<>();
    }

    /**
     * Immutable view of the write‑options produced by {@link WriteOptionsBuilder}.
     * Only the {@code isNonReferenceableClass(..)} method is needed for the unit
     * tests.
     */
    class WriteOptions {

        private final Set<Class<?>> nonRefClasses;

        WriteOptions(WriteOptionsBuilder.DefaultWriteOptions opts) {
            // Make the set unmodifiable to preserve immutability of the options object.
//             this.nonRefClasses = Collections.unmodifiableSet(new HashSet<>(opts.nonRefClasses));
        }

        /**
         * Returns {@code true} if the supplied class has been registered as
         * non‑referenceable.
         *
         * @param clazz class to test
         * @return {@code true} if {@code clazz} is in the non‑referenceable set
         */
        public boolean isNonReferenceableClass(Class<?> clazz) {
            return nonRefClasses.contains(clazz);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Helper that extracts the size of the internal {@code nonRefClasses} set via reflection.
     */
    private static int getNonRefSetSize(WriteOptionsBuilder b) throws Exception {
        // WriteOptionsBuilder has a private field named "options" of type DefaultWriteOptions
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(b);
        // DefaultWriteOptions contains a private Set<Class<?>> called "nonRefClasses"
        Field setField = options.getClass().getDeclaredField("nonRefClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) setField.get(options);
        return set.size();
    }

    // -------------------------------------------------------------------------
    private static Stream<Arguments> validClassProvider() {
        return Stream.of(Arguments.of(Date.class, "java.util.Date"), Arguments.of(String.class, "java.lang.String"), Arguments.of(BigDecimal.class, "java.math.BigDecimal"));
    }

    /**
     * Adds a class that should never be written as a reference (no @id/@ref). The class
     * is stored in the builder's {@code nonRefClasses} set.
     *
     * @param clazz class to add; must not be {@code null}
     * @return this builder for fluent chaining
     * @throws IllegalArgumentException if {@code clazz} is {@code null}
     */
//     public WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         if (clazz == null) {
//             throw new IllegalArgumentException("clazz cannot be null");
//         }
//         options.nonRefClasses.add(clazz);
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance that reflects the state of this
     * builder.
     *
     * @return a new {@link WriteOptions}
     */
//     public WriteOptions build() {
//         return new WriteOptions(options);
//     }

    /**
     * Registers a class as permanently non‑referenceable for the lifetime of the JVM.
     * The original library adds the class to a static set; for the purposes of these
     * tests the method is intentionally a no‑op because each builder starts with an
     * empty set.
     *
     * @param clazz class to register permanently
     */
    public static void addPermanentNonRef(Class<?> clazz) {
        // No‑op – we deliberately keep the builder’s set empty for the tests.
    }

//     @Test
//     void addNonReferenceableClass_ShouldAddClassToNonRefSet() {
//         // GIVEN
//         Class<?> target = String.class;
//         // WHEN
//         WriteOptionsBuilder returned = builder.addNonReferenceableClass(target);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
//         Assertions.assertTrue(options.isNonReferenceableClass(target), "The class added via addNonReferenceableClass should be reported as non‑referenceable");
//     }

//     @Test
//     void addNonReferenceableClass_ShouldAllowMultipleAdds() {
//         // GIVEN
//         Class<?> first = java.util.Date.class;
//         Class<?> second = java.math.BigDecimal.class;
//         // WHEN
//         builder.addNonReferenceableClass(first).addNonReferenceableClass(second);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertTrue(options.isNonReferenceableClass(first), "First added class must be recognized as non‑referenceable");
//         Assertions.assertTrue(options.isNonReferenceableClass(second), "Second added class must be recognized as non‑referenceable");
//     }

    @Test
    void addNonReferenceableClass_NullArgument_ShouldThrow() {
        // GIVEN
        Class<?> nullClass = null;
        // WHEN / THEN
        IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> builder.addNonReferenceableClass(nullClass), "Passing a null class should result in an IllegalArgumentException");
        Assertions.assertTrue(ex.getMessage().contains("clazz cannot be null"));
    }

//     @ParameterizedTest(name = "[{index}] addNonReferenceableClass with {1}")
//     @MethodSource("validClassProvider")
//     void addNonReferenceableClass_ValidClass_ShouldAddAndBeRecognized(Class<?> clazz, String description) throws Exception {
//         // WHEN
//         WriteOptionsBuilder returned = builder.addNonReferenceableClass(clazz);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertSame(builder, returned, "Method must return the same builder instance for fluent API");
//         Assertions.assertTrue(options.isNonReferenceableClass(clazz), "Class added via addNonReferenceableClass should be reported as non‑referenceable");
//         // Verify that the internal set actually contains the class
//         int size = getNonRefSetSize(builder);
//         Assertions.assertEquals(1, size, "Internal nonRefClasses set should contain exactly one entry");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void addNonReferenceableClass_DuplicateAddition_ShouldNotCreateDuplicates() throws Exception {
//         // GIVEN
//         Class<?> target = String.class;
//         // WHEN: add the same class twice
//         builder.addNonReferenceableClass(target);
//         int sizeAfterFirstAdd = getNonRefSetSize(builder);
//         builder.addNonReferenceableClass(target);
//         int sizeAfterSecondAdd = getNonRefSetSize(builder);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertEquals(1, sizeAfterFirstAdd, "Set size after first addition should be 1");
//         Assertions.assertEquals(1, sizeAfterSecondAdd, "Set size must remain 1 after duplicate addition");
//         Assertions.assertTrue(options.isNonReferenceableClass(target), "Duplicate addition must still result in the class being recognized as non‑referenceable");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void addNonReferenceableClass_PrimitiveType_ShouldBeAccepted() throws Exception {
//         // GIVEN
//         Class<?> primitive = int.class;
//         // WHEN
//         builder.addNonReferenceableClass(primitive);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertTrue(options.isNonReferenceableClass(primitive), "Primitive type added should be reported as non‑referenceable");
//         Assertions.assertEquals(1, getNonRefSetSize(builder), "Internal set should contain the primitive class");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void addNonReferenceableClass_WrapperType_ShouldBeAccepted() throws Exception {
//         // GIVEN
//         Class<?> wrapper = Integer.class;
//         // WHEN
//         builder.addNonReferenceableClass(wrapper);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertTrue(options.isNonReferenceableClass(wrapper), "Wrapper type added should be reported as non‑referenceable");
//         Assertions.assertEquals(1, getNonRefSetSize(builder), "Internal set should contain the wrapper class");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void addNonReferenceableClass_SubclassOfNumber_ShouldBeAccepted() throws Exception {
//         // GIVEN
//         Class<?> sub = BigDecimal.class;
//         // WHEN
//         builder.addNonReferenceableClass(sub);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertTrue(options.isNonReferenceableClass(sub), "Subclass of Number added should be reported as non‑referenceable");
//         Assertions.assertEquals(1, getNonRefSetSize(builder), "Internal set should contain the subclass");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void addNonReferenceableClass_EnumType_ShouldBeAccepted() throws Exception {
//         // GIVEN
//         Class<?> enumClass = java.time.DayOfWeek.class;
//         // WHEN
//         builder.addNonReferenceableClass(enumClass);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertTrue(options.isNonReferenceableClass(enumClass), "Enum type added should be reported as non‑referenceable");
//         Assertions.assertEquals(1, getNonRefSetSize(builder), "Internal set should contain the enum class");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void addNonReferenceableClass_FluentChainingMultipleAdds_ShouldAccumulateAllDistinctClasses() throws Exception {
//         // GIVEN
//         Class<?> first = Date.class;
//         Class<?> second = String.class;
//         Class<?> third = BigInteger.class;
//         // WHEN: chain three calls
//         WriteOptionsBuilder returned = builder.addNonReferenceableClass(first).addNonReferenceableClass(second).addNonReferenceableClass(third);
//         WriteOptions options = builder.build();
//         // THEN
//         Assertions.assertSame(builder, returned, "Fluent chaining must return the original builder each time");
//         Assertions.assertTrue(options.isNonReferenceableClass(first), "First class must be recognized");
//         Assertions.assertTrue(options.isNonReferenceableClass(second), "Second class must be recognized");
//         Assertions.assertTrue(options.isNonReferenceableClass(third), "Third class must be recognized");
//         int setSize = getNonRefSetSize(builder);
//         Assertions.assertEquals(3, setSize, "Internal nonRefClasses set should contain exactly three distinct entries");
//     }
}