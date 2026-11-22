package com.cedarsoftware.io.util;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
// class SingletonList_size_Test implements List<T> {

    private SingletonList<String> emptyList;

    private SingletonList<String> nullElementList;

    private SingletonList<String> populatedList;

    /**
     * sentinel object used to represent an un‑initialized state
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the single element or the sentinel when the list is empty
     */
    private Object element = UNINITIALIZED;

    @ExtendWith(MockitoExtension.class)
    class SingletonListSizeTest {

        private SingletonList<String> emptyList;

        private SingletonList<String> nullElementList;

        private SingletonList<String> populatedList;

        @BeforeEach
        void setupBeforeEach() {
            emptyList = new SingletonList<>();
            nullElementList = new SingletonList<>(null);
            populatedList = new SingletonList<>("test");
        }

        @Test
        @DisplayName("size() returns 0 for an empty SingletonList (default constructor)")
        void sizeReturnsZeroWhenUninitialized() {
            assertEquals(0, emptyList.size(), "size() should return 0 when the list has not been initialized with an element");
        }

        @Test
        @DisplayName("size() returns 0 when constructed with a null element")
        void sizeReturnsZeroWhenNullElement() {
            assertEquals(0, nullElementList.size(), "size() should treat a null constructor argument as UNINITIALIZED and return 0");
        }

        @Test
        @DisplayName("size() returns 1 for a SingletonList containing a non‑null element")
        void sizeReturnsOneWhenElementPresent() {
            assertEquals(1, populatedList.size(), "size() should return 1 when the list holds a non‑null element");
        }

        @Test
        @DisplayName("size() returns 1 after adding a single element")
        void sizeAfterAddSingleElement() {
            emptyList.add("foo");
            assertEquals(1, emptyList.size(), "After adding an element, size() should return 1");
        }

        @Test
        @DisplayName("size() returns 0 after adding an element and then clearing the list")
        void sizeAfterAddThenClear() {
            emptyList.add("foo");
            emptyList.clear();
            assertEquals(0, emptyList.size(), "After clear(), size() should return 0");
        }

        @Test
        @DisplayName("size() returns 1 after add(int index, element) on an empty list")
        void sizeAfterAddAtSpecificIndex() {
            emptyList.add(0, "bar");
            assertEquals(1, emptyList.size(), "Inserting at index 0 should initialize the element and size() should be 1");
        }

        @Test
        @DisplayName("size() returns 1 after adding a null element")
        void sizeAfterAddNullElement() {
            emptyList.add(null);
            assertEquals(1, emptyList.size(), "Adding a null value is a valid operation; size() should be 1");
        }

        @Test
        @DisplayName("size() remains 1 after adding a second element (replaces the first)")
        void sizeAfterAddingSecondElement() {
            emptyList.add("first");
            emptyList.add("second");
            assertEquals(1, emptyList.size(), "Adding a second element replaces the first; size() stays 1");
        }

        @Test
        @DisplayName("size() returns 1 after addAll(Collection) with a non‑empty collection")
        void sizeAfterAddAllNonEmpty() {
            List<String> source = new ArrayList<>();
            source.add("a");
            source.add("b");
            emptyList.addAll(source);
            assertEquals(1, emptyList.size(), "addAll with at least one element should store the first element, size() = 1");
        }

        @Test
        @DisplayName("size() returns 0 after addAll(Collection) with an empty collection")
        void sizeAfterAddAllEmpty() {
            List<String> empty = Collections.emptyList();
            emptyList.addAll(empty);
            assertEquals(0, emptyList.size(), "addAll with an empty collection leaves the list uninitialized, size() = 0");
        }

        @Test
        @DisplayName("size() remains 1 after set on a populated list")
        void sizeAfterSetOnPopulated() {
            populatedList.set(0, "newValue");
            assertEquals(1, populatedList.size(), "set replaces the element but does not change size");
        }

        @Test
        @DisplayName("size() throws IndexOutOfBoundsException when set is called on an empty list")
        void sizeAfterSetOnEmptyThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> emptyList.set(0, "x"), "Calling set on an empty SingletonList should throw IndexOutOfBoundsException");
            assertEquals(0, emptyList.size(), "Size should remain 0 after a failed set operation");
        }

        @Test
        @DisplayName("size() returns 0 after remove(int) on a populated list")
        void sizeAfterRemoveByIndexPopulated() {
            emptyList.add("elem");
            emptyList.remove(0);
            assertEquals(0, emptyList.size(), "Removing the sole element should reset size to 0");
        }

        @Test
        @DisplayName("size() throws IndexOutOfBoundsException when remove(int) is called on an empty list")
        void sizeAfterRemoveByIndexEmptyThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> emptyList.remove(0), "remove(0) on an empty SingletonList should throw IndexOutOfBoundsException");
            assertEquals(0, emptyList.size(), "Size should stay 0 after a failed remove operation");
        }

        @Test
        @DisplayName("size() returns 0 after remove(Object) matches the stored element")
        void sizeAfterRemoveObjectMatch() {
            emptyList.add("match");
            boolean removed = emptyList.remove("match");
            assertTrue(removed, "remove(Object) should return true when element matches");
            assertEquals(0, emptyList.size(), "After successful removal, size should be 0");
        }

        @Test
        @DisplayName("size() remains 1 after remove(Object) does not match the stored element")
        void sizeAfterRemoveObjectNoMatch() {
            emptyList.add("present");
            boolean removed = emptyList.remove("different");
            assertFalse(removed, "remove(Object) should return false when element does not match");
            assertEquals(1, emptyList.size(), "Size should stay 1 when removal fails");
        }

        @Test
        @DisplayName("size() remains 0 after clear() on an already empty list")
        void sizeAfterClearOnEmpty() {
            emptyList.clear();
            assertEquals(0, emptyList.size(), "clear() on an empty list should leave size at 0");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        emptyList = new SingletonList<>();
        nullElementList = new SingletonList<>(null);
        populatedList = new SingletonList<>("test");
    }

    //     @AfterEach
    void teardownAfterEach() {
        emptyList = null;
        nullElementList = null;
        populatedList = null;
    }

    /**
     * Returns {@code true} if the list currently holds an element
     */
    private boolean isInitialized() {
        return element != UNINITIALIZED;
    }

    @Override
    public int size() {
        return isInitialized() ? 1 : 0;
    }

    @Override
    public boolean isEmpty() {
        return !isInitialized();
    }

    @Override
    public boolean contains(Object o) {
        return isInitialized() && Objects.equals(element, o);
    }

//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean consumed = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return isInitialized() && !consumed;
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public T next() {
//                 if (!hasNext()) {
//                     throw new NoSuchElementException();
//                 }
//                 consumed = true;
//                 return (T) element;
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        return isInitialized() ? new Object[] { element } : new Object[0];
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T1> T1[] toArray(T1[] a) {
        if (isInitialized()) {
            if (a.length == 0) {
                a = (T1[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
            }
            a[0] = (T1) element;
            if (a.length > 1) {
                a[1] = null;
            }
            return a;
        }
        if (a.length > 0) {
            a[0] = null;
        }
        return a;
    }

//     @Override
//     public boolean add(T e) {
//         // null is a legitimate element – it simply marks the list as initialized
//         element = e;
//         return true;
//     }

    @Override
    public boolean remove(Object o) {
        if (!isInitialized()) {
            return false;
        }
        if (Objects.equals(element, o)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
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
//         // store the first element of the collection (null is allowed)
//         Iterator<? extends T> it = c.iterator();
//         element = it.next();
//         return true;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends T> c) {
//         // For a singleton list the only valid index is 0.
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         return addAll(c);
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            changed |= remove(o);
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (!isInitialized()) {
            return false;
        }
        if (c.contains(element)) {
            return false;
        }
        element = UNINITIALIZED;
        return true;
    }

    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public T get(int index) {
//         if (!isInitialized() || index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         return (T) element;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public T set(int index, T element) {
//         if (!isInitialized()) {
//             throw new IndexOutOfBoundsException("Cannot set on an empty SingletonList");
//         }
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         T old = (T) this.element;
//         this.element = element;
//         return old;
//     }

//     @Override
//     public void add(int index, T element) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         // Adding at index 0 is equivalent to setting/replacing the element.
//         this.element = element;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public T remove(int index) {
//         if (!isInitialized() || index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         T old = (T) element;
//         element = UNINITIALIZED;
//         return old;
//     }

    @Override
    public int indexOf(Object o) {
        return (isInitialized() && Objects.equals(element, o)) ? 0 : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return indexOf(o);
    }

//     @Override
//     public ListIterator<T> listIterator() {
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         if (index < 0 || index > size()) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         return new ListIterator<T>() {
// 
//             private boolean consumed = (index == 1);
// 
//             @Override
//             public boolean hasNext() {
//                 return isInitialized() && !consumed;
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public T next() {
//                 if (!hasNext()) {
//                     throw new NoSuchElementException();
//                 }
//                 consumed = true;
//                 return (T) element;
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return isInitialized() && consumed;
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public T previous() {
//                 if (!hasPrevious()) {
//                     throw new NoSuchElementException();
//                 }
//                 consumed = false;
//                 return (T) element;
//             }
// 
//             @Override
//             public int nextIndex() {
//                 return consumed ? 1 : 0;
//             }
// 
//             @Override
//             public int previousIndex() {
//                 return consumed ? 0 : -1;
//             }
// 
//             @Override
//             public void remove() {
//                 SingletonList.this.clear();
//             }
// 
//             @Override
//             public void set(T t) {
//                 SingletonList.this.set(0, t);
//             }
// 
//             @Override
//             public void add(T t) {
//                 SingletonList.this.add(t);
//             }
//         };
//     }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         if (fromIndex < 0 || toIndex > size() || fromIndex > toIndex) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (fromIndex == toIndex) {
//             return new SingletonList<>();
//         }
//         // fromIndex == 0 && toIndex == 1 && list is non‑empty
//         @SuppressWarnings("unchecked")
//         T e = (T) element;
//         return new SingletonList<>(e);
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof List))
            return false;
        List<?> other = (List<?>) o;
        return other.size() == size() && (isEmpty() || Objects.equals(get(0), other.get(0)));
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 1 : 31 + Objects.hashCode(element);
    }

    @Override
    public String toString() {
        return isEmpty() ? "[]" : "[" + element + "]";
    }
}