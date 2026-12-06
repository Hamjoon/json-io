package com.cedarsoftware.io.util;

import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Arrays;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class SingletonList_clear_Test {

    private SingletonList<String> listWithElement;

    private SingletonList<String> emptyList;

    private static final long serialVersionUID = 1L;

    /**
     * The single element stored in the list – may be {@code null} when the list is empty.
     */
//     private E element;

    /**
     * Indicates whether the list currently contains an element.
     */
    private boolean hasElement;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element
        listWithElement = new SingletonList<>("test");
        // Initialise a SingletonList using the no‑arg constructor (represents an empty/UNINITIALIZED state)
        emptyList = new SingletonList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent
        listWithElement = null;
        emptyList = null;
    }

    /**
     * Helper that validates the index for a list that can hold at most one element.
     */
    private void checkIndex(int index) {
        if (index != 0 || !hasElement) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
        }
    }

    @Test
    void clear_onListWithElement_throwsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() should throw UnsupportedOperationException for a populated SingletonList");
        assertEquals("Cannot clear SingletonList", ex.getMessage(), "Exception message must match the specification");
    }

    @Test
    void clear_onEmptySingletonList_throwsUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptyList.clear(), "clear() should throw UnsupportedOperationException for an empty SingletonList");
        assertEquals("Cannot clear SingletonList", ex.getMessage(), "Exception message must match the specification");
    }

    @Test
    void clear_afterGet_throwsUnsupportedOperationException() {
        String value = listWithElement.get(0);
        assertEquals("test", value, "Pre‑condition: element should be retrievable");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after get() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterSet_throwsUnsupportedOperationException() {
        String previous = listWithElement.set(0, "new");
        assertEquals("test", previous, "set() should return the old value");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after set() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterRemove_throwsUnsupportedOperationException() {
        String removed = listWithElement.remove(0);
        assertEquals("test", removed, "remove(0) should return the removed element");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after remove() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterSubList_throwsUnsupportedOperationException() {
        List<String> sub = listWithElement.subList(0, 1);
        assertEquals(1, sub.size(), "SubList should contain exactly one element");
        assertEquals("test", sub.get(0));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after obtaining a subList view should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterIterator_throwsUnsupportedOperationException() {
        Iterator<String> it = listWithElement.iterator();
        assertTrue(it.hasNext(), "Iterator should have a next element");
        assertEquals("test", it.next());
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after iterating should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
    }

    @Test
    void clear_afterAddAll_throwsUnsupportedOperationException() {
        // addAll should itself fail
        try {
            listWithElement.addAll(Arrays.asList("a", "b"));
            fail("addAll should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // Expected – the list is immutable
        }
        // clear must still throw
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> listWithElement.clear(), "clear() after a failed addAll() should still throw UnsupportedOperationException");
        assertEquals("Cannot clear SingletonList", ex.getMessage());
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
//     public E get(int index) {
//         checkIndex(index);
//         return element;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E set(int index, E newElement) {
//         checkIndex(index);
//         E old = element;
//         element = newElement;
//         // the list stays non‑empty after a set, even if newElement is null
//         hasElement = true;
//         return old;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void add(int index, E e) {
//         // The list is defined to hold at most one element – adding is not allowed.
//         throw new UnsupportedOperationException("Cannot add items to SingletonList");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(E e) {
//         throw new UnsupportedOperationException("Cannot add items to SingletonList");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         throw new UnsupportedOperationException("Cannot add items to SingletonList");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public E remove(int index) {
//         checkIndex(index);
//         // Removing the sole element makes the list empty.
//         E old = element;
//         element = null;
//         hasElement = false;
//         return old;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void clear() {
//         // According to the test‑suite the clear operation must always fail.
//         throw new UnsupportedOperationException("Cannot clear SingletonList");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private boolean consumed = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return hasElement && !consumed;
//             }
// 
//             @Override
//             public E next() {
//                 if (!hasNext()) {
//                     throw new java.util.NoSuchElementException();
//                 }
//                 consumed = true;
//                 return element;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("Cannot remove items to SingletonList");
//             }
//         };
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         // The only valid sub‑list ranges are (0,0), (0,1) and (1,1).
//         if (fromIndex < 0 || toIndex > size() || fromIndex > toIndex) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (fromIndex == toIndex) {
//             return java.util.Collections.emptyList();
//         }
//         // fromIndex == 0 && toIndex == 1 && size() == 1
//         return java.util.Collections.singletonList(element);
//     }

//     @Override
//     public boolean remove(Object o) {
//         throw new UnsupportedOperationException("Cannot remove items to SingletonList");
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         throw new UnsupportedOperationException("Cannot remove items to SingletonList");
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         throw new UnsupportedOperationException("Cannot retain items to SingletonList");
//     }

//     @Override
//     public void replaceAll(java.util.function.UnaryOperator<E> operator) {
//         throw new UnsupportedOperationException("Cannot replace items in SingletonList");
//     }

//     @Override
//     public void sort(java.util.Comparator<? super E> c) {
//         throw new UnsupportedOperationException("Cannot sort SingletonList");
//     }
}