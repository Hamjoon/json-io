package com.cedarsoftware.io.util;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class SingletonSet_toArray_2_Test {

    private SingletonSet<String> emptySet;
    private SingletonSet<String> setWithElement;

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – element is UNINITIALIZED
        emptySet = new SingletonSet<>();
        // Constructor with a non‑null element
        setWithElement = new SingletonSet<>("value");
    }

    private static Stream<Arguments> nonEmptyIntegerArrayProvider() {
        return Stream.of(
                Arguments.of(new Integer[3], 55, null, -1),
                Arguments.of(new Integer[5], 55, null, -1)
        );
    }

    private static Stream<Arguments> zeroLengthArrayProvider() {
        // will be used with a different set below
        return Stream.of(
                Arguments.of(new String[0], "value"),
                Arguments.of(new Number[0], 7)
        );
    }

    @Test
    void toArray_returnsSameArrayWhenSetIsEmpty_andArrayLengthZero() {
        String[] supplied = new String[0];
        String[] result = emptySet.toArray(supplied);
        // The method should return the supplied array unchanged
        assertSame(supplied, result, "Returned array should be the same instance when set is empty");
        assertEquals(0, result.length, "Array length should remain zero");
    }

    @Test
    void toArray_returnsSameArrayWhenSetIsEmpty_andArrayLengthGreaterThanZero() {
        String[] supplied = new String[3];
        // All entries are initially null
        String[] result = emptySet.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the same instance when set is empty");
        // No element is written, so the array stays all null
        for (String s : result) {
            assertNull(s, "Array entries must remain null for an empty set");
        }
    }

    @Test
    void toArray_createsNewArrayWhenSuppliedArrayIsZeroLength() {
        String[] supplied = new String[0];
        String[] result = setWithElement.toArray(supplied);
        // A new array of size 1 must be created
        assertNotSame(supplied, result, "A new array should be created when supplied length is zero");
        assertEquals(1, result.length, "New array must have length 1");
        assertEquals("value", result[0], "The sole element must be placed at index 0");
    }

    @Test
    void toArray_fillsSuppliedArrayWhenLengthIsOne() {
        String[] supplied = new String[1];
        String[] result = setWithElement.toArray(supplied);
        // The supplied array should be returned and filled
        assertSame(supplied, result, "Supplied array should be returned when length >= 1");
        assertEquals("value", result[0], "Element must be stored at index 0");
    }

    @Test
    void toArray_fillsSuppliedArrayAndAddsNullWhenLengthIsTwo() {
        String[] supplied = new String[2];
        String[] result = setWithElement.toArray(supplied);
        assertSame(supplied, result, "Supplied array should be returned when length >= 1");
        assertEquals("value", result[0], "Element must be stored at index 0");
        assertNull(result[1], "Second slot must be set to null when array length > 1");
    }

    @Test
    void toArray_fillsSuppliedArrayAndLeavesExtraSlotsUntouchedWhenLengthGreaterThanTwo() {
        String[] supplied = new String[5];
        // Pre‑populate with a sentinel value to verify it stays unchanged
        for (int i = 0; i < supplied.length; i++) {
            supplied[i] = "sentinel";
        }
        String[] result = setWithElement.toArray(supplied);
        assertSame(supplied, result, "Supplied array should be returned when length >= 1");
        assertEquals("value", result[0], "Element must be stored at index 0");
        assertNull(result[1], "Second slot must be set to null");
        // Slots beyond index 1 should retain their original values
        for (int i = 2; i < supplied.length; i++) {
            assertEquals("sentinel", result[i], "Extra slots must remain unchanged");
        }
    }

    @Test
    void toArray_returnsSameArrayWhenSetIsEmpty_andIntegerArrayLengthGreaterThanZero() {
        Integer[] supplied = new Integer[] { 10, 20 };
        Integer[] result = emptySet.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the same instance for empty set");
        // The method must not touch the contents – they stay null
        for (Integer i : result) {
            assertNull(i, "Elements must remain null because the set is empty");
        }
    }

    @Test
    void toArray_fillsSuppliedArrayWhenNonEmptySetLengthOne_Integer() {
        SingletonSet<Integer> intSet = new SingletonSet<>(99);
        Integer[] supplied = new Integer[1];
        Integer[] result = intSet.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the supplied instance");
        assertEquals(99, result[0], "Array index 0 must contain the set element");
    }

    @ParameterizedTest
    @MethodSource("nonEmptyIntegerArrayProvider")
    void toArray_fillsSuppliedArrayAndHandlesExtraSlots_Integer(Integer[] supplied,
                                                                Integer expectedFirst,
                                                                Integer expectedSecond,
                                                                Integer sentinel) {
        SingletonSet<Integer> intSet = new SingletonSet<>(55);
        // Pre‑populate extra slots with a sentinel value
        for (int i = 2; i < supplied.length; i++) {
            supplied[i] = sentinel;
        }
        Integer[] result = intSet.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the supplied instance");
        assertEquals(expectedFirst, result[0], "First element must be the set value");
        assertEquals(expectedSecond, result[1], "Second element must be null");
        // Verify that slots beyond index 1 stay untouched
        for (int i = 2; i < supplied.length; i++) {
            assertEquals(sentinel, result[i], "Extra slots must remain unchanged");
        }
    }

    @Test
    void toArray_fillsSuppliedObjectArray_LengthTwo() {
        SingletonSet<Object> objSet = new SingletonSet<>("test");
        Object[] supplied = new Object[2];
        Object[] result = objSet.toArray(supplied);
        assertSame(supplied, result, "Returned array should be the supplied instance");
        assertEquals("test", result[0], "First slot must contain the set element");
        assertNull(result[1], "Second slot must be null");
    }

    @ParameterizedTest
    @MethodSource("zeroLengthArrayProvider")
    void toArray_createsNewArrayWhenSuppliedZeroLength(Object[] supplied, Object expectedElement) {
        // The supplied array is zero‑length; the method must allocate a new array
        Object[] result = setWithElement.toArray(supplied);
        assertNotSame(supplied, result, "A new array should be created for zero‑length input");
        assertEquals(1, result.length, "New array must have length 1");
        assertEquals(expectedElement, result[0], "New array must contain the set element");
    }

    @Test
    void toArray_createsNewArrayWhenZeroLengthStringArray() {
        SingletonSet<String> s = new SingletonSet<>("hello");
        String[] supplied = new String[0];
        String[] result = s.toArray(supplied);
        assertNotSame(supplied, result);
        assertEquals(1, result.length);
        assertEquals("hello", result[0]);
    }

    @Test
    void toArray_createsNewArrayWhenZeroLengthNumberArray() {
        SingletonSet<Integer> s = new SingletonSet<>(7);
        Number[] supplied = new Number[0];
        Number[] result = s.toArray(supplied);
        assertNotSame(supplied, result);
        assertEquals(1, result.length);
        assertEquals(7, result[0]);
    }

    @Test
    void toArray_throwsClassCastException_whenArrayComponentIncompatible() {
        SingletonSet<Integer> intSet = new SingletonSet<>(10);
        String[] supplied = new String[1];
        assertThrows(ClassCastException.class,
                () -> intSet.toArray((Object[]) supplied),
                "Assigning Integer to String[] must throw ClassCastException");
    }

    @Test
    void toArray_throwsClassCastException_whenArrayComponentIncompatible_Date() {
        SingletonSet<Double> doubleSet = new SingletonSet<>(3.14);
        java.util.Date[] supplied = new java.util.Date[1];
        assertThrows(ClassCastException.class,
                () -> doubleSet.toArray((Object[]) supplied),
                "Assigning Double to Date[] must throw ClassCastException");
    }

    @Test
    void toArray_throwsNullPointerException_whenArrayIsNull() {
        SingletonSet<Integer> intSet = new SingletonSet<>(5);
        // Cast null to Object[] to disambiguate the overload
        assertThrows(NullPointerException.class,
                () -> intSet.toArray((Object[]) null),
                "Calling toArray(null) must throw NullPointerException");
    }

    @Test
    void toArray_throwsArrayStoreException_forZeroLengthPrimitiveArray() throws Exception {
        SingletonSet<Integer> intSet = new SingletonSet<>(5);
        int[] supplied = new int[0];
        Method m = SingletonSet.class.getMethod("toArray", Object[].class);
        assertThrows(ArrayStoreException.class, () -> {
            try {
                // invoke with a primitive array; reflection bypasses compile‑time checks
                m.invoke(intSet, (Object) supplied);
            } catch (InvocationTargetException e) {
                // unwrap the underlying exception so assertThrows sees the correct type
                throw e.getCause();
            }
        }, "Allocating a primitive int[] and storing Integer must throw ArrayStoreException");
    }

    @Test
    void toArray_throwsArrayStoreException_forPrimitiveArrayLengthOne() throws Exception {
        SingletonSet<Integer> intSet = new SingletonSet<>(5);
        int[] supplied = new int[1];
        Method m = SingletonSet.class.getMethod("toArray", Object[].class);
        assertThrows(ArrayStoreException.class, () -> {
            try {
                m.invoke(intSet, (Object) supplied);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }, "Storing Integer into int[1] must throw ArrayStoreException");
    }
}