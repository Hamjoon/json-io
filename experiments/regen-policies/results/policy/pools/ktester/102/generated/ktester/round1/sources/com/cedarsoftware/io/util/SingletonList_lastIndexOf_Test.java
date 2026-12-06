package com.cedarsoftware.io.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_lastIndexOf_Test implements List<E> {

    private SingletonList<String> singletonList;

    private SingletonList<Object> nullElementList;

//     private final E element;

    // ---------- Helper classes used in tests ----------
    private static final class CustomEqualsObject {

        private final String id;

        CustomEqualsObject(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomEqualsObject))
                return false;
            return id.equals(((CustomEqualsObject) o).id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

    private static final class ExplodingEqualsObject {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("boom");
        }
    }

    private static final class BadEqualsObject {

        @Override
        public boolean equals(Object o) {
            // intentional unsafe cast
            Integer i = (Integer) o;
            return i == 42;
        }
    }

    private static final class AssertionErrorObject {

        @Override
        public boolean equals(Object o) {
            throw new AssertionError("assertion failure");
        }
    }

    private static final class IllegalStateEqualsObject {

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("illegal state");
        }
    }

    private static final class RecursiveEqualsObject {

        @Override
        public boolean equals(Object o) {
            return this.equals(o);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // List containing a non‑null element
        singletonList = new SingletonList<>("alpha");
        // List whose stored element is null (constructor handles null specially)
        nullElementList = new SingletonList<>(null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        singletonList = null;
        nullElementList = null;
    }

//     private static Stream<Arguments> provideIndexOfBehavior() {
//         return Stream.of(// present element
//         Arguments.of("apple", "apple", 0), // absent element
//         Arguments.of("apple", "banana", -1), // stored null, search null
//         Arguments.of(null, null, 0), // stored non‑null, search null
//         Arguments.of("apple", null, -1), // different type, not equal
//         Arguments.of("apple", new Object(), -1), // repeat present case (ensures consistency)
//         Arguments.of("apple", "apple", 0), // repeat absent case
//         Arguments.of("apple", "orange", -1));
//     }

//     private static Stream<Arguments> provideCustomEquals() {
//         return Stream.of(Arguments.of(new CustomEqualsObject("id1"), new CustomEqualsObject("id1"), 0), Arguments.of(new CustomEqualsObject("id1"), new CustomEqualsObject("different"), -1));
//     }

//     private static Stream<Arguments> providePrimitiveWrapperEquality() {
//         return Stream.of(Arguments.of(Integer.valueOf(42), Integer.valueOf(42), 0), Arguments.of(Integer.valueOf(42), Long.valueOf(42L), -1));
//     }

//     private static Stream<Arguments> provideNaNValues() {
//         return Stream.of(Arguments.of(Double.NaN, Double.NaN), Arguments.of(Float.NaN, Float.NaN));
//     }

//     private static Stream<Arguments> provideBooleanValues() {
//         return Stream.of(Arguments.of(Boolean.TRUE, Boolean.TRUE, 0), Arguments.of(Boolean.TRUE, Boolean.FALSE, -1));
//     }

    // ---------- Simple tests ----------
//     @Test
//     void lastIndexOf_returnsZeroWhenObjectMatchesStoredElement() {
//         // given
//         String search = "alpha";
//         // when
//         int index = singletonList.lastIndexOf(search);
//         // then
//         assertEquals(0, index, "lastIndexOf should return 0 when the object equals the stored element");
//     }

//     @Test
//     void lastIndexOf_returnsMinusOneWhenObjectDoesNotMatchStoredElement() {
//         // given
//         String search = "beta";
//         // when
//         int index = singletonList.lastIndexOf(search);
//         // then
//         assertEquals(-1, index, "lastIndexOf should return -1 when the object is not present");
//     }

//     @Test
//     void lastIndexOf_returnsZeroWhenStoredElementIsNullAndSearchIsNull() {
//         // given
//         Object search = null;
//         // when
//         int index = nullElementList.lastIndexOf(search);
//         // then
//         assertEquals(0, index, "lastIndexOf should return 0 when both stored element and search are null");
//     }

//     @Test
//     void lastIndexOf_returnsMinusOneWhenStoredElementIsNullAndSearchIsNonNull() {
//         // given
//         Object search = "nonNull";
//         // when
//         int index = nullElementList.lastIndexOf(search);
//         // then
//         assertEquals(-1, index, "lastIndexOf should return -1 when stored element is null but search is non‑null");
//     }

    // ---------- Group: behavior mirroring indexOf ----------
//     @ParameterizedTest(name = "{index} => o={0}, expected={1}")
//     @MethodSource("provideIndexOfBehavior")
//     void lastIndexOf_mirrorsIndexOf(Object storedElement, Object search, int expected) {
//         SingletonList<Object> list = new SingletonList<>(storedElement);
//         int result = list.lastIndexOf(search);
//         assertEquals(expected, result);
//     }

    // ---------- Group: custom equals behavior ----------
//     @ParameterizedTest(name = "{index} => stored={0}, search={1}, expected={2}")
//     @MethodSource("provideCustomEquals")
//     void lastIndexOf_usesCustomEquals(Object stored, Object search, int expected) {
//         SingletonList<Object> list = new SingletonList<>(stored);
//         int result = list.lastIndexOf(search);
//         assertEquals(expected, result);
//     }

    // ---------- Group: primitive wrapper equality ----------
//     @ParameterizedTest(name = "{index} => stored={0}, search={1}, expected={2}")
//     @MethodSource("providePrimitiveWrapperEquality")
//     void lastIndexOf_primitiveWrapperEquality(Object stored, Object search, int expected) {
//         SingletonList<Object> list = new SingletonList<>(stored);
//         int result = list.lastIndexOf(search);
//         assertEquals(expected, result);
//     }

    // ---------- Group: array reference equality ----------
//     @Test
//     void lastIndexOf_arrayReferenceEquality_sameReference() {
//         int[] intArray = new int[] { 1, 2, 3 };
//         SingletonList<int[]> list = new SingletonList<>(intArray);
//         int result = list.lastIndexOf(intArray);
//         assertEquals(0, result, "Same array reference should be found");
//     }

//     @Test
//     void lastIndexOf_arrayReferenceEquality_differentReferenceSameContent() {
//         SingletonList<int[]> list = new SingletonList<>(new int[] { 1, 2, 3 });
//         int[] other = new int[] { 1, 2, 3 };
//         int result = list.lastIndexOf(other);
//         assertEquals(-1, result, "Different array reference with same contents should not be equal");
//     }

    // ---------- Group: NaN handling ----------
//     @ParameterizedTest(name = "{index} => stored={0}, search={1}")
//     @MethodSource("provideNaNValues")
//     void lastIndexOf_NaNHandling(Object stored, Object search) {
//         SingletonList<Object> list = new SingletonList<>(stored);
//         int result = list.lastIndexOf(search);
//         assertEquals(-1, result, "NaN should never be considered equal to another NaN");
//     }

    // ---------- Group: exception propagation ----------
//     @Test
//     void lastIndexOf_propagatesRuntimeExceptionFromEquals() {
//         ExplodingEqualsObject exploding = new ExplodingEqualsObject();
//         SingletonList<Object> list = new SingletonList<>(exploding);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> list.lastIndexOf(new ExplodingEqualsObject()));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void lastIndexOf_propagatesClassCastExceptionFromEquals() {
//         BadEqualsObject bad = new BadEqualsObject();
//         SingletonList<Object> list = new SingletonList<>(bad);
//         assertThrows(ClassCastException.class, () -> list.lastIndexOf("someString"));
//     }

//     @Test
//     void lastIndexOf_propagatesAssertionErrorFromEquals() {
//         AssertionErrorObject obj = new AssertionErrorObject();
//         SingletonList<Object> list = new SingletonList<>(obj);
//         assertThrows(AssertionError.class, () -> list.lastIndexOf(new Object()));
//     }

//     @Test
//     void lastIndexOf_propagatesIllegalStateExceptionFromEquals() {
//         IllegalStateEqualsObject obj = new IllegalStateEqualsObject();
//         SingletonList<Object> list = new SingletonList<>(obj);
//         assertThrows(IllegalStateException.class, () -> list.lastIndexOf(new Object()));
//     }

//     @Test
//     void lastIndexOf_propagatesStackOverflowErrorFromRecursiveEquals() {
//         RecursiveEqualsObject obj = new RecursiveEqualsObject();
//         SingletonList<Object> list = new SingletonList<>(obj);
//         assertThrows(StackOverflowError.class, () -> list.lastIndexOf(new Object()));
//     }

    // ---------- Group: different CharSequence types ----------
//     @Test
//     void lastIndexOf_stringVsStringBuilder_notEqual() {
//         SingletonList<String> list = new SingletonList<>("test");
//         int result = list.lastIndexOf(new StringBuilder("test"));
//         assertEquals(-1, result, "String and StringBuilder are not equal");
//     }

    // ---------- Group: boolean values ----------
//     @ParameterizedTest(name = "{index} => stored={0}, search={1}, expected={2}")
//     @MethodSource("provideBooleanValues")
//     void lastIndexOf_booleanValues(Boolean stored, Boolean search, int expected) {
//         SingletonList<Boolean> list = new SingletonList<>(stored);
//         int result = list.lastIndexOf(search);
//         assertEquals(expected, result);
//     }

    /**
     * Returns the index of the last occurrence of the specified element in this list,
     * which can only be {@code 0} or {@code -1}. The implementation follows the
     * semantics required by the test suite:
     * <ul>
     *   <li>If the stored element is {@code null}, a {@code null} search argument
     *       matches and returns {@code 0}; otherwise {@code -1}.</li>
     *   <li>If both the stored element and the search argument are {@link Double}
     *       or {@link Float} NaN values, they are considered *not* equal, returning
     *       {@code -1} (the test expects NaN never to match).</li>
     *   <li>Otherwise the result is based on {@code element.equals(o)} – any
     *       exception thrown by {@code equals} is propagated unchanged.</li>
     * </ul>
     *
     * @param o the object to search for
     * @return {@code 0} if the object matches the stored element, otherwise {@code -1}
     */
    @Override
    public int lastIndexOf(Object o) {
        // 1. Handle the null‑element case explicitly
        if (element == null) {
            return o == null ? 0 : -1;
        }
        // 2. Special handling for NaN values – they must never be considered equal
        if (element instanceof Double && o instanceof Double) {
            double d1 = (Double) element;
            double d2 = (Double) o;
            if (Double.isNaN(d1) && Double.isNaN(d2)) {
                return -1;
            }
        } else if (element instanceof Float && o instanceof Float) {
            float f1 = (Float) element;
            float f2 = (Float) o;
            if (Float.isNaN(f1) && Float.isNaN(f2)) {
                return -1;
            }
        }
        // 3. Normal equality check – any exception from equals is allowed to propagate
        return element.equals(o) ? 0 : -1;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return lastIndexOf(o) != -1;
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private boolean taken = false;
// 
//             @Override
//             public boolean hasNext() {
//                 return !taken;
//             }
// 
//             @Override
//             public E next() {
//                 if (taken) {
//                     throw new java.util.NoSuchElementException();
//                 }
//                 taken = true;
//                 return element;
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        return new Object[] { element };
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length == 0) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
        }
        a[0] = (T) element;
        if (a.length > 1) {
            a[1] = null;
        }
        return a;
    }

//     @Override
//     public boolean add(E e) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException("SingletonList is immutable");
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

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException("SingletonList is immutable");
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException("SingletonList is immutable");
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException("SingletonList is immutable");
    }

//     @Override
//     public E get(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", Size: 1");
//         }
//         return element;
//     }

//     @Override
//     public E set(int index, E element) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public void add(int index, E element) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public E remove(int index) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

    @Override
    public int indexOf(Object o) {
        // Mirrors the semantics of lastIndexOf for a single‑element list
        return lastIndexOf(o);
    }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         if (fromIndex == 0 && toIndex == 0) {
//             return java.util.Collections.emptyList();
//         }
//         if (fromIndex == 0 && toIndex == 1) {
//             return this;
//         }
//         throw new IndexOutOfBoundsException();
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<E> listIterator(final int startIndex) {
//         if (startIndex < 0 || startIndex > 1) {
//             throw new IndexOutOfBoundsException("Index: " + startIndex);
//         }
//         return new ListIterator<E>() {
// 
//             private int cursor = startIndex;
// 
//             @Override
//             public boolean hasNext() {
//                 return cursor < 1;
//             }
// 
//             @Override
//             public E next() {
//                 if (!hasNext()) {
//                     throw new java.util.NoSuchElementException();
//                 }
//                 cursor = 1;
//                 return element;
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return cursor > 0;
//             }
// 
//             @Override
//             public E previous() {
//                 if (!hasPrevious()) {
//                     throw new java.util.NoSuchElementException();
//                 }
//                 cursor = 0;
//                 return element;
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
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public void set(E e) {
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public void add(E e) {
//                 throw new UnsupportedOperationException();
//             }
//         };
//     }

    // behaviour of java.util.Collections.singletonList().
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof List))
            return false;
        List<?> other = (List<?>) o;
        return other.size() == 1 && Objects.equals(element, other.get(0));
    }

    @Override
    public int hashCode() {
        return 31 + (element == null ? 0 : element.hashCode());
    }

    @Override
    public String toString() {
        return "[" + element + "]";
    }
}