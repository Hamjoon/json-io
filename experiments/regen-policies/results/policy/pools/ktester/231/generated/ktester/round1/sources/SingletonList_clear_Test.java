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
import java.util.function.Supplier;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_clear_Test {

    /**
     * Supplies the three distinct scenarios for the {@code clear()} tests.
     *
     * @return a stream of arguments: description + supplier of a prepared list
     */
    private static Stream<Arguments> clearScenarios() {
        return Stream.of(// 1. Freshly created empty list
        Arguments.of("fresh list", (Supplier<SingletonList<String>>) SingletonList::new), // 2. List after successfully retrieving the sole element via get(0)
        Arguments.of("after get(0)", (Supplier<SingletonList<String>>) () -> {
            SingletonList<String> l = new SingletonList<>("value");
            // Access the element – this should succeed and not modify state
            l.get(0);
            return l;
        }), // 3. List after an attempted add operation (which itself throws)
        Arguments.of("after failed add", (Supplier<SingletonList<String>>) () -> {
            SingletonList<String> l = new SingletonList<>();
            try {
                l.add("newElement");
            } catch (UnsupportedOperationException ignored) {
                // Expected – we only care that the list remains in its original state
            }
            return l;
        }));
    }

    @Test
    void clearOnInitializedListThrowsUnsupportedOperationException() {
        // given
        SingletonList<String> list = new SingletonList<>("value");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, list::clear, "clear() should throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
        // verify list state unchanged
        assertEquals(1, list.size());
        assertEquals("value", list.get(0));
    }

    @Test
    void clearOnUninitializedListThrowsUnsupportedOperationException() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, list::clear, "clear() should throw UnsupportedOperationException even when uninitialized");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
        // verify list remains uninitialized (size should be 0)
        assertEquals(0, list.size());
    }

    /**
     * Parameterized test that covers the three scenarios described in the
     * JSON test‑case definition.
     *
     * @param description human readable description of the scenario
     * @param listSupplier supplies a {@code SingletonList} that is prepared
     *                     according to the scenario
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("clearScenarios")
    void clearThrowsUnsupportedOperationException(String description, Supplier<SingletonList<String>> listSupplier) {
        // given – a list prepared for the specific scenario
        SingletonList<String> list = listSupplier.get();
        // when / then – clear must always throw the same exception
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, list::clear, "clear() should always throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage(), "Exception message must match expected value");
        // Additional sanity checks: the list's size must be unchanged.
        // For the "fresh" scenario the size is 0; for the other two it is 1.
        if (description.contains("fresh")) {
            assertEquals(0, list.size(), "A fresh list should remain empty after clear() throws");
        } else {
            assertEquals(1, list.size(), "List size should stay at 1 after clear() throws");
        }
    }
}
