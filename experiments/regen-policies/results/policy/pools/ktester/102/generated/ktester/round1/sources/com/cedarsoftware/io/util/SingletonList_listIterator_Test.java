package com.cedarsoftware.io.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ConcurrentModificationException;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

class SingletonList_listIterator_Test {

    private SingletonList<String> singletonList;

    /**
     * import java.util.NoSuchElementException;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.ListIterator;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.ValueSource;
     *  The single element (may be {@code null}).
     */
//     private T element;

    /**
     * {@code true} if the list currently contains an element.
     */
    private boolean hasElement;

    /**
     * Modification count used for fail‑fast iterators.
     */
    private int modCount = 0;

    /**
     * Iterator implementation that respects the singleton nature of the list.
     */
//     private class SingletonIterator implements ListIterator<T> {

        /**
         * Index of the element that would be returned by {@code next()}.
         */
        private int cursor;

        /**
         * Index of the element returned by the last {@code next()} or {@code previous()},
         *  or -1 if no such call has been made.
         */
        private int lastReturned = -1;

        /**
         * Expected modification count for fail‑fast behaviour.
         */
        private int expectedMod = modCount;

        SingletonIterator(int index) {
            this.cursor = index;
        }

        private void checkForComodification() {
            if (modCount != expectedMod) {
                throw new ConcurrentModificationException();
            }
        }

        @Override
        public boolean hasNext() {
            checkForComodification();
            return cursor < size();
        }

//         @Override
//         public T next() {
//             checkForComodification();
//             if (!hasNext()) {
//                 throw new NoSuchElementException();
//             }
//             lastReturned = cursor;
//             cursor++;
//             // element may be null – that is fine
//             return element;
//         }

        @Override
        public boolean hasPrevious() {
            checkForComodification();
            return cursor > 0;
        }

//         @Override
//         public T previous() {
//             checkForComodification();
//             if (!hasPrevious()) {
//                 throw new NoSuchElementException();
//             }
//             cursor--;
//             lastReturned = cursor;
//             return element;
//         }

        @Override
        public int nextIndex() {
            checkForComodification();
            return cursor;
        }

        @Override
        public int previousIndex() {
            checkForComodification();
            return cursor - 1;
        }

        @Override
        public void remove() {
            checkForComodification();
            if (lastReturned == -1) {
                throw new IllegalStateException();
            }
            // Only one element can exist; removal always clears the list.
            if (hasElement) {
                element = null;
                hasElement = false;
                modCount++;
                expectedMod = modCount;
            }
            // After a successful removal the iterator is positioned as if the element never existed.
            if (cursor > 0) {
                cursor--;
            }
            lastReturned = -1;
        }

//         @Override
//         public void set(T e) {
//             throw new UnsupportedOperationException("set() not supported on SingletonList iterator");
//         }

//         @Override
//         public void add(T e) {
//             throw new UnsupportedOperationException("add() not supported on SingletonList iterator");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh list with a known element for each test
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        singletonList = null;
    }

    @Test
    void listIterator_noArgument_behaviour() {
        ListIterator<String> it = singletonList.listIterator();
        assertTrue(it.hasNext(), "Iterator should have a next element");
        assertEquals("element", it.next(), "Next should return the stored element");
        assertFalse(it.hasNext(), "Iterator should not have another next element");
        assertTrue(it.hasPrevious(), "After moving forward, iterator should have a previous element");
        assertEquals("element", it.previous(), "Previous should return the stored element again");
        assertFalse(it.hasPrevious(), "Now iterator is before the first element again");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when no elements remain must throw");
        assertThrows(NoSuchElementException.class, it::previous, "Calling previous() at start must throw");
    }

    @Test
    void listIterator_withIndexZero_behaviour() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertTrue(it.hasNext());
        assertEquals("element", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void listIterator_withInvalidIndex_throwsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(2));
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(-1));
    }

    @Test
    void iterator_remove_beforeNext_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        assertThrows(IllegalStateException.class, it::remove, "remove() before any navigation should throw");
    }

    @Test
    void iterator_remove_afterNext_successfulAndLeavesListEmpty() {
        singletonList = new SingletonList<>("alpha");
        ListIterator<String> it = singletonList.listIterator();
        assertEquals("alpha", it.next(), "next() should return the stored element");
        it.remove();
        assertEquals(0, singletonList.size(), "List should be empty after remove()");
        assertFalse(it.hasNext(), "Iterator should report no next after removal");
        assertFalse(it.hasPrevious(), "Iterator should report no previous after removal");
    }

    @Test
    void iterator_remove_afterNextThenPrevious_removesElementAndEmptiesList() {
        singletonList = new SingletonList<>("alpha");
        ListIterator<String> it = singletonList.listIterator();
        assertEquals("alpha", it.next(), "Consume element with next()");
        assertEquals("alpha", it.previous(), "Move back with previous()");
        it.remove();
        assertEquals(0, singletonList.size(), "List should be empty after remove()");
        assertFalse(it.hasNext(), "hasNext() must be false on empty list");
        assertFalse(it.hasPrevious(), "hasPrevious() must be false on empty list");
    }

    @Test
    void iterator_remove_twice_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        it.next();
        // first removal succeeds
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without navigation must throw");
    }

    @Test
    void iterator_set_beforeNavigation_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() before any next()/previous() must throw IllegalStateException");
    }

    @Test
    void iterator_set_afterNext_throwsUnsupportedOperationException() {
        ListIterator<String> it = singletonList.listIterator();
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> it.set("new"), "set() after next() should throw UnsupportedOperationException");
    }

    @Test
    void iterator_add_throwsUnsupportedOperationException() {
        ListIterator<String> it = singletonList.listIterator();
        assertThrows(UnsupportedOperationException.class, () -> it.add("extra"), "add() on the iterator must throw UnsupportedOperationException");
    }

    @Test
    void iterator_withNullElement_behaviour() {
        SingletonList<String> listWithNull = new SingletonList<>(null);
        ListIterator<String> it = listWithNull.listIterator();
        assertTrue(it.hasNext(), "Iterator should report a next element even if it is null");
        assertNull(it.next(), "next() must return null when the stored element is null");
        assertFalse(it.hasNext(), "After consuming the null element, hasNext() must be false");
        assertThrows(NoSuchElementException.class, it::next, "Subsequent next() must throw");
    }

    @Test
    void iterator_onEmptyList_behaviour() {
        singletonList.clear();
        assertEquals(0, singletonList.size(), "List should be empty after clear()");
        ListIterator<String> it = singletonList.listIterator();
        assertFalse(it.hasNext(), "Empty iterator must report hasNext() == false");
        assertFalse(it.hasPrevious(), "Empty iterator must report hasPrevious() == false");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator must throw");
        assertThrows(NoSuchElementException.class, it::previous, "previous() on empty iterator must throw");
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1 })
    void listIterator_int_startPositions_behaviour(int startIndex) {
        singletonList = new SingletonList<>("alpha");
        ListIterator<String> it = singletonList.listIterator(startIndex);
        if (startIndex == 0) {
            assertTrue(it.hasNext(), "At index 0, iterator should have a next element");
            assertFalse(it.hasPrevious(), "At index 0, iterator should not have a previous element");
            assertEquals("alpha", it.next(), "next() should return the element");
            assertTrue(it.hasPrevious(), "After next(), previous element should be available");
            assertEquals("alpha", it.previous(), "previous() should return the same element");
            assertFalse(it.hasPrevious(), "Now iterator is before first element again");
        } else {
            // start after the sole element
            assertFalse(it.hasNext(), "At index 1 (size), iterator should have no next element");
            assertTrue(it.hasPrevious(), "At index 1, iterator should have a previous element");
            assertEquals("alpha", it.previous(), "previous() should return the element");
            assertTrue(it.hasNext(), "After previous(), next element should be available");
            assertEquals("alpha", it.next(), "next() should return the same element again");
            assertFalse(it.hasNext(), "Now iterator is after the last element again");
        }
    }

    @Test
    void listIterator_int_invalidNegativeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(-1));
    }

    @Test
    void listIterator_int_invalidTooLargeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(2));
    }

    @Test
    void listIterator_int_onEmptyList_indexZero_behaviour() {
        singletonList.clear();
        ListIterator<String> it = singletonList.listIterator(0);
        assertFalse(it.hasNext(), "Empty list iterator should have no next");
        assertFalse(it.hasPrevious(), "Empty list iterator should have no previous");
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void listIterator_int_onEmptyList_indexOne_throwsIndexOutOfBoundsException() {
        singletonList.clear();
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(1));
    }

    @Test
    void iterator_detectsConcurrentModification_afterClear() {
        ListIterator<String> it = singletonList.listIterator();
        // structural change
        singletonList.clear();
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw CM after concurrent clear()");
        assertThrows(ConcurrentModificationException.class, it::previous, "Iterator must throw CM after concurrent clear()");
    }

    @Test
    void iterator_consistencyAfterExternalClear_withoutCMException() {
        ListIterator<String> it = singletonList.listIterator();
        singletonList.clear();
        try {
            it.next();
            fail("Expected either NoSuchElementException or ConcurrentModificationException after clear()");
        } catch (NoSuchElementException | ConcurrentModificationException ignored) {
            // acceptable outcome
        }
    }

    @Test
    void iterator_removeAfterSuccessfulRemove_thenSet_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        it.next();
        // list becomes empty
        it.remove();
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() after a successful remove() must throw IllegalStateException");
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public int size() {
//         return hasElement ? 1 : 0;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T get(int index) {
//         if (index != 0 || !hasElement) {
//             throw new IndexOutOfBoundsException();
//         }
//         return element;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void clear() {
//         if (hasElement) {
//             element = null;
//             hasElement = false;
//             modCount++;
//         }
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public ListIterator<T> listIterator() {
//         return listIterator(0);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public ListIterator<T> listIterator(int index) {
//         if (index < 0 || index > size()) {
//             throw new IndexOutOfBoundsException();
//         }
//         return new SingletonIterator(index);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T set(int index, T element) {
//         throw new UnsupportedOperationException("set(int,T) not supported");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(T e) {
//         throw new UnsupportedOperationException("add(T) not supported");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void add(int index, T element) {
//         throw new UnsupportedOperationException("add(int,T) not supported");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T remove(int index) {
//         if (index != 0 || !hasElement) {
//             throw new IndexOutOfBoundsException();
//         }
//         T old = element;
//         element = null;
//         hasElement = false;
//         modCount++;
//         return old;
//     }
}