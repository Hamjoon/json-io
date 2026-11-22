package com.cedarsoftware.io.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_hashCode_Test {

    /**
     * Sentinel value used to represent an empty list.
     */
    private static final Object UNINITIALIZED = new Object();

    /**
     *  The sole element, or {@link #UNINITIALIZED} when the list is empty.
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.assertj.core.util.Arrays;
     * import java.util.Iterator;
     * import java.util.Collections;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.ListIterator;
     * import java.util.Arrays;
     * import java.util.List;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.function.Supplier;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Objects;
     */
    private Object element = UNINITIALIZED;

    /**
     * Simple custom class with a deterministic hashCode.
     */
    static final class CustomHash {

        @Override
        public int hashCode() {
            return 12345;
        }
    }

    /**
     * Class whose {@code hashCode()} deliberately throws an exception.
     */
    static final class BadHash {

        @Override
        public int hashCode() {
            throw new IllegalStateException("deliberate failure");
        }
    }

    /**
     * Minimal implementation of a list that can hold at most one element.
     */
    static class SingletonList<T> extends AbstractList<T> {

        /**
         * Sentinel object representing an empty list.
         */
        private static final Object UNINITIALIZED = new Object();

        /**
         * Holds the sole element or the sentinel when empty.
         */
        private Object element = UNINITIALIZED;

        /**
         * Helper to validate index 0 when the list is non‑empty.
         */
        private void checkIndex(int index) {
            if (index != 0 || element == UNINITIALIZED) {
                throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
            }
        }

        /**
         * Constructors ----------------------------------------------------
         */
        SingletonList() {
        }

        SingletonList(T value) {
            this.element = value == null ? null : value;
        }

        /**
         * List implementation ----------------------------------------------
         */
        @Override
        public T get(int index) {
            checkIndex(index);
            @SuppressWarnings("unchecked")
            T value = (T) element;
            return value;
        }

        @Override
        public int size() {
            return element == UNINITIALIZED ? 0 : 1;
        }

        @Override
        public T set(int index, T newValue) {
            checkIndex(index);
            @SuppressWarnings("unchecked")
            T old = (T) element;
            element = newValue;
            return old;
        }

        @Override
        public boolean add(T e) {
            if (element != UNINITIALIZED) {
                throw new IllegalStateException("SingletonList can contain only one element");
            }
            element = e;
            modCount++;
            return true;
        }

        @Override
        public void add(int index, T e) {
            if (index != size()) {
                throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
            }
            add(e);
        }

        @Override
        public T remove(int index) {
            checkIndex(index);
            @SuppressWarnings("unchecked")
            T old = (T) element;
            element = UNINITIALIZED;
            modCount++;
            return old;
        }

        @Override
        public void clear() {
            if (element != UNINITIALIZED) {
                element = UNINITIALIZED;
                modCount++;
            }
        }

        @Override
        public int hashCode() {
            if (element == UNINITIALIZED) {
                return 1;
            }
            return Arrays.hashCode(new Object[] { element });
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof List))
                return false;
            List<?> other = (List<?>) o;
            if (size() != other.size())
                return false;
            if (size() == 0)
                return true;
            Object otherElem = other.get(0);
            return Objects.equals(element, otherElem);
        }
    }

    static Stream<Arguments> hashCodeScenarios() {
        return Stream.of(// UNINITIALIZED case – expected constant 1
        Arguments.of((Supplier<SingletonList<String>>) SingletonList::new, 1, "newly created list (UNINITIALIZED)"), // Non‑null element case – delegate to Arrays.hashCode
        Arguments.of((Supplier<SingletonList<String>>) () -> {
            SingletonList<String> l = new SingletonList<>();
            l.add("test");
            return l;
        }, Arrays.hashCode(new Object[] { "test" }), "list with element \"test\""), // Null element case – Arrays.hashCode on a single null yields 31
        Arguments.of((Supplier<SingletonList<String>>) () -> {
            SingletonList<String> l = new SingletonList<>();
            l.add(null);
            return l;
        }, 31, "list with a null element"));
    }

    /**
     * Helper to validate that the supplied index is {@code 0} and that the list is not empty.
     */
    private void checkIndex(int index) {
        if (index != 0 || element == UNINITIALIZED) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size());
        }
    }

    @Test
    void hashCodeWhenElementIsInitializedAndNonNull() {
        // given
        SingletonList<String> list = new SingletonList<>("x");
        // when
        int hash = list.hashCode();
        // then
        assertEquals(Arrays.hashCode(new Object[] { "x" }), hash, "hashCode should delegate to Arrays.hashCode for a non‑null element");
    }

    @Test
    void hashCodeWhenListIsUninitialized() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when
        int hash = list.hashCode();
        // then
        assertEquals(1, hash, "hashCode should return 1 when the internal element is still UNINITIALIZED");
    }

    @Test
    void hashCodeWhenElementIsInitializedToNull() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // set the sole element to null via the public API
        list.set(0, null);
        // when
        int hash = list.hashCode();
        // then
        // Arrays.hashCode treats a null entry as a zero hash, i.e. Arrays.hashCode(new Object[]{null})
        assertEquals(Arrays.hashCode(new Object[] { null }), hash, "hashCode should correctly handle a null element");
    }

    @Test
    void hashCodeConsistencyAcrossCalls() {
        // given
        SingletonList<Integer> list = new SingletonList<>(42);
        // when
        int first = list.hashCode();
        int second = list.hashCode();
        // then
        assertEquals(first, second, "hashCode must be consistent across multiple invocations");
    }

    @Test
    void hashCodeMatchesEqualsContract() {
        // given
        SingletonList<String> listA = new SingletonList<>("value");
        List<String> listB = Collections.singletonList("value");
        // when
        boolean equals = listA.equals(listB);
        int hashA = listA.hashCode();
        int hashB = listB.hashCode();
        // then
        assertTrue(equals, "SingletonList should be equal to a standard singleton list with the same element");
        assertEquals(hashB, hashA, "Equal objects must have equal hash codes");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("hashCodeScenarios")
    void hashCodeVariousScenarios(Supplier<SingletonList<?>> listSupplier, int expected, String description) {
        // given
        SingletonList<?> list = listSupplier.get();
        // when
        int actual = list.hashCode();
        // then
        assertEquals(expected, actual, () -> "hashCode should be " + expected + " for scenario: " + description);
    }

    @Test
    void hashCodeAfterAddingInteger() {
        // given
        SingletonList<Integer> list = new SingletonList<>();
        list.add(42);
        // when
        int hash = list.hashCode();
        // then
        int expected = Arrays.hashCode(new Object[] { 42 });
        assertEquals(expected, hash, "hashCode after adding Integer 42 should be 73");
    }

    @Test
    void hashCodeAfterAddingCustomObject() {
        // given
        SingletonList<CustomHash> list = new SingletonList<>();
        list.add(new CustomHash());
        // when
        int hash = list.hashCode();
        // then
        int expected = Arrays.hashCode(new Object[] { new CustomHash() });
        assertEquals(expected, hash, "hashCode after adding CustomHash should be 12376");
    }

    @Test
    void hashCodeAfterClear() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("x");
        assertNotEquals(1, list.hashCode(), "pre‑condition: hashCode should not be 1 after adding");
        // when
        list.clear();
        // then
        assertEquals(1, list.hashCode(), "hashCode should revert to 1 after clear()");
    }

    @Test
    void hashCodeAfterSet() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add(null);
        // replace with "new"
        list.set(0, "new");
        // when
        int hash = list.hashCode();
        // then
        int expected = Arrays.hashCode(new Object[] { "new" });
        assertEquals(expected, hash, "hashCode after set(0, \"new\") should match Arrays.hashCode for [\"new\"]");
    }

    @Test
    void hashCodeConsistencyMultipleCalls() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("test");
        // when
        int first = list.hashCode();
        int second = list.hashCode();
        int third = list.hashCode();
        // then
        int expected = Arrays.hashCode(new Object[] { "test" });
        assertAll(() -> assertEquals(expected, first, "first call"), () -> assertEquals(expected, second, "second call"), () -> assertEquals(expected, third, "third call"));
    }

    @Test
    void hashCodeAfterRemovingElement() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("a");
        assertNotEquals(1, list.hashCode(), "pre‑condition: hashCode should not be 1 after adding");
        // when
        list.remove(0);
        // then
        assertEquals(1, list.hashCode(), "hashCode should be 1 after the sole element is removed");
    }

    @Test
    void hashCodeExceptionWhenElementHashCodeThrows() {
        // given
        SingletonList<BadHash> list = new SingletonList<>();
        list.add(new BadHash());
        // when / then
        assertThrows(IllegalStateException.class, list::hashCode, "hashCode should propagate IllegalStateException thrown by element's hashCode()");
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public T get(int index) {
//         checkIndex(index);
//         @SuppressWarnings("unchecked")
//         T value = (T) element;
//         return value;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public int size() {
//         return element == UNINITIALIZED ? 0 : 1;
//     }

    /**
     * {@inheritDoc}
     *
     * <p>Only index {@code 0} is valid when the list is non‑empty; otherwise an
     * {@link IndexOutOfBoundsException} is thrown.</p>
     */
//     @Override
//     public T set(int index, T newValue) {
//         checkIndex(index);
//         @SuppressWarnings("unchecked")
//         T old = (T) element;
//         element = newValue;
//         return old;
//     }

    /**
     * {@inheritDoc}
     *
     * <p>The list can accept a single element.  Adding a second element results in
     * an {@link IllegalStateException} because the list can only hold one item.</p>
     */
//     @Override
//     public boolean add(T e) {
//         if (element != UNINITIALIZED) {
//             throw new IllegalStateException("SingletonList can contain only one element");
//         }
//         element = e;
//         modCount++;
//         return true;
//     }

    /**
     * {@inheritDoc}
     *
     * <p>Removes the sole element (if present) and returns it.  After removal the
     * list becomes empty and its {@code hashCode()} returns {@code 1}.</p>
     */
//     @Override
//     public T remove(int index) {
//         checkIndex(index);
//         @SuppressWarnings("unchecked")
//         T old = (T) element;
//         element = UNINITIALIZED;
//         modCount++;
//         return old;
//     }

    /**
     * Clears the list, resetting it to the empty state.
     */
//     @Override
//     public void clear() {
//         if (element != UNINITIALIZED) {
//             element = UNINITIALIZED;
//             modCount++;
//         }
//     }

    /**
     * {@inheritDoc}
     *
     * <p>The hash code follows the contract used by the test suite:
     * <ul>
     *   <li>If the list is empty (element is {@code UNINITIALIZED}) the hash
     *       code is {@code 1}.</li>
     *   <li>Otherwise it delegates to {@link Arrays#hashCode(Object[])} on a
     *       single‑element array containing the stored value.  This matches the
     *       behaviour of {@code java.util.Collections.singletonList(...)}.</li>
     * </ul>
     * </p>
     */
    @Override
    public int hashCode() {
        if (element == UNINITIALIZED) {
            return 1;
        }
        return Arrays.hashCode(new Object[] { element });
    }

    /**
     * {@inheritDoc}
     *
     * <p>Equality is defined in the same way as {@link java.util.List#equals(Object)}:
     * two lists are equal if they have the same size and corresponding elements
     * are equal (including handling of {@code null}).</p>
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof List))
            return false;
        List<?> other = (List<?>) o;
        if (size() != other.size())
            return false;
        // both empty
        if (size() == 0)
            return true;
        Object otherElem = other.get(0);
        return Objects.equals(element, otherElem);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Provides a simple {@code toArray} implementation compatible with the
     * test suite.</p>
     */
//     @Override
//     public <T1> T1[] toArray(T1[] a) {
//         if (a.length < size()) {
//             // create a new array of the required runtime type
//             @SuppressWarnings("unchecked")
//             T1[] newArray = (T1[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size());
//             a = newArray;
//         }
//         if (size() == 1) {
//             @SuppressWarnings("unchecked")
//             T1 value = (T1) element;
//             a[0] = value;
//         }
//         if (a.length > size()) {
//             // per List.toArray contract
//             a[size()] = null;
//         }
//         return a;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Object[] toArray() {
//         if (size() == 0) {
//             return new Object[0];
//         }
//         return new Object[] { element };
//     }

//     @Override
//     public Iterator<T> iterator() {
//         return listIterator();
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
//             private boolean canRemoveOrSet = false;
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
//                 canRemoveOrSet = true;
//                 return get(cursor++);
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
//                 canRemoveOrSet = true;
//                 return get(--cursor);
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
//                 if (!canRemoveOrSet) {
//                     throw new IllegalStateException();
//                 }
//                 SingletonList.this.remove(cursor - 1);
//                 cursor = 0;
//                 canRemoveOrSet = false;
//             }
// 
//             @Override
//             public void set(T t) {
//                 if (!canRemoveOrSet) {
//                     throw new IllegalStateException();
//                 }
//                 SingletonList.this.set(cursor - 1, t);
//             }
// 
//             @Override
//             public void add(T t) {
//                 if (size() == 1) {
//                     throw new IllegalStateException("SingletonList can contain only one element");
//                 }
//                 SingletonList.this.add(t);
//                 cursor = 1;
//                 canRemoveOrSet = false;
//             }
//         };
//     }
}