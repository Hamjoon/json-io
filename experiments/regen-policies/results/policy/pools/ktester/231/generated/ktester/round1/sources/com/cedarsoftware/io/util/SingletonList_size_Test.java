package com.cedarsoftware.io.util;

import java.io.Serializable;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.RandomAccess;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_size_Test extends AbstractList<E> implements List<E>, RandomAccess, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel object used to represent the “no element” state.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds either the single element or the sentinel {@link #UNINITIALIZED}.
     */
    private Object element = UNINITIALIZED;

//     private static Stream<Arguments> provideAddAndExpectedSize() {
//         // non‑null element and null element – both should result in size 1 after add
//         return Stream.of(Arguments.of("nonNull", 1), Arguments.of(null, 1));
//     }

//     private static Stream<Arguments> provideAddAtIndexAndExpectedSize() {
//         return Stream.of(Arguments.of("nonNullIdx", 1), Arguments.of(null, 1));
//     }

//     @Test
//     void sizeReturnsZeroWhenUninitialized() {
//         SingletonList<String> list = new SingletonList<>();
//         assertEquals(0, list.size(), "Size should be 0 for a newly created list without an element");
//     }

//     @Test
//     void sizeReturnsOneWhenInitializedViaConstructor() {
//         SingletonList<String> list = new SingletonList<>("a");
//         assertEquals(1, list.size(), "Size should be 1 when the list is constructed with a non‑null element");
//     }

//     @Test
//     void sizeReturnsZeroWhenConstructorReceivesNull() {
//         // The constructor treats a null argument as UNINITIALIZED
//         SingletonList<String> list = new SingletonList<>(null);
//         assertEquals(0, list.size(), "Size should be 0 when the constructor receives null (treated as uninitialized)");
//     }

//     @Test
//     void sizeBecomesOneAfterSettingElementOnUninitializedList() {
//         SingletonList<String> list = new SingletonList<>();
//         list.set(0, "value");
//         assertEquals(1, list.size(), "Size should become 1 after setting an element on an uninitialized list");
//     }

//     @Test
//     void sizeBecomesOneAfterSettingNullElement() {
//         // Setting a null element is allowed and should count as an initialized element
//         SingletonList<String> list = new SingletonList<>();
//         list.set(0, null);
//         assertEquals(1, list.size(), "Size should be 1 after setting a null element");
//     }

//     @Test
//     void sizeRemainsUnchangedAfterUnsupportedAddOperation() {
//         SingletonList<String> list = new SingletonList<>("x");
//         assertThrows(UnsupportedOperationException.class, () -> list.add(0, "y"));
//         assertEquals(1, list.size(), "Size should remain 1 after an unsupported add operation");
//     }

//     @Test
//     void sizeRemainsUnchangedAfterUnsupportedRemoveOperation() {
//         SingletonList<String> list = new SingletonList<>("x");
//         assertThrows(UnsupportedOperationException.class, () -> list.remove(0));
//         assertEquals(1, list.size(), "Size should remain 1 after an unsupported remove operation");
//     }

    /**
     * Group: SingletonList.size()
     * Verifies that size() reflects the internal state after using add(T) with
     * both a regular value and a null value.
     */
//     @ParameterizedTest(name = "[{index}] add({0}) → expected size {1}")
//     @MethodSource("provideAddAndExpectedSize")
//     void sizeAfterAdd_T_Element(Object element, int expectedSize) {
//         @SuppressWarnings("unchecked")
//         SingletonList<Object> list = new SingletonList<>();
//         // add(T) returns boolean according to List contract; we ignore the return value.
//         list.add(element);
//         assertEquals(expectedSize, list.size(), () -> "After add(" + element + ") size should be " + expectedSize);
//     }

    /**
     * Group: SingletonList.size()
     * After adding an element, calling clear() must reset the internal sentinel,
     * resulting in size() returning 0.
     */
//     @Test
//     void sizeAfterAddThenClear() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("temp");
//         list.clear();
//         assertEquals(0, list.size(), "Size should be 0 after clear() following an add");
//     }

    /**
     * Group: SingletonList.size() after add(int, T)
     * Verifies that inserting at index 0 works for both non‑null and null values.
     */
//     @ParameterizedTest(name = "[{index}] add(0, {0}) → expected size {1}")
//     @MethodSource("provideAddAtIndexAndExpectedSize")
//     void sizeAfterAddAtIndex_Element(Object element, int expectedSize) {
//         @SuppressWarnings("unchecked")
//         SingletonList<Object> list = new SingletonList<>();
//         list.add(0, element);
//         assertEquals(expectedSize, list.size(), () -> "After add(0, " + element + ") size should be " + expectedSize);
//     }

    @Override
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public E get(int index) {
//         if (index != 0 || size() == 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
//         }
//         // may be null – that is fine
//         return (E) element;
//     }

//     @Override
//     public E set(int index, E e) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         // will throw if list was empty
//         E previous = get(0);
//         // null is a legitimate stored value
//         element = e;
//         return previous;
//     }

    /**
     * Adds {@code e} to the list if it is currently empty.
     *
     * @throws UnsupportedOperationException if the list already contains an element
     */
//     @Override
//     public boolean add(E e) {
//         if (size() == 1) {
//             throw new UnsupportedOperationException("Cannot add items to SingletonList");
//         }
//         // null is allowed
//         element = e;
//         return true;
//     }

    /**
     * Adds {@code e} at the specified position. Only index {@code 0} is valid and
     * only when the list is empty.
     *
     * @throws IndexOutOfBoundsException   if {@code index != 0}
     * @throws UnsupportedOperationException if the list already contains an element
     */
//     @Override
//     public void add(int index, E e) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         if (size() == 1) {
//             throw new UnsupportedOperationException("Cannot add items to SingletonList");
//         }
//         // null is allowed
//         element = e;
//     }

    /**
     * Removes the element at the specified position. This operation is not
     * supported because a {@code SingletonList} can only be cleared via {@link #clear()}.
     *
     * @throws UnsupportedOperationException always
     */
//     @Override
//     public E remove(int index) {
//         throw new UnsupportedOperationException("Cannot remove items from SingletonList");
//     }

    /**
     * Clears the list, returning it to the un‑initialized state.
     */
    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

    @Override
    public boolean contains(Object o) {
        if (size() == 0) {
            return false;
        }
        return (element == null) ? o == null : element.equals(o);
    }

//     @Override
//     public Iterator<E> iterator() {
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<E> listIterator(final int startIndex) {
//         if (startIndex < 0 || startIndex > size()) {
//             throw new IndexOutOfBoundsException("Index: " + startIndex);
//         }
//         return new ListIterator<E>() {
// 
//             private boolean visited = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return !visited && size() == 1;
//             }
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public E next() {
//                 if (!hasNext()) {
//                     throw new java.util.NoSuchElementException();
//                 }
//                 visited = true;
//                 return (E) element;
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return false;
//             }
// 
//             @Override
//             public E previous() {
//                 throw new java.util.NoSuchElementException();
//             }
// 
//             @Override
//             public int nextIndex() {
//                 return visited ? 1 : 0;
//             }
// 
//             @Override
//             public int previousIndex() {
//                 return -1;
//             }
// 
//             @Override
//             public void remove() {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public void set(E e) {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public void add(E e) {
//                 throw new UnsupportedOperationException();
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        if (size() == 0) {
            return new Object[0];
        }
        return new Object[] { element };
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size()) {
            // create a new array of the same runtime type
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size());
        }
        if (size() == 1) {
            a[0] = (T) element;
        }
        if (a.length > size()) {
            a[size()] = null;
        }
        return a;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         if (c.isEmpty()) {
//             return false;
//         }
//         if (c.size() > 1) {
//             throw new UnsupportedOperationException("SingletonList can hold at most one element");
//         }
//         return add(c.iterator().next());
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         if (c.isEmpty()) {
//             return false;
//         }
//         if (c.size() > 1) {
//             throw new UnsupportedOperationException("SingletonList can hold at most one element");
//         }
//         add(index, c.iterator().next());
//         return true;
//     }
}