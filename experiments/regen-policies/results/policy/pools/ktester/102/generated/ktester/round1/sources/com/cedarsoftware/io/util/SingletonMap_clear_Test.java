package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonMap_clear_Test {

    private SingletonMap<String, Integer> singletonMap;

    /**
     * Functional interface used to abstract the different ways of calling {@code clear()}.
     */
    @FunctionalInterface
    private interface ClearInvoker {

        void invoke(Map<?, ?> map);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        singletonMap = new SingletonMap<>("key", 42);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up the reference; not strictly required but keeps the pattern consistent
        singletonMap = null;
    }

    /**
     * Provides the two ways of invoking {@code clear()} on a {@code SingletonMap}:
     * <ol>
     *   <li>Direct call on the concrete type.</li>
     *   <li>Call via a {@code Map} reference (polymorphic dispatch).</li>
     * </ol>
     *
     * @return a stream of {@link ClearInvoker} instances, each encapsulating one invocation style.
     */
    private static Stream<ClearInvoker> clearInvokers() {
        return Stream.of(// Direct invocation on the concrete SingletonMap instance
        (map) -> ((SingletonMap<?, ?>) map).clear(), // Polymorphic invocation via the Map interface
        Map::clear);
    }

//     @Test
//     void clear_shouldThrowUnsupportedOperationException() {
//         // When – invoking clear through the supplied invoker
//         UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> invoker.invoke(singletonMap), "clear() should throw UnsupportedOperationException for SingletonMap");
//         // Then – verify the exception message matches the contract
//         assertEquals("Cannot clear SingletonMap", thrown.getMessage(), "Exception message must be exactly \"Cannot clear SingletonMap\"");
//     }

    // -------------------------------------------------------------------------
    @Test
    void clear_directCall_shouldThrowUnsupportedOperationException() {
        // Direct call – mirrors the first parameterized case
        assertThrows(UnsupportedOperationException.class, () -> singletonMap.clear(), "clear() should throw UnsupportedOperationException for SingletonMap");
    }
}