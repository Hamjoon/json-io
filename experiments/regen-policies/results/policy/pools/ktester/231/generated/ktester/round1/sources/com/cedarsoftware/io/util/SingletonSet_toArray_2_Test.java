package com.cedarsoftware.io.util;

import java.util.Collections;
import java.lang.reflect.Array;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonSet_toArray_2_Test {

    /**
     * Marker object used to indicate that the set has never been initialized.
     */
    static final Object UNINITIALIZED = new Object();

    /**
     * The stored element – either a real value (which may be {@code null}) or the sentinel.
     */
    private Object element = UNINITIALIZED;

    /* -----------------------------------------------------------------
     * Data providers for the parameterized tests
     * ----------------------------------------------------------------- */
    static Stream<Arguments> uninitializedArrayProvider() {
        return Stream.of(
                Arguments.of("Array length > 0 – original contents must stay intact", new String[]{"x", "y", "z"}),
                Arguments.of("Zero‑length array – should be returned unchanged", new Integer[0])
        );
    }

    static Stream<Arguments> initializedLongArrayProvider() {
        return Stream.of(
                Arguments.of("String element with 3‑slot array", "hello", new String[]{"placeholder", "old", "data"}, new String[]{"hello", null, "data"}),
                Arguments.of("Integer element with 2‑slot array", 7, new Integer[]{42, 99}, new Integer[]{7, null})
        );
    }

    static Stream<Arguments> initializedExactArrayProvider() {
        return Stream.of(
                Arguments.of("Object array with pre‑filled element", new Object(), new Object[]{new Object()}, new Object()),
                Arguments.of("String element \"world\" into single‑slot array", "world", new String[]{"initial"}, "world")
        );
    }

    static Stream<Arguments> initializedEmptyArrayProvider() {
        return Stream.of(
                Arguments.of("Double element 3.14", 3.14, new Double[0], 3.14),
                Arguments.of("CharSequence element \"test\"", "test", new CharSequence[0], "test")
        );
    }

    static Stream<Arguments> incompatibleArrayProvider() {
        return Stream.of(
                Arguments.of("String element into Integer[]", "oops", new Integer[1]),
                Arguments.of("Boolean element into Date[]", true, new java.util.Date[2])
        );
    }

    static Stream<Arguments> nullElementProvider() {
        // supplied array already has a value – it should be overwritten with null
        return Stream.of(
                // non‑empty array – first slot becomes null
                Arguments.of("Non‑empty array – first slot becomes null", new String[]{"keep"}, new String[]{null}, false),
                // empty Object array – new array with null
                Arguments.of("Empty Object array – new array with null", new Object[0], new Object[]{null}, true)
        );
    }

    /* -----------------------------------------------------------------
     * Regular unit tests
     * ----------------------------------------------------------------- */
    @Test
    void toArray_returnsSuppliedArrayWhenSetIsEmpty() {
        SingletonSet<String> empty = new SingletonSet<>();
        Object[] seed = new Object[]{"seedValue"};
        Object[] result = empty.toArray(seed);
        assertSame(seed, result, "The method should return the supplied array when the set is empty");
        assertEquals("seedValue", result[0], "The original content of the array must not be altered");
    }

    @Test
    void toArray_createsNewArrayWhenSuppliedArrayIsEmpty() {
        SingletonSet<String> set = new SingletonSet<>("value");
        String[] emptyArray = new String[0];
        String[] result = set.toArray(emptyArray);
        assertNotSame(emptyArray, result, "A new array should be created when the supplied one is empty");
        assertArrayEquals(new String[]{"value"}, result);
    }

    @Test
    void toArray_fillsSuppliedArrayWhenItHasExactSize() {
        SingletonSet<Integer> set = new SingletonSet<>(42);
        Integer[] exact = new Integer[1];
        Integer[] result = set.toArray(exact);
        assertSame(exact, result, "The supplied array should be returned when it has exactly one slot");
        assertEquals(42, result[0]);
    }

    @Test
    void toArray_fillsFirstSlotAndNullsSecondWhenArrayIsLarger() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        String[] larger = new String[]{"a", "b", "c"};
        String[] result = set.toArray(larger);
        assertSame(larger, result);
        assertEquals("hello", result[0]);
        assertNull(result[1], "The element following the stored value must be null per Set contract");
        assertEquals("c", result[2], "Elements beyond the null terminator must stay untouched");
    }

    @Test
    void toArray_handlesNullComponentTypeGracefully() {
        SingletonSet<String> set = new SingletonSet<>("test");
        Object[] objArray = new Object[2];
        Object[] result = set.toArray(objArray);
        assertSame(objArray, result);
        assertEquals("test", result[0]);
        assertNull(result[1]);
    }

    @Test
    void toArray_doesNotModifySuppliedArrayWhenSetIsEmptyAndArrayLengthZero() {
        SingletonSet<Integer> empty = new SingletonSet<>();
        Integer[] zeroLength = new Integer[0];
        Integer[] result = empty.toArray(zeroLength);
        assertSame(zeroLength, result);
        assertEquals(0, result.length);
    }

    @Test
    void toArray_compatibleWithCollectionsSingletonSeed() {
        SingletonSet<String> empty = new SingletonSet<>();
        Object[] seed = Collections.singleton("seed").toArray();
        Object[] result = empty.toArray(seed);
        assertSame(seed, result);
        assertEquals("seed", result[0]);
    }

    /* -----------------------------------------------------------------
     * Parameterized tests
     * ----------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("uninitializedArrayProvider")
    void uninitialized_returnsSuppliedArrayUnchanged(String description, Object[] supplied) {
        SingletonSet<Object> set = new SingletonSet<>();
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result, description);
        if (supplied != null) {
            assertArrayEquals(supplied, result, description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("initializedLongArrayProvider")
    void initialized_longArrayFillsFirstAndNullSecond(String description, Object element, Object[] supplied, Object[] expected) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(element);
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result, description);
        assertArrayEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("initializedExactArrayProvider")
    void initialized_exactArrayReplacesContent(String description, Object element, Object[] supplied, Object expectedFirst) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(element);
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result, description);
        assertEquals(expectedFirst, result[0], description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("initializedEmptyArrayProvider")
    void initialized_emptyArrayCreatesNewArray(String description, Object element, Object[] emptyArray, Object expectedFirst) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(element);
        Object[] result = set.toArray(emptyArray);
        assertNotSame(emptyArray, result, description);
        assertEquals(1, result.length, description);
        assertEquals(expectedFirst, result[0], description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("incompatibleArrayProvider")
    void initialized_incompatibleArrayThrows(String description, Object element, Object[] supplied) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(element);
        assertThrows(ClassCastException.class, () -> set.toArray(supplied), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullElementProvider")
    void initialized_nullElementHandled(String description, Object[] supplied, Object[] expected, boolean expectNewArray) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(null);
        Object[] result = set.toArray(supplied);
        if (expectNewArray) {
            assertNotSame(supplied, result, description);
        } else {
            assertSame(supplied, result, description);
        }
        assertArrayEquals(expected, result, description);
    }

    @Test
    void nullArray_uninitializedReturnsNull() {
        SingletonSet<Object> set = new SingletonSet<>();
        Object[] result = set.toArray((Object[]) null);
        assertNull(result, "When the set is uninitialized, a null argument must be returned unchanged");
    }

    @Test
    void nullArray_initializedThrowsNPE() {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add("anything");
        assertThrows(NullPointerException.class, () -> set.toArray((Object[]) null),
                "Calling toArray(null) on an initialized set must throw NPE");
    }
}