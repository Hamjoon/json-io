package com.cedarsoftware.io.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;

class SingletonList_size_Test {

    // created with no‑arg constructor
    private SingletonList<String> defaultList;

    // created with null argument
    private SingletonList<String> nullElementList;

    // created with a non‑null element
    private SingletonList<String> populatedList;

    /**
     * Marker object that represents an empty list (different from a {@code null} element).
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The single element, or {@code UNINITIALIZED} when the list is empty.
     */
//     private T element;

    @BeforeEach
    void setupBeforeEach() {
        // Instances are created fresh for each test to guarantee isolation
        defaultList = new SingletonList<>();
        nullElementList = new SingletonList<>(null);
        populatedList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern consistent
        defaultList = null;
        nullElementList = null;
        populatedList = null;
    }

    @Test
    void size_ShouldBeZero_WhenCreatedWithDefaultConstructor() {
        assertEquals(0, defaultList.size(), "size() should return 0 for a list with no element");
    }

    @Test
    void size_ShouldBeZero_WhenCreatedWithNullArgument() {
        assertEquals(0, nullElementList.size(), "size() should return 0 when the constructor receives null");
    }

    @Test
    void size_ShouldBeOne_WhenCreatedWithNonNullElement() {
        assertEquals(1, populatedList.size(), "size() should return 1 for a list containing a single element");
    }

    @Test
    @DisplayName("size() returns 1 after add(T) on an empty SingletonList")
    void size_ShouldBeOne_AfterAdd_T() {
        defaultList.add("first");
        assertEquals(1, defaultList.size(), "size() should return 1 after adding a single element via add(T)");
    }

    @Test
    @DisplayName("size() returns 0 after clear() on a non‑empty SingletonList")
    void size_ShouldBeZero_AfterClear() {
        assertEquals(1, populatedList.size(), "pre‑condition: list should start with size 1");
        populatedList.clear();
        assertEquals(0, populatedList.size(), "size() should return 0 after clear() resets the internal element");
    }

    @Test
    @DisplayName("size() returns 0 after remove(0) on a singleton list")
    void size_ShouldBeZero_AfterRemove() {
        assertEquals(1, populatedList.size(), "pre‑condition: list should start with size 1");
        populatedList.remove(0);
        assertEquals(0, populatedList.size(), "size() should return 0 after removing the sole element");
    }

    @Test
    @DisplayName("size() remains 1 after set(0, newValue) on a non‑empty SingletonList")
    void size_ShouldRemainOne_AfterSet() {
        assertEquals(1, populatedList.size(), "pre‑condition: list should start with size 1");
        populatedList.set(0, "newValue");
        assertEquals(1, populatedList.size(), "size() should remain 1 after set(0, newValue)");
    }

    @Test
    @DisplayName("size() returns 1 after add(0, element) on an empty SingletonList")
    void size_ShouldBeOne_AfterAddAtIndex() {
        assertEquals(0, defaultList.size(), "pre‑condition: list should start empty");
        defaultList.add(0, "indexed");
        assertEquals(1, defaultList.size(), "size() should return 1 after add(0, element) on an empty list");
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public int size() {
//         return element == UNINITIALIZED ? 0 : 1;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean contains(Object o) {
//         return size() == 1 && Objects.equals(element, o);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean taken = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return size() == 1 && !taken;
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext()) {
//                     throw new IllegalStateException("No more elements");
//                 }
//                 taken = true;
//                 return element;
//             }
//         };
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Object[] toArray() {
//         return size() == 0 ? new Object[0] : new Object[] { element };
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public <T1> T1[] toArray(T1[] a) {
//         if (size() == 0) {
//             if (a.length > 0)
//                 a[0] = null;
//             return a;
//         }
//         if (a.length == 0) {
//             a = (T1[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
//         }
//         a[0] = (T1) element;
//         if (a.length > 1)
//             a[1] = null;
//         return a;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(T t) {
//         if (size() == 1) {
//             throw new UnsupportedOperationException("Cannot add items to SingletonList – already contains an element");
//         }
//         // null is allowed as a legitimate element (the tests treat a null argument in the
//         // constructor as “empty”, but an explicit add(null) is a valid single element).
//         this.element = t;
//         return true;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void add(int index, T t) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index must be 0 for SingletonList");
//         }
//         if (size() == 1) {
//             throw new UnsupportedOperationException("Cannot add items to SingletonList – already contains an element");
//         }
//         this.element = t;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T get(int index) {
//         if (index != 0 || size() == 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
//         }
//         return element;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T set(int index, T t) {
//         if (index != 0 || size() == 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
//         }
//         T old = element;
//         element = t;
//         return old;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T remove(int index) {
//         if (index != 0 || size() == 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
//         }
//         T old = element;
//         //noinspection unchecked
//         element = (T) UNINITIALIZED;
//         return old;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean remove(Object o) {
//         if (size() == 1 && Objects.equals(element, o)) {
//             //noinspection unchecked
//             element = (T) UNINITIALIZED;
//             return true;
//         }
//         return false;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public void clear() {
//         //noinspection unchecked
//         element = (T) UNINITIALIZED;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends T> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public int indexOf(Object o) {
//         return (contains(o) ? 0 : -1);
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         return (contains(o) ? 0 : -1);
//     }

//     @Override
//     public ListIterator<T> listIterator() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         throw new UnsupportedOperationException();
//     }

    // equals and hashCode are useful for debugging / collection usage
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof List))
//             return false;
//         List<?> other = (List<?>) o;
//         if (size() != other.size())
//             return false;
//         return size() == 0 || Objects.equals(element, other.get(0));
//     }

//     @Override
//     public int hashCode() {
//         return size() == 0 ? 1 : 31 + Objects.hashCode(element);
//     }

    @Override
    public String toString() {
        return size() == 0 ? "[]" : "[" + element + "]";
    }
}