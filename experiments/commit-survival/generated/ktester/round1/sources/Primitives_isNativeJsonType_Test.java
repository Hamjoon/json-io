package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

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
     * A simple user‑defined class used in one of the test cases.
     */
    static class CustomClass {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static final field via reflection and make it accessible.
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
        return Stream.of(// String should be recognised when we add it to the set.
        Arguments.of(String.class, true, "String is present in NATIVE_JSON_TYPES"), // Integer is not added → false.
        Arguments.of(Integer.class, false, "Integer is not present in NATIVE_JSON_TYPES"), // Null argument → false.
        Arguments.of(null, false, "null argument should return false"));
    }

    /**
     * Additional test cases covering typical JSON native types and edge cases.
     */
    private static Stream<Arguments> additionalProvider() {
        return Stream.of(Arguments.of(Boolean.class, true, "Boolean is a typical JSON native type (pre‑populated)"), Arguments.of(int.class, false, "Primitive type class (int) is not a wrapper and not stored"), Arguments.of(ArrayList.class, false, "Collection implementations are not native JSON types"), Arguments.of(CustomClass.class, false, "User‑defined class should return false"), // LocalDate will be added dynamically inside the test.
        Arguments.of(LocalDate.class, true, "LocalDate added via reflection should be recognised"));
    }

    @Test
    void returnsFalseWhenClassIsNotInNativeJsonTypes() {
        // Assuming Integer.class is not present in the default set.
        assertFalse(Primitives.isNativeJsonType(Integer.class));
    }

    @Test
    void returnsTrueWhenClassIsAddedToNativeJsonTypes() throws Exception {
        // Add a class to the private set via reflection.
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
        // Capture the size before modification.
        @SuppressWarnings("unchecked")
        Set<Class<?>> nativeSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        int originalSize = nativeSet.size();
        // Add a temporary entry.
        nativeSet.add(Double.class);
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertEquals(originalSize + 1, nativeSet.size());
        // Remove the temporary entry.
        nativeSet.remove(Double.class);
        assertFalse(Primitives.isNativeJsonType(Double.class));
        assertEquals(originalSize, nativeSet.size());
    }

    @ParameterizedTest(name = "{index}: isNativeJsonType({0}) => {1} – {2}")
    @MethodSource("basicProvider")
    void testBasicIsNativeJsonType(Class<?> clazz, boolean expected, String description) throws Exception {
        @SuppressWarnings("unchecked")
        Set<Class<?>> nativeSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        // Ensure the set reflects the expectation before invoking the method.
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
        // For the LocalDate case we need to add it explicitly; for the others we just
        // make sure the set is in the correct state for the expectation.
        if (expected) {
            nativeSet.add(clazz);
        } else {
            nativeSet.remove(clazz);
        }
        assertEquals(expected, Primitives.isNativeJsonType(clazz), description);
    }

    @Test
    void throwsNullPointerExceptionWhenNativeJsonTypesIsNull() throws Exception {
        // Preserve the original set reference so we can restore it later.
        @SuppressWarnings("unchecked")
        Set<Class<?>> originalSet = (Set<Class<?>>) nativeJsonTypesField.get(null);
        try {
            // Set the static field to null.
            nativeJsonTypesField.set(null, null);
            // The method should now throw NPE because it dereferences the null set.
            assertThrows(NullPointerException.class, () -> Primitives.isNativeJsonType(String.class), "Calling isNativeJsonType when NATIVE_JSON_TYPES is null should throw NPE");
        } finally {
            // Restore a fresh set containing the original contents so @AfterEach works.
            nativeJsonTypesField.set(null, new HashSet<>(originalSet));
        }
    }
}
