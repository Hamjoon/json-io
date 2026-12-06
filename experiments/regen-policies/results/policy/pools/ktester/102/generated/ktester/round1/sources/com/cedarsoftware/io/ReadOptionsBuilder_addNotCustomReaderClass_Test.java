package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addNotCustomReaderClass_Test {

    /**
     * The mutable set that accumulates the classes supplied by the user.
     */
//     private final Set<Class<?>> notCustomReadClasses = new HashSet<>();

    /**
     * import org.junit.jupiter.api.*;
     * import java.util.HashSet;
     * import java.util.Objects;
     * import java.util.ArrayList;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Set;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.Collections;
     * import java.util.HashMap;
     * import org.junit.jupiter.api.Test;
     * import java.util.Collection;
     * import java.util.stream.Stream;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.extension.ExtendWith;
     *  Immutable holder for read‑options.  Only the {@code notCustomReadClasses}
     *  field is needed for the supplied unit‑tests, therefore the class is kept
     *  deliberately minimal.
     */
    class ReadOptions {

        /**
         * The set of classes that must not be handled by a custom reader.
         */
        private final Set<Class<?>> notCustomReadClasses;

        /**
         * Package‑private constructor used by {@link ReadOptionsBuilder}.
         *
         * @param classes the classes to be stored; a defensive copy is made.
         */
        ReadOptions(Set<Class<?>> classes) {
            // Defensive copy + unmodifiable wrapper to guarantee immutability.
//             this.notCustomReadClasses = Collections.unmodifiableSet(new HashSet<>(classes));
        }

        /**
         * Checks whether the supplied class has been registered as a
         * not‑custom‑reader class.
         *
         * @param clazz the class to test
         * @return {@code true} if the class is present in the internal set
         */
        public boolean isNotCustomReaderClass(Class<?> clazz) {
            return notCustomReadClasses.contains(clazz);
        }
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Class<?>> basicClassesProvider() {
        return Stream.of(String.class, java.util.ArrayList.class, java.util.HashMap.class);
    }

    /**
     * Add a class to the not‑custom‑reader list.  The class will be ignored by
     * any custom reader that might otherwise be selected through inheritance.
     *
     * @param notCustomClass the class to register; must not be {@code null}
     * @return this builder (for fluent usage)
     * @throws NullPointerException if {@code notCustomClass} is {@code null}
     */
//     public ReadOptionsBuilder addNotCustomReaderClass(Class<?> notCustomClass) {
//         Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
//         notCustomReadClasses.add(notCustomClass);
//         return this;
//     }

    /**
     * Replace the current not‑custom‑reader list with the supplied collection.
     * Existing entries are cleared first.
     *
     * @param classes the new collection of classes; may be {@code null}
     * @return this builder (for fluent usage)
     */
//     public ReadOptionsBuilder replaceNotCustomReaderClasses(Collection<Class<?>> classes) {
//         notCustomReadClasses.clear();
//         if (classes != null) {
//             for (Class<?> c : classes) {
//                 Objects.requireNonNull(c, "Class collection cannot contain null elements");
//                 notCustomReadClasses.add(c);
//             }
//         }
//         return this;
//     }

    /**
     * Stub method present in the original library – not required for the
     * current tests but kept to preserve API compatibility.
     *
     * @param clazz a class to be treated as non‑referenceable (no‑op here)
     * @return this builder
     */
//     public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         // No‑op for the purposes of these tests.
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance containing the accumulated
     * configuration.
     *
     * @return a new {@link ReadOptions}
     */
    public ReadOptions build() {
        return new ReadOptions(notCustomReadClasses);
    }

//     @Test
//     void addNotCustomReaderClass_ShouldAddClassToNotCustomReadSet() {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN
//         builder.addNotCustomReaderClass(String.class);
//         ReadOptions options = builder.build();
//         // THEN
//         assertTrue(options.isNotCustomReaderClass(String.class), "String.class should be registered as a not‑custom‑reader class");
//     }

//     @Test
//     void addNotCustomReaderClass_ShouldReturnSameBuilderInstance() {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN
//         ReadOptionsBuilder returned = builder.addNotCustomReaderClass(Integer.class);
//         // THEN
//         assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
//         // also verify that the class was actually added
//         ReadOptions options = builder.build();
//         assertTrue(options.isNotCustomReaderClass(Integer.class), "Integer.class should be registered as a not‑custom‑reader class");
//     }

//     @Test
//     void addNotCustomReaderClass_MultipleCalls_ShouldAccumulateClasses() {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN
//         builder.addNotCustomReaderClass(Double.class).addNotCustomReaderClass(Float.class);
//         ReadOptions options = builder.build();
//         // THEN
//         assertAll(() -> assertTrue(options.isNotCustomReaderClass(Double.class), "Double.class should be registered"), () -> assertTrue(options.isNotCustomReaderClass(Float.class), "Float.class should be registered"));
//     }

//     @ParameterizedTest
//     @MethodSource("basicClassesProvider")
//     void addNotCustomReaderClass_BasicFunctionality_ShouldRegisterClass(Class<?> clazz) {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN
//         ReadOptionsBuilder returned = builder.addNotCustomReaderClass(clazz);
//         ReadOptions options = builder.build();
//         // THEN
//         assertSame(builder, returned, "Method must return the same builder for fluent usage");
//         assertTrue(options.isNotCustomReaderClass(clazz), () -> clazz.getName() + " should be registered as a not‑custom‑reader class");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void addNotCustomReaderClass_NullArgument_ShouldThrowNullPointerException() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.addNotCustomReaderClass(null), "Adding a null class should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addNotCustomReaderClass_DuplicateAddition_ShouldBeIdempotent() throws Exception {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN: add the same class twice
//         builder.addNotCustomReaderClass(Integer.class);
//         builder.addNotCustomReaderClass(Integer.class);
//         ReadOptions options = builder.build();
//         // THEN: class is present
//         assertTrue(options.isNotCustomReaderClass(Integer.class), "Integer.class should be registered after duplicate addition");
//         // AND: the underlying set contains only one entry (idempotent behaviour)
//         Field setField = options.getClass().getDeclaredField("notCustomReadClasses");
//         setField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Set<Class<?>> set = (Set<Class<?>>) setField.get(options);
//         assertEquals(1, set.size(), "The not‑custom‑reader set should contain exactly one entry for Integer.class");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addNotCustomReaderClass_PrimitiveWrapper_ShouldRegisterBoolean() {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN
//         builder.addNotCustomReaderClass(Boolean.class);
//         ReadOptions options = builder.build();
//         // THEN
//         assertTrue(options.isNotCustomReaderClass(Boolean.class), "Boolean.class (a primitive wrapper) should be registered as a not‑custom‑reader class");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addNotCustomReaderClass_ArrayClass_ShouldRegisterStringArray() {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN
//         builder.addNotCustomReaderClass(String[].class);
//         ReadOptions options = builder.build();
//         // THEN
//         assertTrue(options.isNotCustomReaderClass(String[].class), "String[].class should be registered as a not‑custom‑reader class");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addNotCustomReaderClass_FluentChainingMultipleCalls_ShouldAccumulate() {
//         // GIVEN
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // WHEN: chain two calls
//         ReadOptionsBuilder afterFirst = builder.addNotCustomReaderClass(java.util.HashMap.class);
//         ReadOptionsBuilder afterSecond = afterFirst.addNotCustomReaderClass(java.util.HashSet.class);
//         ReadOptions options = builder.build();
//         // THEN
//         assertSame(builder, afterFirst, "First call must return the original builder");
//         assertSame(builder, afterSecond, "Second call must also return the original builder");
//         assertAll(() -> assertTrue(options.isNotCustomReaderClass(java.util.HashMap.class), "HashMap.class should be registered"), () -> assertTrue(options.isNotCustomReaderClass(java.util.HashSet.class), "HashSet.class should be registered"));
//     }
}