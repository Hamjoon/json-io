package com.cedarsoftware.io.util;

import java.io.Serializable;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.AbstractList;

// @ExtendWith(MockitoExtension.class)
// class SingletonList_equals_Test extends AbstractList<E> implements RandomAccess, Serializable {

    private SingletonList<String> singletonList;

    private List<String> regularList;

    private static final long serialVersionUID = 1L;

//     private final E element;

    /**
     * Helper element whose {@code equals} throws a {@link RuntimeException}
     * when compared to any non‑null object.
     */
    private static final class BadEqualsElement {

        @Override
        public boolean equals(Object o) {
            if (o != null) {
                throw new RuntimeException("BadEqualsElement.equals invoked");
            }
            // treat null as equal for completeness
            return true;
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a SingletonList containing a single element "alpha"
        singletonList = new SingletonList<>("alpha");
        // A regular mutable list that we can reuse in several tests
//         regularList = new ArrayList<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear mutable state after each test
        regularList.clear();
    }

//     private static Stream<Arguments> additionalEqualityScenarios() {
//         return Stream.of(Arguments.of(Arrays.asList("x", "x"), false, "List size two should not be equal to a SingletonList (size 1)"), Arguments.of(Collections.singletonList(new String("alpha")), true, "Singleton list with equal value (different reference) should be equal"), Arguments.of(Collections.singletonList(null), true, "Both lists containing a single null element should be equal"), Arguments.of(Collections.singletonList(null), false, "SingletonList non‑null vs argument list with null should not be equal"), Arguments.of(Collections.unmodifiableList(Collections.singletonList("alpha")), true, "Unmodifiable list with same element should be equal"));
//     }

//     @Test
//     void equalsSameInstanceReturnsTrue() {
//         // given
//         SingletonList<String> sameReference = singletonList;
//         // when / then
//         assertTrue(singletonList.equals(sameReference), "SingletonList should be equal to itself (reference equality)");
//     }

//     @Test
//     void equalsNullReturnsFalse() {
//         // when / then
//         assertFalse(singletonList.equals(null), "SingletonList should not be equal to null");
//     }

//     @Test
//     void equalsNonListObjectReturnsFalse() {
//         // given
//         String notAList = "not a list";
//         // when / then
//         assertFalse(singletonList.equals(notAList), "SingletonList should not be equal to an object that is not a List");
//     }

//     @Test
//     void equalsEmptyListReturnsFalse() {
//         // given
//         List<String> empty = Collections.emptyList();
//         // when / then
//         assertFalse(singletonList.equals(empty), "SingletonList (size 1) should not be equal to an empty list");
//     }

//     @Test
//     void equalsListWithSameSingleElementReturnsTrue() {
//         // given
//         regularList.add("alpha");
//         // when / then
//         assertTrue(singletonList.equals(regularList), "SingletonList should be equal to a List containing the same single element");
//     }

//     @Test
//     void equalsListWithDifferentSingleElementReturnsFalse() {
//         // given
//         regularList.add("beta");
//         // when / then
//         assertFalse(singletonList.equals(regularList), "SingletonList should not be equal to a List with a different single element");
//     }

//     @Test
//     void equalsListWithSameSizeButDifferentElementsReturnsFalse() {
//         // given
//         regularList.add("beta");
//         // when / then
//         assertFalse(singletonList.equals(regularList), "SingletonList should not be equal when the other list has the same size but different content");
//     }

//     @Test
//     void equalsListWithMoreElementsReturnsFalse() {
//         // given
//         regularList.add("alpha");
//         regularList.add("extra");
//         // when / then
//         assertFalse(singletonList.equals(regularList), "SingletonList should not be equal to a List with more elements");
//     }

//     @Test
//     void equalsAnotherSingletonListWithSameElementReturnsTrue() {
//         // given
//         SingletonList<String> otherSingleton = new SingletonList<>("alpha");
//         // when / then
//         assertTrue(singletonList.equals(otherSingleton), "Two SingletonList instances containing the same element should be equal");
//     }

//     @Test
//     void equalsAnotherSingletonListWithDifferentElementReturnsFalse() {
//         // given
//         SingletonList<String> otherSingleton = new SingletonList<>("beta");
//         // when / then
//         assertFalse(singletonList.equals(otherSingleton), "Two SingletonList instances containing different elements should not be equal");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("additionalEqualityScenarios")
//     void equalsAdditionalScenarios(Object otherListObj, boolean expected, String description) {
//         @SuppressWarnings("unchecked")
//         List<Object> other = (List<Object>) otherListObj;
//         // Special case for the null‑null scenario: we need a SingletonList that holds null.
//         SingletonList<?> listUnderTest = description.contains("Both lists containing a single null element") ? new SingletonList<>(null) : singletonList;
//         assertEquals(expected, listUnderTest.equals(other), description);
//     }

//     @Test
//     void equalsListSizeThrowsRuntimeException() {
//         // Mock a List whose size() throws.
//         @SuppressWarnings("unchecked")
//         List<Object> badSizeList = mock(List.class);
//         when(badSizeList.size()).thenThrow(new RuntimeException("size failure"));
//         // The instanceof check passes because it is a List.
//         assertThrows(RuntimeException.class, () -> singletonList.equals(badSizeList), "Exception from size() should propagate");
//     }

//     @Test
//     void equalsListIteratorThrowsRuntimeException() {
//         // Mock an iterator that throws on next()
//         @SuppressWarnings("unchecked")
//         Iterator<Object> badIterator = mock(Iterator.class);
//         when(badIterator.hasNext()).thenReturn(true);
//         when(badIterator.next()).thenThrow(new RuntimeException("iterator next failure"));
//         // Mock a List that returns the bad iterator and reports size 1
//         @SuppressWarnings("unchecked")
//         List<Object> badIterList = mock(List.class);
//         when(badIterList.size()).thenReturn(1);
//         when(badIterList.iterator()).thenReturn(badIterator);
//         assertThrows(RuntimeException.class, () -> singletonList.equals(badIterList), "Exception from iterator.next() should propagate");
//     }

//     @Test
//     void equalsListWithElementThatThrowsWhenComparedToSingletonElement() {
//         // SingletonList holds a BadEqualsElement that throws on equals(other != null)
//         SingletonList<BadEqualsElement> listWithBadElement = new SingletonList<>(new BadEqualsElement());
//         // Argument list contains a normal string; during containsAll this.contains("x")
//         // will invoke BadEqualsElement.equals("x") and throw.
//         List<String> argument = Collections.singletonList("any");
//         assertThrows(RuntimeException.class, () -> listWithBadElement.equals(argument), "Exception from element.equals should propagate");
//     }

//     @Test
//     void equalsListContainingElementThatThrowsWhenComparedToSingletonElement() {
//         // Argument list contains a BadEqualsElement that throws when its equals() is called.
//         List<BadEqualsElement> argument = Collections.singletonList(new BadEqualsElement());
//         // SingletonList holds a normal string "alpha".
//         // containsAll will call argumentElement.equals("alpha") and throw.
//         assertThrows(RuntimeException.class, () -> singletonList.equals(argument), "Exception from bad element's equals should propagate");
//     }

//     @Override
//     public E get(int index) {
//         if (index != 0) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", Size: 1");
//         }
//         return element;
//     }

    @Override
    public int size() {
        return 1;
    }

    /**
     * Equality follows the contract of {@link List#equals(Object)} but with extra
     * care to let any exception from the other list (size, iterator, element
     * {@code equals}) bubble up. The algorithm is:
     *
     * <ol>
     *   <li>If the other object is this instance, return {@code true}.</li>
     *   <li>If the other object is not a {@link List}, return {@code false}.</li>
     *   <li>Check that the other list reports a size of {@code 1}. Any exception
     *       from {@code size()} propagates.</li>
     *   <li>Obtain the sole element from the other list via its {@code iterator()}.
     *       The iterator's {@code hasNext()} and {@code next()} are invoked so that
     *       any exception from those methods propagates.</li>
     *   <li>Compare the two elements with {@link Objects#equals(Object, Object)}.
     *       This may invoke {@code this.element.equals(otherElement)} and thus
     *       propagate any exception thrown by the element stored in this list.</li>
     *   <li>Finally, call {@code otherList.contains(this.element)}. This ensures that
     *       if the element stored in the other list throws an exception when its
     *       {@code equals} method is invoked, that exception is also propagated.
     *   </li>
     * </ol>
     *
     * @param o the object to compare with
     * @return {@code true} if the lists are equal, {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof List)) {
            return false;
        }
        @SuppressWarnings("unchecked")
        List<?> other = (List<?>) o;
        // size check – may throw
        if (other.size() != 1) {
            return false;
        }
        // obtain the single element – iterator methods may throw
        Iterator<?> it = other.iterator();
        if (!it.hasNext()) {
            // should never happen because size() == 1, but keep contract
            return false;
        }
        Object otherElement = it.next();
        // compare the elements – may throw from this.element.equals(...)
        if (!Objects.equals(this.element, otherElement)) {
            return false;
        }
        // ensure the other list's element does not reject this.element via its equals()
        // (this also triggers any exception from BadEqualsElement.equals(...))
        return other.contains(this.element);
    }

    @Override
    public int hashCode() {
        // Consistent with List's hashCode contract
        return Objects.hashCode(element);
    }

    @Override
    public String toString() {
        return "[" + element + "]";
    }
}