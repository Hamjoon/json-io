package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonList_remove_Test {

    /**
     * Instance of the class under test.
     */
    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SingletonList for each test case.
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage.
        singletonList = null;
    }

    /**
     * Supplies the different arguments required by the parameterized test.
     *
     * @return a stream of arguments: null, a String, and a generic Object
     */
    private static Stream<Arguments> removeObjectProvider() {
        return Stream.of(Arguments.of(null), Arguments.of("anyString"), Arguments.of(new Object()));
    }

    @Test
    void removeObject_throwsUnsupportedOperationException() {
        // GIVEN – a singleton list already created in @BeforeEach
        // WHEN & THEN – invoking remove(Object) must throw the expected exception
        assertThrows(UnsupportedOperationException.class, () -> singletonList.remove("anyObject"), "remove(Object) should always throw UnsupportedOperationException");
    }

    @Test
    void removeNullObject_throwsUnsupportedOperationException() {
        // GIVEN – a singleton list already created in @BeforeEach
        // WHEN & THEN – even a null argument must trigger the exception
        assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(null), "remove(null) should also throw UnsupportedOperationException");
    }

    @Test
    void listRemainsUnchangedAfterFailedRemove() {
        // GIVEN – a singleton list with a known element
        assertEquals(1, singletonList.size(), "Pre‑condition: list should contain exactly one element");
        assertEquals("element", singletonList.get(0));
        // WHEN – attempt to remove an element (expected to fail)
        try {
            singletonList.remove("element");
        } catch (UnsupportedOperationException ignored) {
            // Expected – ignore for the purpose of this verification test
        }
        // THEN – the list should still contain the original element
        assertEquals(1, singletonList.size(), "List size must remain unchanged after failed remove");
        assertEquals("element", singletonList.get(0), "Original element must still be present");
    }

    /**
     * Parameterized test that verifies {@code remove(Object)} always throws
     * {@link UnsupportedOperationException} with the expected message,
     * regardless of the argument (null, a String, or a generic Object).
     *
     * @param o the argument to pass to {@code remove}
     */
    @ParameterizedTest(name = "remove({0}) throws UnsupportedOperationException")
    @MethodSource("removeObjectProvider")
    void removeObject_throwsUnsupportedOperationException_withMessage(Object o) {
        // WHEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(o), "remove(Object) should always throw UnsupportedOperationException");
        // THEN – verify the exact exception message
        assertEquals("Cannot remove item from singleton list", ex.getMessage(), "Exception message must match the contract");
    }
}