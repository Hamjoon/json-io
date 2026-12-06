package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Collections;
import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_get_Test extends AbstractList<T> {

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel value that indicates the list has no element.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds either UNINITIALIZED, null, or a non‑null element.
     */
    private Object element = UNINITIALIZED;

//     @Test
//     void getReturnsElementWhenInitialized() {
//         SingletonList<String> list = new SingletonList<>("hello");
//         String result = list.get(0);
//         assertEquals("hello", result);
//     }

//     @Test
//     void getThrowsWhenIndexIsNotZero() {
//         SingletonList<String> list = new SingletonList<>("a");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
//     }

//     @Test
//     void getThrowsWhenListIsUninitialized() {
//         SingletonList<String> list = new SingletonList<>();
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "Uninitialized list must throw IndexOutOfBoundsException for index 0");
//     }

//     @Test
//     void getReturnsNullAfterSettingNull() {
//         SingletonList<String> list = new SingletonList<>();
//         list.set(0, null);
//         String result = list.get(0);
//         assertNull(result);
//     }

//     @Test
//     void getReturnsInitializedElement() {
//         SingletonList<String> list = new SingletonList<>("testValue");
//         String result = list.get(0);
//         assertEquals("testValue", result, "get(0) should return the element supplied at construction");
//     }

//     @Test
//     void getThrowsWhenIndexGreaterThanZero() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("only");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(1), "Any index other than 0 must throw IndexOutOfBoundsException even if element exists");
//     }

//     @Test
//     void getThrowsWhenIndexIsNegative() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("elem");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(-5), "Negative indices must throw IndexOutOfBoundsException");
//     }

//     @Test
//     void getReturnsNullAfterAddingNull() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add(null);
//         String result = list.get(0);
//         assertNull(result, "get(0) should return null when the stored element is null");
//     }

//     @Test
//     void getReturnsNewValueAfterSet() {
//         SingletonList<String> list = new SingletonList<>();
//         list.set(0, "newValue");
//         String result = list.get(0);
//         assertEquals("newValue", result, "After set(0, \"newValue\"), get(0) must return the new value");
//     }

//     @Test
//     void getThrowsAfterClear() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("toBeCleared");
//         list.clear();
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After clear(), the list is uninitialized and get(0) must throw");
//     }

//     @Test
//     void getThrowsAfterRemoveByIndex() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("toBeRemoved");
//         list.remove(0);
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After remove(0), the list is uninitialized and get(0) must throw");
//     }

//     @Test
//     void getReturnsElementAddedViaAddAtIndex() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add(0, "addedViaIndex");
//         String result = list.get(0);
//         assertEquals("addedViaIndex", result, "add(0, \"addedViaIndex\") should store the element so that get(0) returns it");
//     }

//     @Test
//     void getThrowsForIntegerMaxValueIndex() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("elem");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(Integer.MAX_VALUE), "Integer.MAX_VALUE is always out of bounds for a singleton list");
//     }

//     @ParameterizedTest(name = "get throws for negative index {0}")
//     @CsvSource({ // Integer.MIN_VALUE
//     "-1", "-2147483648" })
//     void getThrowsForVariousNegativeIndices(int index) {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("elem");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(index), "Negative index " + index + " must throw IndexOutOfBoundsException");
//     }

//     @Test
//     void getThrowsAfterRemoveObject() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("toRemove");
//         list.remove((Object) "toRemove");
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After remove(Object), the list should be uninitialized and get(0) must throw");
//     }

//     @Test
//     void getThrowsAfterRemoveAll() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("elem");
//         Collection<String> toRemove = Collections.singleton("elem");
//         list.removeAll(toRemove);
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After removeAll containing the element, the list becomes uninitialized");
//     }

//     @Test
//     void getThrowsAfterRetainAllExcludingElement() {
//         SingletonList<String> list = new SingletonList<>();
//         list.add("elem");
//         Collection<String> retain = Collections.emptySet();
//         list.retainAll(retain);
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After retainAll that excludes the element, the list becomes uninitialized");
//     }

//     @Test
//     void getThrowsAfterAddAllEmptyCollection() {
//         SingletonList<String> list = new SingletonList<>();
//         list.addAll(Collections.emptyList());
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "addAll with an empty collection must leave the list uninitialized");
//     }

    @Override
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

//     @Override
//     public T get(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("SingletonList only supports index 0");
//         }
//         if (element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException("SingletonList is uninitialized");
//         }
//         @SuppressWarnings("unchecked")
//         T value = (T) element;
//         return value;
//     }

//     @Override
//     public T set(int index, T value) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("SingletonList only supports index 0");
//         }
//         @SuppressWarnings("unchecked")
//         T // old may be null or UNINITIALIZED (treated as null)
//         old = (T) element;
//         // value may be null
//         element = value;
//         return old;
//     }

//     @Override
//     public boolean add(T e) {
//         if (element != UNINITIALIZED) {
//             throw new IllegalStateException("SingletonList already contains an element");
//         }
//         // e may be null
//         element = e;
//         return true;
//     }

//     @Override
//     public void add(int index, T e) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("SingletonList only supports index 0");
//         }
//         add(e);
//     }

//     @Override
//     public T remove(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("SingletonList only supports index 0");
//         }
//         if (element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException("SingletonList is uninitialized");
//         }
//         @SuppressWarnings("unchecked")
//         T old = (T) element;
//         element = UNINITIALIZED;
//         return old;
//     }

    @Override
    public boolean remove(Object o) {
        if (element != UNINITIALIZED && Objects.equals(element, o)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    @Override
    public void clear() {
        element = UNINITIALIZED;
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c.isEmpty()) {
//             // nothing to add – list stays uninitialized
//             return false;
//         }
//         if (c.size() > 1) {
//             throw new IllegalArgumentException("SingletonList can contain at most one element");
//         }
//         if (element != UNINITIALIZED) {
//             throw new IllegalStateException("SingletonList already contains an element");
//         }
//         // may be null
//         element = c.iterator().next();
//         return true;
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (element != UNINITIALIZED && c.contains(element)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (element != UNINITIALIZED && !c.contains(element)) {
            element = UNINITIALIZED;
            return true;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return element != UNINITIALIZED && Objects.equals(element, o);
    }

    @Override
    public int indexOf(Object o) {
        return contains(o) ? 0 : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return indexOf(o);
    }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         // The only valid sub‑list is the empty list or the whole list.
//         if (fromIndex < 0 || toIndex > size() || fromIndex > toIndex) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (fromIndex == toIndex) {
//             return Collections.emptyList();
//         }
//         // fromIndex == 0 && toIndex == 1
//         return Collections.singletonList(get(0));
//     }

//     @Override
//     public Iterator<T> iterator() {
//         // AbstractList already provides a correct iterator
//         return super.iterator();
//     }
}