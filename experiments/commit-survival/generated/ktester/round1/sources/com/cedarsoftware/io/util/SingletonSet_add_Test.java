package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
// class SingletonSetAddTest implements Set<T> {

    /**
     * Instance of the class under test, created fresh for each test method.
     */
    private SingletonSet<String> emptySet;

    /**
     * Instance pre‑populated with an element, used for the failure scenario.
     */
    private SingletonSet<String> populatedSet;

    /**
     * Marker object used to indicate that the set is empty.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * The single element stored in the set, or {@code UNINITIALIZED} if empty.
     */
    private Object element = UNINITIALIZED;

//     @BeforeEach
    void setupBeforeEach() {
        // A set that has not yet received an element.
        emptySet = new SingletonSet<>();
        // A set that already contains an element – constructed via the
        // constructor that accepts an initial element.
        populatedSet = new SingletonSet<>("alreadyPresent");
    }

//     @AfterEach
    void teardownAfterEach() {
        emptySet = null;
        populatedSet = null;
    }

//     private static Stream<Arguments> provideElementsForSuccessWhenEmpty() {
//         // null is a valid element for SingletonSet
//         return Stream.of(Arguments.of("firstElement"), Arguments.of((String) null));
//     }

//     private static Stream<Arguments> provideElementsForFailureWhenPopulated() {
//         return Stream.of(Arguments.of("firstElement"), Arguments.of("secondElement"));
//     }

//     private static Stream<Arguments> provideElementsForSuccessAfterClear() {
//         return Stream.of(Arguments.of("firstElement"), Arguments.of((String) null));
//     }

//     @Test
//     @DisplayName("add(T) succeeds when the set is empty")
//     void testAddWhenEmpty() {
//         // given
//         String element = "firstElement";
//         // when
//         boolean result = emptySet.add(element);
//         // then
//         assertTrue(result, "add should return true for the first insertion");
//         assertTrue(emptySet.contains(element), "set should contain the added element");
//         assertEquals(1, emptySet.size(), "size should be 1 after successful add");
//     }

//     @Test
//     @DisplayName("add(T) throws UnsupportedOperationException when the set already contains an element")
//     void testAddWhenAlreadyPopulated() {
//         // given
//         String newElement = "secondElement";
//         // when / then
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> populatedSet.add(newElement), "add should throw UnsupportedOperationException when a second element is added");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//         // Ensure original element is still present and size remains 1
//         assertTrue(populatedSet.contains("alreadyPresent"));
//         assertEquals(1, populatedSet.size());
//     }

    /* --------------------------------------------------------------
     *  Success cases – adding to an empty set (including null)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "add_success_when_set_is_empty: t={0}")
//     @MethodSource("provideElementsForSuccessWhenEmpty")
//     @DisplayName("add(T) succeeds when the set is empty")
//     void testAddSuccessWhenEmpty(String t) {
//         // when
//         boolean result = emptySet.add(t);
//         // then
//         assertTrue(result, "add should return true for the first insertion");
//         assertTrue(emptySet.contains(t), "set should contain the added element");
//         assertEquals(1, emptySet.size(), "size should be 1 after successful add");
//     }

    /* --------------------------------------------------------------
     *  Failure cases – adding when a non‑null element already exists
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "add_failure_when_set_already_has_element: t={0}")
//     @MethodSource("provideElementsForFailureWhenPopulated")
//     @DisplayName("add(T) throws UnsupportedOperationException when the set already contains an element")
//     void testAddFailureWhenAlreadyPopulated(String t) {
//         // when / then
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> populatedSet.add(t), "add should throw UnsupportedOperationException when a second element is added");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//         // verify original element is untouched
//         assertTrue(populatedSet.contains("alreadyPresent"));
//         assertEquals(1, populatedSet.size());
//     }

    /* --------------------------------------------------------------
     *  Failure case – set already contains null
     * -------------------------------------------------------------- */
//     @Test
//     @DisplayName("add(T) throws UnsupportedOperationException when the set already contains null")
//     void testAddFailureWhenSetAlreadyHasNull() {
//         // given: populate the empty set with null
//         assertTrue(emptySet.add(null), "first add of null should succeed");
//         // when / then: any subsequent add (null or non‑null) must fail
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> emptySet.add(null), "adding a second element after a null should throw");
//         assertEquals("Cannot add item to singleton set", ex.getMessage());
//         // sanity checks
//         assertTrue(emptySet.contains(null));
//         assertEquals(1, emptySet.size());
//     }

    /* --------------------------------------------------------------
     *  Success after clear – the set is reset to UNINITIALIZED
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "add_success_after_clear: t={0}")
//     @MethodSource("provideElementsForSuccessAfterClear")
//     @DisplayName("add(T) succeeds after the set has been cleared")
//     void testAddSuccessAfterClear(String t) {
//         // given: put an element in the set and then clear it
//         assertTrue(emptySet.add("temp"), "initial add should succeed");
//         emptySet.clear();
//         // when: add the new element (could be null)
//         boolean result = emptySet.add(t);
//         // then
//         assertTrue(result, "add should return true after clear");
//         assertTrue(emptySet.contains(t), "set should contain the newly added element");
//         assertEquals(1, emptySet.size(), "size should be 1 after adding post‑clear");
//     }

    /**
     * Adds the specified element to this set if it is currently empty.
     *
     * @param e element to be added; may be {@code null}
     * @return {@code true} if the element was added
     * @throws UnsupportedOperationException if the set already contains an element
     */
//     @Override
//     public boolean add(T e) {
//         if (element != UNINITIALIZED) {
//             throw new UnsupportedOperationException("Cannot add item to singleton set");
//         }
//         // store the element (null is allowed)
//         element = e;
//         return true;
//     }

    /**
     * Returns {@code true} if this set contains the specified element.
     *
     * @param o element whose presence is to be tested
     * @return {@code true} if the set contains the element
     */
    @Override
    public boolean contains(Object o) {
        if (element == UNINITIALIZED) {
            return false;
        }
        // element may be null – handle that case explicitly
        return (element == null) ? o == null : element.equals(o);
    }

    /**
     * Removes the element from the set, resetting it to the empty state.
     */
    @Override
    public void clear() {
        // The original code threw an exception; the set should be reusable.
        element = UNINITIALIZED;
    }

    @Override
    public int size() {
        return (element == UNINITIALIZED) ? 0 : 1;
    }

    @Override
    public boolean isEmpty() {
        return element == UNINITIALIZED;
    }

//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean consumed = (element == UNINITIALIZED);
// 
//             @SuppressWarnings("unchecked")
//             @Override
//             public T next() {
//                 if (consumed) {
//                     throw new NoSuchElementException();
//                 }
//                 consumed = true;
//                 return (T) element;
//             }
// 
//             @Override
//             public boolean hasNext() {
//                 return !consumed;
//             }
//         };
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c.isEmpty()) {
//             return false;
//         }
//         if (c.size() > 1) {
//             throw new UnsupportedOperationException("Cannot add more than one element to SingletonSet");
//         }
//         return add(c.iterator().next());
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
    public boolean remove(Object o) {
        if (contains(o)) {
            clear();
            return true;
        }
        return false;
    }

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
        if (isEmpty()) {
            return false;
        }
        if (c.contains(element)) {
            return false;
        }
        clear();
        return true;
    }

    @Override
    public Object[] toArray() {
        return isEmpty() ? new Object[0] : new Object[] { element };
    }

    @SuppressWarnings("unchecked")
    @Override
    public <E> E[] toArray(E[] a) {
        if (a.length == 0) {
            // create a new array of the right size
            return (E[]) java.util.Collections.singleton(element).toArray(a);
        }
        if (isEmpty()) {
            a[0] = null;
            return a;
        }
        a[0] = (E) element;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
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
        return isEmpty() || other.contains(element);
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 0 : (element == null ? 0 : element.hashCode());
    }
}