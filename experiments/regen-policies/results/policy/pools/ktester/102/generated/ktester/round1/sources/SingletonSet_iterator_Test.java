package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonSet_iterator_Test {

    private static Stream<Integer> intElementsProvider() {
        return Stream.of(0, 1, -42, Integer.MAX_VALUE);
    }

    @Test
    void iterator_hasNextAndNext_whenElementPresent() {
        // given: a set that contains the supplied element
        String element = "test";
        SingletonSet<String> set = new SingletonSet<>(element);
        // when: we obtain its iterator
        Iterator<String> iterator = set.iterator();
        // then: first call to hasNext() is true and next() returns the element
        assertTrue(iterator.hasNext(), "Iterator should report hasNext() == true before the element is consumed");
        assertEquals(element, iterator.next(), "Iterator should return the stored element on first next() call");
        // after the element is consumed, hasNext() must be false
        assertFalse(iterator.hasNext(), "Iterator should report hasNext() == false after the element has been consumed");
        // a second call to next() must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() after the element is consumed must throw NoSuchElementException");
    }

    @Test
    void iterator_hasNextFalse_andNextThrows_whenSetIsEmpty() {
        // given: a freshly created set with no element (uses the default constructor)
        SingletonSet<Object> emptySet = new SingletonSet<>();
        // when: we obtain its iterator
        Iterator<Object> iterator = emptySet.iterator();
        // then: iterator reports no elements and next() throws
        assertFalse(iterator.hasNext(), "Iterator should report hasNext() == false for an empty set");
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @ParameterizedTest(name = "iterator over a set containing Integer {0}")
    @MethodSource("intElementsProvider")
    void iterator_hasNextAndNext_whenElementPresent_Integer(Integer element) {
        // given: a set that contains the supplied Integer element
        SingletonSet<Integer> set = new SingletonSet<>(element);
        // when: we obtain its iterator
        Iterator<Integer> iterator = set.iterator();
        // then: same contract as with String elements
        assertTrue(iterator.hasNext(), "Iterator should report hasNext() == true before the element is consumed");
        assertEquals(element, iterator.next(), "Iterator should return the stored Integer element on first next() call");
        assertFalse(iterator.hasNext(), "Iterator should report hasNext() == false after the element has been consumed");
        assertThrows(NoSuchElementException.class, iterator::next, "Calling next() after the element is consumed must throw NoSuchElementException");
    }

    /* --------------------------------------------------------------
     *  Unsupported remove() operation
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "iterator.remove() throws UnsupportedOperationException (empty={0})")
    @CsvSource({ // empty set
    // set with an element
    "true", "false" })
    void iterator_remove_unsupported(boolean empty) {
        // given: either an empty set or a set containing a dummy element
        SingletonSet<String> set = empty ? new SingletonSet<>() : new SingletonSet<>("dummy");
        // when: we obtain its iterator
        Iterator<String> iterator = set.iterator();
        // then: remove() must always throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Iterator.remove() must throw UnsupportedOperationException regardless of set state");
    }
}
