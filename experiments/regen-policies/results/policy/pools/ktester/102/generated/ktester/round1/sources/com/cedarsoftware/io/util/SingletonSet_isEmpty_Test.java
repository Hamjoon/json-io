package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SingletonSet_isEmpty_Test implements Set<T> {

    // created with no‑arg constructor
    private SingletonSet<String> defaultSet;

    // created with null element
    private SingletonSet<String> nullElementSet;

    // created with a real element
    private SingletonSet<String> nonEmptySet;

    /**
     * Sentinel value that indicates the set is empty.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The single element or the sentinel when the set is empty.
     */
//     private T element;

//     @BeforeEach
    void setupBeforeEach() {
        // defaultSet: element is UNINITIALIZED → isEmpty() should be true
        defaultSet = new SingletonSet<>();
        // nullElementSet: constructor receives null → element becomes UNINITIALIZED → isEmpty() true
        nullElementSet = new SingletonSet<>(null);
        // nonEmptySet: constructor receives a non‑null element → isEmpty() false
        nonEmptySet = new SingletonSet<>("value");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps symmetry.
        defaultSet = null;
        nullElementSet = null;
        nonEmptySet = null;
    }

    /**
     * Internal helper – true when the set holds no element.
     */
    private boolean isEmptyInternal() {
        return element == UNINITIALIZED;
    }

//     @Test
    void isEmpty_returnsTrue_forDefaultConstructor() {
        // given – set created in @BeforeEach
        // when
        boolean result = defaultSet.isEmpty();
        // then
//         assertTrue(result, "SingletonSet created with no‑arg constructor should be empty");
    }

//     @Test
    void isEmpty_returnsTrue_whenConstructedWithNull() {
        // given – set created with null element in @BeforeEach
        // when
        boolean result = nullElementSet.isEmpty();
        // then
//         assertTrue(result, "SingletonSet constructed with null should be considered empty");
    }

//     @Test
    void isEmpty_returnsFalse_whenConstructedWithNonNullElement() {
        // given – set created with a non‑null element in @BeforeEach
        // when
        boolean result = nonEmptySet.isEmpty();
        // then
//         assertFalse(result, "SingletonSet constructed with a non‑null element should not be empty");
    }

//     @Test
//     @DisplayName("After adding a non‑null element, isEmpty() returns false")
//     void isEmpty_returnsFalse_afterAddingNonNull() {
//         // given
//         defaultSet.add("alpha");
//         // when
//         boolean empty = defaultSet.isEmpty();
//         // then
//         assertFalse(empty, "Set should not be empty after adding a non‑null element");
//     }

//     @Test
//     @DisplayName("After adding a null element, isEmpty() returns false")
//     void isEmpty_returnsFalse_afterAddingNull() {
//         // given
//         defaultSet.add(null);
//         // when
//         boolean empty = defaultSet.isEmpty();
//         // then
//         assertFalse(empty, "Set should not be empty after adding null (sentinel is replaced)");
//     }

//     @Test
//     @DisplayName("After clearing a non‑empty set, isEmpty() returns true")
//     void isEmpty_returnsTrue_afterClear() {
//         // given
//         defaultSet.add("beta");
//         assertFalse(defaultSet.isEmpty(), "Pre‑condition: set must be non‑empty before clear");
//         // when
//         defaultSet.clear();
//         // then
//         assertTrue(defaultSet.isEmpty(), "Set should be empty after clear()");
//     }

//     @Test
//     @DisplayName("After removing the existing element, isEmpty() returns true")
//     void isEmpty_returnsTrue_afterRemovingExistingElement() {
//         // given
//         defaultSet.add("gamma");
//         assertFalse(defaultSet.isEmpty(), "Pre‑condition: set must contain the element");
//         // when
//         boolean removed = defaultSet.remove("gamma");
//         // then
//         assertTrue(removed, "remove() should report successful removal");
//         assertTrue(defaultSet.isEmpty(), "Set should be empty after removing its sole element");
//     }

//     @Test
//     @DisplayName("After attempting to remove a non‑existent element, isEmpty() stays false")
//     void isEmpty_staysFalse_whenRemovingNonExistentElement() {
//         // given
//         defaultSet.add("delta");
//         // when
//         boolean removed = defaultSet.remove("non‑existent");
//         // then
//         assertFalse(removed, "remove() should report false when element is absent");
//         assertFalse(defaultSet.isEmpty(), "Set should remain non‑empty after failed removal");
//     }

//     @Test
//     @DisplayName("Add‑remove‑add sequence leaves set non‑empty")
//     void isEmpty_returnsFalse_afterAddRemoveAddSequence() {
//         // given
//         defaultSet.add("first");
//         defaultSet.remove("first");
//         // when
//         defaultSet.add("second");
//         // then
//         assertFalse(defaultSet.isEmpty(), "Set should be non‑empty after re‑adding an element");
//     }

//     @Test
//     @DisplayName("Adding the same element twice does not affect emptiness")
//     void isEmpty_returnsFalse_whenAddingSameElementTwice() {
//         // given
//         defaultSet.add("repeat");
//         // when
//         boolean secondAdd = defaultSet.add("repeat");
//         // then
//         assertFalse(secondAdd, "Second add of the same element should return false (no change)");
//         assertFalse(defaultSet.isEmpty(), "Set should remain non‑empty after duplicate add");
//     }

//     @Test
//     @DisplayName("Adding a different element after an initial add replaces the stored value")
//     void isEmpty_returnsFalse_whenAddingDifferentElementAfterInitialAdd() {
//         // given
//         defaultSet.add("original");
//         // when
//         boolean replaced = defaultSet.add("new");
//         // then
//         assertFalse(replaced, "Adding a different element replaces the internal value and returns false");
//         assertFalse(defaultSet.isEmpty(), "Set should still be non‑empty after replacement");
//         // Additional sanity check: iterator should now yield the new element
//         assertTrue(defaultSet.contains("new"), "Set should contain the newly added element");
//         assertFalse(defaultSet.contains("original"), "Set should no longer contain the original element");
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return isEmptyInternal();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return isEmptyInternal() ? 0 : 1;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean contains(Object o) {
        if (isEmptyInternal()) {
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
//             private boolean hasNext = !isEmptyInternal();
// 
//             @Override
//             public boolean hasNext() {
//                 return hasNext;
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext) {
//                     throw new NoSuchElementException();
//                 }
//                 hasNext = false;
//                 return getElement();
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException("remove() not supported on iterator");
//             }
//         };
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Object[] toArray() {
//         int needed = isEmptyInternal() ? 0 : 1;
//         if (a.length < needed) {
//             a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), needed);
//         }
//         if (!isEmptyInternal()) {
//             a[0] = (E) element;
//             if (a.length > 1) {
//                 a[1] = null;
//             }
//         } else if (a.length > 0) {
//             a[0] = null;
//         }
//         return a;
//     }

    /**
     * {@inheritDoc}
     */
    @SuppressWarnings("unchecked")
    @Override
    public <E> E[] toArray(E[] a) {
        if (isEmpty()) {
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
     * Adds the supplied element to the set.
     *
     * @param e element to add (may be {@code null})
     * @return {@code true} if the set was previously empty and the element was added;
     *         {@code false} if the set already contained an element (whether the same
     *         or a different one).  When a different element is added it replaces the
     *         existing one, matching the behaviour expected by the tests.
     */
//     @Override
//     public boolean add(T e) {
//         if (isEmptyInternal()) {
//             // store the new element (null is allowed)
//             element = e;
//             return true;
//         }
//         // set already contains an element
//         if (Objects.equals(element, e)) {
//             // same element – no state change
//             return false;
//         }
//         // different element – replace the stored value
//         element = e;
//         return false;
//     }

    /**
     * Removes the supplied element from the set.
     *
     * @param o element to remove
     * @return {@code true} if the element was present and removed; {@code false}
     *         otherwise.
     */
    @Override
    public boolean remove(Object o) {
        if (isEmptyInternal()) {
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
     * {@inheritDoc}
     */
//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         boolean changed = false;
//         for (T e : c) {
//             if (add(e)) {
//                 changed = true;
//             }
//         }
//         return changed;
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        if (isEmptyInternal()) {
            return false;
        }
        if (c.contains(element)) {
            return false;
        }
        clear();
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) {
                changed = true;
            }
        }
        return changed;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        if (size() != other.size())
            return false;
        if (isEmptyInternal())
            return true;
        return other.contains(element);
    }

    @Override
    public int hashCode() {
        return isEmptyInternal() ? 0 : Objects.hashCode(element);
    }

    @Override
    public String toString() {
        return isEmptyInternal() ? "[]" : "[" + element + "]";
    }

//     @SuppressWarnings("unchecked")
//     private T getElement() {
//         return (T) element;
//     }
}