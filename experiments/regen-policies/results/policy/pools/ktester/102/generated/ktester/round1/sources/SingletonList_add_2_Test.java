package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_add_2_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element
        singletonList = new SingletonList<>("initial");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required but keeps the pattern consistent
        singletonList = null;
    }

    /**
     * Supplies the test data extracted from the provided JSON.
     *
     * @return a stream of arguments: index (int) and element (String, may be null)
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> addParametersProvider() {
        return Stream.of(// Group: add(int, T) throws UnsupportedOperationException
        org.junit.jupiter.params.provider.Arguments.of(0, "test"), org.junit.jupiter.params.provider.Arguments.of(1, null), org.junit.jupiter.params.provider.Arguments.of(-1, "42"), // Additional cases
        org.junit.jupiter.params.provider.Arguments.of(Integer.MAX_VALUE, "maxIndex"), org.junit.jupiter.params.provider.Arguments.of(0, null), org.junit.jupiter.params.provider.Arguments.of(-5, "negative"), org.junit.jupiter.params.provider.Arguments.of(2, "outOfRange"), org.junit.jupiter.params.provider.Arguments.of(Integer.MIN_VALUE, null), org.junit.jupiter.params.provider.Arguments.of(0, "customObject"));
    }

    @Test
    void add_atIndex_throwsUnsupportedOperationException() {
        // Given: a SingletonList with one element (already set up in @BeforeEach)
        // When / Then: invoking add(int, T) must throw UnsupportedOperationException
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> singletonList.add(0, "newElement"), "add(int, T) should throw UnsupportedOperationException");
        // Optional: verify the exception message
        assertEquals("Cannot add items to SingletonList", exception.getMessage());
    }

    @Test
    void add_atInvalidIndex_throwsUnsupportedOperationException() {
        // Given: a SingletonList with one element
        // When / Then: even with an out‑of‑range index the same exception is expected
        assertThrows(UnsupportedOperationException.class, () -> singletonList.add(5, "another"), "add(int, T) should always throw UnsupportedOperationException regardless of index");
    }

    /**
     * Parameterized test that verifies {@code add(int, T)} throws
     * {@link UnsupportedOperationException} for every combination described in the JSON.
     */
    @ParameterizedTest(name = "[{index}] add({0}, {1}) → UnsupportedOperationException")
    @MethodSource("addParametersProvider")
    void add_variousInputs_throwsUnsupportedOperationException(int index, String element) {
        // When / Then: the method must always throw UnsupportedOperationException,
        // regardless of the index value or element (including null).
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> singletonList.add(index, element), () -> "Expected UnsupportedOperationException for add(" + index + ", " + element + ")");
        // Verify the standard exception message
        assertEquals("Cannot add items to SingletonList", exception.getMessage(), "Exception message should be consistent");
    }
}
