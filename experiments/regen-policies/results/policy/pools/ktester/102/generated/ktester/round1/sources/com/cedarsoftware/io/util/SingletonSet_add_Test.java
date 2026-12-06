package com.cedarsoftware.io.util;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

// class SingletonSetAddTest extends AbstractSet<T> {

    private SingletonSet<String> emptySet;

    private SingletonSet<String> prefilledSet;

    /**
     * sentinel used to indicate that the set has not been initialised
     */
    static final Object UNINITIALIZED = new Object();

    /**
     * the single element stored in the set, or UNINITIALIZED if the set is empty
     */
//     private T element;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh empty SingletonSet for each test
        emptySet = new SingletonSet<>();
        // Create a SingletonSet that already contains an element
        prefilledSet = new SingletonSet<>("alreadyPresent");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        emptySet = null;
        prefilledSet = null;
    }

//     static Stream<Arguments> successfulAdditionProvider() {
//         return Stream.of(Arguments.of(42), Arguments.of((Object) null));
//     }

//     @Test
//     @DisplayName("add(T) succeeds when set is empty")
//     void testAddSucceedsOnEmptySet() {
//         // given
//         String element = "firstElement";
//         // when
//         boolean added = emptySet.add(element);
//         // then
//         assertTrue(added, "add should return true for the first element");
//         assertEquals(1, emptySet.size(), "size should be 1 after adding an element");
//         assertTrue(emptySet.contains(element), "set should contain the added element");
//     }

//     @Test
//     @DisplayName("add(T) throws UnsupportedOperationException when set already has an element")
//     void testAddFailsWhenAlreadyHasElement() {
//         // given
//         String newElement = "newElement";
//         // when / then
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> prefilledSet.add(newElement), "add should throw UnsupportedOperationException when set already contains an element");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//         // Ensure original element is still present and size unchanged
//         assertEquals(1, prefilledSet.size());
//         assertTrue(prefilledSet.contains("alreadyPresent"));
//     }

//     @Test
//     @DisplayName("add(T) on a set constructed with null behaves like an empty set")
//     void testAddOnNullConstructedSet() {
//         // given
//         SingletonSet<String> nullConstructed = new SingletonSet<>(null);
//         String element = "first";
//         // when
//         boolean added = nullConstructed.add(element);
//         // then
//         assertTrue(added);
//         assertEquals(1, nullConstructed.size());
//         assertTrue(nullConstructed.contains(element));
//     }

//     @Test
//     @DisplayName("add(T) throws when adding null after set is already initialized")
//     void testAddNullAfterInitializedThrows() {
//         // given
//         // prefilledSet already contains a non‑null element
//         // when / then
//         assertThrows(UnsupportedOperationException.class, () -> prefilledSet.add(null));
//     }

    /**
     * Group: "add method - successful addition"
     * Verifies that the first call to {@code add} on an empty set returns {@code true}
     * and stores the supplied value (including {@code null}).
     */
//     @ParameterizedTest(name = "[{index}] add({0}) on empty set returns true")
//     @MethodSource("successfulAdditionProvider")
//     void testAddSuccessfulFirstElement(Object value) {
//         // Use a fresh empty set with the appropriate generic type
//         @SuppressWarnings("unchecked")
//         SingletonSet<Object> set = new SingletonSet<>();
//         boolean result = set.add(value);
//         assertTrue(result, "add should return true for the first element");
//         assertEquals(1, set.size(), "size must be 1 after first addition");
//         assertTrue(set.contains(value), "set must contain the element that was added");
//     }

    /**
     * Group: "add method - adding second element throws UnsupportedOperationException"
     * After a successful first addition, any subsequent call to {@code add}
     * must throw {@code UnsupportedOperationException}.
     */
//     @Test
//     @DisplayName("add second element after successful first addition throws")
//     void testAddSecondElementThrows() {
//         SingletonSet<Integer> set = new SingletonSet<>();
//         assertTrue(set.add(42), "first addition should succeed");
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add(99), "second addition must throw UnsupportedOperationException");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//         // Verify state unchanged
//         assertEquals(1, set.size());
//         assertTrue(set.contains(42));
//     }

    /**
     * Group: "add method - adding after null first element throws UnsupportedOperationException"
     * When the first stored element is {@code null}, any later call to {@code add}
     * must still fail.
     */
//     @Test
//     @DisplayName("add after null first element throws")
//     void testAddAfterNullFirstElementThrows() {
//         SingletonSet<String> set = new SingletonSet<>();
//         assertTrue(set.add(null), "adding null as the first element should succeed");
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add("anyValue"), "adding after a null first element must throw");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//         // Verify state unchanged (still contains null)
//         assertEquals(1, set.size());
//         assertTrue(set.contains(null));
//     }

    /**
     * Group: "add method - adding same element again throws UnsupportedOperationException"
     * Even if the same value is supplied, the set rejects a second addition.
     */
//     @Test
//     @DisplayName("add same element again throws")
//     void testAddSameElementAgainThrows() {
//         SingletonSet<Integer> set = new SingletonSet<>();
//         assertTrue(set.add(42), "first addition should succeed");
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add(42), "adding the same element again must throw");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//         // State must remain unchanged
//         assertEquals(1, set.size());
//         assertTrue(set.contains(42));
//     }

    /**
     * Group: "add method - state unchanged after failed add"
     * After a failed second addition, the original element must still be present
     * and the iterator must return it.
     */
//     @Test
//     @DisplayName("state unchanged after failed second add")
//     void testStateUnchangedAfterFailedAdd() {
//         SingletonSet<Integer> set = new SingletonSet<>();
//         assertTrue(set.add(42), "first addition should succeed");
//         // Attempt a second addition that must fail
//         assertThrows(UnsupportedOperationException.class, () -> set.add(100));
//         // Verify the internal state has not been overwritten
//         assertEquals(1, set.size(), "size must remain 1 after failed add");
//         assertTrue(set.contains(42), "original element must still be present");
//         // Verify iterator returns the original element
//         var it = set.iterator();
//         assertTrue(it.hasNext(), "iterator should have an element");
//         assertEquals(42, it.next(), "iterator should return the original element");
//         assertFalse(it.hasNext(), "iterator should contain exactly one element");
//     }

    /**
     * Adds the supplied element to the set.
     *
     * @return {@code true} if the element was added; never {@code false}
     * @throws UnsupportedOperationException if the set already contains an element
     */
//     @Override
//     public boolean add(T e) {
//         if (this.element == UNINITIALIZED) {
//             // may be null – that is allowed for the first element
//             this.element = e;
//             return true;
//         }
//         throw new UnsupportedOperationException("Cannot add item to singleton set");
//     }

    /**
     * Returns {@code true} if this set contains the specified element.
     * Handles the case where the stored element is {@code null}.
     */
    @Override
    public boolean contains(Object o) {
        if (this.element == UNINITIALIZED) {
            return false;
        }
        // element may be null – compare safely
        return Objects.equals(this.element, o);
    }

    /**
     * Returns the number of elements in this set (0 or 1).
     */
    @Override
    public int size() {
        return (this.element == UNINITIALIZED) ? 0 : 1;
    }

    /**
     * Returns an iterator over the single element (if present).
     */
//     @Override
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
//             public T next() {
//                 if (!hasNext) {
//                     throw new NoSuchElementException();
//                 }
//                 hasNext = false;
//                 return element;
//             }
//         };
//     }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException("remove is not supported by SingletonSet");
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         throw new UnsupportedOperationException("addAll is not supported by SingletonSet");
//     }

//     @Override
//     public void clear() {
//         // resetting to the empty state is allowed – it does not violate the
//         // “singleton” nature of the collection.
//         //noinspection unchecked
//         this.element = (T) UNINITIALIZED;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException("retainAll is not supported by SingletonSet");
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException("removeAll is not supported by SingletonSet");
    }
}