package com.cedarsoftware.io;

import java.util.Set;
import java.util.Collections;
import java.util.HashSet;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Primitives_isPrimitive_Test {

    /**
     * A mutable set that holds wrapper classes which should be treated as primitive.
     * The set is deliberately empty on class loading; tests add entries dynamically.
     */
    public static final Set<Class<?>> PRIMITIVE_WRAPPERS = Collections.synchronizedSet(new HashSet<>());

    static Stream<Class<?>> primitiveClasses() {
        return Stream.of(boolean.class, byte.class, char.class, short.class, int.class, long.class, float.class, double.class, void.class);
    }

    static Stream<Class<?>> wrapperClasses() {
        return Stream.of(Boolean.class, Byte.class, Character.class, Short.class, Integer.class, Long.class, Float.class, Double.class);
    }

    static Stream<Class<?>> arrayClasses() {
        return Stream.of(int[].class, String[].class, Object[][].class);
    }

    /**
     * Returns {@code true} if the supplied class is a Java primitive type
     * or if it has been added to {@link #PRIMITIVE_WRAPPERS}.
     *
     * @param c the class to test; must not be {@code null}
     * @return {@code true} if {@code c} is a primitive or a registered wrapper
     * @throws NullPointerException if {@code c} is {@code null}
     */
    public static boolean isPrimitive(Class<?> c) {
        if (c == null) {
            throw new NullPointerException("Class argument is null");
        }
        // Direct primitive types (int, boolean, void, …)
        if (c.isPrimitive()) {
            return true;
        }
        // Wrapper types that have been explicitly registered
        return PRIMITIVE_WRAPPERS.contains(c);
    }

    /**
     * Determines whether the supplied class is a native JSON type.
     * The implementation delegates to {@link #isPrimitive(Class)} because,
     * for the purposes of the library, primitive types (including any
     * registered wrappers) are considered native JSON types.
     *
     * @param c the class to test; must not be {@code null}
     * @return {@code true} if {@code c} is a primitive or a registered wrapper
     */
    public static boolean isNativeJsonType(Class<?> c) {
        // Re‑use the primitive logic – this method is part of the public API.
        return isPrimitive(c);
    }

    /**
     * Verify that all Java primitive types are recognised as primitive.
     */
    @ParameterizedTest
    @MethodSource("primitiveClasses")
    void primitiveClasses_areRecognisedAsPrimitive(Class<?> primitiveClass) {
        assertTrue(Primitives.isPrimitive(primitiveClass),
                () -> "Expected primitive class " + primitiveClass.getName() + " to be recognised as primitive");
    }

    /**
     * Verify that a non‑primitive, non‑wrapper class is not considered primitive.
     */
    @Test
    void nonPrimitiveNonWrapper_returnsFalse() {
        assertFalse(Primitives.isPrimitive(String.class), "String.class should not be treated as primitive");
        assertFalse(Primitives.isPrimitive(Object.class), "Object.class should not be treated as primitive");
        assertFalse(Primitives.isPrimitive(java.util.Date.class), "java.util.Date.class should not be treated as primitive");
    }

    /**
     * Verify the behaviour for wrapper types when the internal wrapper set is empty.
     * In the current implementation the set is empty, so wrappers are not recognised.
     */
    @ParameterizedTest
    @MethodSource("wrapperClasses")
    void wrapperClasses_whenSetIsEmpty_returnFalse(Class<?> wrapperClass) {
        assertFalse(Primitives.isPrimitive(wrapperClass),
                () -> "Expected wrapper class " + wrapperClass.getName() + " to be false when wrapper set is empty");
    }

    /**
     * Verify that passing a null reference results in a NullPointerException.
     */
    @Test
    void nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Primitives.isPrimitive(null));
    }

    /**
     * Verify that array types are not considered primitive.
     */
    @ParameterizedTest
    @MethodSource("arrayClasses")
    void arrayClasses_areNotPrimitive(Class<?> arrayClass) {
        assertFalse(Primitives.isPrimitive(arrayClass),
                () -> "Array class " + arrayClass.getName() + " should not be recognised as primitive");
    }

    /**
     * Dynamically add a wrapper type to {@code PRIMITIVE_WRAPPERS} via reflection
     * and verify that {@code isPrimitive} now returns {@code true} for that type.
     *
     * The test also confirms that a wrapper not added (e.g., {@code Character.class})
     * continues to return {@code false}.
     */
    @Test
    void dynamicWrapperRegistration_isRecognisedAfterAddingToSet() throws Exception {
        // Obtain the mutable Set backing the static final field
        Field wrappersField = Primitives.class.getDeclaredField("PRIMITIVE_WRAPPERS");
        wrappersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> wrappersSet = (Set<Class<?>>) wrappersField.get(null);
        // Ensure a clean state before the test
        boolean alreadyPresent = wrappersSet.contains(Long.class);
        try {
            // Add Long.class to the set if it is not already there
            wrappersSet.add(Long.class);
            assertTrue(Primitives.isPrimitive(Long.class), "Long.class should be recognised as primitive after being added to PRIMITIVE_WRAPPERS");
            // Character.class has not been added – it must still be false
            assertFalse(Primitives.isPrimitive(Character.class), "Character.class should still be false because it is not in PRIMITIVE_WRAPPERS");
        } finally {
            // Clean up: remove Long.class if we added it (preserve original state)
            if (!alreadyPresent) {
                wrappersSet.remove(Long.class);
            }
        }
    }
}