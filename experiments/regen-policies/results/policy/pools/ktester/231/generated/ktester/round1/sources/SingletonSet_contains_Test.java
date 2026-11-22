package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

class SingletonSet_contains_Test {

    private SingletonSet<String> stringSet;

    private SingletonSet<Object> objectSet;

    private SingletonSet<String> emptySet;

    /**
     * Simple spy that records whether {@code equals} has been called.
     */
    private static final class EqualsSpy {

        private final String value;

        private boolean equalsCalled = false;

        EqualsSpy(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            equalsCalled = true;
            if (this == o)
                return true;
            if (o == null)
                return false;
            if (o instanceof String) {
                return value.equals(o);
            }
            if (o instanceof EqualsSpy) {
                return value.equals(((EqualsSpy) o).value);
            }
            return false;
        }

        boolean wasEqualsCalled() {
            return equalsCalled;
        }

        void reset() {
            equalsCalled = false;
        }
    }

    /**
     * An element whose {@code equals} method always returns {@code true}
     * for any non‑null argument.
     */
    private static final class AlwaysTrueEquals {

        @Override
        public boolean equals(Object obj) {
            return obj != null;
        }
    }

    /**
     * An element whose {@code equals} method unconditionally casts the argument
     * to {@link Integer}, causing a {@link ClassCastException} for incompatible types.
     */
    private static final class CastEquals {

        @Override
        public boolean equals(Object obj) {
            // This will throw ClassCastException if obj is not an Integer
            Integer i = (Integer) obj;
            // arbitrary logic
            return i == 0;
        }
    }

    /**
     * An element whose {@code equals} method expects a {@link String} and throws
     * {@link IllegalArgumentException} otherwise.
     */
    private static final class ArgEquals {

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof String)) {
                throw new IllegalArgumentException("Argument must be a String");
            }
            // logic irrelevant for the test
            return true;
        }
    }

    /**
     * An element whose {@code equals} method always throws
     * {@link UnsupportedOperationException}.
     */
    private static final class RuntimeEquals {

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("equals is unsupported");
        }
    }

    /**
     * An element whose {@code equals} method throws an {@link AssertionError}
     * (a subclass of {@link Error}).
     */
    private static final class ErrorEquals {

        @Override
        public boolean equals(Object obj) {
            throw new AssertionError("Intentional error from equals");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation
        stringSet = new SingletonSet<>("alpha");
        emptySet = new SingletonSet<>();
        objectSet = new SingletonSet<>(new EqualsSpy("beta"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        stringSet = null;
        emptySet = null;
        objectSet = null;
    }

    /**
     * Verify that {@code contains} returns {@code true} when the set holds the queried element.
     */
    @Test
    void containsReturnsTrueForMatchingElement() {
        assertTrue(stringSet.contains("alpha"), "SingletonSet should contain the element it was constructed with");
    }

    /**
     * Verify that {@code contains} returns {@code false} for a non‑matching element.
     */
    @Test
    void containsReturnsFalseForNonMatchingElement() {
        assertFalse(stringSet.contains("beta"), "SingletonSet should not contain an element it was not constructed with");
    }

    /**
     * Verify that {@code contains} returns {@code false} when the set is empty (uninitialized).
     */
    @Test
    void containsReturnsFalseWhenEmpty() {
        assertFalse(emptySet.contains("anything"), "Empty SingletonSet must report that it does not contain any element");
    }

    /**
     * Verify that {@code contains} returns {@code false} when the query is {@code null},
     * regardless of the stored element.
     */
    @Test
    void containsReturnsFalseForNullQuery() {
        assertFalse(stringSet.contains(null), "contains(null) must return false even if the stored element is non‑null");
        assertFalse(emptySet.contains(null), "contains(null) must return false for an empty set");
    }

    /**
     * Verify that {@code contains} delegates to the stored element's {@code equals} method.
     * The custom {@code EqualsSpy} records whether {@code equals} was invoked.
     */
    @Test
    void containsDelegatesToElementEquals() {
        // the stored element
        EqualsSpy spy = (EqualsSpy) objectSet.iterator().next();
        assertFalse(spy.wasEqualsCalled(), "equals should not have been called before contains");
        // Query with an object that is equal according to EqualsSpy
        assertTrue(objectSet.contains("beta"));
        assertTrue(spy.wasEqualsCalled(), "contains should have called equals on the stored element");
        spy.reset();
        // Query with a non‑matching object
        assertFalse(objectSet.contains("gamma"));
        assertTrue(spy.wasEqualsCalled(), "contains must still call equals even when the objects do not match");
    }

    /**
     * Group: Uninitialized element
     * When the SingletonSet has never had an element added, the internal sentinel
     * UNINITIALIZED is still present. The method should short‑circuit and return false.
     */
    @Test
    void uninitializedElementShouldReturnFalse() {
        assertFalse(emptySet.contains("anyString"), "contains should return false for any argument when the set is uninitialized");
    }

    /**
     * Group: Initialized element – matching value
     * After adding the element "hello" to the set, calling contains with the same value
     * should return true.
     */
    @Test
    void initializedElementMatchingValueReturnsTrue() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertTrue(set.contains("hello"), "contains should return true when queried with the stored element");
    }

    /**
     * Group: Initialized element – non‑matching value
     * The set contains "hello". Passing a different object ("world") should return false.
     */
    @Test
    void initializedElementNonMatchingValueReturnsFalse() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertFalse(set.contains("world"), "contains should return false for a non‑matching value");
    }

    /**
     * Group: Null element handling
     * If {@code null} is added to the set, the internal element becomes {@code null}.
     * The subsequent call to {@code contains(null)} triggers a {@link NullPointerException}.
     */
    @Test
    void nullElementAddedCausesNPEOnContains() {
        SingletonSet<Object> set = new SingletonSet<>(null);
        assertThrows(NullPointerException.class, () -> set.contains(null), "contains should throw NullPointerException when the stored element is null");
    }

    /**
     * Group: Contains null when element is non‑null
     * A non‑null element (e.g., "hello") has been added. Calling {@code contains(null)}
     * should return {@code false} without throwing.
     */
    @Test
    void containsNullWhenElementNonNullReturnsFalse() {
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertFalse(set.contains(null), "contains(null) must return false when the stored element is non‑null");
    }

    /**
     * Group: Contains same reference object
     * Add a specific object instance to the set, then pass the exact same instance to {@code contains}.
     */
    @Test
    void containsSameReferenceObjectReturnsTrue() {
        Object reference = new Object();
        SingletonSet<Object> set = new SingletonSet<>(reference);
        assertTrue(set.contains(reference), "contains should return true when the exact same object reference is queried");
    }

    /**
     * Group: Contains with different but equal value type (Integer vs Long)
     * Add an {@code Integer} 5 to the set. Passing a {@code Long} 5L should return false.
     */
    @Test
    void integerElementComparedWithLongReturnsFalse() {
        SingletonSet<Integer> set = new SingletonSet<>(5);
        assertFalse(set.contains(5L), "Integer.equals(Long) returns false, thus contains should return false");
    }

    /**
     * Group: Custom element with equals always true
     * Add an instance of a custom class whose {@code equals} returns true for any non‑null argument.
     */
    @Test
    void customElementEqualsAlwaysTrueReturnsTrue() {
        SingletonSet<AlwaysTrueEquals> set = new SingletonSet<>(new AlwaysTrueEquals());
        assertTrue(set.contains(new Object()), "contains should return true because the element's equals always returns true");
    }

    /**
     * Group: Element is a mutable collection – contains same collection reference
     */
    @Test
    void mutableCollectionSameReferenceReturnsTrue() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        SingletonSet<List<Integer>> set = new SingletonSet<>(list);
        assertTrue(set.contains(list), "contains should return true when the exact same List instance is queried");
    }

    /**
     * Group: Element is a mutable collection – contains equal but distinct collection
     */
    @Test
    void mutableCollectionEqualButDistinctReturnsTrue() {
        List<Integer> stored = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<Integer> query = new ArrayList<>(Arrays.asList(1, 2, 3));
        SingletonSet<List<Integer>> set = new SingletonSet<>(stored);
        assertTrue(set.contains(query), "List.equals compares contents, so contains should return true for an equal but distinct list");
    }

    /**
     * Group: Element is a mutable collection – contains non‑equal collection
     */
    @Test
    void mutableCollectionDifferentReturnsFalse() {
        List<Integer> stored = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<Integer> query = new ArrayList<>(Arrays.asList(4, 5, 6));
        SingletonSet<List<Integer>> set = new SingletonSet<>(stored);
        assertFalse(set.contains(query), "contains should return false when the queried list has different contents");
    }

    /**
     * Group: Element equals throws ClassCastException
     */
    @Test
    void elementEqualsThrowsClassCastExceptionPropagates() {
        SingletonSet<CastEquals> set = new SingletonSet<>(new CastEquals());
        assertThrows(ClassCastException.class, () -> set.contains("someString"), "ClassCastException thrown from element.equals should propagate");
    }

    /**
     * Group: Element equals throws IllegalArgumentException
     */
    @Test
    void elementEqualsThrowsIllegalArgumentExceptionPropagates() {
        SingletonSet<ArgEquals> set = new SingletonSet<>(new ArgEquals());
        assertThrows(IllegalArgumentException.class, () -> set.contains(42), "IllegalArgumentException thrown from element.equals should propagate");
    }

    /**
     * Group: Element equals throws RuntimeException (UnsupportedOperationException)
     */
    @Test
    void elementEqualsThrowsRuntimeExceptionPropagates() {
        SingletonSet<RuntimeEquals> set = new SingletonSet<>(new RuntimeEquals());
        assertThrows(UnsupportedOperationException.class, () -> set.contains("trigger"), "UnsupportedOperationException thrown from element.equals should propagate");
    }

    /**
     * Group: Element equals throws Error (AssertionError)
     */
    @Test
    void elementEqualsThrowsErrorPropagates() {
        SingletonSet<ErrorEquals> set = new SingletonSet<>(new ErrorEquals());
        assertThrows(AssertionError.class, () -> set.contains("any"), "AssertionError thrown from element.equals should propagate");
    }
}
