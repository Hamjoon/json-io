package com.cedarsoftware.io.util;

import java.io.Serializable;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_equals_Test implements List<E>, RandomAccess, Serializable {

    /**
     * No external resources are required, but we keep a reference list for reuse in some tests.
     */
//     private List<String> referenceList;

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel object used internally to represent a {@code null} element.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The stored element – either the real element or {@link #NULL_SENTINEL}.
     */
    private final Object element;

    /**
     * Simple value object used for custom equality tests.
     */
    private static final class Point {

        private final int x;

        private final int y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Point))
                return false;
            Point p = (Point) o;
            return x == p.x && y == p.y;
        }

//         @Override
//         public int hashCode() {
//             return Objects.hash(x, y);
//         }

        @Override
        public String toString() {
            return "Point(" + x + "," + y + ")";
        }
    }

    /**
     * Placeholder used in the branch‑coverage provider to indicate that the test
     * should compare the {@code SingletonList} instance with itself.
     *
     * <p>The {@code equals_branchCoverage} test method detects this placeholder
     * and replaces it with the actual SUT before invoking {@code equals}.</p>
     */
    private static final class SameInstancePlaceholder {
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A simple reference list containing a single element "alpha".
//         referenceList = Collections.singletonList("alpha");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference list to avoid accidental cross‑test contamination.
        referenceList = null;
    }

//     private static Stream<Arguments> branchCoverageProvider() {
//         return Stream.of(// same instance – we need to pass the exact same object reference
//         Arguments.// same instance – we need to pass the exact same object reference
//         of(// the provider creates it lazily inside the test method
//         // so we use a placeholder that will be replaced with the SUT itself.
//         // The test method will handle this case specially.
//         new SameInstancePlaceholder(), true, "Same instance: argument refers to the exact SingletonList object"), Arguments.of(null, false, "Null argument: not an instance of List"), Arguments.of("some string", false, "Non‑List argument (String)"), Arguments.of(Collections.emptyList(), false, "Empty List: size differs (0 vs 1)"), Arguments.of(Arrays.asList("different"), false, "List with same size but different element"), Arguments.of(Arrays.asList("element"), true, "ArrayList with the same single element"), Arguments.of(new SingletonList<>("element"), true, "Another SingletonList containing the identical element"));
//     }

//     private static Stream<Arguments> nullElementProvider() {
//         return Stream.of(Arguments.of(Collections.singletonList(null), true, "Both lists contain a single null element"), Arguments.of(Arrays.asList((String) null), true, "ArrayList with a single null element compared to a SingletonList holding null"), Arguments.of(Collections.singletonList("not null"), false, "SingletonList holds null while the other list holds a non‑null element"));
//     }

//     private static Stream<Arguments> differentImplementationProvider() {
//         return Stream.of(Arguments.of(new LinkedList<>(Collections.singletonList("element")), true, "Equality works with a LinkedList implementation"), Arguments.of(new Vector<>(Collections.singletonList("element")), true, "Equality works with a Vector implementation"));
//     }

//     private static Stream<Arguments> sizeMismatchProvider() {
//         return Stream.of(Arguments.of(Arrays.asList("element", "element"), false, "Other list has size 2 while SingletonList has size 1"), Arguments.of(new ArrayList<>(Arrays.asList("element", "other")), false, "Same element present but extra element causes size mismatch"));
//     }

//     private static Stream<Arguments> customObjectProvider() {
//         Point sameState = new Point(1, 2);
//         Point otherState = new Point(2, 1);
//         // reference equality case
//         Point sameInstance = sameState;
//         return Stream.of(Arguments.of(Collections.singletonList(new Point(1, 2)), true, "Custom Point objects with equal state are considered equal"), Arguments.of(Collections.singletonList(new Point(2, 1)), false, "Different Point values cause containsAll to fail"), Arguments.of(Collections.singletonList(sameInstance), true, "Both lists reference the exact same Point instance"));
//     }

//     @Test
//     void equalsSameInstance_returnsTrue() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         assertTrue(list.equals(list), "A list should be equal to itself");
//     }

//     @Test
//     void equalsNull_returnsFalse() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         assertFalse(list.equals(null), "A list should not be equal to null");
//     }

//     @Test
//     void equalsNonListObject_returnsFalse() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         assertFalse(list.equals("not a list"), "A list should not be equal to an object that is not a List");
//     }

//     @Test
//     void equalsDifferentSizeList_returnsFalse() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         List<String> larger = Arrays.asList("alpha", "beta");
//         assertFalse(list.equals(larger), "A singleton list should not be equal to a list with a different size");
//     }

//     @Test
//     void equalsSameElementList_returnsTrue() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         List<String> other = Collections.singletonList("alpha");
//         assertTrue(list.equals(other), "Singleton list with the same element should be equal to another singleton list");
//     }

//     @Test
//     void equalsSameElementDifferentImplementation_returnsTrue() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         List<String> other = new ArrayList<>(Collections.singletonList("alpha"));
//         assertTrue(list.equals(other), "Equality should work regardless of the concrete List implementation");
//     }

//     @Test
//     void equalsSameSizeDifferentElement_returnsFalse() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         List<String> other = Collections.singletonList("beta");
//         assertFalse(list.equals(other), "Singleton lists with different elements should not be equal");
//     }

//     @Test
//     void equalsEmptyList_returnsFalse() {
//         SingletonList<String> list = new SingletonList<>("alpha");
//         List<String> empty = Collections.emptyList();
//         assertFalse(list.equals(empty), "A non‑empty singleton list should not be equal to an empty list");
//     }

//     @Test
//     void equalsNullElementSingletonListAndListContainingNull_returnsTrue() {
//         // The constructor substitutes a sentinel for a null element, but size() is still 1.
//         SingletonList<String> list = new SingletonList<>(null);
//         List<String> other = Collections.singletonList(null);
//         assertTrue(list.equals(other), "Singleton list created with null should be equal to a list containing null");
//     }

//     @Test
//     void equalsNullElementSingletonListAndNonNullList_returnsFalse() {
//         SingletonList<String> list = new SingletonList<>(null);
//         List<String> other = Collections.singletonList("not null");
//         assertFalse(list.equals(other), "Singleton list with null element should not equal a list with a non‑null element");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("branchCoverageProvider")
//     void equals_branchCoverage(Object other, boolean expected, String description) {
//         SingletonList<String> sut = new SingletonList<>("element");
//         Object argument = other instanceof SameInstancePlaceholder ? sut : other;
//         assertEquals(expected, sut.equals(argument), description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("nullElementProvider")
//     void equals_nullElementHandling(Object other, boolean expected, String description) {
//         SingletonList<String> sut = new SingletonList<>(null);
//         assertEquals(expected, sut.equals(other), description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("differentImplementationProvider")
//     void equals_differentListImplementations(Object other, boolean expected, String description) {
//         SingletonList<String> sut = new SingletonList<>("element");
//         assertEquals(expected, sut.equals(other), description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("sizeMismatchProvider")
//     void equals_sizeMismatchWithSameElement(Object other, boolean expected, String description) {
//         SingletonList<String> sut = new SingletonList<>("element");
//         assertEquals(expected, sut.equals(other), description);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void equals_unmodifiableSingletonList_returnsTrue() {
//         SingletonList<String> sut = new SingletonList<>("element");
//         // immutable singleton
//         List<String> other = Collections.singletonList("element");
//         assertTrue(sut.equals(other), "Equality with Java's built‑in immutable singleton list");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("customObjectProvider")
//     void equals_customObjectEquality(Object other, boolean expected, String description) {
//         SingletonList<Point> sut = new SingletonList<>(new Point(1, 2));
//         assertEquals(expected, sut.equals(other), description);
//     }

    /**
     * Returns the logical element, converting the sentinel back to {@code null}.
     */
//     @SuppressWarnings("unchecked")
//     private E logicalElement() {
//         return (E) (element == NULL_SENTINEL ? null : element);
//     }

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
        return Objects.equals(logicalElement(), o);
    }

//     @Override
//     public Iterator<E> iterator() {
//         return Collections.singletonList(logicalElement()).iterator();
//     }

    @Override
    public Object[] toArray() {
        return new Object[] { logicalElement() };
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length == 0) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
        }
        a[0] = (T) logicalElement();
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

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o)) {
//                 return false;
//             }
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         throw new UnsupportedOperationException("SingletonList is immutable");
//     }

    @Override
    public void clear() {
        throw new UnsupportedOperationException("SingletonList is immutable");
    }

//     @Override
//     public E get(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index);
//         }
//         return logicalElement();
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
        return contains(o) ? 0 : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        return indexOf(o);
    }

//     @Override
//     public ListIterator<E> listIterator() {
//         return Collections.singletonList(logicalElement()).listIterator();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         return Collections.singletonList(logicalElement()).listIterator(index);
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         if (fromIndex == 0 && toIndex == 0)
//             return Collections.emptyList();
//         if (fromIndex == 0 && toIndex == 1)
//             return this;
//         if (fromIndex == 1 && toIndex == 1)
//             return Collections.emptyList();
//         throw new IndexOutOfBoundsException();
//     }

    /**
     * Returns {@code true} if the supplied object is a {@link List} that also
     * contains exactly one element which is equal (according to {@link Objects#equals})
     * to this list's element.  The method correctly treats {@code null}
     * elements, which are stored internally as a sentinel.
     *
     * @param o the object to compare with
     * @return {@code true} if the lists are equal
     */
    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof List))
            return false;
        List<?> other = (List<?>) o;
        if (other.size() != 1)
            return false;
        Object otherElement = other.get(0);
        return Objects.equals(logicalElement(), otherElement);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(logicalElement());
    }

    @Override
    public String toString() {
        return "[" + logicalElement() + "]";
    }
}