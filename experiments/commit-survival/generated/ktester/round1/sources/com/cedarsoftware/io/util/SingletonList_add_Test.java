package com.cedarsoftware.io.util;

import java.util.AbstractList;
import java.util.RandomAccess;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_add_Test extends AbstractList<T> implements RandomAccess {

    /**
     * Sentinel object used to represent the empty (uninitialized) state.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds the single element or the sentinel when empty.
     */
    private Object element = UNINITIALIZED;

//     @Test
//     void add_WhenListIsEmpty_ShouldStoreElementAndReturnTrue() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         // when
//         boolean result = list.add("first");
//         // then
//         assertTrue(result, "add should return true for the first element");
//         assertEquals(1, list.size(), "size should be 1 after adding an element");
//         assertEquals("first", list.get(0), "the stored element should be retrievable via get(0)");
//     }

//     @Test
//     void add_WhenListAlreadyContainsElement_ShouldThrowUnsupportedOperationException() {
//         // given
//         SingletonList<Integer> list = new SingletonList<>(42);
//         // when / then
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add(99), "add should throw UnsupportedOperationException when a second element is added");
//         assertEquals("Cannot add item to singleton list", ex.getMessage());
//         // ensure original element is unchanged
//         assertEquals(1, list.size(), "size should remain 1");
//         assertEquals(42, list.get(0), "original element should remain unchanged");
//     }

//     @Test
//     void add_NullElementWhenEmpty_ShouldAcceptNullAndReturnTrue() {
//         // given
//         SingletonList<Object> list = new SingletonList<>();
//         // when
//         boolean result = list.add(null);
//         // then
//         assertTrue(result, "add should return true when adding null as the first element");
//         assertEquals(1, list.size(), "size should be 1 after adding null");
//         assertNull(list.get(0), "the stored element should be null");
//     }

    /**
     * After a successful add, calling {@code clear()} should reset the list to the
     * uninitialized state, allowing a new element to be added.
     */
//     @Test
//     void add_AfterClear_ShouldSucceedAgain() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         assertTrue(list.add("first"), "initial add must succeed");
//         assertEquals(1, list.size(), "size should be 1 after first add");
//         // when
//         list.clear();
//         boolean secondResult = list.add("readded");
//         // then
//         assertTrue(secondResult, "add after clear should return true");
//         assertEquals(1, list.size(), "size should be 1 after adding post‑clear");
//         assertEquals("readded", list.get(0), "element after clear‑add should be the newly added value");
//     }

    /**
     * Removing the sole element via {@code remove(0)} should bring the list back to the
     * uninitialized state, permitting a subsequent {@code add}.
     */
//     @Test
//     void add_AfterRemove_ShouldSucceed() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         assertTrue(list.add("toBeRemoved"), "initial add must succeed");
//         assertEquals(1, list.size(), "size should be 1 after initial add");
//         // when
//         String removed = list.remove(0);
//         assertEquals("toBeRemoved", removed, "remove should return the original element");
//         assertEquals(0, list.size(), "size should be 0 after removal");
//         boolean addResult = list.add("afterRemove");
//         // then
//         assertTrue(addResult, "add after successful remove should return true");
//         assertEquals(1, list.size(), "size should be 1 after re‑adding");
//         assertEquals("afterRemove", list.get(0), "new element should be stored correctly");
//     }

    /**
     * Replacing the stored element via {@code set(0, ...)} does **not** reset the
     * UNINITIALIZED flag. Consequently, a subsequent {@code add} must still throw
     * {@link UnsupportedOperationException}.
     */
//     @Test
//     void add_AfterSet_ShouldThrowUnsupportedOperationException() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         assertTrue(list.add("original"), "initial add must succeed");
//         // when: replace the element using set()
//         String previous = list.set(0, "replaced");
//         assertEquals("original", previous, "set should return the previous element");
//         assertEquals("replaced", list.get(0), "element should be replaced");
//         // then: another add must fail
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add("newAfterSet"), "add after set should still be prohibited");
//         assertEquals("Cannot add item to singleton list", ex.getMessage());
//         // sanity check: list still contains the element set earlier
//         assertEquals(1, list.size(), "size should remain 1");
//         assertEquals("replaced", list.get(0), "element after failed add should remain the one set earlier");
//     }

    /**
     * Verifies that attempting to add a second element when the list already holds one
     * (added in a previous step) results in {@link UnsupportedOperationException}.
     * This mirrors the JSON test case "add(T) - unsupported addition after element present".
     */
//     @Test
//     void add_SecondElementWhenAlreadyPresent_ShouldThrowUnsupportedOperationException() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         assertTrue(list.add("first"), "first add must succeed");
//         // when / then
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.add("second"), "adding a second element must throw");
//         assertEquals("Cannot add item to singleton list", ex.getMessage());
//         // confirm original element unchanged
//         assertEquals(1, list.size(), "size should stay 1");
//         assertEquals("first", list.get(0), "original element must remain");
//     }

    /**
     * Confirms that adding a non‑null element to a freshly instantiated list works as
     * expected (returns true, size becomes 1, element retrievable). This mirrors the
     * JSON test case "add(T) - successful addition to empty list".
     */
//     @Test
//     void add_NonNullWhenEmpty_ShouldReturnTrueAndStoreElement() {
//         // given
//         SingletonList<String> list = new SingletonList<>();
//         // when
//         boolean result = list.add("first");
//         // then
//         assertTrue(result, "add should return true for non‑null first element");
//         assertEquals(1, list.size(), "size should be 1 after addition");
//         assertEquals("first", list.get(0), "stored element should match the added value");
//     }

    /**
     * Verifies that a null element can be added as the singleton value.
     * Mirrors the JSON test case "add(T) - add null element".
     */
//     @Test
//     void add_NullWhenEmpty_ShouldReturnTrueAndStoreNull() {
//         // given
//         SingletonList<Object> list = new SingletonList<>();
//         // when
//         boolean result = list.add(null);
//         // then
//         assertTrue(result, "add should return true when adding null as the first element");
//         assertEquals(1, list.size(), "size should be 1 after adding null");
//         assertNull(list.get(0), "stored element should be null");
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T get(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException();
//         }
//         @SuppressWarnings("unchecked")
//         T value = (T) element;
//         return value;
//     }

    /**
     * {@inheritDoc}
     */
    @Override
    public int size() {
        return element == UNINITIALIZED ? 0 : 1;
    }

    /**
     * Adds the supplied element if the list is currently empty.
     *
     * @throws UnsupportedOperationException if an element is already present
     */
//     @Override
//     public boolean add(T e) {
//         if (element != UNINITIALIZED) {
//             throw new UnsupportedOperationException("Cannot add item to singleton list");
//         }
//         // null is a legitimate value
//         element = e;
//         return true;
//     }

    /**
     * Clears the list, returning it to the uninitialized state.
     *
     * @throws UnsupportedOperationException if the list is already empty
     */
    @Override
    public void clear() {
        if (element == UNINITIALIZED) {
            throw new UnsupportedOperationException("Cannot clear SingletonList");
        }
        element = UNINITIALIZED;
    }

    /**
     * Removes the sole element (index 0) and returns it, resetting the list.
     *
     * @throws UnsupportedOperationException if the list is empty
     * @throws IndexOutOfBoundsException     if the supplied index is not 0
     */
//     @Override
//     public T remove(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (element == UNINITIALIZED) {
//             throw new UnsupportedOperationException("Cannot remove items to SingletonList");
//         }
//         @SuppressWarnings("unchecked")
//         T old = (T) element;
//         element = UNINITIALIZED;
//         return old;
//     }

    /**
     * Replaces the stored element with the supplied value.
     *
     * @throws IndexOutOfBoundsException if the list is empty or index != 0
     */
//     @Override
//     public T set(int index, T e) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (element == UNINITIALIZED) {
//             throw new IndexOutOfBoundsException();
//         }
//         @SuppressWarnings("unchecked")
//         T previous = (T) element;
//         // null is allowed
//         element = e;
//         return previous;
//     }
}