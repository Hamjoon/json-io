package com.cedarsoftware.io.util;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SingletonList#toArray()} and related behaviours.
 */
class SingletonList_toArray_Test {

    private SingletonList<String> emptyList;
    private SingletonList<String> nonEmptyList;
    private SingletonList<String> nullElementList;

    /**
     * Sentinel object that represents the absence of an element.
     */
    private static final Object UNINITIALIZED = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // List created with the no‑arg constructor – element stays UNINITIALIZED
        emptyList = new SingletonList<>();
        // List created with a non‑null element
        nonEmptyList = new SingletonList<>("hello");
        // List created with a null element – constructor converts null to UNINITIALIZED
        nullElementList = new SingletonList<>(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and ensure test isolation
        emptyList = null;
        nonEmptyList = null;
        nullElementList = null;
    }

    /**
     * Provides the data for {@link #toArray_scenarios(String, Consumer, Object[])}.
     */
    private static Stream<Arguments> provideToArrayScenarios() {
        return Stream.of(
                Arguments.of(
                        "Empty list (never initialized)",
                        (Consumer<SingletonList<String>>) list -> { },
                        new Object[0]),
                Arguments.of(
                        "List with a single element \"alpha\"",
                        (Consumer<SingletonList<String>>) list -> list.add("alpha"),
                        new Object[] { "alpha" }),
                Arguments.of(
                        "List holding a null element",
                        (Consumer<SingletonList<String>>) list -> list.add(null),
                        new Object[] { null })
        );
    }

    /**
     * Provides the data for {@link #toArray_afterRemoval_scenarios(String, Consumer, Object[])}.
     */
    private static Stream<Arguments> provideRemovalScenarios() {
        return Stream.of(
                Arguments.of(
                        "Element removed by index (list becomes empty)",
                        (Consumer<SingletonList<String>>) list -> {
                            list.add("beta");
                            list.remove(0);
                        },
                        new Object[0]),
                Arguments.of(
                        "Element removed by object reference (list becomes empty)",
                        (Consumer<SingletonList<String>>) list -> {
                            list.add("gamma");
                            list.remove((Object) "gamma");
                        },
                        new Object[0])
        );
    }

    @Test
    void toArray_returnsEmptyArray_whenListIsUninitialized() {
        Object[] result = emptyList.toArray();
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Array should be empty when the list is uninitialized");
    }

    @Test
    void toArray_returnsEmptyArray_whenElementWasNull() {
        Object[] result = nullElementList.toArray();
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Array should be empty when the stored element is null (treated as uninitialized)");
    }

    @Test
    void toArray_returnsSingleElementArray_whenListHasElement() {
        Object[] result = nonEmptyList.toArray();
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(1, result.length, "Array should contain exactly one element");
        assertEquals("hello", result[0], "Array element should be the one stored in the list");
    }

    @Test
    void toArray_returnsNewArrayInstanceEachCall() {
        Object[] first = nonEmptyList.toArray();
        Object[] second = nonEmptyList.toArray();
        assertNotSame(first, second, "Each call to toArray should return a new array instance");
        // Verify content is still correct
        assertArrayEquals(new Object[] { "hello" }, first);
        assertArrayEquals(new Object[] { "hello" }, second);
    }

    /**
     * Scenarios for the generic {@code toArray()} method.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideToArrayScenarios")
    void toArray_scenarios(String description, Consumer<SingletonList<String>> setup, Object[] expected) {
        // GIVEN a fresh list
        SingletonList<String> list = new SingletonList<>();
        // WHEN the test‑specific setup is applied
        setup.accept(list);
        // AND toArray() is invoked
        Object[] result = list.toArray();
        // THEN the result matches the expectation
        assertNotNull(result, description + " – result must not be null");
        assertArrayEquals(expected, result, description + " – unexpected array content");
    }

    /**
     * Scenarios that involve removal operations before calling {@code toArray()}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideRemovalScenarios")
    void toArray_afterRemoval_scenarios(String description, Consumer<SingletonList<String>> setup, Object[] expected) {
        // GIVEN a fresh list
        SingletonList<String> list = new SingletonList<>();
        // WHEN the test‑specific setup is applied (add + remove)
        setup.accept(list);
        // AND toArray() is invoked
        Object[] result = list.toArray();
        // THEN the result matches the expectation
        assertNotNull(result, description + " – result must not be null");
        assertArrayEquals(expected, result, description + " – unexpected array content");
    }

    @Test
    void remove_byIndex_throwsUnsupportedOperationException() {
        SingletonList<String> list = new SingletonList<>();
        list.add("beta");
        assertThrows(UnsupportedOperationException.class, () -> list.remove(0),
                "Removing by index should not be supported");
    }

    @Test
    void remove_byObject_throwsUnsupportedOperationException() {
        SingletonList<String> list = new SingletonList<>();
        list.add("gamma");
        assertThrows(UnsupportedOperationException.class, () -> list.remove((Object) "gamma"),
                "Removing by object reference should not be supported");
    }

    @Test
    void clear_throwsUnsupportedOperationException() {
        SingletonList<String> list = new SingletonList<>();
        list.add("temp");
        assertThrows(UnsupportedOperationException.class, list::clear,
                "Clearing the singleton list should not be supported");
    }
}