package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonSet_retainAll_Test {

    /**
     * Instance under test – a singleton set containing a single element.
     */
    private SingletonSet<String> singletonSet;

    /**
     * A reusable collection used as argument for {@code retainAll}.
     */
    private Collection<String> someCollection;

    /**
     * A minimal {@link Collection} implementation that throws a {@link RuntimeException}
     * from {@link #size()} to ensure that {@code retainAll} does not invoke the method
     * before throwing its own {@link UnsupportedOperationException}.
     */
    private static class ThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public int size() {
            throw new RuntimeException("size() should not be called");
        }

        @Override
        public Iterator<E> iterator() {
            // Not expected to be called, but provide a simple iterator to satisfy the contract.
            return Collections.emptyIterator();
        }
    }

    /**
     * A minimal {@link Collection} implementation that throws a {@link RuntimeException}
     * from {@link #iterator()} to verify that {@code retainAll} does not attempt to
     * iterate over the argument before throwing its own exception.
     */
    private static class IteratorThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("iterator() should not be called");
        }

        @Override
        public int size() {
            // Size is irrelevant for this test; return a harmless value.
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the singleton set with a non‑null element.
        singletonSet = new SingletonSet<>("element");
        // Prepare a non‑empty collection to pass to retainAll.
        someCollection = new ArrayList<>();
        someCollection.add("element");
        someCollection.add("other");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern.
        singletonSet = null;
        someCollection = null;
    }

    /**
     * Supplies a stream of arguments representing the different collections
     * described in the JSON test cases.  Each argument consists of:
     * <ul>
     *   <li>The collection to pass to {@code retainAll}</li>
     *   <li>A placeholder (currently unused) – kept for future extensibility</li>
     *   <li>A human‑readable description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideCollectionsForRetainAll() {
        return Stream.of(// 1. Empty list
        Arguments.of(Collections.emptyList(), null, "Calling retainAll with an empty collection should always throw UnsupportedOperationException because the singleton set is immutable."), // 2. Non‑empty list
        Arguments.of(Arrays.asList("a", "b"), null, "Calling retainAll with a non‑empty collection should also throw UnsupportedOperationException."), // 3. Null collection
        Arguments.of(null, null, "Even when the argument is null, retainAll must throw UnsupportedOperationException (the method does not perform a null check before throwing)."), // 4. Singleton collection containing the same element
        Arguments.of(Collections.singleton("single"), null, "A collection containing exactly one element (the same type as the set) should still cause UnsupportedOperationException because the set is immutable."), // 5. Empty mutable ArrayList
        Arguments.of(new ArrayList<>(), null, "An empty mutable ArrayList is passed; retainAll must still throw UnsupportedOperationException regardless of mutability of the argument."), // 6. Unmodifiable collection wrapper
        Arguments.of(Collections.unmodifiableCollection(Arrays.asList("a", "b", "c")), null, "An unmodifiable collection (wrapper) is supplied; the method should not inspect the collection and must throw UnsupportedOperationException."), // 7. Empty immutable Set
        Arguments.of(Collections.emptySet(), null, "An empty immutable Set is used as argument; retainAll must still reject the operation."), // 8. Large LinkedList (1000 identical elements)
        Arguments.of(new LinkedList<>(Collections.nCopies(1000, "elem")), null, "A large LinkedList (1000 identical elements) is passed to verify that size of the collection does not affect the exception thrown."), // 9. Concurrent collection
        Arguments.of(new ConcurrentLinkedQueue<>(Arrays.asList("x", "y")), null, "A concurrent collection is supplied; retainAll should still immediately throw UnsupportedOperationException."), // 10. Custom collection whose size() throws RuntimeException
        Arguments.of(new ThrowingCollection<>(), null, "A custom Collection implementation whose size() method throws RuntimeException. retainAll must throw UnsupportedOperationException before any method on the argument is invoked, so the RuntimeException is never propagated."), // 11. Custom collection whose iterator() throws RuntimeException
        Arguments.of(new IteratorThrowingCollection<>(), null, "A custom Collection whose iterator() throws an exception. The method should still throw UnsupportedOperationException without delegating to iterator()."));
    }

    @Test
    @DisplayName("retainAll should always throw UnsupportedOperationException")
    void retainAll_throwsUnsupportedOperationException() {
        // GIVEN – a singleton set and a collection (already prepared in @BeforeEach)
        // WHEN / THEN – invoking retainAll must throw the expected exception.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.retainAll(someCollection), "retainAll should throw UnsupportedOperationException");
        // Verify the exception message matches the contract.
        assertEquals("Cannot modify singleton set", ex.getMessage());
    }

    @Test
    @DisplayName("retainAll with null collection should also throw UnsupportedOperationException")
    void retainAll_nullCollection_throwsUnsupportedOperationException() {
        // GIVEN – a singleton set and a null collection argument.
        // WHEN / THEN – the method must still throw the same exception.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.retainAll(null), "retainAll(null) should throw UnsupportedOperationException");
        assertEquals("Cannot modify singleton set", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideCollectionsForRetainAll")
    @DisplayName("retainAll should throw UnsupportedOperationException for any collection")
    void retainAll_variousInputs_throwsUnsupportedOperationException(Collection<?> input, String ignored, String description) {
        // The 'ignored' parameter exists only to keep the method signature compatible
        // with the JSON description (it can be used for future extensions).
        // WHEN / THEN – the method must throw UnsupportedOperationException
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.retainAll(input), "retainAll should throw UnsupportedOperationException for: " + description);
        assertEquals("Cannot modify singleton set", ex.getMessage(), "Exception message must be exactly as defined in the contract");
    }
}