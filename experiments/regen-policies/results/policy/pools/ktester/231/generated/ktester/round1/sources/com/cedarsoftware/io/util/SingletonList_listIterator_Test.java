package com.cedarsoftware.io.util;

import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_listIterator_Test {

    private static final long serialVersionUID = 1L;

    /**
     * The single element, may be {@code null}.
     */
//     private final T element;

    /**
     * {@code true} if the list contains an element, {@code false} if it is empty.
     */
    private final boolean hasElement;

//     private class SingletonListIterator implements ListIterator<T> {

        /**
         * Position of the next element to return (0 or 1).
         */
        private int cursor;

        /**
         * Index of the element returned by the last call to {@code next()} or {@code previous()},
         *  or -1 if no such call has been made.
         */
        private int lastReturned = -1;

        SingletonListIterator(int startIndex) {
            this.cursor = startIndex;
        }

        @Override
        public boolean hasNext() {
            return cursor < size();
        }

//         @Override
//         public T next() {
//             if (!hasNext()) {
//                 throw new NoSuchElementException();
//             }
//             lastReturned = cursor;
//             cursor++;
//             // safe because size() == 1 only when hasElement is true
//             return element;
//         }

        @Override
        public boolean hasPrevious() {
            return cursor > 0;
        }

//         @Override
//         public T previous() {
//             if (!hasPrevious()) {
//                 throw new NoSuchElementException();
//             }
//             cursor--;
//             lastReturned = cursor;
//             return element;
//         }

        @Override
        public int nextIndex() {
            return cursor;
        }

        @Override
        public int previousIndex() {
            return cursor - 1;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("remove() is not supported");
        }

//         @Override
//         public void set(T e) {
//             // If no element has been returned yet, the contract requires IllegalStateException.
//             if (lastReturned == -1) {
//                 throw new IllegalStateException("set() cannot be called before next() or previous()");
//             }
//             // The list is immutable – after a successful navigation we still reject the operation.
//             throw new UnsupportedOperationException("set() is not supported on immutable SingletonList");
//         }

//         @Override
//         public void add(T e) {
//             throw new UnsupportedOperationException("add() is not supported");
//         }
    }

    /* ------------------------------------------------------------
     *  Group: listIterator with invalid indices (negative / > size)
     * ------------------------------------------------------------ */
    static Stream<Integer> invalidIndicesProvider() {
        // -1 (negative) and 2 (> size of a singleton list)
        return Stream.of(-1, 2);
    }

    @Test
    void testListIteratorUninitialized() {
        // GIVEN an empty SingletonList (no element set)
        SingletonList<String> list = new SingletonList<>();
        // WHEN we obtain a list iterator at the default position
        ListIterator<String> it = list.listIterator();
        // THEN the iterator reports no elements and behaves correctly
        assertFalse(it.hasNext(), "Iterator should have no next element");
        assertFalse(it.hasPrevious(), "Iterator should have no previous element");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1");
        assertThrows(NoSuchElementException.class, it::next, "next() should throw");
        assertThrows(NoSuchElementException.class, it::previous, "previous() should throw");
        assertThrows(IllegalStateException.class, () -> it.set("x"), "set() without a next/previous should throw");
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() is unsupported");
        assertThrows(UnsupportedOperationException.class, () -> it.add("y"), "add() is unsupported");
    }

    @Test
    void testListIteratorInitialized() {
        // GIVEN a SingletonList that already contains an element
        SingletonList<String> list = new SingletonList<>("foo");
        // WHEN we obtain a list iterator at the start of the list
        ListIterator<String> it = list.listIterator();
        // THEN iterator can traverse forward and backward exactly once
        assertTrue(it.hasNext(), "Iterator should have a next element");
        assertEquals("foo", it.next(), "next() should return the stored element");
        assertFalse(it.hasNext(), "After consuming the element, hasNext() should be false");
        assertTrue(it.hasPrevious(), "hasPrevious() should be true after moving forward");
        assertEquals("foo", it.previous(), "previous() should return the same element");
        assertTrue(it.hasNext(), "After moving back, hasNext() should be true again");
        // index checks
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 at start");
        // move to the end again
        it.next();
        assertEquals(1, it.nextIndex(), "nextIndex should be 1 after the element");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0 after the element");
        // mutation attempts
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() is unsupported");
        assertThrows(UnsupportedOperationException.class, () -> it.add("baz"), "add() is unsupported");
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() without a preceding next/previous should throw");
    }

    @Test
    void testListIteratorWithExplicitIndex() {
        // GIVEN a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("x");
        // WHEN we request an iterator starting at index 1 (i.e., after the element)
        ListIterator<String> it = list.listIterator(1);
        // THEN the iterator reports no forward element but a previous one
        assertFalse(it.hasNext(), "hasNext() should be false at the end of the list");
        assertTrue(it.hasPrevious(), "hasPrevious() should be true at the end of the list");
        assertEquals("x", it.previous(), "previous() should return the stored element");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 after moving back");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 after moving back to start");
    }

    @Test
    void testListIteratorInvalidIndices() {
        // GIVEN a non‑empty SingletonList
        SingletonList<String> list = new SingletonList<>("x");
        // THEN requesting an iterator with an out‑of‑range index throws
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(2));
        // AND the same holds for an empty list
        SingletonList<String> empty = new SingletonList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> empty.listIterator(1));
    }

    @Test
    void testIteratorMethodDelegatesToListIterator() {
        // GIVEN a populated SingletonList
        SingletonList<String> list = new SingletonList<>("alpha");
        // WHEN we call iterator()
        var it = list.iterator();
        // THEN the returned iterator behaves like listIterator()
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        assertFalse(it.hasNext());
    }

    /* ------------------------------------------------------------
     *  Group: listIterator default start (no index argument)
     * ------------------------------------------------------------ */
    @Test
    void testListIteratorDefaultStart() {
        // GIVEN a SingletonList that already contains an element
        SingletonList<String> list = new SingletonList<>("alpha");
        // WHEN we obtain a list iterator at the default position (index 0)
        ListIterator<String> it = list.listIterator();
        // THEN initial state is as expected
        assertTrue(it.hasNext(), "Initial hasNext() should be true");
        assertFalse(it.hasPrevious(), "Initial hasPrevious() should be false");
        assertEquals(0, it.nextIndex(), "Initial nextIndex should be 0");
        assertEquals(-1, it.previousIndex(), "Initial previousIndex should be -1");
        // AND next() returns the sole element
        assertEquals("alpha", it.next(), "next() should return the stored element");
        // AFTER consuming the element
        assertFalse(it.hasNext(), "hasNext() should be false after the only element");
        assertTrue(it.hasPrevious(), "hasPrevious() should be true after moving forward");
        assertEquals(1, it.nextIndex(), "nextIndex should be 1 after the element");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0 after the element");
        // next() now throws NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next, "next() at end should throw");
        // previous() returns the element again
        assertEquals("alpha", it.previous(), "previous() should return the element");
        // iterator state after moving back to start
        assertTrue(it.hasNext(), "hasNext() should be true after moving back");
        assertFalse(it.hasPrevious(), "hasPrevious() should be false at start");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 after moving back");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 after moving back");
        // mutation attempts – all must be unsupported
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must be unsupported");
        assertThrows(UnsupportedOperationException.class, () -> it.add("new"), "add() must be unsupported");
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() without a preceding next/previous must throw");
    }

    /* ------------------------------------------------------------
     *  Group: listIterator with explicit start index 0
     * ------------------------------------------------------------ */
    @Test
    void testListIteratorExplicitIndexZero() {
        // GIVEN a populated SingletonList
        SingletonList<String> list = new SingletonList<>("beta");
        // WHEN we request an iterator at index 0
        ListIterator<String> it = list.listIterator(0);
        // THEN behavior mirrors the no‑arg version
        assertTrue(it.hasNext(), "hasNext() should be true at index 0");
        assertFalse(it.hasPrevious(), "hasPrevious() should be false at index 0");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 at index 0");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 at index 0");
        // Advance once
        assertEquals("beta", it.next(), "next() should return the element");
        assertFalse(it.hasNext(), "hasNext() should be false after consuming the element");
        assertTrue(it.hasPrevious(), "hasPrevious() should be true after consumption");
        assertEquals(1, it.nextIndex(), "nextIndex should be 1 after the element");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0 after the element");
    }

    /* ------------------------------------------------------------
     *  Group: listIterator with end index 1 (position after the only element)
     * ------------------------------------------------------------ */
    @Test
    void testListIteratorExplicitIndexOne() {
        // GIVEN a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("gamma");
        // WHEN we request an iterator at index 1 (i.e., after the element)
        ListIterator<String> it = list.listIterator(1);
        // THEN there is no forward element but a previous one
        assertFalse(it.hasNext(), "hasNext() should be false at index 1");
        assertTrue(it.hasPrevious(), "hasPrevious() should be true at index 1");
        assertEquals(1, it.nextIndex(), "nextIndex should be 1 at index 1");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0 at index 1");
        // previous() returns the stored element
        assertEquals("gamma", it.previous(), "previous() should return the element");
        // After moving back to start, another previous() must fail
        assertFalse(it.hasPrevious(), "hasPrevious() should be false after moving to start");
        assertThrows(NoSuchElementException.class, it::previous, "second previous() should throw");
    }

    @Test
    void testListIteratorInvalidIndexOnEmptyList() {
        // Empty list – size is 0, so index 1 is invalid
        SingletonList<String> empty = new SingletonList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> empty.listIterator(1), "listIterator(1) on empty list must throw IndexOutOfBoundsException");
    }

    /* ------------------------------------------------------------
     *  Group: independent iterators
     * ------------------------------------------------------------ */
    @Test
    void testIndependentIteratorsDoNotInterfere() {
        SingletonList<String> list = new SingletonList<>("theta");
        // Obtain two iterators at different positions
        // at start
        ListIterator<String> it1 = list.listIterator();
        // after the element
        ListIterator<String> it2 = list.listIterator(1);
        // Advance the first iterator
        assertEquals("theta", it1.next(), "it1.next() should return the element");
        assertFalse(it1.hasNext(), "it1 should now be at end");
        // The second iterator should remain unchanged (still after the element)
        assertFalse(it2.hasNext(), "it2 should still have no next element");
        assertTrue(it2.hasPrevious(), "it2 should still have a previous element");
        assertEquals("theta", it2.previous(), "it2.previous() should return the element");
    }

    /* ------------------------------------------------------------
     *  Group: iterator mutation operations unsupported
     * ------------------------------------------------------------ */
    @Test
    void testIteratorRemoveUnsupported() {
        SingletonList<String> list = new SingletonList<>("zeta");
        ListIterator<String> it = list.listIterator();
        // remove() must always throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must be unsupported");
    }

    @Test
    void testIteratorSetUnsupported() {
        SingletonList<String> list = new SingletonList<>("eta");
        ListIterator<String> it = list.listIterator();
        // set() without a preceding next/previous should throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() without prior navigation must throw IllegalStateException");
        // After a successful next(), set() should still be unsupported (Immutable list)
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> it.set("new"), "set() on immutable SingletonList must throw UnsupportedOperationException");
    }

    @Test
    void testIteratorAddUnsupported() {
        SingletonList<String> list = new SingletonList<>("theta");
        ListIterator<String> it = list.listIterator();
        // add() must always throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> it.add("new"), "add() must be unsupported");
    }

//     @Override
//     public T get(int index) {
//         if (!hasElement || index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
//         }
//         return element;
//     }

//     @Override
//     public int size() {
//         return hasElement ? 1 : 0;
//     }

    /* -----------------------------------------------------------------
     *  Mutating operations – the list is immutable, so they all fail.
     * ----------------------------------------------------------------- */
//     @Override
//     public T set(int index, T element) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public void add(int index, T element) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public T remove(int index) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public boolean addAll(int index, java.util.Collection<? extends T> c) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

    /* -----------------------------------------------------------------
     *  Iterator / ListIterator implementation
     * ----------------------------------------------------------------- */
//     @Override
//     public ListIterator<T> listIterator() {
//         return new SingletonListIterator(0);
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         int sz = size();
//         if (index < 0 || index > sz) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + sz);
//         }
//         return new SingletonListIterator(index);
//     }

//     @Override
//     public java.util.Iterator<T> iterator() {
//         // The default iterator is just a ListIterator with no‑arg start.
//         return listIterator();
//     }

    /* -----------------------------------------------------------------
     *  The remaining methods from AbstractList have sensible defaults.
     * ----------------------------------------------------------------- */
//     @Override
//     public boolean contains(Object o) {
//         return hasElement && (element == null ? o == null : element.equals(o));
//     }

//     @Override
//     public int indexOf(Object o) {
//         return contains(o) ? 0 : -1;
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         return indexOf(o);
//     }

//     @Override
//     public Object[] toArray() {
//         return hasElement ? new Object[] { element } : new Object[0];
//     }

//     @Override
//     public <E> E[] toArray(E[] a) {
//         if (a.length < size()) {
//             // Create a new array of the required size
//             @SuppressWarnings("unchecked")
//             E[] newArray = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size());
//             a = newArray;
//         }
//         if (hasElement) {
//             a[0] = (E) element;
//         }
//         if (a.length > size()) {
//             a[size()] = null;
//         }
//         return a;
//     }

    @Override
    public String toString() {
        return hasElement ? "[" + element + "]" : "[]";
    }

//     @Override
//     public boolean isEmpty() {
//         return !hasElement;
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof List))
//             return false;
//         List<?> other = (List<?>) o;
//         return other.size() == size() && (size() == 0 || element.equals(other.get(0)));
//     }

//     @Override
//     public int hashCode() {
//         return hasElement ? Collections.singletonList(element).hashCode() : 1;
//     }
}