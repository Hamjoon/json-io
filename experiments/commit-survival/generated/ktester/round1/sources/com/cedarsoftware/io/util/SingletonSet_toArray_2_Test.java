package com.cedarsoftware.io.util;

import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class SingletonSet_toArray_2_Test {

    private SingletonSet<String> nonEmptyStringSet;
    private SingletonSet<Integer> nonEmptyIntegerSet;
    private SingletonSet<String> emptySet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise sets used in the tests
        nonEmptyStringSet = new SingletonSet<>("hello");
        nonEmptyIntegerSet = new SingletonSet<>(42);
        // uses the no‑arg constructor → UNINITIALIZED element
        emptySet = new SingletonSet<>();
    }

    private static Stream<Arguments> uninitializedArrayProvider() {
        return Stream.of(
                Arguments.of(new Object[0]),
                Arguments.of(new Object[] { null, null, null })
        );
    }

    @Test
    void toArray_ReturnsProvidedArrayWhenSetIsEmpty() {
        String[] supplied = new String[0];
        String[] result = emptySet.toArray(supplied);
        // The method should return the same array instance unchanged
        assertSame(supplied, result, "Empty set should return the supplied array unchanged");
        assertEquals(0, result.length, "Returned array should remain empty");
    }

    @Test
    void toArray_CreatesNewArrayWhenSuppliedArrayIsEmptyAndSetIsNonEmpty() {
        String[] supplied = new String[0];
        String[] result = nonEmptyStringSet.toArray(supplied);
        // A new array of size 1 must be created
        assertNotSame(supplied, result, "A new array should be created when supplied array length is 0");
        assertEquals(1, result.length, "New array should have length 1");
        assertEquals("hello", result[0], "Element should be placed at index 0");
    }

    @Test
    void toArray_FillsSuppliedArrayWhenLengthIsOne() {
        String[] supplied = new String[1];
        String[] result = nonEmptyStringSet.toArray(supplied);
        // The same array should be returned, with the element stored at index 0
        assertSame(supplied, result, "Array of length 1 should be returned unchanged");
        assertEquals("hello", result[0], "Element should be stored at index 0");
    }

    @Test
    void toArray_FillsFirstAndNullsSecondWhenLengthIsTwo() {
        String[] supplied = new String[2];
        String[] result = nonEmptyStringSet.toArray(supplied);
        assertSame(supplied, result, "Array of length 2 should be returned unchanged");
        assertEquals("hello", result[0], "First element should be the set element");
        assertNull(result[1], "Second element should be null per contract");
    }

    @Test
    void toArray_WithDifferentGenericTypeWorksCorrectly() {
        Integer[] supplied = new Integer[1];
        Integer[] result = nonEmptyIntegerSet.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the same instance");
        assertEquals(Integer.valueOf(42), result[0], "Array should contain the integer element");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] empty set with supplied array length {0}")
    @MethodSource("uninitializedArrayProvider")
    void toArray_UninitializedElement_ReturnsSuppliedArrayUnchanged(Object[] supplied) {
        // emptySet is already UNINITIALIZED
        Object[] result = emptySet.toArray(supplied);
        assertSame(supplied, result, "When UNINITIALIZED, method must return the supplied array unchanged");
        // Verify that the contents are untouched
        for (int i = 0; i < supplied.length; i++) {
            assertNull(supplied[i], "All slots must remain null");
        }
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_InitializedElement_SuppliedArrayLengthZero_CreatesNewArray() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Integer[] supplied = new Integer[0];
        Integer[] result = set.toArray(supplied);
        assertNotSame(supplied, result, "A new array must be created when supplied length is 0");
        assertArrayEquals(new Integer[]{5}, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_InitializedElement_SuppliedArrayLengthOne_UsesSuppliedArray() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Integer[] supplied = new Integer[1];
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result, "Array of length 1 should be returned unchanged");
        assertArrayEquals(new Integer[]{5}, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_InitializedElement_SuppliedArrayLengthGreaterThanOne_OverwritesAndNulls() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Integer[] supplied = new Integer[]{null, null, null};
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result, "Original array must be returned");
        assertArrayEquals(new Integer[]{5, null, null}, result,
                "First slot replaced with element, second slot set to null, rest unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_TypeCompatibility_NumberArray_Succeeds() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Number[] supplied = new Number[1];
        Number[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertEquals(Integer.valueOf(5), result[0]);
    }

    @Test
    void toArray_TypeCompatibility_IncompatibleStringArray_ThrowsClassCastException() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        String[] supplied = new String[1];
        assertThrows(ClassCastException.class, () -> set.toArray(supplied),
                "Storing Integer into String[] must throw ClassCastException");
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_NullArrayArgument_ThrowsNullPointerException() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        // Cast null to an array type to disambiguate the overload.
        assertThrows(NullPointerException.class, () -> set.toArray((Object[]) null),
                "Passing null as the array argument should throw NPE");
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_ElementIsNull_SuppliedArrayLengthOne_WritesNull() {
        SingletonSet<Object> set = new SingletonSet<>();
        // now element is initialized to null
        set.add(null);
        Object[] supplied = new Object[1];
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertNull(result[0], "The stored null element should be written to index 0");
    }

    @Test
    void toArray_ElementIsNull_SuppliedArrayLengthThree_WritesNullsCorrectly() {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(null);
        Object[] supplied = new Object[]{null, null, null};
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result);
        // index 0 = null (element), index 1 = null (explicit), index 2 unchanged (null)
        assertArrayEquals(new Object[]{null, null, null}, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_SuppliedArrayPreFilled_OverwriteOnlyRequiredSlots() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Integer[] supplied = new Integer[]{99, 88, 77};
        Integer[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertArrayEquals(new Integer[]{5, null, 77}, result,
                "Only index 0 and 1 should be altered; index 2 must stay as originally set");
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_SuppliedObjectArray_ZeroLength_CreatesNewObjectArray() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Object[] supplied = new Object[0];
        Object[] result = set.toArray(supplied);
        assertNotSame(supplied, result, "Zero‑length Object[] should cause a new array to be created");
        assertArrayEquals(new Object[]{5}, result);
    }

    @Test
    void toArray_SuppliedObjectArray_LengthOne_UsesSuppliedArray() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Object[] supplied = new Object[1];
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result);
        assertArrayEquals(new Object[]{5}, result);
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_IncompatibleBooleanArray_ThrowsClassCastException() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        Boolean[] supplied = new Boolean[1];
        assertThrows(ClassCastException.class, () -> set.toArray(supplied),
                "Storing Integer into Boolean[] must throw ClassCastException");
    }

    // -----------------------------------------------------------------
    @Test
    void toArray_UninitializedElement_ZeroLengthNumberArray_ReturnsSameInstance() {
        // emptySet is UNINITIALIZED
        Number[] supplied = new Number[0];
        Number[] result = emptySet.toArray(supplied);
        assertSame(supplied, result, "When UNINITIALIZED, should return the supplied zero‑length array unchanged");
        assertEquals(0, result.length);
    }
}