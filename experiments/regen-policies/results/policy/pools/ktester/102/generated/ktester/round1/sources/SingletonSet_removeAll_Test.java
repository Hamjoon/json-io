package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

class SingletonSet_removeAll_Test {

    private SingletonSet<String> singletonSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a singleton set with a non‑null element for clarity.
        singletonSet = new SingletonSet<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        singletonSet = null;
    }

    private static Stream<Arguments> provideCollectionsForAlwaysThrow() {
        return Stream.of(// null argument
        Arguments.of((Collection<?>) null), // empty collection
        Arguments.of(Collections.emptyList()), // collection with a single element (may match the singleton's element)
        Arguments.of(Collections.singleton("a")), // collection with multiple elements
        Arguments.of(Arrays.asList("x", "y", "z")), // empty mutable Set
        Arguments.of(new HashSet<>()));
    }

    private static Stream<Arguments> provideDiverseCollections() {
        // The test class instance will be created by JUnit, so we cannot reference
        // the non‑static field `singletonSet` here.  Instead we create a temporary
        // SingletonSet instance inside the test method for the self‑reference case.
        return Stream.of(// Unmodifiable Set containing a single element
        Arguments.of(Collections.unmodifiableSet(Collections.singleton("a"))), // List containing a null element and a non‑null element
        Arguments.of(Arrays.asList(null, "b")), // Mutable LinkedList with one element
        Arguments.of(new LinkedList<>(Collections.singletonList("x"))), // Concurrent CopyOnWriteArrayList with one element
        Arguments.of(new CopyOnWriteArrayList<>(Collections.singleton("c"))), // Self‑reference: the SingletonSet instance itself.
        // The actual instance will be supplied by the test method via a lambda.
        // placeholder, replaced in test
        Arguments.of((Collection<?>) null));
    }

    @Test
    void removeAll_WithEmptyCollection_throwsUnsupportedOperationException() {
        List<Object> empty = Collections.emptyList();
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(empty), "removeAll should always throw UnsupportedOperationException");
        assertEquals("Cannot remove items from singleton set", thrown.getMessage());
    }

    @Test
    void removeAll_WithNonEmptyCollection_throwsUnsupportedOperationException() {
        List<Object> someItems = new ArrayList<>();
        someItems.add("any");
        someItems.add(123);
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(someItems), "removeAll should always throw UnsupportedOperationException");
        assertEquals("Cannot remove items from singleton set", thrown.getMessage());
    }

    @Test
    void removeAll_WithNullCollection_throwsUnsupportedOperationException() {
        // According to the current implementation, null is ignored because the method
        // immediately throws UnsupportedOperationException.
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(null), "removeAll should throw UnsupportedOperationException even when the argument is null");
        assertEquals("Cannot remove items from singleton set", thrown.getMessage());
    }

    @ParameterizedTest(name = "[{index}] removeAll(null/empty/various) → throws")
    @MethodSource("provideCollectionsForAlwaysThrow")
    void removeAll_alwaysThrowsUnsupportedOperationException(Collection<?> collection) {
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(collection), "removeAll must always throw UnsupportedOperationException");
        assertEquals("Cannot remove items from singleton set", thrown.getMessage(), "Exception message must match the contract");
    }

    @ParameterizedTest(name = "[{index}] removeAll(diverse collection) → throws")
    @MethodSource("provideDiverseCollections")
    void removeAll_diverseCollections_alwaysThrowsUnsupportedOperationException(Collection<?> collection) {
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(collection), "removeAll must always throw UnsupportedOperationException regardless of collection type");
        assertEquals("Cannot remove items from singleton set", thrown.getMessage(), "Exception message must be consistent");
    }

    /**
     * Special handling for the self‑reference case. JUnit does not allow us to
     * pass the live {@code singletonSet} instance via a static method source,
     * so we replace the placeholder argument with the actual instance inside
     * the test execution.
     */
    @Test
    void removeAll_selfReference_throwsUnsupportedOperationException() {
        // Pass the SingletonSet itself as the collection argument.
        Collection<?> selfReference = singletonSet;
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> singletonSet.removeAll(selfReference), "removeAll must throw UnsupportedOperationException even when passed itself");
        assertEquals("Cannot remove items from singleton set", thrown.getMessage(), "Exception message must be consistent");
    }
}
