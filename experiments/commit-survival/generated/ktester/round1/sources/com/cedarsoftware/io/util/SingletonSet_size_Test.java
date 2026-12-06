package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class SingletonSetSizeTest implements java.util.Set<T> {

    private SingletonSet<String> set;

    /**
     * Sentinel used to represent an empty set – never exposed to callers.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The sole element of the set, or {@link #UNINITIALIZED} if the set is empty.
     */
    private Object element = UNINITIALIZED;

//     @BeforeEach
    void setupBeforeEach() {
        // each test creates its own instance
        set = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // help GC
        set = null;
    }

//     @Test
//     @DisplayName("size() returns 0 for a newly created empty SingletonSet (default constructor)")
//     void sizeReturnsZeroForDefaultConstructor() {
//         set = new SingletonSet<>();
//         int actualSize = set.size();
//         assertEquals(0, actualSize, "size() should be 0 when the set is uninitialized");
//     }

//     @Test
//     @DisplayName("size() returns 0 when constructed with a null element")
//     void sizeReturnsZeroWhenConstructedWithNull() {
//         set = new SingletonSet<>(null);
//         int actualSize = set.size();
//         assertEquals(0, actualSize, "size() should be 0 when the element is null (treated as uninitialized)");
//     }

//     @Test
//     @DisplayName("size() returns 1 when constructed with a non‑null element")
//     void sizeReturnsOneWhenElementIsPresent() {
//         String element = "testElement";
//         set = new SingletonSet<>(element);
//         int actualSize = set.size();
//         assertEquals(1, actualSize, "size() should be 1 when the set contains a non‑null element");
//     }

//     @Test
//     @DisplayName("size() returns 1 after adding a non‑null element via add()")
//     void sizeReturnsOneAfterAddNonNull() {
//         set = new SingletonSet<>();
//         boolean added = set.add("hello");
//         int actualSize = set.size();
//         assertTrue(added, "add() should report true for first insertion");
//         assertEquals(1, actualSize, "size() should be 1 after adding a non‑null element");
//     }

//     @Test
//     @DisplayName("size() returns 1 after adding a null element via add()")
//     void sizeReturnsOneAfterAddNull() {
//         set = new SingletonSet<>();
//         boolean added = set.add(null);
//         int actualSize = set.size();
//         assertTrue(added, "add(null) should report true for first insertion");
//         assertEquals(1, actualSize, "size() should be 1 after adding a null element (null != UNINITIALIZED)");
//     }

//     @Test
//     @DisplayName("size() returns 0 after clear() resets the internal element")
//     void sizeReturnsZeroAfterClear() {
//         set = new SingletonSet<>();
//         set.add("temp");
//         assertEquals(1, set.size(), "pre‑condition: size must be 1 before clear");
//         set.clear();
//         assertEquals(0, set.size(), "size() should be 0 after clear()");
//     }

//     @Test
//     @DisplayName("size() returns 1 when the private field 'element' is set via reflection")
//     void sizeReturnsOneWhenElementSetByReflection() throws Exception {
//         set = new SingletonSet<>();
//         Field elementField = SingletonSet.class.getDeclaredField("element");
//         elementField.setAccessible(true);
//         elementField.set(set, "reflectedValue");
//         int actualSize = set.size();
//         assertEquals(1, actualSize, "size() should be 1 when element is set directly via reflection");
//     }

//     @Test
//     @DisplayName("size() becomes 0 after removing the only non‑null element")
//     void sizeZeroAfterRemovingExistingElement() {
//         set = new SingletonSet<>();
//         set.add("foo");
//         assertEquals(1, set.size());
//         boolean removed = set.remove("foo");
//         assertTrue(removed, "remove(existing) should return true");
//         assertEquals(0, set.size(), "size() should be 0 after removing the sole element");
//     }

//     @Test
//     @DisplayName("size() becomes 0 after removing the only null element")
//     void sizeZeroAfterRemovingNullElement() {
//         set = new SingletonSet<>();
//         set.add(null);
//         assertEquals(1, set.size());
//         boolean removed = set.remove(null);
//         assertTrue(removed, "remove(null) should return true");
//         assertEquals(0, set.size(), "size() should be 0 after removing the null element");
//     }

//     @Test
//     @DisplayName("size() stays 1 when attempting to remove a non‑present element")
//     void sizeStaysOneWhenRemoveFails() {
//         set = new SingletonSet<>();
//         set.add("bar");
//         assertEquals(1, set.size());
//         boolean removed = set.remove("baz");
//         assertFalse(removed, "remove(non‑existent) should return false");
//         assertEquals(1, set.size(), "size() should remain 1 after failed removal");
//     }

//     @Test
//     @DisplayName("size() stays 0 after addAll with an empty collection")
//     void sizeZeroAfterAddAllEmpty() {
//         set = new SingletonSet<>();
//         Collection<String> empty = Collections.emptyList();
//         boolean changed = set.addAll(empty);
//         assertFalse(changed, "addAll(empty) should return false");
//         assertEquals(0, set.size(), "size() should remain 0 after adding empty collection");
//     }

//     @Test
//     @DisplayName("size() becomes 1 after addAll with a single element")
//     void sizeOneAfterAddAllSingle() {
//         set = new SingletonSet<>();
//         Collection<String> single = Collections.singleton("x");
//         boolean changed = set.addAll(single);
//         assertTrue(changed, "addAll(single) should return true");
//         assertEquals(1, set.size(), "size() should be 1 after adding a collection with one element");
//     }

//     @Test
//     @DisplayName("size() stays 1 after addAll with multiple elements (singleton behavior)")
//     void sizeOneAfterAddAllMultiple() {
//         set = new SingletonSet<>();
//         Collection<String> many = Arrays.asList("a", "b");
//         boolean changed = set.addAll(many);
//         assertTrue(changed, "addAll(multiple) should return true (first element stored)");
//         assertEquals(1, set.size(), "size() should stay 1 because only a single element is kept");
//     }

//     @Test
//     @DisplayName("size() stays 1 when retainAll collection contains the element")
//     void sizeStaysOneAfterRetainAllContaining() {
//         set = new SingletonSet<>();
//         set.add("c");
//         Collection<String> retain = Arrays.asList("c", "d");
//         boolean changed = set.retainAll(retain);
//         assertFalse(changed, "retainAll should return false because the set remains unchanged");
//         assertEquals(1, set.size(), "size() should stay 1 when element is retained");
//     }

//     @Test
//     @DisplayName("size() becomes 0 when retainAll collection does NOT contain the element")
//     void sizeZeroAfterRetainAllNotContaining() {
//         set = new SingletonSet<>();
//         set.add("c");
//         Collection<String> retain = Arrays.asList("d", "e");
//         boolean changed = set.retainAll(retain);
//         assertTrue(changed, "retainAll should return true because the element was removed");
//         assertEquals(0, set.size(), "size() should be 0 after element is not retained");
//     }

//     @Test
//     @DisplayName("size() becomes 0 after removeAll that contains the element")
//     void sizeZeroAfterRemoveAllContaining() {
//         set = new SingletonSet<>();
//         set.add("y");
//         Collection<String> toRemove = Arrays.asList("y", "z");
//         boolean changed = set.removeAll(toRemove);
//         assertTrue(changed, "removeAll should return true because the element was removed");
//         assertEquals(0, set.size(), "size() should be 0 after successful removeAll");
//     }

//     @Test
//     @DisplayName("size() stays 1 after removeAll that does NOT contain the element")
//     void sizeStaysOneAfterRemoveAllNotContaining() {
//         set = new SingletonSet<>();
//         set.add("y");
//         Collection<String> toRemove = Collections.singleton("z");
//         boolean changed = set.removeAll(toRemove);
//         assertFalse(changed, "removeAll should return false because nothing was removed");
//         assertEquals(1, set.size(), "size() should remain 1 when removeAll does not match element");
//     }

//     @Test
//     @DisplayName("size() remains 0 after calling clear() on an empty set")
//     void sizeRemainsZeroAfterClearOnEmpty() {
//         set = new SingletonSet<>();
//         assertEquals(0, set.size());
//         set.clear();
//         assertEquals(0, set.size(), "size() should stay 0 after clear() on an empty set");
//     }

//     @Test
//     @DisplayName("size() stays 1 after using iterator's hasNext() and next()")
//     void sizeStaysOneAfterIteratorTraversal() {
//         set = new SingletonSet<>();
//         set.add("p");
//         Iterator<String> it = set.iterator();
//         assertTrue(it.hasNext(), "Iterator should report hasNext()");
//         String value = it.next();
//         assertEquals("p", value, "Iterator should return the stored element");
//         assertEquals(1, set.size(), "size() should remain 1 after iterator traversal");
//     }

//     @Test
//     @DisplayName("iterator.remove() throws UnsupportedOperationException and size stays unchanged")
//     void iteratorRemoveUnsupported() {
//         set = new SingletonSet<>();
//         set.add("p");
//         Iterator<String> it = set.iterator();
//         assertThrows(UnsupportedOperationException.class, it::remove, "Calling iterator.remove() should throw UnsupportedOperationException");
//         assertEquals(1, set.size(), "size() should stay 1 after failed iterator.remove()");
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(Object o) {
        if (size() == 0) {
            return false;
        }
        return Objects.equals(element, o);
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean consumed = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return !consumed && size() == 1;
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public T next() {
//                 if (!hasNext()) {
//                     throw new NoSuchElementException();
//                 }
//                 consumed = true;
//                 return (T) element;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("Iterator.remove() is not supported");
//             }
//         };
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object[] toArray() {
        if (size() == 0) {
            return new Object[0];
        }
        return new Object[] { element };
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] a) {
        if (size() == 0) {
            if (a.length > 0) {
                a[0] = null;
            }
            return a;
        }
        if (a.length == 0) {
            a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
        }
        a[0] = (E) element;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }

    /**
     * Adds the specified element to the set if it is currently empty.
     *
     * @param e element to be added (may be {@code null})
     * @return {@code true} if the set was empty and the element was added,
     *         {@code false} if the set already contained an element
     */
//     @Override
//     public boolean add(T e) {
//         if (size() == 0) {
//             // e may be null – that's fine
//             element = e;
//             return true;
//         }
//         return false;
//     }

    /**
     * Removes the specified element from the set if it is present.
     *
     * @param o element to be removed
     * @return {@code true} if the element was present and removed,
     *         {@code false} otherwise
     */
    @Override
    public boolean remove(Object o) {
        if (size() == 0) {
            return false;
        }
        if (Objects.equals(element, o)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Adds the first element of the given collection to this set if the set
     * is currently empty.
     *
     * @param c collection containing elements to be added
     * @return {@code true} if this set changed as a result of the call
     */
//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c.isEmpty() || size() == 1) {
//             return false;
//         }
//         // store the first element (including null) from the collection
//         Iterator<? extends T> it = c.iterator();
//         // may be null
//         element = it.next();
//         return true;
//     }

    /**
     * Retains this set's element only if it is contained in the given collection.
     *
     * @param c collection containing elements to be retained
     * @return {@code true} if this set changed as a result of the call
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        if (size() == 0) {
            return false;
        }
        boolean contained = c.contains(element);
        if (!contained) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    /**
     * Removes this set's element if it is present in the given collection.
     *
     * @param c collection containing elements to be removed
     * @return {@code true} if this set changed as a result of the call
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        if (size() == 0) {
            return false;
        }
        if (c.contains(element)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> other = (Set<?>) o;
//         if (size() != other.size())
//             return false;
//         if (size() == 0)
//             return true;
//         return other.contains(element);
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return size() == 0 ? 0 : Objects.hashCode(element);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return size() == 0 ? "[]" : "[" + String.valueOf(element) + "]";
    }
}