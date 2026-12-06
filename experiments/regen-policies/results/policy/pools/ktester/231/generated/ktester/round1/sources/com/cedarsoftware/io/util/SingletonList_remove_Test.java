package com.cedarsoftware.io.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_remove_Test {

    /**
     * Supplies the different argument values for the parameterized test.
     *
     * @return a stream of arguments representing the {@code o} parameter.
     */
    private static Stream<Arguments> removeObjectProvider() {
        return Stream.of(// remove(null)
        Arguments.of((Object) null), // remove(Object) where the argument equals the sole element
        Arguments.of("singleElement"), // remove(Object) where the argument does not match the element
        Arguments.of("differentElement"), // remove(Object) with a completely different type (Integer)
        Arguments.of(12345));
    }

    @Test
    void removeObjectThrowsUnsupportedOperationExceptionWhenListIsInitialized() {
        SingletonList<String> list = new SingletonList<>("a");
        assertThrows(UnsupportedOperationException.class, () -> list.remove("a"));
    }

    @Test
    void removeObjectThrowsUnsupportedOperationExceptionWhenListIsUninitialized() {
        SingletonList<String> list = new SingletonList<>();
        assertThrows(UnsupportedOperationException.class, () -> list.remove("anything"));
    }

    @Test
    void removeObjectDoesNotModifyListBeforeException() {
        SingletonList<String> list = new SingletonList<>("only");
        // The call should throw, but we verify the list still contains the original element
        assertThrows(UnsupportedOperationException.class, () -> list.remove("only"));
        assertEquals(1, list.size());
        assertEquals("only", list.get(0));
    }

    /**
     * Parameterized test that verifies {@code remove(Object)} always throws
     * {@link UnsupportedOperationException} with the expected message,
     * regardless of the argument supplied.
     *
     * The arguments are derived from the JSON test case group
     * {@code remove_ShouldThrowUnsupportedOperationException}.
     */
    @ParameterizedTest(name = "remove({0}) should throw UnsupportedOperationException")
    @MethodSource("removeObjectProvider")
    void removeObjectThrowsUnsupportedOperationExceptionForVariousInputs(Object o) {
        // Initialise a SingletonList with a known element.
        SingletonList<String> list = new SingletonList<>("singleElement");
        // Execute and capture the exception.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.remove(o), "Expected remove(Object) to throw UnsupportedOperationException");
        // Verify the exception message matches the contract.
        assertEquals("Cannot remove item from singleton list", ex.getMessage(), "Exception message should be the defined constant");
        // Ensure the list state is unchanged after the exception.
        assertEquals(1, list.size(), "List size must remain 1 after failed removal");
        assertEquals("singleElement", list.get(0), "Stored element must remain unchanged");
    }
}
