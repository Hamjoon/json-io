package com.cedarsoftware.io.util;

import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.io.Serializable;
import java.util.AbstractList;

// @ExtendWith(MockitoExtension.class)
// class SingletonListIteratorTest extends AbstractList<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * The single element (may be {@code null}).
     */
//     private T element;

    /**
     * {@code true} if the list has been initialised (even with a {@code null} element).
     */
    private boolean initialized;

    /**
     * Helper class for parameterized test arguments.
     */
    private static final class ArgumentsHolder {

        final SingletonList<String> list;

        final boolean expectedHasNextBefore;

        final String expectedElement;

        final boolean afterConsumeHasNext;

        ArgumentsHolder(SingletonList<String> list, boolean expectedHasNextBefore, String expectedElement, boolean afterConsumeHasNext) {
            this.list = list;
            this.expectedHasNextBefore = expectedHasNextBefore;
            this.expectedElement = expectedElement;
            this.afterConsumeHasNext = afterConsumeHasNext;
        }
    }

    /**
     * ListIterator implementation for the singleton list.
     * It correctly handles the three states:
     * <ul>
     *   <li>cursor == 0 – positioned before the element</li>
     *   <li>cursor == 1 – positioned after the element</li>
     *   <li>empty list – cursor is always 0 but {@code hasElement()} is false</li>
     * </ul>
     */
//     private class SingletonIterator implements ListIterator<T> {

        /**
         * 0 = before element, 1 = after element
         */
        private int cursor;

        /**
         * Index of the element returned by the last call to {@code next()} or {@code previous()},
         * or -1 if neither has been called (or after a call to {@code set}).
         */
        private int lastReturned = -1;

        SingletonIterator(int startIndex) {
            // startIndex is already validated by listIterator(int)
            this.cursor = startIndex;
        }

        @Override
        public boolean hasNext() {
            return hasElement() && cursor == 0;
        }

//         @Override
//         public T next() {
//             if (!hasNext()) {
//                 throw new NoSuchElementException();
//             }
//             lastReturned = cursor;
//             // move after the element
//             cursor = 1;
//             return element;
//         }

        @Override
        public boolean hasPrevious() {
            return hasElement() && cursor == 1;
        }

//         @Override
//         public T previous() {
//             if (!hasPrevious()) {
//                 throw new NoSuchElementException();
//             }
//             // which is 0
//             lastReturned = cursor - 1;
//             // move before the element
//             cursor = 0;
//             return element;
//         }

        @Override
        public int nextIndex() {
            // For an empty list the specification says nextIndex() must be 0.
            return hasElement() ? cursor : 0;
        }

        @Override
        public int previousIndex() {
            // For an empty list the specification says previousIndex() must be -1.
            return hasElement() ? cursor - 1 : -1;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("remove() is not supported by SingletonList");
        }

//         @Override
//         public void set(T e) {
//             if (lastReturned == -1) {
//                 throw new IllegalStateException("set() may only be called after next() or previous()");
//             }
//             // The element is always at index 0, regardless of direction.
//             SingletonList.this.element = e;
//             // The list stays initialised.
//             SingletonList.this.initialized = true;
//         }

//         @Override
//         public void add(T e) {
//             throw new UnsupportedOperationException("add() is not supported by SingletonList");
//         }
    }

//     private static Stream<ArgumentsHolder> basicIteratorProvider() {
//         return Stream.of(new ArgumentsHolder(new SingletonList<>("alpha"), true, "alpha", false), new ArgumentsHolder(new SingletonList<>("beta"), true, "beta", false), new ArgumentsHolder(new SingletonList<>(null), true, null, false));
//     }

//     private static Stream<SingletonList<String>> unsupportedOperationProvider() {
//         return Stream.of(new SingletonList<>("gamma"), new SingletonList<>("delta"));
//     }

    /**
     * Returns {@code true} if the list currently holds an element (including {@code null}).
     */
    private boolean hasElement() {
        return initialized;
    }

//     @Test
//     void iteratorOnUninitializedListBehavesLikeEmptyListIterator() {
//         // GIVEN an empty SingletonList (no element has been set)
//         SingletonList<String> list = new SingletonList<>();
//         // WHEN we obtain an iterator
//         Iterator<String> it = list.iterator();
//         // THEN it should be a ListIterator with the same behaviour as an empty list iterator
//         assertTrue(it instanceof ListIterator, "iterator() should return a ListIterator");
//         ListIterator<String> lit = (ListIterator<String>) it;
//         assertFalse(lit.hasNext(), "hasNext should be false for empty list");
//         assertFalse(lit.hasPrevious(), "hasPrevious should be false for empty list");
//         assertEquals(0, lit.nextIndex(), "nextIndex should be 0 for empty list");
//         assertEquals(-1, lit.previousIndex(), "previousIndex should be -1 for empty list");
//         assertThrows(NoSuchElementException.class, lit::next, "next() on empty iterator must throw");
//         assertThrows(NoSuchElementException.class, lit::previous, "previous() on empty iterator must throw");
//         assertThrows(IllegalStateException.class, () -> lit.set("x"), "set() without a preceding next/previous must throw");
//         assertThrows(UnsupportedOperationException.class, lit::remove, "remove() is unsupported");
//         assertThrows(UnsupportedOperationException.class, () -> lit.add("y"), "add() is unsupported");
//     }

//     @Test
//     void iteratorOnInitializedListIteratesSingleElement() {
//         // GIVEN a SingletonList containing a single element
//         SingletonList<String> list = new SingletonList<>("foo");
//         // WHEN we obtain an iterator
//         Iterator<String> it = list.iterator();
//         // THEN it should iterate over that single element
//         assertTrue(it instanceof ListIterator, "iterator() should return a ListIterator");
//         ListIterator<String> lit = (ListIterator<String>) it;
//         // first element
//         assertTrue(lit.hasNext(), "hasNext should be true before the element is consumed");
//         assertEquals("foo", lit.next(), "next() should return the stored element");
//         assertFalse(lit.hasNext(), "hasNext should be false after the element is consumed");
//         assertTrue(lit.hasPrevious(), "hasPrevious should be true after moving forward");
//         // back to the element
//         assertEquals("foo", lit.previous(), "previous() should return the same element");
//         assertTrue(lit.hasNext(), "hasNext should be true after moving back");
//         // index checks
//         assertEquals(0, lit.nextIndex(), "nextIndex should be 0 when positioned before the element");
//         assertEquals(-1, lit.previousIndex(), "previousIndex should be -1 when positioned before the element");
//         // unsupported operations
//         assertThrows(UnsupportedOperationException.class, lit::remove, "remove() is unsupported");
//         assertThrows(UnsupportedOperationException.class, () -> lit.add("bar"), "add() is unsupported");
//         // set() is allowed only after a next/previous call; we have just called previous()
//         lit.set("baz");
//         assertEquals("baz", list.get(0), "set() via iterator should replace the stored element");
//     }

//     @Test
//     void iteratorRemoveIsUnsupportedEvenAfterNext() {
//         // GIVEN a populated SingletonList
//         SingletonList<Integer> list = new SingletonList<>(42);
//         Iterator<Integer> it = list.iterator();
//         // WHEN we advance the iterator
//         assertTrue(it.hasNext());
//         it.next();
//         // THEN remove must still be unsupported
//         assertThrows(UnsupportedOperationException.class, () -> ((ListIterator<Integer>) it).remove(), "remove() must remain unsupported after a successful next()");
//     }

//     @ParameterizedTest(name = "[{index}] iterator basic with element={1}")
//     @MethodSource("basicIteratorProvider")
//     void iteratorBasicFunctionality(ArgumentsHolder holder) {
//         // GIVEN a SingletonList as described in the holder
//         SingletonList<String> list = holder.list;
//         // WHEN we obtain an iterator
//         Iterator<String> it = list.iterator();
//         // THEN the iterator should behave according to expectations
//         assertTrue(it.hasNext(), "hasNext() should be true before consuming the element");
//         assertEquals(holder.expectedElement, it.next(), "next() should return the stored element");
//         assertEquals(holder.afterConsumeHasNext, it.hasNext(), "hasNext() after element consumption must match expectation");
//     }

//     @Test
//     void iteratorNextAfterExhaustionThrows() {
//         // GIVEN a list with a single element
//         SingletonList<String> list = new SingletonList<>("beta");
//         Iterator<String> it = list.iterator();
//         // consume the only element
//         assertTrue(it.hasNext());
//         it.next();
//         // THEN calling next() again must throw NoSuchElementException
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() after the sole element has been consumed must throw");
//     }

//     @ParameterizedTest
//     @MethodSource("unsupportedOperationProvider")
//     void iteratorUnsupportedOperations(SingletonList<String> list) {
//         Iterator<String> it = list.iterator();
//         ListIterator<String> lit = (ListIterator<String>) it;
//         // remove must be unsupported
//         assertThrows(UnsupportedOperationException.class, lit::remove, "remove() must throw UnsupportedOperationException");
//         // add must be unsupported
//         assertThrows(UnsupportedOperationException.class, () -> lit.add("newElement"), "add() must throw UnsupportedOperationException");
//         // set without prior navigation should throw IllegalStateException
//         assertThrows(IllegalStateException.class, () -> lit.set("x"), "set() without a preceding next/previous must throw IllegalStateException");
//     }

//     @Test
//     void listIteratorStartIndexZeroBehavesLikeIterator() {
//         SingletonList<String> list = new SingletonList<>("epsilon");
//         ListIterator<String> it = list.listIterator(0);
//         assertTrue(it.hasNext());
//         assertEquals("epsilon", it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void listIteratorStartIndexOneIsAfterLastElement() {
//         SingletonList<String> list = new SingletonList<>("zeta");
//         ListIterator<String> it = list.listIterator(1);
//         assertFalse(it.hasNext(), "hasNext() should be false when start index equals size");
//         assertThrows(NoSuchElementException.class, it::next, "next() must throw when iterator is positioned after the last element");
//     }

//     @Test
//     void listIteratorStartIndexNegativeThrows() {
//         SingletonList<String> list = new SingletonList<>("eta");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(-1), "listIterator(-1) must throw IndexOutOfBoundsException");
//     }

//     @Test
//     void listIteratorStartIndexTooLargeThrows() {
//         SingletonList<String> list = new SingletonList<>("theta");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(2), "listIterator(2) must throw IndexOutOfBoundsException for size 1");
//     }

//     @Test
//     void iteratorHasNextIsIdempotent() {
//         SingletonList<String> list = new SingletonList<>("omega");
//         ListIterator<String> it = (ListIterator<String>) list.iterator();
//         // multiple calls before next() must all return true
//         assertTrue(it.hasNext());
//         assertTrue(it.hasNext());
//         assertTrue(it.hasNext());
//         // after consuming the element, repeated hasNext() must stay false
//         it.next();
//         assertFalse(it.hasNext());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void iteratorNextCalledTwiceThrowsSecondTime() {
//         SingletonList<String> list = new SingletonList<>("phi");
//         Iterator<String> it = list.iterator();
//         assertEquals("phi", it.next());
//         assertThrows(NoSuchElementException.class, it::next, "Second call to next() on a singleton iterator must throw");
//     }

//     @Test
//     void iteratorRemoveBeforeNextThrows() {
//         SingletonList<String> list = new SingletonList<>(null);
//         ListIterator<String> it = (ListIterator<String>) list.iterator();
//         assertThrows(UnsupportedOperationException.class, it::remove, "remove() before any navigation must throw UnsupportedOperationException");
//     }

//     @Override
//     public T get(int index) {
//         if (!hasElement() || index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
//         }
//         return element;
//     }

//     @Override
//     public T set(int index, T element) {
//         if (!hasElement() || index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
//         }
//         T old = this.element;
//         this.element = element;
//         return old;
//     }

    @Override
    public int size() {
        return hasElement() ? 1 : 0;
    }

//     @Override
//     public Iterator<T> iterator() {
//         // The iterator must be a ListIterator, as required by the tests.
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         int sz = size();
//         if (index < 0 || index > sz) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + sz);
//         }
//         return new SingletonIterator(index);
//     }
}