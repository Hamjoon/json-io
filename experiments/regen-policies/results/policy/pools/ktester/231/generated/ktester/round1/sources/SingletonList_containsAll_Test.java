package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SingletonList_containsAll_Test {

    /* --------------------------------------------------------------------- */
    private static final class CustomEquals {

        private final String value;

        CustomEquals(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomEquals))
                return false;
            CustomEquals that = (CustomEquals) o;
            return Objects.equals(value, that.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }

        @Override
        public String toString() {
            return "CustomEquals{" + value + '}';
        }
    }

    private static Stream<Arguments> singleElementMatchingProvider() {
        return Stream.of(// Simple String match
        Arguments.of(Collections.singletonList("alpha"), true), // CustomEquals objects that are equal via overridden equals()
        Arguments.of(Collections.singletonList(new CustomEquals("beta")), true));
    }

    private static Stream<Arguments> singleElementNonMatchingProvider() {
        return Stream.of(Arguments.of(Collections.singletonList("gamma"), false), Arguments.of(Collections.singletonList(null), false));
    }

    private static Stream<Arguments> collectionSizeGreaterThanOneProvider() {
        return Stream.of(Arguments.of(Arrays.asList("alpha", "beta"), false), Arguments.of(Collections.nCopies(2, "alpha"), false));
    }

    private static Stream<Arguments> nullElementInSingletonProvider() {
        return Stream.of(Arguments.of(Collections.singletonList(null), true), Arguments.of(Collections.singletonList("nonNull"), false));
    }

    @Test
    void containsAllReturnsTrueWhenSingleElementMatches() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> collection = Collections.singletonList("alpha");
        assertTrue(list.containsAll(collection), "containsAll should return true when the collection has exactly one element that the list contains");
    }

    @Test
    void containsAllReturnsFalseWhenSingleElementDoesNotMatch() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> collection = Collections.singletonList("beta");
        assertFalse(list.containsAll(collection), "containsAll should return false when the collection has exactly one element that the list does not contain");
    }

    @Test
    void containsAllReturnsFalseWhenCollectionIsEmpty() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> empty = Collections.emptyList();
        assertFalse(list.containsAll(empty), "containsAll should return false when the supplied collection is empty (size != 1)");
    }

    @Test
    void containsAllReturnsFalseWhenCollectionHasMoreThanOneElement() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> many = Arrays.asList("alpha", "beta");
        assertFalse(list.containsAll(many), "containsAll should return false when the supplied collection size is greater than one");
    }

    @Test
    void containsAllHandlesNullElementInList() {
        // Create an uninitialized list and then set its sole element to null
        SingletonList<String> list = new SingletonList<>();
        list.set(0, null);
        Collection<String> collection = Collections.singletonList(null);
        assertTrue(list.containsAll(collection), "containsAll should return true when both the list and the collection contain a null element");
    }

    @Test
    void containsAllReturnsFalseWhenListIsUninitializedAndCollectionHasOneElement() {
        // List has no element (UNINITIALIZED sentinel). contains will return false.
        SingletonList<String> list = new SingletonList<>();
        Collection<String> collection = Collections.singletonList("anything");
        assertFalse(list.containsAll(collection), "containsAll should return false for an uninitialized list even if the collection size is 1");
    }

    @Test
    void containsAllDoesNotModifyTheSuppliedCollection() {
        SingletonList<String> list = new SingletonList<>("x");
        List<String> mutable = new ArrayList<>(Collections.singletonList("x"));
        // Capture state before call
        List<String> before = new ArrayList<>(mutable);
        assertTrue(list.containsAll(mutable));
        // Verify the collection is unchanged
        assertEquals(before, mutable, "containsAll must not alter the supplied collection");
    }

    @Test
    void containsAllWithCollectionContainingNullWhenListDoesNotContainNull() {
        SingletonList<String> list = new SingletonList<>("value");
        Collection<String> collection = Collections.singletonList(null);
        assertFalse(list.containsAll(collection), "containsAll should return false when the collection contains null but the list does not");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] collection = {0}")
    @MethodSource("singleElementMatchingProvider")
    void containsAll_singleElementMatching(Collection<?> collection, boolean expected) {
        // List holds "alpha" (String) or a CustomEquals("beta") instance.
        SingletonList<Object> list;
        if (collection.iterator().next() instanceof CustomEquals) {
            list = new SingletonList<>(new CustomEquals("beta"));
        } else {
            list = new SingletonList<>("alpha");
        }
        assertEquals(expected, list.containsAll(collection), "containsAll should return " + expected + " for matching single element");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] collection = {0}")
    @MethodSource("singleElementNonMatchingProvider")
    void containsAll_singleElementNonMatching(Collection<?> collection, boolean expected) {
        // List holds "delta" (or a non‑null element "epsilon")
        SingletonList<String> list = new SingletonList<>("delta");
        // Special case: when collection contains null we need a list with non‑null element.
        if (collection.contains(null)) {
            list = new SingletonList<>("epsilon");
        }
        assertEquals(expected, list.containsAll(collection), "containsAll should return " + expected + " for non‑matching single element");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] collection size = {0}")
    @MethodSource("collectionSizeGreaterThanOneProvider")
    void containsAll_collectionSizeGreaterThanOne(Collection<?> collection, boolean expected) {
        SingletonList<String> list = new SingletonList<>("alpha");
        assertEquals(expected, list.containsAll(collection), "containsAll must return false when collection size != 1");
    }

    // -----------------------------------------------------------------
    @Test
    void containsAll_emptyCollection() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> empty = Collections.emptyList();
        assertFalse(list.containsAll(empty), "containsAll should return false for an empty collection (size 0)");
    }

    // -----------------------------------------------------------------
    @Test
    void containsAll_nullCollection() {
        SingletonList<String> list = new SingletonList<>("alpha");
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when the supplied collection is null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] collection = {0}")
    @MethodSource("nullElementInSingletonProvider")
    void containsAll_nullElementInSingleton(Collection<?> collection, boolean expected) {
        // Construct a SingletonList whose sole element is null.
        SingletonList<String> list = new SingletonList<>();
        // The default constructor creates an "uninitialized" list; we set index 0 to null.
        list.set(0, null);
        assertEquals(expected, list.containsAll(collection), "containsAll should handle null element in the singleton list correctly");
    }
}
