package com.cedarsoftware.io.util;

import java.util.AbstractList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_get_Test extends AbstractList<T> {

    private SingletonList<String> listWithElement;

    private SingletonList<String> emptyList;

    /**
     * Sentinel object used to denote that the list has not been initialised.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the single element, or {@code UNINITIALIZED} when the list is empty.
     */
    private Object element = UNINITIALIZED;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a list that contains a concrete element.
        listWithElement = new SingletonList<>("hello");
        // Initialise a list that is in its default (empty) state.
        emptyList = new SingletonList<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        listWithElement = null;
        emptyList = null;
    }

    /**
     * Supplies the set of invalid indexes defined in the JSON test cases:
     * -1, 1, Integer.MAX_VALUE
     */
//     private static Stream<Arguments> outOfBoundsIndexProvider() {
//         return Stream.of(Arguments.of(-1), Arguments.of(1), Arguments.of(Integer.MAX_VALUE));
//     }

//     @Test
//     @DisplayName("get(0) returns the stored element when list is initialized")
//     void getReturnsElementWhenInitialized() {
//         // when
//         String result = listWithElement.get(0);
//         // then
//         assertEquals("hello", result, "The element returned by get(0) should match the stored value.");
//     }

//     @Test
//     @DisplayName("get(0) throws IndexOutOfBoundsException when list is uninitialized")
//     void getThrowsWhenUninitialized() {
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> emptyList.get(0), "Calling get(0) on an uninitialized SingletonList should throw IndexOutOfBoundsException");
//     }

//     @Test
//     @DisplayName("get(index) throws IndexOutOfBoundsException for any index other than 0")
//     void getThrowsForNonZeroIndex() {
//         assertAll(() -> assertThrows(IndexOutOfBoundsException.class, () -> listWithElement.get(1), "Index 1 should be out of bounds"), () -> assertThrows(IndexOutOfBoundsException.class, () -> listWithElement.get(-1), "Negative index should be out of bounds"));
//     }

    /**
     * Group: get_success
     * Verify that after adding a value to an otherwise empty list,
     * get(0) returns exactly that value.
     */
//     @Test
//     @DisplayName("get(0) returns the added element")
//     void getSuccessReturnsAddedElement() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         // use the List interface's add method
//         list.add("value");
//         // when
//         String result = list.get(0);
//         // then
//         assertEquals("value", result, "After adding \"value\", get(0) should return the same value.");
//     }

    /**
     * Group: get_nullElement
     * Adding a null element should be allowed and get(0) must return null.
     */
//     @Test
//     @DisplayName("get(0) returns null when a null element was added")
//     void getReturnsNullWhenElementIsNull() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         list.add(null);
//         // when
//         String result = list.get(0);
//         // then
//         assertNull(result, "When null is added, get(0) should return null.");
//     }

    /**
     * Group: get_afterClear
     * After adding an element and clearing the list, the list becomes uninitialized.
     */
//     @Test
//     @DisplayName("get(0) throws after clear()")
//     void getThrowsAfterClear() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         list.add("temp");
//         // now the internal element should be UNINITIALIZED again
//         list.clear();
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After clear(), get(0) must throw IndexOutOfBoundsException.");
//     }

    /**
     * Parameterized test for all out‑of‑bounds index values (negative,
     * greater than zero, and Integer.MAX_VALUE). The list may be either
     * empty or contain a single element – both cases must throw.
     */
//     @ParameterizedTest(name = "[{index}] index = {0}")
//     @MethodSource("outOfBoundsIndexProvider")
//     @DisplayName("get(index) throws IndexOutOfBoundsException for invalid indexes")
//     void getThrowsForInvalidIndexes(int invalidIndex) {
//         // Test against an initialized list
//         assertThrows(IndexOutOfBoundsException.class, () -> listWithElement.get(invalidIndex), () -> "Initialized list should throw for index " + invalidIndex);
//         // Test against an uninitialized (empty) list
//         assertThrows(IndexOutOfBoundsException.class, () -> emptyList.get(invalidIndex), () -> "Uninitialized list should throw for index " + invalidIndex);
//     }

    /**
     * {@inheritDoc}
     * <p>
     * Returns the element at index {@code 0} if the list has been initialised.
     * Any other index, or an empty list, results in {@link IndexOutOfBoundsException}.
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public T get(int index) {
//         if (index != 0 || element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
//         }
//         return (T) element;
//     }

    /**
     * {@inheritDoc}
     * <p>
     * Replaces the element at index {@code 0} with the supplied value and returns the
     * previous element.  If the list is empty, an {@link IndexOutOfBoundsException}
     * is thrown.
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public T set(int index, T newElement) {
//         if (index != 0 || element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
//         }
//         T old = (T) element;
//         element = newElement;
//         return old;
//     }

    /**
     * {@inheritDoc}
     * <p>
     * Adds the supplied element as the sole entry in the list, replacing any
     * existing element.  Always returns {@code true} to conform with the
     * {@link List} contract.
     */
//     @Override
//     public boolean add(T e) {
//         element = e;
//         return true;
//     }

    /**
     * {@inheritDoc}
     * <p>
     * Removes the element at index {@code 0} and returns it.  If the list is empty,
     * an {@link IndexOutOfBoundsException} is thrown.
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public T remove(int index) {
//         if (index != 0 || element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
//         }
//         T old = (T) element;
//         element = UNINITIALIZED;
//         return old;
//     }

    /**
     * Clears the list, resetting it to the uninitialised state.
     */
    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

    /**
     * Returns {@code 0} if the list is empty, otherwise {@code 1}.
     */
    @Override
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean contains(Object o) {
        return size() == 1 && (element == null ? o == null : element.equals(o));
    }

//     @Override
//     public Iterator<T> iterator() {
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<T> listIterator(final int startIndex) {
//         if (startIndex < 0 || startIndex > size()) {
//             throw new IndexOutOfBoundsException("Index: " + startIndex);
//         }
//         return new ListIterator<T>() {
// 
//             private int cursor = startIndex;
// 
//             @Override
//             public boolean hasNext() {
//                 return cursor < size();
//             }
// 
//             @Override
//             public T next() {
//                 if (!hasNext()) {
//                     throw new java.util.NoSuchElementException();
//                 }
//                 cursor++;
//                 return get(cursor - 1);
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return cursor > 0;
//             }
// 
//             @Override
//             public T previous() {
//                 if (!hasPrevious()) {
//                     throw new java.util.NoSuchElementException();
//                 }
//                 cursor--;
//                 return get(cursor);
//             }
// 
//             @Override
//             public int nextIndex() {
//                 return cursor;
//             }
// 
//             @Override
//             public int previousIndex() {
//                 return cursor - 1;
//             }
// 
//             @Override
//             public void remove() {
//                 if (cursor == 0 || element == UNINITIALIZED) {
//                     throw new IllegalStateException();
//                 }
//                 SingletonList.this.clear();
//                 cursor = 0;
//             }
// 
//             @Override
//             public void set(T e) {
//                 if (cursor == 0 || element == UNINITIALIZED) {
//                     throw new IllegalStateException();
//                 }
//                 SingletonList.this.set(cursor - 1, e);
//             }
// 
//             @Override
//             public void add(T e) {
//                 if (size() == 1) {
//                     throw new IllegalStateException("SingletonList can hold only one element");
//                 }
//                 SingletonList.this.add(e);
//                 cursor = 1;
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

    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] a) {
        if (a.length < size()) {
            // create a new array of the required runtime type
            a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size());
        }
        if (size() == 1) {
            a[0] = (E) element;
        }
        if (a.length > size()) {
            a[size()] = null;
        }
        return a;
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c.isEmpty()) {
//             return false;
//         }
//         if (c.size() > 1) {
//             throw new IllegalArgumentException("SingletonList can contain at most one element");
//         }
//         // replace any existing element
//         element = c.iterator().next();
//         return true;
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        if (c.contains(element)) {
            clear();
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (size() == 0) {
            return false;
        }
        if (!c.contains(element)) {
            clear();
            return true;
        }
        return false;
    }
}