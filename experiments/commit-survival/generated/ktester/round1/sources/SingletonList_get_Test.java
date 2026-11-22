package com.cedarsoftware.io.util;

import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_get_Test {

    private SingletonList<String> listWithElement;
    private SingletonList<String> emptyList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a list that contains a concrete element.
        listWithElement = new SingletonList<>("hello");
        // Initialise a list that is in its default (empty) state.
        emptyList = new SingletonList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        listWithElement = null;
        emptyList = null;
    }

    /**
     * Supplies the set of invalid indexes defined in the JSON test cases:
     * -1, 1, Integer.MAX_VALUE
     */
    private static Stream<Arguments> outOfBoundsIndexProvider() {
        return Stream.of(
                Arguments.of(-1),
                Arguments.of(1),
                Arguments.of(Integer.MAX_VALUE)
        );
    }

    @Test
    @DisplayName("get(0) returns the stored element when list is initialized")
    void getReturnsElementWhenInitialized() {
        // when
        String result = listWithElement.get(0);
        // then
        assertEquals("hello", result, "The element returned by get(0) should match the stored value.");
    }

    @Test
    @DisplayName("get(0) throws IndexOutOfBoundsException when list is uninitialized")
    void getThrowsWhenUninitialized() {
        // when / then
        assertThrows(IndexOutOfBoundsException.class,
                () -> emptyList.get(0),
                "Calling get(0) on an uninitialized SingletonList should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("get(index) throws IndexOutOfBoundsException for any index other than 0")
    void getThrowsForNonZeroIndex() {
        assertAll(
                () -> assertThrows(IndexOutOfBoundsException.class,
                        () -> listWithElement.get(1),
                        "Index 1 should be out of bounds"),
                () -> assertThrows(IndexOutOfBoundsException.class,
                        () -> listWithElement.get(-1),
                        "Negative index should be out of bounds")
        );
    }

    /**
     * Group: get_success
     * Verify that after adding a value to an otherwise empty list,
     * get(0) returns exactly that value.
     */
    @Test
    @DisplayName("get(0) returns the added element")
    void getSuccessReturnsAddedElement() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // use the List interface's add method
        list.add("value");
        // when
        String result = list.get(0);
        // then
        assertEquals("value", result, "After adding \"value\", get(0) should return the same value.");
    }

    /**
     * Group: get_nullElement
     * Adding a null element should be allowed and get(0) must return null.
     */
    @Test
    @DisplayName("get(0) returns null when a null element was added")
    void getReturnsNullWhenElementIsNull() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add(null);
        // when
        String result = list.get(0);
        // then
        assertNull(result, "When null is added, get(0) should return null.");
    }

    /**
     * Group: get_afterClear
     * After adding an element and clearing the list, the list becomes uninitialized.
     */
    @Test
    @DisplayName("get(0) throws after clear()")
    void getThrowsAfterClear() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("temp");
        // now the internal element should be UNINITIALIZED again
        list.clear();
        // when / then
        assertThrows(IndexOutOfBoundsException.class,
                () -> list.get(0),
                "After clear(), get(0) must throw IndexOutOfBoundsException.");
    }

    /**
     * Parameterized test for all out‑of‑bounds index values (negative,
     * greater than zero, and Integer.MAX_VALUE). The list may be either
     * empty or contain a single element – both cases must throw.
     */
    @ParameterizedTest(name = "[{index}] index = {0}")
    @MethodSource("outOfBoundsIndexProvider")
    @DisplayName("get(index) throws IndexOutOfBoundsException for invalid indexes")
    void getThrowsForInvalidIndexes(int invalidIndex) {
        // Test against an initialized list
        assertThrows(IndexOutOfBoundsException.class,
                () -> listWithElement.get(invalidIndex),
                () -> "Initialized list should throw for index " + invalidIndex);
        // Test against an uninitialized (empty) list
        assertThrows(IndexOutOfBoundsException.class,
                () -> emptyList.get(invalidIndex),
                () -> "Uninitialized list should throw for index " + invalidIndex);
    }
}