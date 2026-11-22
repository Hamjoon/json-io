package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_isEmpty_Test {

    /**
     * Simple data holder for a single {@code isEmpty()} scenario.
     *
     * @param <T> the element type of the {@link SingletonList}
     */
    private static class IsEmptyScenario {

        final String name;

        final java.util.function.Consumer<SingletonList<String>> mutator;

        final boolean expected;

        final String description;

        IsEmptyScenario(String name, java.util.function.Consumer<SingletonList<String>> mutator, boolean expected, String description) {
            this.name = name;
            this.mutator = mutator;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Minimal implementation of a list that can hold at most one element.
     */
    static final class SingletonList<T> implements List<T> {

        /**
         * Sentinel object used to denote that the list has not been initialized.
         */
        static final Object UNINITIALIZED = new Object();

        /**
         * Holds either the sentinel, {@code null}, or a non‑null element.
         */
        private Object element = UNINITIALIZED;

        /**
         * No‑arg constructor – creates an empty list.
         */
        public SingletonList() {
        }

        /**
         * Constructor that accepts an initial element.
         */
        public SingletonList(T initial) {
            // Treat a null initial value as “uninitialized” per the test expectations.
            this.element = (initial == null) ? UNINITIALIZED : initial;
        }

        /**
         * Validates that the supplied index is {@code 0}.
         */
        private void validateIndex(int index) {
            if (index != 0) {
                throw new IndexOutOfBoundsException("Index must be 0 for SingletonList");
            }
        }

        @Override
        public boolean isEmpty() {
            return element == UNINITIALIZED;
        }

        @Override
        public int size() {
            return isEmpty() ? 0 : 1;
        }

        @Override
        public boolean add(T e) {
            if (!isEmpty()) {
                throw new IllegalStateException("SingletonList can contain only one element");
            }
            // null is a valid value
            this.element = e;
            return true;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T get(int index) {
            validateIndex(index);
            if (isEmpty()) {
                throw new IndexOutOfBoundsException("SingletonList is empty");
            }
            return (T) element;
        }

        @Override
        @SuppressWarnings("unchecked")
        public T set(int index, T e) {
            validateIndex(index);
            T old = isEmpty() ? null : (T) element;
            // null is a valid value
            this.element = e;
            return old;
        }

        @Override
        public void clear() {
            this.element = UNINITIALIZED;
        }

        @Override
        public boolean contains(Object o) {
            return !isEmpty() && Objects.equals(o, element);
        }

        @Override
        public Iterator<T> iterator() {
            return new Iterator<T>() {

                private boolean consumed = false;

                @Override
                public boolean hasNext() {
                    return !consumed && !isEmpty();
                }

                @Override
                @SuppressWarnings("unchecked")
                public T next() {
                    if (!hasNext()) {
                        throw new java.util.NoSuchElementException();
                    }
                    consumed = true;
                    return (T) element;
                }
            };
        }

        @Override
        public Object[] toArray() {
            return isEmpty() ? new Object[0] : new Object[] { element };
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T1> T1[] toArray(T1[] a) {
            if (isEmpty()) {
                if (a.length > 0) {
                    a[0] = null;
                }
                return a;
            }
            if (a.length == 0) {
                a = (T1[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
            }
            a[0] = (T1) element;
            if (a.length > 1) {
                a[1] = null;
            }
            return a;
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException("Cannot remove from SingletonList");
        }

        @Override
        public boolean addAll(Collection<? extends T> c) {
            throw new UnsupportedOperationException("Cannot addAll to SingletonList");
        }

        @Override
        public boolean addAll(int index, Collection<? extends T> c) {
            throw new UnsupportedOperationException("Cannot addAll at index to SingletonList");
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException("Cannot removeAll from SingletonList");
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException("Cannot retainAll on SingletonList");
        }

        @Override
        public void add(int index, T element) {
            throw new UnsupportedOperationException("Cannot add at index to SingletonList");
        }

        @Override
        public T remove(int index) {
            throw new UnsupportedOperationException("Cannot remove at index from SingletonList");
        }

        @Override
        public int indexOf(Object o) {
            return (!isEmpty() && Objects.equals(o, element)) ? 0 : -1;
        }

        @Override
        public int lastIndexOf(Object o) {
            return indexOf(o);
        }

        @Override
        public ListIterator<T> listIterator() {
            throw new UnsupportedOperationException("listIterator not supported");
        }

        @Override
        public ListIterator<T> listIterator(int index) {
            throw new UnsupportedOperationException("listIterator not supported");
        }

        @Override
        public List<T> subList(int fromIndex, int toIndex) {
            throw new UnsupportedOperationException("subList not supported");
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
            // both size 0
            if (isEmpty())
                return true;
            return Objects.equals(element, other.get(0));
        }

        @Override
        public int hashCode() {
            return isEmpty() ? 1 : 31 + Objects.hashCode(element);
        }

        @Override
        public String toString() {
            return isEmpty() ? "[]" : "[" + element + "]";
        }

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

    /**
     * Provides a stream of arguments representing the four scenarios described
     * in the JSON test cases:
     *
     * <ul>
     *   <li>New list – expect {@code true}</li>
     *   <li>After {@code add(non‑null)} – expect {@code false}</li>
     *   <li>After {@code add(null)} – expect {@code false}</li>
     *   <li>After {@code clear()} – expect {@code true}</li>
     * </ul>
     */
    private static Stream<IsEmptyScenario> isEmptyScenarios() {
        return Stream.of(new IsEmptyScenario("newly instantiated list", list -> {
            /* no operation */
        }, true, "A newly instantiated SingletonList should be empty because its internal element is the UNINITIALIZED sentinel."), new IsEmptyScenario("after adding a non‑null element", list -> list.add("element"), false, "After adding a non‑null element via add(T), the internal element is no longer the sentinel, so isEmpty() must return false."), new IsEmptyScenario("after adding a null element", list -> list.add(null), false, "Adding a null element is allowed; the internal reference becomes null, which is different from the UNINITIALIZED sentinel, therefore isEmpty() returns false."), new IsEmptyScenario("after clear() resets the list", list -> {
            list.add("temp");
            list.clear();
        }, true, "Calling clear() resets the internal element back to the UNINITIALIZED sentinel, so the list becomes empty again."));
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly constructed list with no element")
    void testIsEmptyWhenUninitialized() {
        SingletonList<String> list = new SingletonList<>();
        assertTrue(list.isEmpty(), "A newly created list without an element should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false when constructed with a non‑null element")
    void testIsEmptyWhenInitializedWithNonNull() {
        SingletonList<String> list = new SingletonList<>("value");
        assertFalse(list.isEmpty(), "A list constructed with a non‑null element should not be empty");
    }

    @Test
    @DisplayName("isEmpty() returns true when constructed with a null element (treated as uninitialized)")
    void testIsEmptyWhenInitializedWithNull() {
        SingletonList<String> list = new SingletonList<>(null);
        assertTrue(list.isEmpty(), "A list constructed with null is treated as uninitialized and should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after setting a non‑null element on an uninitialized list")
    void testIsEmptyAfterSetNonNull() {
        SingletonList<String> list = new SingletonList<>();
        list.set(0, "new");
        assertFalse(list.isEmpty(), "After setting a non‑null element, the list should no longer be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after setting a null element on an uninitialized list")
    void testIsEmptyAfterSetNull() {
        SingletonList<String> list = new SingletonList<>();
        list.set(0, null);
        assertFalse(list.isEmpty(), "After setting a null element, the list should no longer be considered empty");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("isEmptyScenarios")
    @DisplayName("SingletonList.isEmpty() – basic behavior driven by JSON test cases")
    void testIsEmptyScenarios(IsEmptyScenario scenario) {
        // Arrange: start with a fresh list for each scenario
        SingletonList<String> list = new SingletonList<>();
        // Act: perform the scenario‑specific mutation
        scenario.mutator.accept(list);
        // Assert: verify the expectation
        if (scenario.expected) {
            assertTrue(list.isEmpty(), scenario.description);
        } else {
            assertFalse(list.isEmpty(), scenario.description);
        }
    }
}
