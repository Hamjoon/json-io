package com.cedarsoftware.io.util;

import java.io.Serializable;
import java.util.AbstractList;
import java.util.Collections;
import java.util.List;
import java.util.RandomAccess;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_get_Test extends AbstractList<T> implements RandomAccess, Serializable {

    /**
     * Instance under test – created fresh for each test method.
     */
    private SingletonList<String> listWithElement;

    private SingletonList<String> emptyList;

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel object used to indicate that the list has no element.
     */
    static final Object UNINITIALIZED = new Object();

    /**
     * The sole element of the list, or {@code UNINITIALIZED} if the list is empty.
     */
//     private T element = (T) UNINITIALIZED;

//     @BeforeEach
    void setupBeforeEach() {
        // A list that has been initialized with a non‑null element.
        listWithElement = new SingletonList<>("hello");
        // A list created with the no‑arg constructor – its element is UNINITIALIZED.
        emptyList = new SingletonList<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        listWithElement = null;
        emptyList = null;
    }

//     @Test
//     @DisplayName("get(0) returns the stored element when list is initialized")
//     void getReturnsElementWhenInitialized() {
//         // given
//         // (listWithElement already contains "hello")
//         // when
//         String result = listWithElement.get(0);
//         // then
//         assertEquals("hello", result, "The element returned by get(0) should match the stored value.");
//     }

//     @Test
//     @DisplayName("get(0) throws IndexOutOfBoundsException when element is UNINITIALIZED")
//     void getThrowsWhenUninitialized() {
//         // given
//         // (emptyList has UNINITIALIZED element)
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> emptyList.get(0), "Calling get(0) on an uninitialized SingletonList must throw IndexOutOfBoundsException.");
//     }

//     @Test
//     @DisplayName("get(non‑zero index) always throws IndexOutOfBoundsException")
//     void getThrowsForNonZeroIndex() {
//         // Test a few non‑zero (including negative) indices.
//         int[] indices = { -1, 1, 2 };
//         // populated list
//         assertAll(() -> {
//             for (int index : indices) {
//                 assertThrows(IndexOutOfBoundsException.class, () -> listWithElement.get(index), "Index " + index + " should be out of bounds for a populated SingletonList.");
//             }
//         }, // empty list
//         () -> {
//             for (int index : indices) {
//                 assertThrows(IndexOutOfBoundsException.class, () -> emptyList.get(index), "Index " + index + " should be out of bounds for an empty SingletonList.");
//             }
//         });
//     }

//     @Test
//     @DisplayName("get(0) returns the new element after set replaces the old one")
//     void getAfterSetReplacesElement() {
//         // given
//         SingletonList<String> list = new SingletonList<>("oldValue");
//         // when
//         list.set(0, "newValue");
//         // then
//         assertEquals("newValue", list.get(0), "After set(0, \"newValue\"), get(0) must return \"newValue\".");
//     }

//     @Test
//     @DisplayName("get(0) returns null when the stored element is null")
//     void getReturnsNullWhenElementIsNull() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         // add a null element
//         list.add(null);
//         // when / then
//         assertNull(list.get(0), "A stored null element should be returned as null.");
//     }

//     @Test
//     @DisplayName("get(0) throws after clear() resets the internal element")
//     void getThrowsAfterClear() {
//         // given
//         SingletonList<String> list = new SingletonList<>("toBeCleared");
//         // resets element to UNINITIALIZED
//         list.clear();
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After clear(), get(0) must throw IndexOutOfBoundsException.");
//     }

//     @Test
//     @DisplayName("get(0) throws after remove(0) resets the internal element")
//     void getThrowsAfterRemove() {
//         // given
//         SingletonList<String> list = new SingletonList<>("toBeRemoved");
//         // should reset element to UNINITIALIZED
//         list.remove(0);
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> list.get(0), "After remove(0), get(0) must throw IndexOutOfBoundsException.");
//     }

//     @Test
//     @DisplayName("get(0) throws for negative index even when list is initialized")
//     void getThrowsForNegativeIndex() {
//         // This test is covered by the parameterized test above (index = -1),
//         // but we keep a dedicated, readable test for documentation purposes.
//         assertThrows(IndexOutOfBoundsException.class, () -> listWithElement.get(-1), "Negative indices must always cause IndexOutOfBoundsException.");
//     }

//     @Override
//     public T get(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         if (element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException("SingletonList is empty");
//         }
//         return element;
//     }

    @Override
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

//     @Override
//     public T set(int index, T newElement) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         // get(0) will throw if the list is empty – this matches List#set contract.
//         T old = get(0);
//         this.element = newElement;
//         return old;
//     }

//     @Override
//     public void add(int index, T newElement) {
//         if (size() != 0) {
//             throw new UnsupportedOperationException("SingletonList can contain only one element");
//         }
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         this.element = newElement;
//     }

//     @Override
//     public T remove(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         if (element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException("SingletonList is empty");
//         }
//         T old = element;
//         element = (T) UNINITIALIZED;
//         return old;
//     }

//     @Override
//     public void clear() {
//         element = (T) UNINITIALIZED;
//     }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         // Validate bounds according to List contract.
//         if (fromIndex < 0 || toIndex > size() || fromIndex > toIndex) {
//             throw new IndexOutOfBoundsException();
//         }
//         // Empty sub‑list.
//         if (fromIndex == toIndex) {
//             return Collections.emptyList();
//         }
//         // Sub‑list of size 1 is the list itself.
//         return this;
//     }
}