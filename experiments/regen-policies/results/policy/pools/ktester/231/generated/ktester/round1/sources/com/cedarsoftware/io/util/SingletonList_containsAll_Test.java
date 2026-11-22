package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.ListIterator;
import java.util.RandomAccess;

// class SingletonList_containsAll_Test implements List<E>, RandomAccess {

    /**
     * The single element stored in this list.
     */
//     private E element;

    /**
     * Flag indicating whether the list has been initialized with a value.
     */
    private boolean initialized;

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

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> singleElementMatchingProvider() {
//         return Stream.of(Arguments.of(Collections.singletonList("alpha"), true), Arguments.of(Collections.singletonList(new CustomEquals("beta")), true));
//     }

//     private static Stream<Arguments> singleElementNonMatchingProvider() {
//         return Stream.of(Arguments.of(Collections.singletonList("gamma"), false), Arguments.of(Collections.singletonList(null), false));
//     }

//     private static Stream<Arguments> collectionSizeGreaterThanOneProvider() {
//         return Stream.of(Arguments.of(List.of("alpha", "beta"), false), Arguments.of(Collections.nCopies(2, "alpha"), false));
//     }

//     private static Stream<Arguments> nullElementInSingletonProvider() {
//         return Stream.of(Arguments.of(Collections.singletonList(null), true), Arguments.of(Collections.singletonList("nonNull"), false));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsAllReturnsTrueWhenSingleElementMatches() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         Collection<String> collection = Collections.singletonList("alpha");
//         assertTrue(list.containsAll(collection), "containsAll should return true when the collection has exactly one element that the list contains");
//     }

//     @Test
//     void containsAllReturnsFalseWhenSingleElementDoesNotMatch() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         Collection<String> collection = Collections.singletonList("beta");
//         assertFalse(list.containsAll(collection), "containsAll should return false when the collection has exactly one element that the list does not contain");
//     }

//     @Test
//     void containsAllReturnsFalseWhenCollectionIsEmpty() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         Collection<String> empty = Collections.emptyList();
//         assertFalse(list.containsAll(empty), "containsAll should return false when the supplied collection is empty (size != 1)");
//     }

//     @Test
//     void containsAllReturnsFalseWhenCollectionHasMoreThanOneElement() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         Collection<String> many = List.of("alpha", "beta");
//         assertFalse(list.containsAll(many), "containsAll should return false when the supplied collection size is greater than one");
//     }

//     @Test
//     void containsAllHandlesNullElementInList() {
//         SingletonList<String> list = new SingletonList<>();
//         list.set(0, null);
//         Collection<String> collection = Collections.singletonList(null);
//         assertTrue(list.containsAll(collection), "containsAll should return true when both the list and the collection contain a null element");
//     }

//     @Test
//     void containsAllReturnsFalseWhenListIsUninitializedAndCollectionHasOneElement() {
//         SingletonList<String> list = new SingletonList<>();
//         Collection<String> collection = Collections.singletonList("anything");
//         assertFalse(list.containsAll(collection), "containsAll should return false for an uninitialized list even if the collection size is 1");
//     }

//     @Test
//     void containsAllDoesNotModifyTheSuppliedCollection() {
//         SingletonList<String> list = new SingletonList<>("x");
//         List<String> mutable = new ArrayList<>(Collections.singletonList("x"));
//         List<String> before = new ArrayList<>(mutable);
//         assertTrue(list.containsAll(mutable));
//         assertEquals(before, mutable, "containsAll must not alter the supplied collection");
//     }

//     @Test
//     void containsAllWithCollectionContainingNullWhenListDoesNotContainNull() {
//         SingletonList<String> list = new SingletonList<>("value");
//         Collection<String> collection = Collections.singletonList(null);
//         assertFalse(list.containsAll(collection), "containsAll should return false when the collection contains null but the list does not");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] collection = {0}")
//     @MethodSource("singleElementMatchingProvider")
//     void containsAll_singleElementMatching(Collection<?> collection, boolean expected) {
//         SingletonList<Object> list;
//         if (collection.iterator().next() instanceof CustomEquals) {
//             list = new SingletonList<>(new CustomEquals("beta"));
//         } else {
//             list = new SingletonList<>("alpha");
//         }
//         assertEquals(expected, list.containsAll(collection), "containsAll should return " + expected + " for matching single element");
//     }

//     @ParameterizedTest(name = "[{index}] collection = {0}")
//     @MethodSource("singleElementNonMatchingProvider")
//     void containsAll_singleElementNonMatching(Collection<?> collection, boolean expected) {
//         SingletonList<String> list = new SingletonList<>("delta");
//         if (collection.contains(null)) {
//             list = new SingletonList<>("epsilon");
//         }
//         assertEquals(expected, list.containsAll(collection), "containsAll should return " + expected + " for non‑matching single element");
//     }

//     @ParameterizedTest(name = "[{index}] collection size = {0}")
//     @MethodSource("collectionSizeGreaterThanOneProvider")
//     void containsAll_collectionSizeGreaterThanOne(Collection<?> collection, boolean expected) {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         assertEquals(expected, list.containsAll(collection), "containsAll must return false when collection size != 1");
//     }

//     @Test
//     void containsAll_emptyCollection() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         Collection<String> empty = Collections.emptyList();
//         assertFalse(list.containsAll(empty), "containsAll should return false for an empty collection (size 0)");
//     }

//     @Test
//     void containsAll_nullCollection() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when the supplied collection is null");
//     }

//     @ParameterizedTest(name = "[{index}] collection = {0}")
//     @MethodSource("nullElementInSingletonProvider")
//     void containsAll_nullElementInSingleton(Collection<?> collection, boolean expected) {
//         SingletonList<String> list = new SingletonList<>();
//         list.set(0, null);
//         assertEquals(expected, list.containsAll(collection), "containsAll should handle null element in the singleton list correctly");
//     }

    /**
     * Replaces the element at index {@code 0} with the supplied value.
     *
     * @param index   must be {@code 0}
     * @param element the new element; may be {@code null}
     * @return the previous element (or {@code null} if the list was not
     *         previously initialized)
     */
//     @Override
//     public E set(int index, E element) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException("SingletonList only supports index 0");
//         E old = this.element;
//         this.element = element;
//         this.initialized = true;
//         return old;
//     }

    /**
     * Returns {@code true} if this list contains the specified element.
     * Handles {@code null} correctly.
     */
    @Override
    public boolean contains(Object o) {
        if (!initialized)
            return false;
        if (element == null)
            return o == null;
        return element.equals(o);
    }

    /**
     * Returns {@code true} only when the supplied collection has exactly one
     * element and that element is contained in this list.  An empty collection,
     * a collection with more than one element, or a {@code null} collection
     * all result in {@code false} (or {@link NullPointerException} for a null
     * collection, as required by the tests).
     */
    @Override
    public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c, "The supplied collection must not be null");
        // The contract for this class (as exercised by the test suite) is:
        // - size must be exactly 1
        // - the single element must be present in the list
        if (c.size() != 1)
            return false;
        if (!initialized)
            return false;
        Iterator<?> it = c.iterator();
        Object o = it.next();
        return contains(o);
    }

    @Override
    public int size() {
        return initialized ? 1 : 0;
    }

    @Override
    public boolean isEmpty() {
        return !initialized;
    }

//     @Override
//     public E get(int index) {
//         if (!initialized)
//             throw new IndexOutOfBoundsException("List is not initialized");
//         if (index != 0)
//             throw new IndexOutOfBoundsException("SingletonList only supports index 0");
//         return element;
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private boolean hasNext = initialized;
// 
//             @Override
//             public boolean hasNext() {
//                 return hasNext;
//             }
// 
//             @Override
//             public E next() {
//                 if (!hasNext)
//                     throw new java.util.NoSuchElementException();
//                 hasNext = false;
//                 return element;
//             }
//         };
//     }

//     @Override
//     public boolean add(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public void add(int index, E element) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         throw new UnsupportedOperationException();
//     }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    // already defined above
//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return containsAll(c);
//     }

//     @Override
//     public boolean equals(Object o) {
//         return List.super.equals(o);
//     }

//     @Override
//     public int hashCode() {
//         return List.super.hashCode();
//     }

    @Override
    public int indexOf(Object o) {
        return contains(o) ? 0 : -1;
    }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

//     @Override
//     public E remove(int index) {
//         throw new UnsupportedOperationException();
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

//     @Override
//     public E set(int index, E element) {
//         return set(index, element);
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         throw new UnsupportedOperationException();
//     }

    @Override
    public Object[] toArray() {
        return initialized ? new Object[] { element } : new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }

//     @Override
//     public ListIterator<E> listIterator() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         throw new UnsupportedOperationException();
//     }
}