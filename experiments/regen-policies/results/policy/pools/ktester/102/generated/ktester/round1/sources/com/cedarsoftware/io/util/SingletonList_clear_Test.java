package com.cedarsoftware.io.util;

import java.util.List;
import java.util.ListIterator;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import java.util.Iterator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class SingletonList_clear_Test {

    private SingletonList<String> singletonList;

    private static final long serialVersionUID = 1L;

//     private E element;

//     private class SingletonListIterator implements ListIterator<E> {

        /**
         * 0 – before the element, 1 – after the element
         */
        private int cursor;

        /**
         * true if {@code next()} has been called and we are positioned after the element
         */
        private boolean nextCalled = false;

        SingletonListIterator(int start) {
            this.cursor = start;
        }

        @Override
        public boolean hasNext() {
            return cursor == 0;
        }

//         @Override
//         public E next() {
//             if (!hasNext()) {
//                 throw new NoSuchElementException();
//             }
//             nextCalled = true;
//             cursor = 1;
//             return element;
//         }

        @Override
        public boolean hasPrevious() {
            return cursor == 1;
        }

//         @Override
//         public E previous() {
//             if (!hasPrevious()) {
//                 throw new NoSuchElementException();
//             }
//             // moving back resets the “next called” state
//             nextCalled = false;
//             cursor = 0;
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
            if (!nextCalled) {
                // conforms to ListIterator contract
                throw new IllegalStateException();
            }
            // removal is not supported even after a successful next()
            throw new UnsupportedOperationException("Cannot remove items from SingletonList");
        }

//         @Override
//         public void set(E e) {
//             if (!nextCalled) {
//                 throw new IllegalStateException();
//             }
//             SingletonList.this.set(0, e);
//         }

//         @Override
//         public void add(E e) {
//             throw new UnsupportedOperationException("Cannot add items to SingletonList");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element for each test
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        singletonList = null;
    }

    @Test
    @DisplayName("clear() should always throw UnsupportedOperationException")
    void testClearThrowsUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() should throw UnsupportedOperationException for SingletonList");
    }

    @Test
    @DisplayName("clear() throws with the exact message defined in the implementation")
    void testClearThrowsWithExactMessage() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "Expected UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage(), "Exception message must match the implementation");
    }

    @Test
    @DisplayName("size remains 1 after clear() throws")
    void testSizeUnchangedAfterClearException() {
        try {
            singletonList.clear();
            fail("clear() should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        assertEquals(1, singletonList.size(), "Size must remain 1 after clear() throws");
        assertEquals("element", singletonList.get(0), "Stored element must remain unchanged");
    }

    @Test
    @DisplayName("clear() after set(0, newValue) still throws UnsupportedOperationException")
    void testClearAfterSet() {
        singletonList.set(0, "newValue");
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() must still throw after set()");
    }

    @Test
    @DisplayName("clear() on a SingletonList constructed with null element still throws")
    void testClearOnNullElementList() {
        SingletonList<String> nullList = new SingletonList<>(null);
        assertThrows(UnsupportedOperationException.class, () -> nullList.clear(), "clear() must throw even when the stored element is null");
    }

    @Test
    @DisplayName("clear() after iterating with iterator still throws")
    void testClearAfterIterating() {
        // Consume the iterator (no state change expected)
        singletonList.iterator().forEachRemaining(e -> {
            /* no‑op */
        });
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() must still throw after iterator traversal");
    }

    @Test
    @DisplayName("clear() after converting to array still throws")
    void testClearAfterToArray() {
        Object[] arr = singletonList.toArray();
        assertNotNull(arr, "toArray() should not return null");
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() must still throw after toArray()");
    }

    @Test
    @DisplayName("clear() on subList(0,1) view still throws")
    void testClearOnFullSubListView() {
        List<String> view = singletonList.subList(0, 1);
        assertThrows(UnsupportedOperationException.class, view::clear, "clear() on a full subList view must throw");
    }

    @Test
    @DisplayName("clear() on empty subList(0,0) view still throws")
    void testClearOnEmptySubListView() {
        List<String> emptyView = singletonList.subList(0, 0);
        assertTrue(emptyView.isEmpty(), "Sublist should be empty");
        assertThrows(UnsupportedOperationException.class, emptyView::clear, "clear() on an empty subList view must still throw");
    }

    @Test
    @DisplayName("clear() after moving ListIterator cursor with next() still throws")
    void testClearAfterListIteratorNext() {
        ListIterator<String> it = singletonList.listIterator();
        assertTrue(it.hasNext(), "Iterator should have a next element");
        // move cursor
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() must still throw after ListIterator.next()");
    }

    @Test
    @DisplayName("clear() after remove(0) which throws still throws")
    void testClearAfterRemoveMethodThrows() {
        // remove(int) is unsupported and throws; we catch it then call clear()
        assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(0), "remove(0) should throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() must still throw after remove(0) throws");
    }

    @Test
    @DisplayName("clear() after ListIterator.remove() throws IllegalStateException still throws")
    void testClearAfterListIteratorRemoveIllegalState() {
        ListIterator<String> it = singletonList.listIterator();
        // According to ListIterator contract, remove() before next() throws IllegalStateException
        assertThrows(IllegalStateException.class, it::remove, "ListIterator.remove() before next() should throw IllegalStateException");
        // Now clear() must still throw
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() must still throw after ListIterator.remove() throws IllegalStateException");
    }

    @Test
    @DisplayName("clear() after ListIterator.remove() (unsupported) still throws")
    void testClearAfterListIteratorRemoveUnsupported() {
        ListIterator<String> it = singletonList.listIterator();
        // move to the element
        it.next();
        // remove() is not supported for SingletonList, expect UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, it::remove, "ListIterator.remove() should throw UnsupportedOperationException");
        // Finally, clear() must still throw
        assertThrows(UnsupportedOperationException.class, () -> singletonList.clear(), "clear() must still throw after ListIterator.remove() throws");
    }

//     @Override
//     public E get(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException();
//         }
//         return element;
//     }

//     @Override
//     public int size() {
//         return 1;
//     }

//     @Override
//     public Object[] toArray() {
//         return new Object[] { element };
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         if (a.length == 0) {
//             T[] r = (T[]) Array.newInstance(a.getClass().getComponentType(), 1);
//             r[0] = (T) element;
//             return r;
//         }
//         a[0] = (T) element;
//         if (a.length > 1) {
//             a[1] = null;
//         }
//         return a;
//     }

//     @Override
//     public E set(int index, E element) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException();
//         }
//         E old = this.element;
//         this.element = element;
//         return old;
//     }

//     @Override
//     public void clear() {
//         throw new UnsupportedOperationException("Cannot clear SingletonList");
//     }

//     @Override
//     public void add(int index, E element) {
//         throw new UnsupportedOperationException("Cannot add items to SingletonList");
//     }

//     @Override
//     public E remove(int index) {
//         throw new UnsupportedOperationException("Cannot remove items from SingletonList");
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return listIterator();
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         if (index < 0 || index > 1) {
//             throw new IndexOutOfBoundsException();
//         }
//         return new SingletonListIterator(index);
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         if (fromIndex < 0 || toIndex > 1 || fromIndex > toIndex) {
//             throw new IndexOutOfBoundsException();
//         }
//         // Empty sub‑list – return an immutable empty list that throws
//         // UnsupportedOperationException on clear()
//         if (fromIndex == toIndex) {
//             return Collections.emptyList();
//         }
//         // The only non‑empty view is the whole list itself
//         return this;
//     }
}