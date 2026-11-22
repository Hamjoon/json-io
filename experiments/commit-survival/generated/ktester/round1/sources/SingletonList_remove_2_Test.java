package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_remove_2_Test {

    /**
     * Instance of the class under test
     */
    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element.
        // The element itself is irrelevant for the remove(int) behaviour.
        singletonList = new SingletonList<>("dummy");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent.
        singletonList = null;
    }

    @Test
    @DisplayName("remove(int) should always throw UnsupportedOperationException")
    void removeThrowsUnsupportedOperationException() {
        // when / then – invoking remove must throw the expected exception
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(0), "remove(int) did not throw the expected exception");
        // optional: verify the exception message
        assertEquals("Cannot remove items to SingletonList", exception.getMessage(), "Exception message differs from the expected one");
    }

//     @Test
//     @DisplayName("remove(int) throws the same exception for any index")
//     void removeThrowsForArbitraryIndex() {
//         UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(index), () -> "remove(" + index + ") did not throw the expected exception");
//         // The message must be identical for all indices.
//         assertEquals("Cannot remove items to SingletonList", exception.getMessage(), "Exception message differs from the expected one for index " + index);
//     }

    /**
     * Verify that {@code remove(0)} throws the expected exception.
     */
    @Test
    @DisplayName("remove(0) should always throw UnsupportedOperationException")
    void removeZeroThrowsUnsupportedOperationException() {
        UnsupportedOperationException exception = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(0), "remove(0) did not throw the expected exception");
        assertEquals("Cannot remove items to SingletonList", exception.getMessage(), "Exception message differs from the expected one");
    }
}