package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.AbstractSet;
import java.util.NoSuchElementException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class SingletonSetSizeTest extends AbstractSet<T> {

    // Test fixtures
    private SingletonSet<String> nullElementSet;

    private SingletonSet<String> emptySet;

    private SingletonSet<String> populatedSet;

    /**
     * Marker object used to indicate that the set currently holds no element.
     */
    private static final Object UNSET = new Object();

    /**
     * The stored element – may be {@code null}; {@code UNSET} means the set is empty.
     */
    private Object element = UNSET;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a set where the constructor receives a null element.
        nullElementSet = new SingletonSet<>(null);
        // Initialise a set using the no‑arg constructor (empty).
        emptySet = new SingletonSet<>();
        // Initialise a set with a real element.
        populatedSet = new SingletonSet<>("value");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        nullElementSet = null;
        emptySet = null;
        populatedSet = null;
    }

//     static Stream<Arguments> basicBehaviourProvider() {
//         // a newly created set (empty)
//         SingletonSet<String> newlyCreated = new SingletonSet<>();
//         // after add(T) with non‑null
//         SingletonSet<String> afterAdd = new SingletonSet<>();
//         afterAdd.add("elem");
//         // after add(T) then clear()
//         SingletonSet<String> afterAddClear = new SingletonSet<>();
//         afterAddClear.add("elem");
//         afterAddClear.clear();
//         // after adding a null element
//         SingletonSet<String> afterAddNull = new SingletonSet<>();
//         afterAddNull.add(null);
//         return Stream.of(Arguments.of("newly created SingletonSet should have size 0", newlyCreated, 0), Arguments.of("after add(non‑null) size should be 1", afterAdd, 1), Arguments.of("after add then clear size should be 0", afterAddClear, 0), Arguments.of("after add(null) size should be 1", afterAddNull, 1));
//     }

//     static Stream<Arguments> addAllNonEmptyProvider() {
//         return Stream.of(Arguments.of("addAll with ['alpha','beta'] should store first element and size = 1", Arrays.asList("alpha", "beta"), 1), Arguments.of("addAll with [null] should store null and size = 1", Collections.singletonList(null), 1));
//     }

//     static Stream<Arguments> addAllEmptyProvider() {
//         // case 1: newly created set, empty collection
//         SingletonSet<String> emptySet = new SingletonSet<>();
//         // case 2: set already containing an element, empty collection
//         SingletonSet<String> alreadyHasOne = new SingletonSet<>();
//         alreadyHasOne.add("present");
//         return Stream.of(Arguments.of("addAll on empty set with empty collection keeps size 0", emptySet, Collections.emptyList(), 0), Arguments.of("addAll on set with element using empty collection keeps size 1", alreadyHasOne, Collections.emptyList(), 1));
//     }

//     static Stream<Arguments> removeProvider() {
//         // set with element "xyz"
//         SingletonSet<String> setWithXyz = new SingletonSet<>();
//         setWithXyz.add("xyz");
//         // set with null element
//         SingletonSet<String> setWithNull = new SingletonSet<>();
//         setWithNull.add(null);
//         // set with element "keep"
//         SingletonSet<String> setWithKeep = new SingletonSet<>();
//         setWithKeep.add("keep");
//         return Stream.of(Arguments.of("remove exact element should clear the set (size 0)", setWithXyz, "xyz", 0), Arguments.of("remove null when stored element is null should clear the set (size 0)", setWithNull, null, 0), Arguments.of("remove non‑present element should leave size unchanged (1)", setWithKeep, "notPresent", 1));
//     }

//     static Stream<Arguments> duplicateAddProvider() {
//         return Stream.of(Arguments.of("adding same non‑null element twice keeps size 1", "dup", "dup", 1), Arguments.of("adding null twice keeps size 1", null, null, 1));
//     }

//     static Stream<Arguments> addRemoveAddProvider() {
//         return Stream.of(Arguments.of("add 'first', remove it, then add 'second' => size 1", "first", "first", "second", 1), Arguments.of("add null, remove null, then add non‑null => size 1", null, null, "nowNonNull", 1));
//     }

    /**
     * Returns {@code true} if the set currently holds an element.
     */
    private boolean hasElement() {
        return element != UNSET;
    }

//     @Test
//     void sizeReturnsZeroWhenConstructedWithNull() {
//         assertTrue(nullElementSet.isEmpty(), "Set should be empty when constructed with null");
//         assertEquals(0, nullElementSet.size(), "Size should be 0 for a set constructed with null");
//     }

//     @Test
//     void sizeReturnsZeroForDefaultConstructor() {
//         assertTrue(emptySet.isEmpty(), "Set should be empty when created with default constructor");
//         assertEquals(0, emptySet.size(), "Size should be 0 for an empty set");
//     }

//     @Test
//     void sizeReturnsOneWhenElementIsPresent() {
//         assertFalse(populatedSet.isEmpty(), "Set should not be empty when an element is present");
//         assertEquals(1, populatedSet.size(), "Size should be 1 for a set containing an element");
//     }

//     @Test
//     void sizeRemainsOneAfterAddingElementViaAddMethod() {
//         SingletonSet<String> set = new SingletonSet<>();
//         assertTrue(set.add("first"));
//         assertEquals(1, set.size(), "Size should be 1 after adding the first element");
//         assertThrows(UnsupportedOperationException.class, () -> set.add("second"));
//         assertEquals(1, set.size(), "Size should still be 1 after a failed add");
//     }

    // ---------- 1. Basic behaviour ----------
//     @ParameterizedTest(name = "{index} => description=''{0}''")
//     @MethodSource("basicBehaviourProvider")
//     void sizeBasicBehaviour(String description, SingletonSet<String> set, int expected) {
//         assertEquals(expected, set.size(), () -> "Expected size " + expected + " for case: " + description);
//     }

    // ---------- 2. addAll() with non‑empty collection ----------
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("addAllNonEmptyProvider")
//     void sizeAfterAddAllNonEmpty(String description, Collection<String> collection, int expected) {
//         SingletonSet<String> set = new SingletonSet<>();
//         boolean changed = set.addAll(collection);
//         assertTrue(changed, "addAll should report a change for non‑empty collection");
//         assertEquals(expected, set.size(), () -> "Size mismatch after addAll with collection " + collection);
//     }

    // ---------- 3. addAll() with empty collection ----------
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("addAllEmptyProvider")
//     void sizeAfterAddAllEmpty(String description, SingletonSet<String> prefilledSet, Collection<String> emptyCollection, int expected) {
//         boolean changed = prefilledSet.addAll(emptyCollection);
//         assertFalse(changed, "addAll should report no change for empty collection");
//         assertEquals(expected, prefilledSet.size(), () -> "Size should be " + expected + " after addAll(empty)");
//     }

    // ---------- 4. remove() ----------
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("removeProvider")
//     void sizeAfterRemove(String description, SingletonSet<String> set, Object toRemove, int expected) {
//         boolean changed = set.remove(toRemove);
//         // The boolean outcome is not important for the size check; we only verify the final size.
//         assertEquals(expected, set.size(), () -> "After remove(" + toRemove + ") size should be " + expected);
//     }

    // ---------- 5. duplicate add() calls ----------
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("duplicateAddProvider")
//     void sizeAfterDuplicateAdds(String description, Object firstAdd, Object secondAdd, int expected) {
//         SingletonSet<Object> set = new SingletonSet<>();
//         boolean firstChanged = set.add(firstAdd);
//         boolean secondChanged = set.add(secondAdd);
//         assertTrue(firstChanged, "First add must succeed");
//         // second add may return false or throw; we only care about final size
//         assertEquals(expected, set.size(), () -> "After duplicate adds size should be " + expected);
//     }

    // ---------- 6. add‑remove‑add sequence ----------
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("addRemoveAddProvider")
//     void sizeAfterAddRemoveAddSequence(String description, Object firstAdd, Object remove, Object secondAdd, int expected) {
//         SingletonSet<Object> set = new SingletonSet<>();
//         set.add(firstAdd);
//         set.remove(remove);
//         set.add(secondAdd);
//         assertEquals(expected, set.size(), () -> "After add‑remove‑add sequence size should be " + expected);
//     }

    @Override
    public int size() {
        return hasElement() ? 1 : 0;
    }

    @Override
    public boolean isEmpty() {
        return !hasElement();
    }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private boolean consumed = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return hasElement() && !consumed;
//             }
// 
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
//             public void remove() {
//                 throw new UnsupportedOperationException();
//             }
//         };
//     }

    @Override
    public boolean contains(Object o) {
        if (!hasElement()) {
            return false;
        }
        return Objects.equals(element, o);
    }

//     @Override
//     public boolean add(T e) {
//         if (!hasElement()) {
//             // store the new element (may be null)
//             element = e;
//             return true;
//         }
//         // already have an element – if it is equal we simply report no change
//         if (Objects.equals(element, e)) {
//             return false;
//         }
//         // a different element would violate the singleton contract
//         throw new UnsupportedOperationException("Cannot add item to singleton set");
//     }

    @Override
    public boolean remove(Object o) {
        if (!hasElement()) {
            return false;
        }
        if (Objects.equals(element, o)) {
            // clear the stored element
            element = UNSET;
            return true;
        }
        return false;
    }

    @Override
    public void clear() {
        element = UNSET;
    }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c.isEmpty()) {
//             return false;
//         }
//         // Grab the first element from the collection (the contract of this set is to keep only one)
//         T first = null;
//         for (T e : c) {
//             first = e;
//             break;
//         }
//         if (!hasElement()) {
//             // store it (may be null)
//             element = first;
//             return true;
//         }
//         // Set already contains an element – nothing changes
//         return false;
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
}