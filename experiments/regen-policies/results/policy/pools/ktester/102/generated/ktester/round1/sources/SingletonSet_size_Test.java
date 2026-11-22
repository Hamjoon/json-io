package com.cedarsoftware.io.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonSet_size_Test {

    private SingletonSet<String> emptySet;

    private SingletonSet<String> nonEmptySet;

    /**
     *  Marker object used to indicate that the set has never been given a value.
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.Objects;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Set;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.Collections;
     * import java.util.Iterator;
     * import org.assertj.core.util.Arrays;
     * import org.junit.jupiter.api.Test;
     * import java.util.Collection;
     * import java.util.stream.Stream;
     * import java.util.Arrays;
     * import org.junit.jupiter.api.extension.ExtendWith;
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     * Holds either {@link #UNINITIALIZED}, {@code null}, or a non‑null element.
     */
    private Object element = UNINITIALIZED;

    @BeforeEach
    void setupBeforeEach() {
        // No‑arg constructor – element stays UNINITIALIZED
        emptySet = new SingletonSet<>();
        // Constructor with a non‑null element – size should be 1
        nonEmptySet = new SingletonSet<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        emptySet = null;
        nonEmptySet = null;
    }

//     static Stream<Arguments> addAllProvider() {
//         return Stream.of(Arguments.of(Collections.singletonList("single"), 1, "single non‑null element"), Arguments.of(Arrays.asList("a", "b", "c"), 1, "multiple elements – only one is stored"), Arguments.of(Collections.singletonList(null), 1, "single null element"));
//     }

//     static Stream<Arguments> retainAllProvider() {
//         return Stream.of(Arguments.of(Collections.singleton("present"), false, 1, "collection contains the stored non‑null element"), Arguments.of(Collections.singleton("other"), false, 0, "collection does NOT contain the stored non‑null element"), Arguments.of(Collections.singleton(null), true, 1, "collection contains null, retaining stored null"), Arguments.of(Collections.singleton("notNull"), true, 0, "collection does NOT contain null, removing stored null"));
//     }

    @Test
    void sizeReturnsZeroWhenSetIsUninitialized() {
        int size = emptySet.size();
        assertEquals(0, size, "size() should return 0 when the SingletonSet has no element");
    }

    @Test
    void sizeReturnsOneWhenSetHasAnElement() {
        int size = nonEmptySet.size();
        assertEquals(1, size, "size() should return 1 when the SingletonSet contains an element");
    }

    @Test
    @DisplayName("size() returns 1 after adding a non‑null element")
    void sizeAfterAddingNonNull() {
        emptySet.add("foo");
        assertEquals(1, emptySet.size(), "size() should be 1 after adding a non‑null element");
    }

    @Test
    @DisplayName("size() returns 1 after adding a null element")
    void sizeAfterAddingNull() {
        emptySet.add(null);
        assertEquals(1, emptySet.size(), "size() should be 1 after adding a null element");
    }

    @Test
    @DisplayName("size() returns 0 after clear()")
    void sizeAfterClear() {
        nonEmptySet.clear();
        assertEquals(0, nonEmptySet.size(), "size() should be 0 after clear()");
    }

//     @ParameterizedTest(name = "{index}: addAll with collection {0}")
//     @MethodSource("addAllProvider")
//     @DisplayName("size() after addAll() with various collections")
//     void sizeAfterAddAll(Collection<String> toAdd, int expectedSize, String description) {
//         SingletonSet<String> set = new SingletonSet<>();
//         set.addAll(toAdd);
//         assertEquals(expectedSize, set.size(), () -> "size() after addAll(): " + description);
//     }

    @Test
    @DisplayName("size() remains 1 after adding a different element")
    void sizeAfterAddingDifferentElement() {
        emptySet.add("first");
        emptySet.add("second");
        assertEquals(1, emptySet.size(), "SingletonSet can hold only one element; size stays 1 after a different add");
    }

    @Test
    @DisplayName("size() remains 1 after adding null then a non‑null element")
    void sizeAfterAddingNullThenNonNull() {
        emptySet.add(null);
        emptySet.add("nowNotNull");
        assertEquals(1, emptySet.size(), "Replacing null with a non‑null still results in size 1");
    }

    @Test
    @DisplayName("size() remains 1 after adding the same element twice")
    void sizeAfterAddingSameElementTwice() {
        emptySet.add("dup");
        emptySet.add("dup");
        assertEquals(1, emptySet.size(), "Adding the same element twice should be a no‑op; size stays 1");
    }

    @Test
    @DisplayName("size() becomes 0 after removing the existing non‑null element")
    void sizeAfterRemovingExistingNonNull() {
        nonEmptySet.remove("element");
        assertEquals(0, nonEmptySet.size(), "Removing the stored element should reset size to 0");
    }

    @Test
    @DisplayName("size() becomes 0 after removing the existing null element")
    void sizeAfterRemovingExistingNull() {
        emptySet.add(null);
        emptySet.remove(null);
        assertEquals(0, emptySet.size(), "Removing a stored null element should reset size to 0");
    }

    @Test
    @DisplayName("size() stays 1 when attempting to remove a missing element")
    void sizeAfterRemovingMissingElement() {
        nonEmptySet.remove("missing");
        assertEquals(1, nonEmptySet.size(), "Removing a non‑existent element must not change size");
    }

    @Test
    @DisplayName("size() stays 0 when removing from an already empty set")
    void sizeAfterRemovingFromEmpty() {
        emptySet.remove("anything");
        assertEquals(0, emptySet.size(), "Removing from an empty set must keep size at 0");
    }

//     @ParameterizedTest(name = "{index}: retainAll with collection {0}")
//     @MethodSource("retainAllProvider")
//     @DisplayName("size() after retainAll() with various collections")
//     void sizeAfterRetainAll(Collection<String> retainCollection, boolean initiallyNull, int expectedSize, String description) {
//         SingletonSet<String> set = new SingletonSet<>();
//         if (initiallyNull) {
//             set.add(null);
//         } else {
//             set.add("present");
//         }
//         set.retainAll(retainCollection);
//         assertEquals(expectedSize, set.size(), () -> "retainAll(): " + description);
//     }

    @Test
    @DisplayName("size() repeatedly returns 0 on a newly created empty set")
    void sizeIdempotentEmpty() {
        assertAll(() -> assertEquals(0, emptySet.size()), () -> assertEquals(0, emptySet.size()), () -> assertEquals(0, emptySet.size()));
    }

    @Test
    @DisplayName("size() repeatedly returns 1 after adding an element")
    void sizeIdempotentAfterAdd() {
        emptySet.add("once");
        assertAll(() -> assertEquals(1, emptySet.size()), () -> assertEquals(1, emptySet.size()), () -> assertEquals(1, emptySet.size()));
    }

    @Test
    @DisplayName("size() repeatedly returns 0 after clear()")
    void sizeIdempotentAfterClear() {
        nonEmptySet.clear();
        assertAll(() -> assertEquals(0, nonEmptySet.size()), () -> assertEquals(0, nonEmptySet.size()), () -> assertEquals(0, nonEmptySet.size()));
    }

    /**
     * Returns {@code true} if the set contains no element.
     */
//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

    /**
     * Returns the number of elements in the set – either {@code 0} or {@code 1}.
     */
//     @Override
//     public int size() {
//         return element == UNINITIALIZED ? 0 : 1;
//     }

    /**
     * Returns {@code true} if the stored element equals {@code o}.
     */
//     @Override
//     public boolean contains(Object o) {
//         if (element == UNINITIALIZED)
//             return false;
//         return Objects.equals(element, o);
//     }

    /**
     * Returns an iterator over the (zero or one) element(s) in the set.
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public Iterator<T> iterator() {
//         if (element == UNINITIALIZED)
//             return Collections.emptyIterator();
//         return (Iterator<T>) Collections.singleton(element).iterator();
//     }

    /**
     * Returns an array containing the (single) element, or an empty array if the set is empty.
     */
//     @Override
//     public Object[] toArray() {
//         if (element == UNINITIALIZED)
//             return new Object[0];
//         return new Object[] { element };
//     }

    /**
     * Returns an array containing the (single) element, or an empty array if the set is empty.
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public <E> E[] toArray(E[] a) {
//         if (element == UNINITIALIZED) {
//             if (a.length > 0)
//                 a[0] = null;
//             return a;
//         }
//         if (a.length == 0)
//             a = (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
//         a[0] = (E) element;
//         if (a.length > 1)
//             a[1] = null;
//         return a;
//     }

    /**
     * Adds the supplied element to the set if the set is currently empty.
     * If the set already contains an element, the operation is a no‑op.
     *
     * @return {@code true} if the set changed as a result of the call
     */
//     @Override
//     public boolean add(T e) {
//         if (element == UNINITIALIZED) {
//             // e may be null – that's fine
//             element = e;
//             return true;
//         }
//         // already has an element; if it's equal to the new one we consider the set unchanged
//         return false;
//     }

    /**
     * Removes the supplied element if it is the one stored in the set.
     *
     * @return {@code true} if the set changed as a result of the call
     */
//     @Override
//     public boolean remove(Object o) {
//         if (element == UNINITIALIZED)
//             return false;
//         if (Objects.equals(element, o)) {
//             element = UNINITIALIZED;
//             return true;
//         }
//         return false;
//     }

    /**
     * Clears the set, making it empty.
     */
//     @Override
//     public void clear() {
//         element = UNINITIALIZED;
//     }

    /**
     * Adds all elements from the supplied collection, but only the first element
     * is actually stored (and only if the set is currently empty). Subsequent
     * elements are ignored because the set can hold at most one item.
     *
     * @return {@code true} if the set changed as a result of the call
     */
//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         if (c == null || c.isEmpty())
//             return false;
//         if (element != UNINITIALIZED)
//             // already holds something – cannot add another
//             return false;
//         Iterator<? extends T> it = c.iterator();
//         if (it.hasNext()) {
//             // may be null – allowed
//             element = it.next();
//             return true;
//         }
//         return false;
//     }

    /**
     * Retains the stored element only if the supplied collection contains it.
     * If the collection does not contain the element, the set becomes empty.
     *
     * @return {@code true} if the set changed as a result of the call
     */
//     @Override
//     public boolean retainAll(Collection<?> c) {
//         if (element == UNINITIALIZED)
//             // nothing to retain
//             return false;
//         if (c.contains(element))
//             // still present – no change
//             return false;
//         element = UNINITIALIZED;
//         return true;
//     }

    /**
     * Removes all elements that are also contained in the supplied collection.
     */
//     @Override
//     public boolean removeAll(Collection<?> c) {
//         if (element == UNINITIALIZED)
//             return false;
//         if (c.contains(element)) {
//             element = UNINITIALIZED;
//             return true;
//         }
//         return false;
//     }

    /**
     * Returns {@code true} if the set contains all elements of the supplied collection.
     */
//     @Override
//     public boolean containsAll(Collection<?> c) {
//         if (c.isEmpty())
//             return true;
//         if (element == UNINITIALIZED)
//             return false;
//         // Since this set can hold only one element, it can contain all of c only
//         // when c has exactly one element equal to the stored one.
//         if (c.size() == 1)
//             return Objects.equals(element, c.iterator().next());
//         return false;
//     }

    /**
     * Equality based on the single stored element.
     */
//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> other = (Set<?>) o;
//         if (size() != other.size())
//             return false;
//         if (isEmpty())
//             return true;
//         // both sets have exactly one element
//         Object otherElem = other.iterator().next();
//         return Objects.equals(element, otherElem);
//     }

    /**
     * Hash code consistent with {@link Set#hashCode()}.
     */
//     @Override
//     public int hashCode() {
//         return element == UNINITIALIZED ? 0 : Objects.hashCode(element);
//     }

    @Override
    public String toString() {
        if (element == UNINITIALIZED)
            return "[]";
        return "[" + element + "]";
    }
}