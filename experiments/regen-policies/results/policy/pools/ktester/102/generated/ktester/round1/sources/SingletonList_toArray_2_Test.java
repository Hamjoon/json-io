package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SingletonList_toArray_2_Test {

    private SingletonList<String> emptyList;

    private SingletonList<String> singletonList;

    // ---------- Null element handling ----------
    @Nested
    class NullElementHandling {

        private SingletonList<String> nullElementList;

        @BeforeEach
        void init() {
            // Construct a list whose stored element is null (not UNINITIALIZED)
            nullElementList = new SingletonList<>(null);
        }

        @Test
        void toArray_EmptySuppliedArray() {
            String[] supplied = new String[0];
            String[] result = nullElementList.toArray(supplied);
            assertNotSame(supplied, result, "A new array should be created for zero‑length input");
            assertEquals(1, result.length);
            assertNull(result[0], "Stored null should be placed at index 0");
        }

        @Test
        void toArray_SuppliedArrayLengthOne() {
            String[] supplied = new String[] { "foo" };
            String[] result = nullElementList.toArray(supplied);
            assertSame(supplied, result, "Should reuse the supplied array");
            assertNull(result[0], "Null element overwrites existing value");
        }

        @Test
        void toArray_SuppliedArrayLengthTwo() {
            String[] supplied = new String[] { "foo", "bar" };
            String[] result = nullElementList.toArray(supplied);
            assertSame(supplied, result, "Should reuse the supplied array");
            assertNull(result[0], "First slot must be null");
            assertNull(result[1], "Second slot must be null (list terminator)");
        }
    }

    // ---------- Array type compatibility ----------
    @Nested
    class ArrayTypeCompatibility {

        @Test
        void toArray_ObjectArrayWithIntegerElement() {
            // List holds an Integer, supplied array is Object[]
            SingletonList<Integer> intList = new SingletonList<>(5);
            Object[] supplied = new Object[] { "a", "b" };
            Object[] result = intList.toArray(supplied);
            assertSame(supplied, result, "Should return the original Object[]");
            // Integer stored as Object
            assertEquals(5, result[0]);
            // Terminator
            assertNull(result[1]);
            // Unchanged element beyond index 1
            assertEquals("b", result[2]);
        }

        @Test
        void toArray_ArrayStoreExceptionWhenComponentTypeIncompatible() {
            // List holds a String, supplied array is Number[]
            SingletonList<String> strList = new SingletonList<>("s");
            Number[] supplied = new Number[1];
            assertThrows(ArrayStoreException.class, () -> strList.toArray(supplied), "Storing a String into a Number[] must throw ArrayStoreException");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // List with no element (UNINITIALIZED)
        emptyList = new SingletonList<>();
        // List with a single non‑null element
        singletonList = new SingletonList<>("value");
    }

    /**
     * Helper to create a SingletonList with a given element (including null).
     */
    private <E> SingletonList<E> listWith(E element) {
        return new SingletonList<>(element);
    }

    /**
     * Parameter source for the "Uninitialized element" group.
     */
    private static Stream<Arguments> uninitializedProvider() {
        return Stream.of(// a length > 0
        Arguments.of(new String[] { "foo", "bar" }, new String[] { null, "bar" }, "Supplied array length > 0, first element set to null"), // a length == 0
        Arguments.of(new String[0], new String[0], "Supplied zero‑length array should be returned unchanged"));
    }

    /**
     * Parameter source for the "Initialized element" group (non‑null element).
     */
    private static Stream<Arguments> initializedProvider() {
        return Stream.of(Arguments.of(new String[0], new String[] { "x" }, "Zero‑length array – new array created with element"), Arguments.of(new String[] { "placeholder" }, new String[] { "x" }, "Length‑1 array – element stored at index 0"), Arguments.of(new String[] { "a", "b" }, new String[] { "x", null }, "Length‑2 array – element stored, terminator null at index 1"), Arguments.of(new String[] { "a", "b", "c" }, new String[] { "x", null, "c" }, "Length >2 – element stored, null at index 1, rest unchanged"));
    }

    /**
     * Parameter source for the "Null element handling" group.
     */
    private static Stream<Arguments> nullElementProvider() {
        return Stream.of(Arguments.of(new String[0], new String[] { null }, "Zero‑length array – new array with null"), Arguments.of(new String[] { "foo" }, new String[] { null }, "Length‑1 array – null overwrites existing value"), Arguments.of(new String[] { "foo", "bar" }, new String[] { null, null }, "Length‑2 array – both slots become null"));
    }

    /**
     * Parameter source for the "Array type compatibility" group.
     */
    private static Stream<Arguments> arrayCompatibilityProvider() {
        return Stream.of(// Integer element into Object[]
        Arguments.of(new Object[] { "a", "b" }, new Object[] { 5, null }, "Integer stored into Object[] with terminator null"), // String element into Number[] – expect exception
        Arguments.of(new Number[1], "ArrayStoreException", "Storing String into Number[] should throw ArrayStoreException"));
    }

    /**
     * Parameter source for the "ClassCastException on type mismatch" group.
     */
    private static Stream<Arguments> classCastProvider() {
        return Stream.of(Arguments.of(new String[0], "ClassCastException", "Integer element into zero‑length String[] should throw ClassCastException"));
    }

    /**
     * Parameter source for the "Null array argument" group.
     */
    private static Stream<Arguments> nullArrayProvider() {
        return Stream.of(Arguments.of((Object) null, "NullPointerException", "Calling toArray(null) must throw NullPointerException"));
    }

    @Test
    void toArray_EmptyList_ArrayLengthGreaterThanZero() {
        String[] supplied = new String[2];
        supplied[0] = "original";
        supplied[1] = "original2";
        String[] result = emptyList.toArray(supplied);
        // The method should set the first element to null and return the same array
        assertSame(supplied, result, "Returned array should be the supplied one");
        assertNull(result[0], "First element must be null for empty list");
        // The rest of the array should remain unchanged
        assertEquals("original2", result[1], "Elements beyond the first should stay untouched");
    }

    @Test
    void toArray_EmptyList_ArrayLengthZero() {
        String[] supplied = new String[0];
        String[] result = emptyList.toArray(supplied);
        // A new array of length 0 is returned (same as supplied because length 0)
        assertNotSame(supplied, result, "A new array should be created when supplied length is 0");
        assertEquals(0, result.length, "Resulting array length must be 0");
    }

    @Test
    void toArray_NonEmptyList_ArrayLengthGreaterThanZero() {
        String[] supplied = new String[2];
        supplied[0] = "old";
        supplied[1] = "old2";
        String[] result = singletonList.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the supplied one");
        assertEquals("value", result[0], "First element must contain the singleton value");
        assertNull(result[1], "Second element must be null to terminate the list");
    }

    @Test
    void toArray_NonEmptyList_ArrayLengthOne() {
        String[] supplied = new String[1];
        supplied[0] = "old";
        String[] result = singletonList.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the supplied one");
        assertEquals("value", result[0], "First element must contain the singleton value");
    }

    @Test
    void toArray_NonEmptyList_ArrayLengthZero() {
        String[] supplied = new String[0];
        String[] result = singletonList.toArray(supplied);
        assertNotSame(supplied, result, "A new array should be created when supplied length is 0");
        assertEquals(1, result.length, "Resulting array length must be 1");
        assertEquals("value", result[0], "The new array must contain the singleton value");
    }

    // ---------- Null array argument ----------
    @Test
    void toArray_NullArrayArgument_ThrowsNullPointerException() {
        SingletonList<String> anyList = new SingletonList<>("any");
        // Cast null to the expected array type to avoid the ambiguous overload
        assertThrows(NullPointerException.class, () -> anyList.toArray((String[]) null), "Calling toArray(null) must throw NullPointerException");
    }

    // ---------- ClassCastException on type mismatch ----------
    @Test
    void toArray_ClassCastExceptionWhenStoredElementCannotBeCast() {
        // List holds an Integer, supplied array is String[]
        SingletonList<Integer> intList = new SingletonList<>(5);
        String[] supplied = new String[0];
        assertThrows(ClassCastException.class, () -> intList.toArray(supplied), "Casting Integer to String should result in ClassCastException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("uninitializedProvider")
    void toArray_UninitializedElement(String[] supplied, String[] expected, String description) {
        // emptyList is already UNINITIALIZED
        // clone to avoid mutating test data
        String[] result = emptyList.toArray(supplied.clone());
        assertArrayEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("initializedProvider")
    void toArray_InitializedElement(String[] supplied, String[] expected, String description) {
        SingletonList<String> list = listWith("x");
        String[] result = list.toArray(supplied.clone());
        assertArrayEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nullElementProvider")
    void toArray_NullElement(String[] supplied, String[] expected, String description) {
        SingletonList<String> list = listWith(null);
        String[] result = list.toArray(supplied.clone());
        assertArrayEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("arrayCompatibilityProvider")
    void toArray_ArrayTypeCompatibility(Object supplied, Object expectedOrException, String description) {
        if ("ArrayStoreException".equals(expectedOrException)) {
            SingletonList<String> list = listWith("s");
            assertThrows(ArrayStoreException.class, () -> list.toArray((Number[]) supplied), description);
        } else {
            // Integer element case
            SingletonList<Integer> list = listWith(5);
            Object[] result = list.toArray((Object[]) supplied);
            assertArrayEquals((Object[]) expectedOrException, result, description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("classCastProvider")
    void toArray_ClassCastException(String[] supplied, String expectedException, String description) {
        SingletonList<Integer> list = listWith(5);
        assertThrows(ClassCastException.class, () -> list.toArray(supplied), description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nullArrayProvider")
    void toArray_NullArrayArgument(Object supplied, String expectedException, String description) {
        SingletonList<String> list = listWith("any");
        assertThrows(NullPointerException.class, () -> list.toArray((String[]) supplied), description);
    }
}
