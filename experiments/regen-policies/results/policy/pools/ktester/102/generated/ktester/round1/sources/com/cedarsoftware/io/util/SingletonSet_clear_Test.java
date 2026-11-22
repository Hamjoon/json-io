package com.cedarsoftware.io.util;

import java.util.Iterator;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class SingletonSet_clear_Test {

    private SingletonSet<String> singletonSet;

    private static final long serialVersionUID = 1L;

//     private final E element;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonSet instance before each test.
        singletonSet = new SingletonSet<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary).
        singletonSet = null;
    }

    /* --------------------------------------------------------------------- */
    private void assertUnsupportedClear() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.clear(), "clear() should throw UnsupportedOperationException");
        assertEquals("Cannot clear singleton set", ex.getMessage());
    }

    @Test
    void clear_ShouldThrowUnsupportedOperationException() {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.clear(), "clear() should throw UnsupportedOperationException");
        assertEquals("Cannot clear singleton set", ex.getMessage());
    }

    @Test
    void clear_AfterAdd_ShouldThrowUnsupportedOperationException() {
        // add() may return false because the set already contains an element,
        // but the call is still performed to simulate a mutating attempt.
        singletonSet.add("another");
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterAddAll_ShouldThrowUnsupportedOperationException() {
        List<String> list = Collections.singletonList("another");
        singletonSet.addAll(list);
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterRemove_ShouldThrowUnsupportedOperationException() {
        // Attempt to remove the existing element; result is ignored.
        singletonSet.remove("element");
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterRetainAll_ShouldThrowUnsupportedOperationException() {
        // retainAll with a collection that contains the element (no change)
        singletonSet.retainAll(Collections.singleton("element"));
        assertUnsupportedClear();
        // also test retainAll with an empty collection (would clear if allowed)
        singletonSet.retainAll(Collections.emptySet());
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterIteratorTraversal_ShouldThrowUnsupportedOperationException() {
        Iterator<String> it = singletonSet.iterator();
        while (it.hasNext()) {
            // just traverse
            it.next();
        }
        assertUnsupportedClear();
    }

    @Test
    void clear_DoesNotModifySetState_ShouldThrowAndSizeUnchanged() {
        // should be 1 for a newly created set
        int sizeBefore = singletonSet.size();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.clear(), "clear() should still throw");
        assertEquals("Cannot clear singleton set", ex.getMessage());
        // verify that size is unchanged
        assertEquals(sizeBefore, singletonSet.size(), "set size must remain unchanged after clear() throws");
    }

    @Test
    void clear_AfterRemoveAll_ShouldThrowUnsupportedOperationException() {
        // removeAll with an empty collection – no effect
        singletonSet.removeAll(Collections.emptySet());
        assertUnsupportedClear();
        // removeAll with a collection containing the element – would empty the set if allowed
        singletonSet.removeAll(Collections.singleton("element"));
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterContains_ShouldThrowUnsupportedOperationException() {
        // contains is a read‑only operation
        singletonSet.contains("element");
        singletonSet.contains("non‑existent");
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterContainsAll_ShouldThrowUnsupportedOperationException() {
        // various containsAll scenarios
        singletonSet.containsAll(Collections.emptySet());
        singletonSet.containsAll(Collections.singleton("element"));
        singletonSet.containsAll(Collections.singleton("non‑existent"));
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterIsEmpty_ShouldThrowUnsupportedOperationException() {
        // isEmpty is a query; it should not affect clear()
        singletonSet.isEmpty();
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterSize_ShouldThrowUnsupportedOperationException() {
        // size() is a query; it should not affect clear()
        singletonSet.size();
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterToArray_ShouldThrowUnsupportedOperationException() {
        Object[] arr = singletonSet.toArray();
        assertNotNull(arr);
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterToArrayTyped_ShouldThrowUnsupportedOperationException() {
        String[] arr = singletonSet.toArray(new String[0]);
        assertNotNull(arr);
        assertUnsupportedClear();
    }

    @Test
    void clear_AfterIteratorRemove_ShouldThrowUnsupportedOperationException() {
        Iterator<String> it = singletonSet.iterator();
        if (it.hasNext()) {
            it.next();
        }
        // iterator.remove() itself is unsupported – verify it throws
        assertThrows(UnsupportedOperationException.class, it::remove, "iterator.remove() must also be unsupported");
        // after catching that, clear() must still throw
        assertUnsupportedClear();
    }

    @Test
    void clear_CalledTwiceConsecutively_ShouldThrowBothTimes() {
        // first call
        UnsupportedOperationException first = assertThrows(UnsupportedOperationException.class, () -> singletonSet.clear(), "first clear() should throw");
        assertEquals("Cannot clear singleton set", first.getMessage());
        // second call immediately after
        UnsupportedOperationException second = assertThrows(UnsupportedOperationException.class, () -> singletonSet.clear(), "second clear() should also throw");
        assertEquals("Cannot clear singleton set", second.getMessage());
    }

//     @Override
//     public int size() {
//         return 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return false;
//     }

//     @Override
//     public boolean contains(Object o) {
//         return Objects.equals(element, o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private boolean hasNext = true;
// 
//             @Override
//             public boolean hasNext() {
//                 return hasNext;
//             }
// 
//             @Override
//             public E next() {
//                 if (!hasNext) {
//                     throw new NoSuchElementException();
//                 }
//                 hasNext = false;
//                 return element;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException();
//             }
//         };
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
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o)) {
//                 return false;
//             }
//         }
//         return true;
//     }

    /**
     * Adding an element would break the singleton invariant, therefore the method
     * does nothing and returns {@code false}.
     */
//     @Override
//     public boolean add(E e) {
//         return false;
//     }

    /**
     * Removing the sole element would empty the set, which is not allowed.
     * The method does nothing and returns {@code false}.
     */
//     @Override
//     public boolean remove(Object o) {
//         return false;
//     }

    /**
     * Adding a collection would violate the singleton nature, so this is a no‑op.
     */
//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         return false;
//     }

    /**
     * Retaining a subset would potentially change the content; this implementation
     * treats the operation as a no‑op and returns {@code false}.
     */
//     @Override
//     public boolean retainAll(Collection<?> c) {
//         return false;
//     }

    /**
     * Removing a collection would potentially change the content; this implementation
     * treats the operation as a no‑op and returns {@code false}.
     */
//     @Override
//     public boolean removeAll(Collection<?> c) {
//         return false;
//     }

    /**
     * Explicitly unsupported – the test suite expects an exception with a specific
     * message.
     */
//     @Override
//     public void clear() {
//         throw new UnsupportedOperationException("Cannot clear singleton set");
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> other = (Set<?>) o;
//         return other.size() == 1 && other.contains(element);
//     }

//     @Override
//     public int hashCode() {
//         return Objects.hashCode(element);
//     }

    @Override
    public String toString() {
        return "[" + element + "]";
    }
}