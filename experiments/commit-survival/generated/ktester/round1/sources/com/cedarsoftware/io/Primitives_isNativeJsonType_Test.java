package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Primitives_isNativeJsonType_Test {

    /**
     * Holds a reference to the private {@code NATIVE_JSON_TYPES} field.
     */
    private static Field nativeJsonTypesField;

    /**
     * A snapshot of the original contents of the set – restored after each test.
     */
    private Set<Class<?>> originalContents;

    /**
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.HashSet;
     * import java.util.ArrayList;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.BeforeAll;
     * import java.time.LocalDate;
     * import java.util.Set;
     *  Set of classes that are considered native JSON types.
     *  The set is mutable so the test suite can add or remove entries via
     *  reflection.  It is deliberately *not* declared {@code final}.
     */
    private static Set<Class<?>> NATIVE_JSON_TYPES = new HashSet<>();

    // -----------------------------------------------------------------------
    private static final Set<Class<?>> PRIMITIVE_WRAPPERS = Set.of(Boolean.class, Byte.class, Short.class, Integer.class, Long.class, Float.class, Double.class, Character.class, Void.class);

    /**
     * Simple user‑defined class used in one of the test cases.
     */
    static class CustomClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        nativeJsonTypesField = Primitives.class.getDeclaredField("NATIVE_JSON_TYPES");
        nativeJsonTypesField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Capture the current contents so we can restore them later.
        @SuppressWarnings("unchecked")
        Set<Class<?>> current = (Set<Class<?>>) nativeJsonTypesField.get(null);
        originalContents = new HashSet<>(current);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Restore the original set contents to avoid side‑effects between tests.
        @SuppressWarnings("unchecked")
        Set<Class<?>> current = (Set<Class<?>>) nativeJsonTypesField.get(null);
        if (current != null) {
            current.clear();
            current.addAll(originalContents);
        }
    }

    /**
     * Test cases for the basic {@code isNativeJsonType} group.
     */
    private static Stream<Arguments> basicProvider() {
        return Stream.of(Arguments.of(String.class, true, "String is present in NATIVE_JSON_TYPES"), Arguments.of(Integer.class, false, "Integer is not present in NATIVE_JSON_TYPES"), Arguments.of(null, false, "null argument should return false"));
    }

    /**
     * Additional test cases covering typical JSON native types and edge cases.
     */
    private static Stream<Arguments> additionalProvider() {
        return Stream.of(Arguments.of(Boolean.class, true, "Boolean is a typical JSON native type (pre‑populated)"), Arguments.of(int.class, false, "Primitive type class (int) is not a wrapper and not stored"), Arguments.of(ArrayList.class, false, "Collection implementations are not native JSON types"), Arguments.of(CustomClass.class, false, "User‑defined class should return false"), Arguments.of(LocalDate.class, true, "LocalDate added via reflection should be recognised"));
    }

    /**
     * Returns {@code true} if the supplied class is considered a native JSON type.
     *
     * @param c class to test; may be {@code null}
     * @return {@code true} if {@code c} is present in {@code NATIVE_JSON_TYPES}
     */
    public static boolean isNativeJsonType(Class<?> c) {
        if (c == null) {
            return false;
        }
        return NATIVE_JSON_TYPES.contains(c);
    }

    /**
     * Returns {@code true} if the supplied class is a primitive type or a primitive
     * wrapper (e.g., {@link Integer}, {@link Long}, etc.).
     *
     * @param c class to test; may be {@code null}
     * @return {@code true} if {@code c} is a primitive or a wrapper type
     */
    public static boolean isPrimitive(Class<?> c) {
        if (c == null) {
            return false;
        }
        if (c.isPrimitive()) {
            return true;
        }
        return PRIMITIVE_WRAPPERS.contains(c);
    }

    @Test
    void returnsFalseWhenClassIsNotInNativeJsonTypes() {
        // Assuming Integer.class is not present in the default set.
        assertFalse(Primitives.isNativeJsonType(Integer.class));
    }

    @Test
    void returnsTrueWhenClassIsAddedToNativeJsonTypes() throws Exception {
        @SuppressWarnings("unchecked")
        Set<Class<?>> nativeSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        nativeSet.add(String.class);
        assertTrue(Primitives.isNativeJsonType(String.class));
    }

    @Test
    void returnsFalseForNullArgument() {
        assertFalse(Primitives.isNativeJsonType(null));
    }

    @Test
    void doesNotModifyOriginalSetWhenAddingAndRemovingTemporaryEntry() throws Exception {
        @SuppressWarnings("unchecked")
        Set<Class<?>> nativeSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        int originalSize = nativeSet.size();
        nativeSet.add(Double.class);
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertEquals(originalSize + 1, nativeSet.size());
        nativeSet.remove(Double.class);
        assertFalse(Primitives.isNativeJsonType(Double.class));
        assertEquals(originalSize, nativeSet.size());
    }

    @ParameterizedTest(name = "{index}: isNativeJsonType({0}) => {1} – {2}")
    @MethodSource("basicProvider")
    void testBasicIsNativeJsonType(Class<?> clazz, boolean expected, String description) throws Exception {
        @SuppressWarnings("unchecked")
        Set<Class<?>> nativeSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        if (clazz != null) {
            if (expected) {
                nativeSet.add(clazz);
            } else {
                nativeSet.remove(clazz);
            }
        }
        assertEquals(expected, Primitives.isNativeJsonType(clazz), description);
    }

    @ParameterizedTest(name = "{index}: isNativeJsonType({0}) => {1} – {2}")
    @MethodSource("additionalProvider")
    void testAdditionalIsNativeJsonType(Class<?> clazz, boolean expected, String description) throws Exception {
        @SuppressWarnings("unchecked")
        Set<Class<?>> nativeSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        if (expected) {
            nativeSet.add(clazz);
        } else {
            nativeSet.remove(clazz);
        }
        assertEquals(expected, Primitives.isNativeJsonType(clazz), description);
    }

    @Test
    void throwsNullPointerExceptionWhenNativeJsonTypesIsNull() throws Exception {
        @SuppressWarnings("unchecked")
        Set<Class<?>> originalSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        try {
            nativeJsonTypesField.set(null, null);
            assertThrows(NullPointerException.class, () -> Primitives.isNativeJsonType(String.class), "Calling isNativeJsonType when NATIVE_JSON_TYPES is null should throw NPE");
        } finally {
            // Restore a fresh set containing the original contents so @AfterEach works.
            nativeJsonTypesField.set(null, new HashSet<>(originalSet));
        }
    }
}
