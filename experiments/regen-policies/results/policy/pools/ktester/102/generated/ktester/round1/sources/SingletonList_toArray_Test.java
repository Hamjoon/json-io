package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonList_toArray_Test {

    @Test
    void toArray_returnsEmptyArray_whenListIsUninitialized() {
        // given: a SingletonList created with the no‑arg constructor (element stays UNINITIALIZED)
        SingletonList<String> list = new SingletonList<>();
        // when: toArray() is invoked
        Object[] result = list.toArray();
        // then: the result is an empty array (length 0)
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Array should be empty when the list is uninitialized");
    }

    @Test
    void toArray_returnsArrayContainingElement_whenListIsInitialized() {
        // given: a SingletonList created with a non‑null element
        String expected = "hello";
        SingletonList<String> list = new SingletonList<>(expected);
        // when: toArray() is invoked
        Object[] result = list.toArray();
        // then: the result contains exactly that element
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(1, result.length, "Array should contain exactly one element");
        assertSame(expected, result[0], "Array element should be the same instance that was supplied");
    }

    @Test
    void toArray_returnsEmptyArray_whenListIsInitializedWithNull() {
        // given: a SingletonList created with a null element (treated as UNINITIALIZED)
        SingletonList<String> list = new SingletonList<>(null);
        // when: toArray() is invoked
        Object[] result = list.toArray();
        // then: the result is an empty array
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Array should be empty when the list is initialized with null");
    }

    @Test
    void toArray_returnsArrayContainingElement_whenListIsInitializedWithNonNull() {
        // given: a SingletonList with a non‑null element added via the List API
        String expected = "hello";
        SingletonList<String> list = new SingletonList<>();
        // sets the internal element
        list.add(expected);
        // when: toArray() is invoked
        Object[] result = list.toArray();
        // then: the result contains exactly that element
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(1, result.length, "Array should contain exactly one element");
        assertSame(expected, result[0], "Array element should be the same instance that was supplied");
    }

    @Test
    void toArray_returnsArrayContainingNull_whenListIsInitializedWithNull() {
        // given: a SingletonList with a null element added (null is a legitimate value, distinct from UNINITIALIZED)
        SingletonList<String> list = new SingletonList<>();
        list.add(null);
        // when: toArray() is invoked
        Object[] result = list.toArray();
        // then: the result is an array of size 1 whose sole entry is null
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(1, result.length, "Array should contain exactly one element");
        assertNull(result[0], "The sole element of the array should be null");
    }

    @Test
    void toArray_returnsNewArrayInstance_onMultipleCalls() {
        // given: a SingletonList with a known element
        SingletonList<String> list = new SingletonList<>();
        list.add("element");
        // when: toArray() is called twice
        Object[] firstCall = list.toArray();
        Object[] secondCall = list.toArray();
        // then: the two returned arrays are distinct objects (no caching)
        assertNotSame(firstCall, secondCall, "Each call to toArray() should return a new array instance");
        // and they contain equal content
        assertArrayEquals(firstCall, secondCall, "Contents of both arrays should be equal");
    }

    @Test
    void toArray_modifyingReturnedArrayDoesNotAffectList() {
        // given: a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>();
        list.add("world");
        // when: we retrieve the array and mutate its content
        Object[] firstArray = list.toArray();
        firstArray[0] = "modified";
        // then: a subsequent call to toArray() must reflect the original internal state
        Object[] secondArray = list.toArray();
        assertEquals(1, secondArray.length, "Array should still contain exactly one element");
        assertEquals("world", secondArray[0], "Internal list state must remain unchanged after external array mutation");
    }

    /**
     * Parameterized test that covers both null and non‑null single‑element scenarios.
     * Demonstrates that the list correctly distinguishes between the UNINITIALIZED sentinel
     * and an explicit null value.
     */
    @ParameterizedTest(name = "[{index}] element={0}")
    @CsvSource({ // non‑null element, expect not null in array
    // empty string (still non‑null)
    "'hello', false", // literal string "null" to avoid CSV null handling
    "'', true", "'null', true" })
    void toArray_parameterizedSingleElement(String element, boolean expectNull) {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add(element);
        // when
        Object[] result = list.toArray();
        // then
        assertEquals(1, result.length, "Array should contain exactly one element");
        if (expectNull) {
            assertNull(result[0], "Expected null element in array");
        } else {
            assertEquals(element, result[0], "Array element should match the supplied value");
        }
    }
}
