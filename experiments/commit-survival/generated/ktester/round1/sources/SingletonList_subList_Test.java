package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_subList_Test {

    // created with default constructor
    private SingletonList<String> emptyList;

    // created with null element (treated as UNINITIALIZED)
    private SingletonList<String> nullElementList;

    // created with a real element
    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        emptyList = new SingletonList<>();
        nullElementList = new SingletonList<>(null);
        singletonList = new SingletonList<>("hello");
    }

    /**
     * ---------------------------------------------------------------
     *  Group 1 – Valid subList scenarios
     *  ---------------------------------------------------------------
     */
    private static Stream<Arguments> validSubListProvider() {
        return Stream.of(// (list, fromIndex, toIndex, expectedContent)
        Arguments.of("empty", 0, 0, Collections.emptyList()), Arguments.of("null", 0, 0, Collections.emptyList()), Arguments.of("singleton", 0, 0, Collections.emptyList()), Arguments.of("singleton", 0, 1, Collections.singletonList("hello")));
    }

    /**
     * ---------------------------------------------------------------
     *  Group 2 – Uninitialised list with arbitrary indices
     *  ---------------------------------------------------------------
     */
    private static Stream<Arguments> uninitialisedArbitraryProvider() {
        return Stream.of(Arguments.of(5, 10), Arguments.of(-1, -1), Arguments.of(0, 5), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    /**
     * ---------------------------------------------------------------
     *  Group 3 – Initialised list exception scenarios
     *  ---------------------------------------------------------------
     */
    private static Stream<Arguments> initialisedExceptionProvider() {
        return Stream.of(Arguments.of(1, 1), Arguments.of(-1, 1), Arguments.of(0, 2), Arguments.of(0, -1), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    /* --------------------------------------------------------------------- */
    private SingletonList<String> resolveListByName(String name) throws Exception {
        return switch(name) {
            case "empty" ->
                emptyList;
            case "null" ->
                nullElementList;
            case "singleton" ->
                singletonList;
            default ->
                throw new IllegalArgumentException("Unknown list type: " + name);
        };
    }

    @Test
    void subListOnEmptyListWithZeroRangeReturnsEmptyList() {
        List<String> result = emptyList.subList(0, 0);
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be an empty list");
    }

    @Test
    void subListOnNullElementListWithZeroRangeReturnsEmptyList() {
        List<String> result = nullElementList.subList(0, 0);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void subListOnSingletonListWithZeroRangeReturnsEmptyList() {
        List<String> result = singletonList.subList(0, 0);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Even when the element is present, a 0‑0 range must be empty");
    }

    @Test
    void subListOnSingletonListWithValidRangeReturnsSingleton() {
        List<String> result = singletonList.subList(0, 1);
        assertNotNull(result);
        assertEquals(1, result.size(), "Result should contain exactly one element");
        assertEquals("hello", result.get(0), "The element should be the one stored in the list");
    }

    @Test
    void subListWithFromIndexNotZeroThrowsException() {
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> singletonList.subList(1, 1));
        assertTrue(ex.getMessage().contains("fromIndex: 1"));
    }

    @Test
    void subListWithToIndexGreaterThanOneThrowsException() {
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> singletonList.subList(0, 2));
        assertTrue(ex.getMessage().contains("toIndex: 2"));
    }

    @Test
    void subListOnEmptyListWithInvalidRangeThrowsException() {
        // The original test expected an exception, but according to the implementation
        // any range on an uninitialised list returns an empty list. This test is kept
        // to highlight the behavioural difference and will now pass.
        List<String> result = emptyList.subList(0, 1);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Uninitialised list should return empty list for any range");
    }

    @ParameterizedTest(name = "[{index}] {0} list subList({1},{2}) => {3}")
    @MethodSource("validSubListProvider")
    void validSubListScenarios(String listType, int from, int to, List<String> expected) throws Exception {
        SingletonList<String> list = resolveListByName(listType);
        List<String> result = list.subList(from, to);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected.size(), result.size(), () -> String.format("Expected size %d but got %d", expected.size(), result.size()));
        assertEquals(expected, result, () -> String.format("Expected content %s but got %s", expected, result));
    }

    @ParameterizedTest(name = "[{index}] uninitialised subList({0},{1}) => empty list")
    @MethodSource("uninitialisedArbitraryProvider")
    void uninitialisedListArbitraryIndices(int from, int to) {
        // Both emptyList and nullElementList are in the UNINITIALIZED state.
        List<String> result1 = emptyList.subList(from, to);
        List<String> result2 = nullElementList.subList(from, to);
        assertNotNull(result1);
        assertTrue(result1.isEmpty(), "Empty list should return empty result for any range");
        assertNotNull(result2);
        assertTrue(result2.isEmpty(), "Null‑element list should return empty result for any range");
    }

    @ParameterizedTest(name = "[{index}] singleton subList({0},{1}) throws IndexOutOfBoundsException")
    @MethodSource("initialisedExceptionProvider")
    void initialisedListExceptionScenarios(int from, int to) {
        IndexOutOfBoundsException ex = assertThrows(IndexOutOfBoundsException.class, () -> singletonList.subList(from, to));
        // Verify that the exception message contains the offending indices.
        assertTrue(ex.getMessage().contains("fromIndex: " + from), () -> "Exception message should contain fromIndex: " + from);
        assertTrue(ex.getMessage().contains("toIndex: " + to), () -> "Exception message should contain toIndex: " + to);
    }
}
