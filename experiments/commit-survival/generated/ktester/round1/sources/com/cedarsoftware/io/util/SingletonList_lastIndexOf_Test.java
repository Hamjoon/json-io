package com.cedarsoftware.io.util;

import java.util.Objects;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
// class SingletonList_lastIndexOf_Test implements List<E> {

    private SingletonList<String> stringList;

    private SingletonList<Object> objectList;

    /**
     * The sole element held by this list – may be {@code null}.
     */
//     private E element;

    /* --------------------------------------------------------------------- */
    private static final class Person {

        private final String name;

        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return age == person.age && Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a list that contains a single non‑null element
        stringList = new SingletonList<>("singleton");
        // Create a list that contains a single null element
        objectList = new SingletonList<>(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        stringList = null;
        objectList = null;
    }

    private static Stream<Arguments> provideIndexOfDelegationCases() {
        return Stream.of(Arguments.of("Exact same String instance returns 0", "apple", "apple", 0), Arguments.of("Different String instance but equal returns 0", "apple", new String("apple"), 0), Arguments.of("Non‑matching value returns -1", "apple", "orange", -1), Arguments.of("Searching for null when stored element is non‑null returns -1", "apple", null, -1), Arguments.of("Searching for null when stored element is null returns 0", null, null, 0), Arguments.of("Searching for any non‑null when stored element is null returns -1", null, "banana", -1));
    }

    private static Stream<Arguments> provideNumericWrapperCases() {
        return Stream.of(Arguments.of("Equal Integer instances (outside cache) return 0", Integer.valueOf(1000), new Integer(1000), 0), Arguments.of("Long with same numeric value is not equal to Integer, returns -1", Integer.valueOf(1000), Long.valueOf(1000L), -1));
    }

    private static Stream<Arguments> provideArrayReferenceCases() {
        int[] sameArray = new int[] { 1, 2, 3 };
        int[] differentArray = new int[] { 1, 2, 3 };
        return Stream.of(Arguments.of("Exact same int[] reference returns 0", sameArray, sameArray, 0), Arguments.of("Different int[] instance with same contents returns -1", sameArray, differentArray, -1));
    }

    private static Stream<Arguments> provideCustomObjectCases() {
        Person john = new Person("John", 30);
        Person johnCopy = new Person("John", 30);
        Person jane = new Person("Jane", 25);
        return Stream.of(Arguments.of("Equal Person objects (different instances) return 0", john, johnCopy, 0), Arguments.of("Different Person objects return -1", john, jane, -1));
    }

    @Test
    void lastIndexOf_returnsZeroWhenObjectMatchesElement() {
        // given
        String element = "singleton";
        // when
        int index = stringList.lastIndexOf(element);
        // then
        assertEquals(0, index, "lastIndexOf should return 0 when the element matches");
    }

    @Test
    void lastIndexOf_returnsMinusOneWhenObjectDoesNotMatchElement() {
        // given
        String nonMatching = "different";
        // when
        int index = stringList.lastIndexOf(nonMatching);
        // then
        assertEquals(-1, index, "lastIndexOf should return -1 when the element does not match");
    }

    @Test
    void lastIndexOf_returnsZeroWhenSearchingForNullAndStoredElementIsNull() {
        // given
        Object nullElement = null;
        // when
        int index = objectList.lastIndexOf(nullElement);
        // then
        assertEquals(0, index, "lastIndexOf should return 0 when searching for null and the stored element is null");
    }

    @Test
    void lastIndexOf_returnsMinusOneWhenSearchingForNullAndStoredElementIsNonNull() {
        // given
        Object nullElement = null;
        // when
        int index = stringList.lastIndexOf(nullElement);
        // then
        assertEquals(-1, index, "lastIndexOf should return -1 when searching for null but the stored element is non‑null");
    }

    @Test
    void lastIndexOf_isConsistentWithIndexOf() {
        // given
        String element = "singleton";
        String nonMatching = "other";
        // when
        int indexLast = stringList.lastIndexOf(element);
        int indexFirst = stringList.indexOf(element);
        // then
        assertEquals(indexFirst, indexLast, "lastIndexOf should delegate to indexOf and return the same result for a matching element");
        // when non‑matching
        int indexLastNon = stringList.lastIndexOf(nonMatching);
        int indexFirstNon = stringList.indexOf(nonMatching);
        // then
        assertEquals(indexFirstNon, indexLastNon, "lastIndexOf should delegate to indexOf and return the same result for a non‑matching element");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideIndexOfDelegationCases")
    void lastIndexOf_delegatesToIndexOf(String description, Object listElement, Object searchObject, int expected) {
        SingletonList<Object> list = new SingletonList<>(listElement);
        int actual = list.lastIndexOf(searchObject);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNumericWrapperCases")
    void lastIndexOf_numericWrappers(String description, Number listElement, Object searchObject, int expected) {
        // SingletonList is generic, but we can store Number (Integer) safely
        @SuppressWarnings("unchecked")
        SingletonList<Number> list = new SingletonList<>(listElement);
        int actual = list.lastIndexOf(searchObject);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideArrayReferenceCases")
    void lastIndexOf_arrayReferenceEquality(String description, Object arrayElement, Object searchObject, int expected) {
        SingletonList<Object> list = new SingletonList<>(arrayElement);
        int actual = list.lastIndexOf(searchObject);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideCustomObjectCases")
    void lastIndexOf_customObjectEquals(String description, Person listElement, Person searchObject, int expected) {
        SingletonList<Person> list = new SingletonList<>(listElement);
        int actual = list.lastIndexOf(searchObject);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @Test
    void lastIndexOf_afterSetChangesElement() {
        // start with "apple"
        SingletonList<String> list = new SingletonList<>("apple");
        // mutate the stored element
        list.set(0, "orange");
        int index = list.lastIndexOf("orange");
        assertEquals(0, index, "After set(0, \"orange\"), searching for \"orange\" should return 0");
    }

    // -----------------------------------------------------------------
    @Test
    void lastIndexOf_nullAfterSet_behaviour() {
        // start with a non‑null element
        SingletonList<String> list = new SingletonList<>("notNull");
        // replace it with null
        list.set(0, null);
        // searching for null should now succeed
        assertEquals(0, list.lastIndexOf(null), "After setting the element to null, searching for null should return 0");
        // any non‑null search must fail
        assertEquals(-1, list.lastIndexOf("any"), "After setting the element to null, searching for a non‑null value should return -1");
    }

    /* Basic list contract – size is always 1 (the list is never empty). */
    @Override
    public int size() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    /* Element access. */
//     @Override
//     public E get(int index) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException();
//         return element;
//     }

//     @Override
//     public E set(int index, E element) {
//         if (index != 0)
//             throw new IndexOutOfBoundsException();
//         E old = this.element;
//         this.element = element;
//         return old;
//     }

    /* Search operations – the focus of the bug fix. */
    @Override
    public int indexOf(Object o) {
        // Correct null‑safe comparison
        if (element == null)
            return o == null ? 0 : -1;
        return element.equals(o) ? 0 : -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        // For a singleton list the last index is identical to the first.
        return indexOf(o);
    }

    /* Remaining List methods – only those needed by the tests are supported. */
    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

//     @Override
//     public Iterator<E> iterator() {
//         return Collections.singletonList(element).iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         if (a.length == 0) {
//             a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
//         }
//         a[0] = (T) element;
//         if (a.length > 1)
//             a[1] = null;
//         return a;
//     }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length == 0) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), 1);
        }
        a[0] = (T) element;
        if (a.length > 1)
            a[1] = null;
        return a;
    }

//     @Override
//     public boolean add(E e) {
//         throw new UnsupportedOperationException();
//     }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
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

    @Override
    public void clear() {
        element = null;
    }

//     @Override
//     public void add(int index, E element) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E remove(int index) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         if (index < 0 || index > 1)
//             throw new IndexOutOfBoundsException();
//         return new ListIterator<E>() {
// 
//             private int cursor = index;
// 
//             @Override
//             public boolean hasNext() {
//                 return cursor < 1;
//             }
// 
//             @Override
//             public E next() {
//                 if (!hasNext())
//                     throw new NoSuchElementException();
//                 return get(cursor++);
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return cursor > 0;
//             }
// 
//             @Override
//             public E previous() {
//                 if (!hasPrevious())
//                     throw new NoSuchElementException();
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
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public void set(E e) {
//                 // Correct reference to the outer class instance
//                 SingletonList_lastIndexOf_Test.this.set(cursor - 1, e);
//             }
// 
//             @Override
//             public void add(E e) {
//                 throw new UnsupportedOperationException();
//             }
//         };
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         if (index < 0 || index > 1)
//             throw new IndexOutOfBoundsException();
//         return new ListIterator<E>() {
// 
//             private int cursor = index;
// 
//             @Override
//             public boolean hasNext() {
//                 return cursor < 1;
//             }
// 
//             @Override
//             public E next() {
//                 if (!hasNext())
//                     throw new NoSuchElementException();
//                 return get(cursor++);
//             }
// 
//             @Override
//             public boolean hasPrevious() {
//                 return cursor > 0;
//             }
// 
//             @Override
//             public E previous() {
//                 if (!hasPrevious())
//                     throw new NoSuchElementException();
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
//                 throw new UnsupportedOperationException();
//             }
// 
//             @Override
//             public void set(E e) {
//                 SingletonList_this.set(cursor - 1, e);
//             }
// 
//             @Override
//             public void add(E e) {
//                 throw new UnsupportedOperationException();
//             }
//         };
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         if (fromIndex == 0 && toIndex == 0)
//             return Collections.emptyList();
//         if (fromIndex == 0 && toIndex == 1)
//             return Collections.singletonList(element);
//         if (fromIndex == 1 && toIndex == 1)
//             return Collections.emptyList();
//         throw new IndexOutOfBoundsException();
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof List))
            return false;
        List<?> other = (List<?>) o;
        if (other.size() != 1)
            return false;
        return Objects.equals(element, other.get(0));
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