package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class SingletonList_iterator_Test {

    /**
     * Instance containing a non‑null element.
     */
    private SingletonList<String> singletonWithElement;

    /**
     * Instance created with the default constructor – represents an “empty” singleton.
     */
    private SingletonList<String> emptySingleton;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the objects that will be used by each test.
        singletonWithElement = new SingletonList<>("single");
        emptySingleton = new SingletonList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent.
        singletonWithElement = null;
        emptySingleton = null;
    }

    @Test
    void iteratorReturnsAListIterator() {
        Iterator<String> it = singletonWithElement.iterator();
        assertNotNull(it, "iterator() should not return null");
        assertTrue(it instanceof ListIterator, "iterator() should be a ListIterator");
    }

    @Test
    void iteratorIteratesOverTheSingleElement() {
        Iterator<String> it = singletonWithElement.iterator();
        // The iterator must report that an element is present.
        assertTrue(it.hasNext(), "Iterator should have a next element");
        // The element returned must be the one supplied to the constructor.
        assertEquals("single", it.next(), "Iterator should return the stored element");
        // After the single element, the iterator must be exhausted.
        assertFalse(it.hasNext(), "Iterator should have no further elements");
        // Calling next() when exhausted must throw NoSuchElementException.
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator should throw NoSuchElementException");
    }

    @Test
    void iteratorOnEmptySingletonHasNoElements() {
        Iterator<String> it = emptySingleton.iterator();
        // An empty singleton must report no elements.
        assertFalse(it.hasNext(), "Iterator of an empty SingletonList should have no next element");
        // next() must immediately throw NoSuchElementException.
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }

    /**
     * Verify that two successive calls to {@code iterator()} return distinct iterator
     * objects, each starting from the beginning of the list.
     */
    @Test
    void iteratorInstancesAreDistinctAndIndependent() {
        Iterator<String> it1 = singletonWithElement.iterator();
        Iterator<String> it2 = singletonWithElement.iterator();
        // The two iterators must be different objects.
        assertNotSame(it1, it2, "Each call to iterator() should return a new iterator instance");
        // Both iterators must start at the first (and only) element.
        assertTrue(it1.hasNext(), "First iterator should have a next element");
        assertTrue(it2.hasNext(), "Second iterator should have a next element");
        assertEquals("single", it1.next(), "First iterator should return the stored element");
        assertEquals("single", it2.next(), "Second iterator should also return the stored element");
        // Both must now be exhausted.
        assertFalse(it1.hasNext(), "First iterator should be exhausted after one element");
        assertFalse(it2.hasNext(), "Second iterator should be exhausted after one element");
    }

    /**
     * Parameterized test that checks iterator behaviour when the stored element is {@code null}.
     *
     * @param element the element to store in the SingletonList; {@code null} is supplied by the test framework.
     */
    @ParameterizedTest(name = "iterator with element [{0}]")
    @NullSource
    @ValueSource(strings = { "nonNull" })
    void iteratorHandlesNullAndNonNullElements(String element) {
        // Build a list that stores the supplied element (may be null).
        SingletonList<String> list = new SingletonList<>(element);
        Iterator<String> it = list.iterator();
        // The iterator must report one element.
        assertTrue(it.hasNext(), "Iterator should have a next element even if the element is null");
        // The element returned must be exactly the stored value (including null).
        assertSame(element, it.next(), "Iterator should return the stored element (null or non‑null)");
        // After the single element the iterator is exhausted.
        assertFalse(it.hasNext(), "Iterator should have no further elements after the stored one");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator must throw NoSuchElementException");
    }

    /**
     * Ensure that a structural modification after obtaining an iterator is detected.
     * The expected behaviour (per the contract of {@link java.util.ListIterator}) is to
     * throw {@link ConcurrentModificationException} on the next call to {@code next()}.
     */
    @Test
    void iteratorDetectsConcurrentModificationAfterClear() {
        // Obtain an iterator before mutating the list.
        Iterator<String> it = singletonWithElement.iterator();
        // Structural modification: clear the list (or add a new element).
        singletonWithElement.clear();
        // The iterator should now detect the modification.
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw ConcurrentModificationException after the list is structurally modified");
    }

    /**
     * Another variant of concurrent‑modification detection using {@code add()}.
     */
    @Test
    void iteratorDetectsConcurrentModificationAfterAdd() {
        Iterator<String> it = singletonWithElement.iterator();
        // Add a new element – this changes the internal size/modCount.
        singletonWithElement.add("another");
        // Expect CME on next().
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw ConcurrentModificationException after an element is added");
    }
}
