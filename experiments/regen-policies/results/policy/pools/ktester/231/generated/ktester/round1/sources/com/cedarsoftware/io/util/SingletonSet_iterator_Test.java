package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonSet_iterator_Test {

    /**
     * Set that contains a single element – used for the “non‑empty” scenarios.
     */
    private SingletonSet<String> nonEmptySet;

    /**
     * Set that contains no element – used for the “empty” scenarios.
     */
    private SingletonSet<String> emptySet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        nonEmptySet = new SingletonSet<>("alpha");
        emptySet = new SingletonSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no accidental state leaks between tests.
        nonEmptySet = null;
        emptySet = null;
    }

    /**
     * Provides the test data for the {@code iteratorEmptySet} group.
     *
     * <p>The JSON description states that a newly created {@code SingletonSet}
     * has no element; its iterator should report {@code hasNext()==false}
     * and {@code next()} must throw {@link NoSuchElementException}.</p>
     */
    private static Stream<SingletonSet<?>> emptySetProvider() {
        return Stream.of(new SingletonSet<>());
    }

    /**
     * Provides the test data for the {@code iteratorNextAfterElementConsumed} group.
     *
     * <p>The JSON description: after retrieving the sole element, a second
     * call to {@code next()} must throw {@link NoSuchElementException}.</p>
     */
    private static Stream<SingletonSet<String>> nonEmptySetProvider() {
        return Stream.of(new SingletonSet<>("beta"));
    }

    @Test
    @DisplayName("Iterator on an empty SingletonSet reports no elements")
    void iteratorOnEmptySet() {
        Iterator<String> it = emptySet.iterator();
        assertFalse(it.hasNext(), "Empty set iterator should report hasNext == false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    @DisplayName("Iterator on a non‑empty SingletonSet yields the single element exactly once")
    void iteratorOnNonEmptySet() {
        Iterator<String> it = nonEmptySet.iterator();
        assertTrue(it.hasNext(), "Iterator should have a next element before first call to next()");
        assertEquals("alpha", it.next(), "The element returned must be the one stored in the set");
        assertFalse(it.hasNext(), "After the single element is consumed, hasNext() must be false");
        assertThrows(NoSuchElementException.class, it::next, "A second call to next() must throw NoSuchElementException");
    }

    @Test
    @DisplayName("Multiple iterators from the same SingletonSet are independent")
    void multipleIteratorsAreIndependent() {
        // First iterator consumes the element.
        Iterator<String> first = nonEmptySet.iterator();
        assertTrue(first.hasNext());
        assertEquals("alpha", first.next());
        assertFalse(first.hasNext());
        // A second iterator should start over, still seeing the element.
        Iterator<String> second = nonEmptySet.iterator();
        assertTrue(second.hasNext(), "A fresh iterator must see the element again");
        assertEquals("alpha", second.next(), "Second iterator must return the same element");
        assertFalse(second.hasNext());
    }

    @Test
    @DisplayName("Calling iterator() repeatedly on an empty set always returns a fresh iterator")
    void repeatedIteratorsOnEmptySet() {
        for (int i = 0; i < 3; i++) {
            Iterator<String> it = emptySet.iterator();
            assertFalse(it.hasNext(), "Iteration " + i + " should report no elements");
            assertThrows(NoSuchElementException.class, it::next, "Iteration " + i + " must throw when next() is invoked");
        }
    }

    @Test
    @DisplayName("Calling iterator() repeatedly on a non‑empty set always returns a fresh iterator")
    void repeatedIteratorsOnNonEmptySet() {
        for (int i = 0; i < 3; i++) {
            Iterator<String> it = nonEmptySet.iterator();
            assertTrue(it.hasNext(), "Iteration " + i + " should initially have a next element");
            assertEquals("alpha", it.next(), "Iteration " + i + " must return the stored element");
            assertFalse(it.hasNext(), "Iteration " + i + " must be exhausted after one next()");
        }
    }

    @ParameterizedTest(name = "[{index}] iterator on empty set")
    @MethodSource("emptySetProvider")
    @DisplayName("JSON‑driven: iterator on an empty set")
    void iteratorEmptySet_Scenario(SingletonSet<?> set) {
        Iterator<?> it = set.iterator();
        // Expected behaviour derived from JSON: hasNext false, next throws.
        assertFalse(it.hasNext(), "Iterator on an empty SingletonSet must report hasNext == false");
        assertThrows(NoSuchElementException.class, it::next, "Iterator.next() on an empty SingletonSet must throw NoSuchElementException");
    }

    @ParameterizedTest(name = "[{index}] iterator next after element consumed")
    @MethodSource("nonEmptySetProvider")
    @DisplayName("JSON‑driven: second next() after element consumed")
    void iteratorNextAfterElementConsumed_Scenario(SingletonSet<String> set) {
        Iterator<String> it = set.iterator();
        // First call should succeed.
        assertTrue(it.hasNext(), "First hasNext() must be true for a non‑empty set");
        assertEquals("beta", it.next(), "First next() must return the stored element");
        // After the element is consumed, iterator must be exhausted.
        assertFalse(it.hasNext(), "hasNext() must be false after the single element is consumed");
        // Second call to next() must throw.
        assertThrows(NoSuchElementException.class, it::next, "Second call to next() after element consumption must throw NoSuchElementException");
    }
}
