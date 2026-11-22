package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_add_2_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element for the test cases
        singletonList = new SingletonList<>("initial");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps the pattern consistent
        singletonList = null;
    }

    /**
     * Supplies the exhaustive set of test cases extracted from the provided JSON.
     */
    private static Stream<Arguments> provideAddUnsupportedCases() {
        return Stream.of(// Group: add(int, T) throws UnsupportedOperationException
        // null element, index 0
        Arguments.of(0, null), // index beyond size, non‑null String
        Arguments.of(1, "test"), // negative index, Integer element
        Arguments.of(-5, 123), // Group: add(int, T) throws UnsupportedOperationException - additional scenarios
        // valid index, non‑null String
        Arguments.of(0, "nonNullString"), // index beyond size, null element
        Arguments.of(1, null), // extreme positive index
        Arguments.of(Integer.MAX_VALUE, "maxIntIndex"), // extreme negative index
        Arguments.of(Integer.MIN_VALUE, null), // far beyond size, Integer element
        Arguments.of(2, 12345), // negative index, non‑null String
        Arguments.of(-1, "negativeIndex"));
    }

    @Test
    @DisplayName("add(int, T) should always throw UnsupportedOperationException")
    void addAtIndexThrowsUnsupportedOperationException() {
        // GIVEN a populated SingletonList (already set up in @BeforeEach)
        // WHEN / THEN attempting to add an element at any index throws the expected exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.add(0, "newElement"), "add(int, T) must throw UnsupportedOperationException");
        assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Exception message must match the contract");
    }

    @Test
    @DisplayName("add(int, T) throws even when list is created with no element")
    void addAtIndexThrowsWhenListIsEmpty() {
        // GIVEN a SingletonList created with the no‑arg constructor (element will be UNINITIALIZED)
        SingletonList<String> emptyList = new SingletonList<>();
        // WHEN / THEN the same exception is thrown
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptyList.add(0, "any"), "add(int, T) must throw UnsupportedOperationException even for an empty SingletonList");
        assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Exception message must match the contract");
    }

    /**
     * Parameterized test that iterates over all additional scenarios described in the JSON test
     * specification.  Each combination of {@code index} and {@code element} must result in the same
     * {@link UnsupportedOperationException} with the exact message.
     */
    @ParameterizedTest(name = "add({0}, {1}) → UnsupportedOperationException")
    @MethodSource("provideAddUnsupportedCases")
    @DisplayName("add(int, T) throws UnsupportedOperationException for various inputs")
    void addAtIndexThrowsUnsupportedOperationException_ForVariousInputs(int index, Object element) {
        // Use a raw SingletonList<Object> so we can pass any type of element (String, Integer, null, …)
        SingletonList<Object> list = new SingletonList<>("initial");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add(index, element), () -> String.format("add(%d, %s) should throw UnsupportedOperationException", index, element == null ? "null" : element.toString()));
        assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Exception message must be consistent across all inputs");
    }
}