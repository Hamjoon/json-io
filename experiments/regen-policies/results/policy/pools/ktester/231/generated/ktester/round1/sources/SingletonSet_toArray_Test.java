package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SingletonSet_toArray_Test {

    /**
     * Provides test data for {@link #toArray_ParameterizedTests}.
     *
     * Each {@code Arguments} object encodes:
     * - a description (used only for readability),
     * - the element to add to the set (null means no element, i.e., empty set),
     * - expected array length,
     * - expected array class name,
     * - expected first element (null if not applicable).
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> toArrayTestCases() {
        return Stream.of(// Group: SingletonSet.toArray() - empty set
        org.junit.jupiter.params.provider.Arguments.of(// description
        "Empty set should return an empty Object[]", // no element added
        null, // expected length
        0, // expected class name for Object[]
        "[Ljava.lang.Object;", // no first element
        null), // Group: SingletonSet.toArray() - single non‑null element
        org.junit.jupiter.params.provider.Arguments.of("Single element set should return an Object[] of length 1 containing the element", // element to add
        "alpha", // expected length
        1, // expected class name for Object[]
        "[Ljava.lang.Object;", // expected first element
        "alpha"));
    }

    /**
     * Test the no‑arg toArray() on an empty SingletonSet **
     */
    @Test
    void toArray_EmptySet_ReturnsNewEmptyObjectArray() {
        // given
        SingletonSet<String> empty = new SingletonSet<>();
        // when
        Object[] firstCall = empty.toArray();
        Object[] secondCall = empty.toArray();
        // then
        assertNotNull(firstCall, "Result must not be null");
        assertEquals(0, firstCall.length, "Empty set should produce an array of length 0");
        assertNotSame(firstCall, secondCall, "Each call should return a new array instance");
        assertArrayEquals(new Object[0], firstCall, "Content of the returned array must be empty");
    }

    /**
     * Test the no‑arg toArray() on a non‑empty SingletonSet **
     */
    @Test
    void toArray_NonEmptySet_ReturnsArrayWithSingleElement() {
        // given
        String element = "singleton";
        SingletonSet<String> set = new SingletonSet<>(element);
        // when
        Object[] first = set.toArray();
        Object[] second = set.toArray();
        // then
        assertNotNull(first, "Result must not be null");
        assertEquals(1, first.length, "Array length must be 1 for a non‑empty set");
        assertEquals(element, first[0], "Array should contain the set's element");
        assertNotSame(first, second, "Each call should return a new array instance");
        // Mutating the returned array must not affect the set
        first[0] = "changed";
        Object[] third = set.toArray();
        assertEquals(element, third[0], "Subsequent calls must still return the original element");
    }

    /**
     * Verify that the returned array is of type Object[] (not a typed array) **
     */
    @Test
    void toArray_ReturnedArrayIsObjectArray() {
        // given
        SingletonSet<Integer> set = new SingletonSet<>(42);
        // when
        Object[] arr = set.toArray();
        // then
        assertTrue(arr instanceof Object[], "Returned array must be an Object[]");
        assertEquals(Integer.valueOf(42), arr[0]);
    }

    /**
     * Ensure that toArray() does not expose the internal UNINITIALIZED sentinel **
     */
    @Test
    void toArray_EmptySetDoesNotExposeSentinel() {
        // given
        SingletonSet<String> empty = new SingletonSet<>();
        // when
        Object[] arr = empty.toArray();
        // then
        assertEquals(0, arr.length, "Empty set must produce an empty array, never the sentinel");
    }

    /**
     * Parameterized test that validates {@link SingletonSet#toArray()} against the
     * scenarios described in the JSON test case definition.
     *
     * @param description   human‑readable description of the scenario
     * @param elementToAdd  element to place into the set; {@code null} means the set stays empty
     * @param expectedLength expected length of the returned array
     * @param expectedClassName expected runtime class name of the returned array
     * @param expectedFirstElement expected first element value (or {@code null} if not applicable)
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("toArrayTestCases")
    void toArray_ParameterizedTests(String description, String elementToAdd, int expectedLength, String expectedClassName, String expectedFirstElement) {
        // -------------------------------------------------
        // given: create a SingletonSet and optionally add an element
        // -------------------------------------------------
        SingletonSet<String> set = (elementToAdd == null) ? new SingletonSet<>() : new SingletonSet<>(elementToAdd);
        // -------------------------------------------------
        // when: invoke the method under test
        // -------------------------------------------------
        Object[] result = set.toArray();
        // -------------------------------------------------
        // then: verify array characteristics
        // -------------------------------------------------
        assertNotNull(result, "toArray() must never return null");
        assertEquals(expectedLength, result.length, "Array length does not match expectation for scenario: " + description);
        assertEquals(expectedClassName, result.getClass().getName(), "Returned array class mismatch for scenario: " + description);
        if (expectedLength > 0) {
            assertEquals(expectedFirstElement, result[0], "First element mismatch for scenario: " + description);
        }
        // Ensure a fresh array is returned on each call (defensive check)
        Object[] secondCall = set.toArray();
        assertNotSame(result, secondCall, "Each invocation should produce a new array instance");
    }
}
