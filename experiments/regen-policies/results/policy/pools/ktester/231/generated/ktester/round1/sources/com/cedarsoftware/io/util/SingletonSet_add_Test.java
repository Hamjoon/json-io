package com.cedarsoftware.io.util;

import java.util.Iterator;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SingletonSet_add_Test implements Set<T> {

    /**
     * Sentinel used to indicate that the set has not been populated yet.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The single element, or {@link #UNINITIALIZED} if the set is empty.
     */
    private Object element = UNINITIALIZED;

//     private static Stream<Arguments> firstAdditionProvider() {
//         return // Adding a null element – allowed when the set is empty
//         Stream.// Adding a null element – allowed when the set is empty
//         of(// Adding a non‑null element
//         Arguments.of((Object) null), Arguments.of("firstElement"));
//     }

//     @Test
//     void addSecondElementThrowsUnsupportedOperationException() {
//         // GIVEN a SingletonSet that already holds a non‑null element
//         SingletonSet<String> set = new SingletonSet<>();
//         assertTrue(set.add("firstElement"), "First addition must succeed");
//         // WHEN attempting to add a second element
//         // THEN an UnsupportedOperationException is thrown
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add("secondElement"), "Adding a second element must throw UnsupportedOperationException");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//     }

//     @Test
//     void addNullElementIsAllowedWhenSetIsEmpty() {
//         // GIVEN an empty SingletonSet
//         SingletonSet<String> set = new SingletonSet<>();
//         // WHEN adding a null element
//         boolean added = set.add(null);
//         // THEN the operation succeeds
//         assertTrue(added);
//         // AND the set reports it contains null
//         assertTrue(set.contains(null));
//         // AND size reflects the single element
//         assertEquals(1, set.size());
//         // AND iterator returns null as the sole element
//         Iterator<String> it = set.iterator();
//         assertTrue(it.hasNext());
//         assertNull(it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void addAfterConstructionWithNonNullElementIsUnsupported() {
//         // GIVEN a SingletonSet constructed with a non‑null element (via a constructor not shown above)
//         SingletonSet<String> set = new SingletonSet<>("prepopulated");
//         // WHEN trying to add any element (including null)
//         // THEN an UnsupportedOperationException is thrown
//         assertThrows(UnsupportedOperationException.class, () -> set.add("any"));
//         assertThrows(UnsupportedOperationException.class, () -> set.add(null));
//     }

//     @Test
//     void addAfterConstructionWithNullTreatsSetAsEmpty() {
//         // GIVEN a SingletonSet constructed with null (treated as empty)
//         SingletonSet<String> set = new SingletonSet<>(null);
//         assertTrue(set.isEmpty(), "Set should be empty when constructed with null");
//         // WHEN adding an element
//         assertTrue(set.add("nowFilled"));
//         // THEN the set behaves as a normal singleton
//         assertFalse(set.isEmpty());
//         assertEquals(1, set.size());
//         assertTrue(set.contains("nowFilled"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void addSecondElementAfterNullThrowsUnsupportedOperationException() {
//         // GIVEN a SingletonSet that already holds a null element
//         SingletonSet<String> set = new SingletonSet<>();
//         assertTrue(set.add(null), "Adding null as the first element must succeed");
//         // WHEN attempting to add any further element
//         // THEN an UnsupportedOperationException is thrown
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add("secondElement"), "Adding a second element after a null first addition must throw UnsupportedOperationException");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//     }

    /**
     * Adds the supplied element to the set.
     *
     * @param e element to add, may be {@code null}
     * @return {@code true} if the element was added
     * @throws UnsupportedOperationException if the set already contains an
     *         element (including {@code null})
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public boolean add(T e) {
//         if (element == UNINITIALIZED) {
//             // first (and only) element – store it (null is allowed)
//             element = e;
//             return true;
//         }
//         throw new UnsupportedOperationException("Cannot add item to singleton set");
//     }

    /**
     * Returns {@code true} if this set contains the specified element.
     *
     * @param o element to test for presence, may be {@code null}
     * @return {@code true} if the element is present
     */
    @Override
    @SuppressWarnings("unchecked")
    public boolean contains(Object o) {
        if (element == UNINITIALIZED) {
            return false;
        }
        // element may be null – handle that case explicitly
        if (element == null) {
            return o == null;
        }
        return element.equals(o);
    }

    /**
     * Returns the number of elements in this set – either {@code 0} or {@code 1}.
     */
    @Override
    public int size() {
        return (element == UNINITIALIZED) ? 0 : 1;
    }

    /**
     * Returns {@code true} if the set contains no elements.
     */
    @Override
    public boolean isEmpty() {
        return element == UNINITIALIZED;
    }

    /**
     * Returns an iterator over the single element (if present).  The iterator
     * complies with the {@link Iterator} contract.
     *
     * @return an iterator that yields the element once, or an empty iterator
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean hasNext = element != UNINITIALIZED;
// 
//             @Override
//             public boolean hasNext() {
//                 return hasNext;
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public T next() {
//                 if (!hasNext) {
//                     throw new NoSuchElementException();
//                 }
//                 hasNext = false;
//                 return (T) element;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException();
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        if (isEmpty()) {
            return new Object[0];
        }
        return new Object[] { element };
    }

    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] a) {
        if (isEmpty()) {
            if (a.length > 0)
                a[0] = null;
            return a;
        }
        if (a.length == 0) {
            a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
        }
        a[0] = (E) element;
        if (a.length > 1)
            a[1] = null;
        return a;
    }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c.isEmpty()) {
//             return false;
//         }
//         if (c.size() > 1) {
//             throw new UnsupportedOperationException("Cannot add more than one element to singleton set");
//         }
//         T e = c.iterator().next();
//         add(e);
//         return true;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

    @Override
    public int hashCode() {
        return (element == UNINITIALIZED) ? 0 : (element == null ? 0 : element.hashCode());
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Set))
            return false;
        Set<?> other = (Set<?>) obj;
        if (size() != other.size())
            return false;
        if (isEmpty())
            return true;
        // size == 1
        Object otherElement = other.iterator().next();
        return (element == null) ? otherElement == null : element.equals(otherElement);
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "[]";
        }
        return "[" + element + "]";
    }
}