package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SingletonSet_toArray_Test {

    private static SingletonSet<String> emptySet;

    private static SingletonSet<String> populatedSet;

    @BeforeAll
    static void setupBeforeAll() {
        // A set created with the no‑arg constructor has an uninitialized element.
        emptySet = new SingletonSet<>();
        // A set created with a non‑null element should return that element in the array.
        populatedSet = new SingletonSet<>("test-value");
    }

    @AfterAll
    static void teardownAfterAll() {
        // Help the GC – not strictly necessary but keeps the pattern consistent.
        emptySet = null;
        populatedSet = null;
    }

    /**
     * Supplies the arguments for {@link #toArray_VariousScenarios(String, java.util.function.Supplier, Object[])}.
     *
     * <p>Each {@code Arguments} entry represents one test case from the JSON description.
     */
    private static Stream<Arguments> toArrayProvider() {
        return Stream.of(// Case 1 – newly created set, never added any element.
        Arguments.of("Empty set (no element ever added) should return an empty array", (java.util.function.Supplier<SingletonSet<String>>) SingletonSet::new, // null signals “empty array expected”
        null), // Case 2 – after adding a non‑null element via add().
        Arguments.of("Set with a non‑null element added should return a single‑element array containing that element", (java.util.function.Supplier<SingletonSet<String>>) () -> {
            SingletonSet<String> s = new SingletonSet<>();
            s.add("foo");
            return s;
        }, new Object[] { "foo" }), // Case 3 – after adding a null element via add().
        Arguments.of("Set with a null element added should return a single‑element array whose entry is null", (java.util.function.Supplier<SingletonSet<String>>) () -> {
            SingletonSet<String> s = new SingletonSet<>();
            s.add(null);
            return s;
        }, new Object[] { null }));
    }

    @Test
    void toArray_ShouldReturnEmptyArray_WhenSetIsUninitialized() {
        // given: emptySet created in @BeforeAll (no element added)
        // when
        Object[] result = emptySet.toArray();
        // then
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(0, result.length, "Array should be empty when the set has no element");
    }

    @Test
    void toArray_ShouldReturnSingleElementArray_WhenSetContainsAnElement() {
        // given
        // (populatedSet already created in @BeforeAll)
        // when
        Object[] result = populatedSet.toArray();
        // then
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(1, result.length, "Array should contain exactly one element");
        assertEquals("test-value", result[0], "Array element must be the one stored in the set");
    }

    /**
     * Parameterized test for the three cases under the group {@code SingletonSet.toArray}.
     *
     * @param description human‑readable description of the scenario
     * @param setFactory  a supplier that creates a fresh {@link SingletonSet} configured for the case
     * @param expected    the expected array content (null means the array should be empty)
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("toArrayProvider")
    void toArray_VariousScenarios(String description, java.util.function.Supplier<SingletonSet<String>> setFactory, Object[] expected) {
        // given
        SingletonSet<String> set = setFactory.get();
        // when
        Object[] result = set.toArray();
        // then
        assertNotNull(result, "Resulting array must not be null");
        if (expected == null) {
            assertEquals(0, result.length, description);
        } else {
            assertEquals(expected.length, result.length, description);
            for (int i = 0; i < expected.length; i++) {
                assertEquals(expected[i], result[i], String.format("%s – element at index %d differs", description, i));
            }
        }
    }

    /**
     * Test for the group {@code SingletonSet.toArray after clear on empty set}.
     *
     * <p>The set is cleared while still empty; the internal sentinel should remain unchanged,
     * and {@code toArray()} must therefore return an empty array.
     */
    @Test
    void toArray_ShouldReturnEmptyArray_AfterClearOnEmptySet() {
        // given: a fresh empty set
        SingletonSet<String> set = new SingletonSet<>();
        // ensure it is indeed empty
        assertEquals(0, set.size(), "Pre‑condition: set should be empty before clear");
        // when: clear is invoked (no‑op for an already empty set)
        set.clear();
        // then
        Object[] result = set.toArray();
        assertNotNull(result, "Resulting array must not be null after clear");
        assertEquals(0, result.length, "Array should be empty after clearing an empty set");
    }

    /**
     * Additional sanity check: clearing a populated set should also result in an empty array.
     * This is not part of the original JSON but strengthens coverage.
     */
    @Test
    void toArray_ShouldReturnEmptyArray_AfterClearOnPopulatedSet() {
        // given
        SingletonSet<String> set = new SingletonSet<>("will-be-cleared");
        assertEquals(1, set.size(), "Pre‑condition: set should contain one element before clear");
        // when
        set.clear();
        // then
        Object[] result = set.toArray();
        assertNotNull(result, "Resulting array must not be null after clear");
        assertEquals(0, result.length, "Array should be empty after clearing a populated set");
    }
}
