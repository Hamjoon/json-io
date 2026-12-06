package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SingletonList_removeAll_Test {

    /**
     * Instance of the class under test.
     */
    private SingletonList<String> singletonList;

    /**
     * A sample collection used as the argument to {@code removeAll}.
     */
    private Collection<String> sampleCollection;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element.
        singletonList = new SingletonList<>("element");
        // Initialise a sample collection – the actual contents are irrelevant
        // because the method should never reach the collection processing logic.
        sampleCollection = new ArrayList<>();
        sampleCollection.add("unused");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        singletonList = null;
        sampleCollection = null;
    }

    /**
     * Supplies the different collections required by the test cases.
     *
     * @return a stream of arguments: the collection to pass and a textual description
     */
    private static Stream<Arguments> removeAllProvider() {
        return Stream.of(// non‑empty collection
        Arguments.of(Arrays.asList("a", "b"), "non‑empty collection"), // empty collection
        Arguments.of(Collections.emptyList(), "empty collection"), // null collection
        Arguments.of(null, "null collection"));
    }

    @Test
    void removeAll_ShouldThrowUnsupportedOperationException() {
        // GIVEN a populated SingletonList and a non‑empty collection
        // WHEN removeAll is invoked
        // THEN an UnsupportedOperationException is thrown
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(sampleCollection), "removeAll must throw UnsupportedOperationException");
    }

    @Test
    void removeAll_WithEmptyCollection_ShouldThrowUnsupportedOperationException() {
        // GIVEN an empty collection
        Collection<String> empty = Collections.emptyList();
        // WHEN removeAll is invoked
        // THEN an UnsupportedOperationException is thrown
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(empty), "removeAll must throw UnsupportedOperationException even for empty collections");
    }

    @Test
    void removeAll_WithNullCollection_ShouldThrowUnsupportedOperationException() {
        // GIVEN a null collection reference
        Collection<?> nullCollection = null;
        // WHEN removeAll is invoked
        // THEN an UnsupportedOperationException is thrown (null is not validated before the exception)
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(nullCollection), "removeAll must throw UnsupportedOperationException even when the argument is null");
    }

    /**
     * Parameterized test that verifies {@code removeAll} always throws
     * {@link UnsupportedOperationException} with the expected message,
     * regardless of the supplied collection (non‑empty, empty, or {@code null}).
     *
     * @param collection the collection passed to {@code removeAll}
     * @param description a short description of the scenario (used for test readability)
     */
    @ParameterizedTest(name = "[{index}] removeAll with {1}")
    @MethodSource("removeAllProvider")
    void removeAll_ShouldAlwaysThrowUnsupportedOperationException(Collection<?> collection, String description) {
        // WHEN & THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(collection), "removeAll must throw UnsupportedOperationException for scenario: " + description);
        // Verify the exception message matches the contract of SingletonList
        assertEquals("Cannot remove items from SingletonList", ex.getMessage(), "Exception message should be exactly as defined");
    }
}