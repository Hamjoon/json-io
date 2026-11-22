package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.junit.jupiter.MockitoExtension.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonSet_toArray_2_Test {

    static Stream<Arguments> uninitializedArrayProvider() {
        return Stream.of(Arguments.of("Array length > 0 – original contents must stay intact", new String[] { "x", "y", "z" }), Arguments.of("Zero‑length array – should be returned unchanged", new Integer[0]));
    }

    static Stream<Arguments> initializedLongArrayProvider() {
        return Stream.of(Arguments.of("String element with 3‑slot array", "hello", new String[] { "placeholder", "old", "data" }, new String[] { "hello", null, "data" }), Arguments.of("Integer element with 2‑slot array", 7, new Integer[] { 42, 99 }, new Integer[] { 7, null }));
    }

    static Stream<Arguments> initializedExactArrayProvider() {
        return Stream.of(Arguments.of("Object array with pre‑filled element", new Object(), new Object[] { new Object() }, new Object()), Arguments.of("String element \"world\" into single‑slot array", "world", new String[] { "initial" }, "world"));
    }

    static Stream<Arguments> initializedEmptyArrayProvider() {
        return Stream.of(Arguments.of("Double element 3.14", 3.14, new Double[0], 3.14), Arguments.of("CharSequence element \"test\"", "test", new CharSequence[0], "test"));
    }

    static Stream<Arguments> incompatibleArrayProvider() {
        return Stream.of(Arguments.of("String element into Integer[]", "oops", new Integer[1]), Arguments.of("Boolean element into Date[]", true, new java.util.Date[2]));
    }

    static Stream<Arguments> nullElementProvider() {
        return Stream.of(// supplied array already has a value – it should be overwritten with null
        Arguments.of("Non‑empty array – first slot becomes null", new String[] { "keep" }, new String[] { null }, false), // empty array – a new array of length 1 containing null is created
        Arguments.of("Empty Object array – new array with null", new Object[0], new Object[] { null }, true));
    }

    @Test
    void toArray_returnsSuppliedArrayWhenSetIsEmpty() {
        // GIVEN an empty SingletonSet and a pre‑filled array (seed)
        SingletonSet<String> empty = new SingletonSet<>();
        Object[] seed = new Object[] { "seedValue" };
        // WHEN toArray is invoked with the seed array
        Object[] result = empty.toArray(seed);
        // THEN the same array instance is returned unchanged
        assertSame(seed, result, "The method should return the supplied array when the set is empty");
        assertEquals("seedValue", result[0], "The original content of the array must not be altered");
    }

    @Test
    void toArray_createsNewArrayWhenSuppliedArrayIsEmpty() {
        // GIVEN a non‑empty set and an empty array of the correct component type
        SingletonSet<String> set = new SingletonSet<>("value");
        String[] emptyArray = new String[0];
        // WHEN toArray is called
        String[] result = set.toArray(emptyArray);
        // THEN a new array of length 1 is created and returned
        assertNotSame(emptyArray, result, "A new array should be created when the supplied one is empty");
        assertArrayEquals(new String[] { "value" }, result);
    }

    @Test
    void toArray_fillsSuppliedArrayWhenItHasExactSize() {
        // GIVEN a set with one element and an array of size 1
        SingletonSet<Integer> set = new SingletonSet<>(42);
        Integer[] exact = new Integer[1];
        // WHEN toArray is called
        Integer[] result = set.toArray(exact);
        // THEN the same array instance is returned, now containing the element
        assertSame(exact, result, "The supplied array should be returned when it has exactly one slot");
        assertEquals(42, result[0]);
    }

    @Test
    void toArray_fillsFirstSlotAndNullsSecondWhenArrayIsLarger() {
        // GIVEN a set with one element and an array larger than needed
        SingletonSet<String> set = new SingletonSet<>("hello");
        String[] larger = new String[] { "a", "b", "c" };
        // WHEN toArray is called
        String[] result = set.toArray(larger);
        // THEN the same array is returned, first slot holds the element,
        // second slot is set to null, and the rest of the array is left untouched.
        assertSame(larger, result);
        assertEquals("hello", result[0]);
        assertNull(result[1], "The element following the stored value must be null per Set contract");
        // The third slot should remain unchanged (it was "c" before the call)
        assertEquals("c", result[2], "Elements beyond the null terminator must stay untouched");
    }

    @Test
    void toArray_handlesNullComponentTypeGracefully() {
        // GIVEN a set with a non‑null element and an array of a supertype (Object[])
        SingletonSet<String> set = new SingletonSet<>("test");
        // larger than needed
        Object[] objArray = new Object[2];
        // WHEN toArray is called
        Object[] result = set.toArray(objArray);
        // THEN the same array instance is returned, first slot filled, second slot null
        assertSame(objArray, result);
        assertEquals("test", result[0]);
        assertNull(result[1]);
    }

    @Test
    void toArray_doesNotModifySuppliedArrayWhenSetIsEmptyAndArrayLengthZero() {
        // GIVEN an empty set and a zero‑length array of a primitive wrapper type
        SingletonSet<Integer> empty = new SingletonSet<>();
        Integer[] zeroLength = new Integer[0];
        // WHEN toArray is invoked
        Integer[] result = empty.toArray(zeroLength);
        // THEN the same zero‑length array is returned (no new allocation)
        assertSame(zeroLength, result);
        assertEquals(0, result.length);
    }

    @Test
    void toArray_compatibleWithCollectionsSingletonSeed() {
        // GIVEN an empty set and a seed array taken from Collections.singleton(...)
        SingletonSet<String> empty = new SingletonSet<>();
        Object[] seed = Collections.singleton("seed").toArray();
        // WHEN toArray is called
        Object[] result = empty.toArray(seed);
        // THEN the same array instance is returned unchanged
        assertSame(seed, result);
        assertEquals("seed", result[0]);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("uninitializedArrayProvider")
    void uninitialized_returnsSuppliedArrayUnchanged(String description, Object[] supplied) {
        // never added any element
        SingletonSet<Object> set = new SingletonSet<>();
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result, description);
        // verify content unchanged (if any)
        if (supplied != null) {
            assertArrayEquals(supplied, result, description);
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("initializedLongArrayProvider")
    void initialized_longArrayFillsFirstAndNullSecond(String description, Object element, Object[] supplied, Object[] expected) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(element);
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result, description);
        assertArrayEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("initializedExactArrayProvider")
    void initialized_exactArrayReplacesContent(String description, Object element, Object[] supplied, Object expectedFirst) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(element);
        Object[] result = set.toArray(supplied);
        assertSame(supplied, result, description);
        assertEquals(expectedFirst, result[0], description);
    }

    // -----------------------------------------------------------------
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

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("incompatibleArrayProvider")
    void initialized_incompatibleArrayThrows(String description, Object element, Object[] supplied) {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add(element);
        assertThrows(ClassCastException.class, () -> set.toArray(supplied), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullElementProvider")
    void initialized_nullElementHandled(String description, Object[] supplied, Object[] expected, boolean expectNewArray) {
        SingletonSet<Object> set = new SingletonSet<>();
        // store a null element
        set.add(null);
        Object[] result = set.toArray(supplied);
        if (expectNewArray) {
            assertNotSame(supplied, result, description);
        } else {
            assertSame(supplied, result, description);
        }
        assertArrayEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void nullArray_uninitializedReturnsNull() {
        SingletonSet<Object> set = new SingletonSet<>();
        // Cast null to Object[] to select the array‑based overload
        Object[] result = set.toArray((Object[]) null);
        assertNull(result, "When the set is uninitialized, a null argument must be returned unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    void nullArray_initializedThrowsNPE() {
        SingletonSet<Object> set = new SingletonSet<>();
        set.add("anything");
        // Cast null to Object[] so the call resolves to the array overload, which should throw NPE
        assertThrows(NullPointerException.class, () -> set.toArray((Object[]) null), "Calling toArray(null) on an initialized set must throw NPE");
    }
}
