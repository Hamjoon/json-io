package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SingletonList_indexOf_Test {

    /**
     * Initialized list containing a matching element must return index {@code 0}.
     */
    static Stream<Arguments> matchingElementProvider() {
        return Stream.of(Arguments.of("alpha"), Arguments.of("beta"));
    }

    @Test
    void indexOf_UninitializedList_ReturnsMinusOne() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(-1, list.indexOf("anything"));
        assertEquals(-1, list.indexOf(null));
    }

    @Test
    void indexOf_InitializedList_ElementMatches_ReturnsZero() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals(0, list.indexOf("foo"));
    }

    @Test
    void indexOf_InitializedList_ElementDoesNotMatch_ReturnsMinusOne() {
        SingletonList<String> list = new SingletonList<>("foo");
        assertEquals(-1, list.indexOf("bar"));
        assertEquals(-1, list.indexOf(null));
    }

    @Test
    void indexOf_InitializedList_WithNullElement_ThrowsNPEOnSearchForNull() {
        SingletonList<String> list = new SingletonList<>();
        // set the single element to null (the list becomes initialized)
        list.set(0, null);
        // element is null, calling element.equals(null) triggers NPE
        assertThrows(NullPointerException.class, () -> list.indexOf(null));
        // searching for any non‑null value also triggers NPE because element.equals(...)
        assertThrows(NullPointerException.class, () -> list.indexOf("anything"));
    }

    @Test
    void indexOf_InitializedList_WithNonNullElement_SearchForDifferentType_ReturnsMinusOne() {
        SingletonList<Integer> list = new SingletonList<>(42);
        // searching for a String that is not equal to the Integer element
        assertEquals(-1, list.indexOf("42"));
    }

    @Test
    void indexOf_EmptyList_DelegatesToLastIndexOf() {
        // lastIndexOf simply calls indexOf, this test ensures the contract is consistent
        SingletonList<String> list = new SingletonList<>();
        assertEquals(list.indexOf("x"), list.lastIndexOf("x"));
    }

    /**
     * Empty list (never initialized) should return {@code -1} for any search value.
     */
    @ParameterizedTest(name = "empty list – search=''{0}'' → -1")
    @ValueSource(strings = { "any", "", "null" })
    void indexOf_EmptyList_ReturnsMinusOne(String search) {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(-1, list.indexOf(search), "Empty list must return -1 for any search value");
    }

    @ParameterizedTest(name = "list with element ''{0}'' – search same → 0")
    @MethodSource("matchingElementProvider")
    void indexOf_NonEmptyList_ElementMatches_ReturnsZero(String element) {
        SingletonList<String> list = new SingletonList<>();
        // Initialise the singleton via the public add method
        list.add(element);
        assertEquals(0, list.indexOf(element), "When the stored element equals the search value, indexOf should return 0");
    }

    /**
     * When the stored element does not match the search value, {@code -1} is expected.
     */
    @Test
    void indexOf_NonEmptyList_ElementDoesNotMatch_ReturnsMinusOne() {
        SingletonList<String> list = new SingletonList<>();
        list.add("alpha");
        assertEquals(-1, list.indexOf("beta"));
        assertEquals(-1, list.indexOf(null));
    }

    /**
     * If the singleton holds {@code null}, any call to {@code indexOf} must throw
     * {@link NullPointerException} because the implementation does {@code element.equals(o)}.
     */
    @Test
    void indexOf_ListWithNullElement_ThrowsNullPointerException() {
        SingletonList<String> list = new SingletonList<>();
        // Initialise with a null element
        list.add(null);
        assertAll(() -> assertThrows(NullPointerException.class, () -> list.indexOf(null)), () -> assertThrows(NullPointerException.class, () -> list.indexOf("anything")));
    }

    /**
     * Searching for an object of a different type (e.g., {@code String} vs {@code Integer})
     * must return {@code -1}.
     */
    @Test
    void indexOf_NonEmptyList_SearchDifferentType_ReturnsMinusOne() {
        SingletonList<Integer> list = new SingletonList<>();
        list.add(42);
        assertEquals(-1, list.indexOf("42"));
    }

    /**
     * Verify that {@code indexOf} and {@code lastIndexOf} are consistent for an empty list.
     */
    @Test
    void indexOf_EmptyList_ConsistentWithLastIndexOf() {
        SingletonList<String> list = new SingletonList<>();
        assertEquals(list.indexOf("x"), list.lastIndexOf("x"));
    }

    /**
     * Additional sanity check: when the list reports {@code size()==1},
     * {@code indexOf} should behave as documented.
     */
    @Test
    void indexOf_SizeRelation_WithInitializedElement() {
        SingletonList<String> list = new SingletonList<>();
        list.add("value");
        assertEquals(1, list.size(), "SingletonList should report size 1 after initialization");
        assertEquals(0, list.indexOf("value"));
        assertEquals(-1, list.indexOf("other"));
    }
}
