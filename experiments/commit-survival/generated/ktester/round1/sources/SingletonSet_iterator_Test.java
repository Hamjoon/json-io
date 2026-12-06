package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonSet_iterator_Test {

    private SingletonSet<String> setWithElement;

    private SingletonSet<String> emptySet;

    @BeforeEach
    void setupBeforeEach() {
        setWithElement = new SingletonSet<>("value");
        emptySet = new SingletonSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references for GC
        setWithElement = null;
        emptySet = null;
    }

    @Test
    void iteratorHasNextAndNextWhenElementPresent() {
        Iterator<String> it = setWithElement.iterator();
        // initially hasNext should be true
        assertTrue(it.hasNext(), "Iterator should report hasNext true before consuming the element");
        // next should return the stored element
        String element = it.next();
        assertEquals("value", element, "Iterator should return the element stored in the set");
        // after the single element is consumed, hasNext must be false
        assertFalse(it.hasNext(), "Iterator should report hasNext false after the element is consumed");
        // calling next again must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when no elements remain should throw NoSuchElementException");
    }

    @Test
    void iteratorHasNoElementsWhenSetIsEmpty() {
        Iterator<String> it = emptySet.iterator();
        // For an empty set iterator hasNext must be false immediately
        assertFalse(it.hasNext(), "Iterator of an empty SingletonSet should report hasNext false");
        // next must throw NoSuchElementException without any prior hasNext call
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty SingletonSet iterator should throw NoSuchElementException");
    }

    /**
     * Null element iterator behavior.
     * The set should accept a null element and the iterator must return it.
     */
    @Test
    void iteratorHandlesNullElement() {
        SingletonSet<String> setWithNull = new SingletonSet<>(null);
        Iterator<String> it = setWithNull.iterator();
        assertTrue(it.hasNext(), "Iterator should report hasNext true when the stored element is null");
        assertNull(it.next(), "Iterator should return null as the stored element");
        assertFalse(it.hasNext(), "After returning the null element, hasNext must be false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after the null element is consumed must throw NoSuchElementException");
    }

    /**
     * Non‑null element iterator behavior (already covered by the existing test,
     * but kept here for completeness and documentation).
     */
    @Test
    void iteratorHandlesNonNullElement() {
        SingletonSet<String> set = new SingletonSet<>("foo");
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext(), "Iterator should report hasNext true before consuming the element");
        assertEquals("foo", it.next(), "Iterator should return the added element");
        assertFalse(it.hasNext(), "Iterator should report hasNext false after the element is consumed");
        assertThrows(NoSuchElementException.class, it::next, "Further calls to next() must throw NoSuchElementException");
    }

    /**
     * Iterator independence – two iterators obtained from the same set must
     * operate independently.
     */
    @Test
    void iteratorIndependence() {
        SingletonSet<String> set = new SingletonSet<>("elem");
        Iterator<String> it1 = set.iterator();
        Iterator<String> it2 = set.iterator();
        // Both iterators start with hasNext == true
        assertTrue(it1.hasNext(), "First iterator should initially have next");
        assertTrue(it2.hasNext(), "Second iterator should initially have next");
        // Each iterator returns the element exactly once
        assertEquals("elem", it1.next(), "First iterator should return the element");
        assertEquals("elem", it2.next(), "Second iterator should also return the element");
        // Consumption of one iterator does not affect the other
        assertFalse(it1.hasNext(), "First iterator should be exhausted after one next()");
        assertFalse(it2.hasNext(), "Second iterator should be exhausted after one next()");
    }

    /**
     * The iterator does not support the remove operation.
     */
    @Test
    void iteratorRemoveUnsupported() {
        Iterator<String> it = setWithElement.iterator();
        assertThrows(UnsupportedOperationException.class, it::remove, "Calling remove() on the iterator must throw UnsupportedOperationException");
    }

    /**
     * Iterator captures the state of the set at creation time – modifications
     * after the iterator is obtained must not affect its behaviour.
     */
    @Test
    void iteratorStateImmutabilityAfterAdd() {
        SingletonSet<String> set = new SingletonSet<>("first");
        Iterator<String> it = set.iterator();
        // Replace the stored element after iterator creation
        set.add("second");
        // Iterator should still see the original element
        assertTrue(it.hasNext(), "Iterator should still report hasNext true based on captured state");
        assertEquals("first", it.next(), "Iterator must return the element that was present at creation time");
        assertFalse(it.hasNext(), "Iterator must be exhausted after returning the captured element");
        assertThrows(NoSuchElementException.class, it::next, "Further calls to next() must throw NoSuchElementException");
    }

    /**
     * An iterator created after a clear() operation must reflect the empty state.
     */
    @Test
    void iteratorAfterClearIsEmpty() {
        SingletonSet<String> set = new SingletonSet<>("temp");
        // make the set empty
        set.clear();
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext(), "Iterator created after clear() must report hasNext false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an iterator after clear() must throw NoSuchElementException");
    }

    /**
     * An iterator created before an element is added must not see the new element.
     */
    @Test
    void iteratorDoesNotSeeElementAddedAfterCreation() {
        SingletonSet<String> set = new SingletonSet<>();
        // iterator sees empty set
        Iterator<String> it = set.iterator();
        // Add an element after iterator creation
        set.add("new");
        // Iterator should still behave as if the set were empty
        assertFalse(it.hasNext(), "Iterator should still report hasNext false after post‑creation addition");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() must throw NoSuchElementException because iterator state is immutable");
    }
}
