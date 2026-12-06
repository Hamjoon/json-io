package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonSet_clear_Test {

    /**
     * Instance under test
     */
    private SingletonSet<String> singletonSet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SingletonSet for each test case.
        // Using a non‑null element to avoid the UNINITIALIZED sentinel.
        singletonSet = new SingletonSet<>("test-element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        singletonSet = null;
    }

    /**
     * Verify that {@link SingletonSet#clear()} always throws an
     * {@link UnsupportedOperationException}.
     */
    @Test
    void clear_ShouldThrowUnsupportedOperationException() {
        // Given – the singletonSet is already prepared in @BeforeEach
        // When & Then – invoking clear must throw the expected exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.clear(), "clear() should throw UnsupportedOperationException");
        // Optional: assert the exception message matches the contract
        assertEquals("Cannot clear singleton set", ex.getMessage(), "Exception message should be as defined in the implementation");
    }

    /**
     * Verify that {@link SingletonSet#clear()} always throws an
     * {@link UnsupportedOperationException} for a {@code SingletonSet<String>}.
     */
    @Test
    void clear_StringElement_ShouldThrowUnsupportedOperationException() {
        // Given – the singletonSet is already prepared in @BeforeEach
        // When & Then – invoking clear must throw the expected exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.clear(), "clear() should throw UnsupportedOperationException");
        // Optional: assert the exception message matches the contract
        assertEquals("Cannot clear singleton set", ex.getMessage(), "Exception message should be as defined in the implementation");
    }

    /**
     * Verify that {@link SingletonSet#clear()} also throws an
     * {@link UnsupportedOperationException} for a {@code SingletonSet<Integer>}.
     *
     * <p>This test uses a locally‑created instance because the field
     * {@code singletonSet} is typed to {@code String}.</p>
     */
    @Test
    void clear_IntegerElement_ShouldThrowUnsupportedOperationException() {
        // Given – a SingletonSet that holds an Integer value
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        // When & Then – invoking clear must throw the expected exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, intSet::clear, "clear() should throw UnsupportedOperationException for Integer element");
        // Verify the exception message is consistent across element types
        assertEquals("Cannot clear singleton set", ex.getMessage(), "Exception message should be as defined in the implementation");
    }
}
