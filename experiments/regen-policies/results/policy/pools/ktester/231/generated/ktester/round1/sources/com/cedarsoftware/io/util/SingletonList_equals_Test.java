import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_equals_Test {

//     private SingletonList<String> singletonWithValue;

//     private SingletonList<String> singletonEmpty;

//     private SingletonList<String> singletonWithNull;

    /**
     * Simple value class used in some tests.
     */
    class MyValue {

        final int v;

        MyValue(int v) {
            this.v = v;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyValue) && (((MyValue) o).v == v);
        }

        @Override
        public int hashCode() {
            return Objects.hash(v);
        }
    }

    /**
     * Arguments holder for the parameterized tests.
     */
    private static class EqualsCase {

        final Object other;

        final boolean expected;

        final String description;

        EqualsCase(Object other, boolean expected, String description) {
            this.other = other;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a few different list states used by the tests
//         singletonWithValue = new SingletonList<>("x");
//         singletonEmpty = new SingletonList<>();
//         singletonWithNull = new SingletonList<>();
        // The internal array is initially filled with a sentinel UNINITIALIZED value.
        // Using set(0, null) puts an actual null into the singleton slot.
        singletonWithNull.set(0, null);
    }

    /**
     * Branch‑coverage cases.
     */
//     private static Stream<EqualsCase> branchCoverageCases() {
//         String singletonElement = "x";
//         return Stream.of(new EqualsCase(new SingletonList<>("x"), true, "same instance (o == this)"), new EqualsCase(null, false, "null argument – instanceof check fails"), new EqualsCase("some string", false, "non‑List argument – instanceof check fails"), new EqualsCase(new ArrayList<>(), false, "empty List – size mismatch (0 vs 1)"), new EqualsCase(Arrays.asList("different"), false, "different element – size matches but containsAll fails"), new EqualsCase(Arrays.asList(singletonElement), true, "same element – size and containsAll succeed"), new EqualsCase(new LinkedList<>(Arrays.asList(singletonElement)), true, "different List implementation (LinkedList) with same element"), new EqualsCase(Arrays.asList(singletonElement, "extra"), false, "list of size 2 – size mismatch"));
//     }

    /**
     * Additional cases (null handling, custom objects, views, unmodifiable).
     */
//     private static Stream<EqualsCase> additionalCases() {
//         String singletonElement = "x";
//         // Helper to create a SingletonList containing a given element (including null)
//         SingletonList<String> listWithNull = new SingletonList<>();
//         listWithNull.set(0, null);
//         return Stream.of(new EqualsCase(Collections.singletonList(null), true, "both contain a single null element"), new EqualsCase(Arrays.asList(null), true, "singleton null vs Arrays.asList(null)"), new EqualsCase(Collections.singletonList("value"), false, "singleton null vs non‑null element"), new EqualsCase(Collections.singletonList(new MyValue(10)), true, "MyValue(10) equals another MyValue(10)"), new EqualsCase(Collections.singletonList(new MyValue(20)), false, "MyValue(10) does NOT equal MyValue(20)"), new EqualsCase(Arrays.asList(singletonElement).subList(0, 1), true, "subList view with same element"), new EqualsCase(Collections.unmodifiableList(Arrays.asList(singletonElement)), true, "unmodifiable List wrapping same element"));
//     }

    @Test
    void equalsSameInstance() {
        // WHEN / THEN
        assertTrue(singletonWithValue.equals(singletonWithValue), "A list must be equal to itself");
    }

    @Test
    void equalsDifferentType() {
        // WHEN / THEN
        assertFalse(singletonWithValue.equals("not a list"), "Equality with a non‑List should be false");
    }

    @Test
    void equalsDifferentSize() {
        // GIVEN
        List<String> longer = Arrays.asList("x", "y");
        // WHEN / THEN
        assertFalse(singletonWithValue.equals(longer), "Lists of different size must not be equal");
    }

    @Test
    void equalsSameElement() {
        // GIVEN
        List<String> other = Collections.singletonList("x");
        // WHEN / THEN
        assertTrue(singletonWithValue.equals(other), "SingletonList should be equal to another List with the same single element");
    }

    @Test
    void equalsDifferentElement() {
        // GIVEN
        List<String> other = Collections.singletonList("y");
        // WHEN / THEN
        assertFalse(singletonWithValue.equals(other), "SingletonList should not be equal when the contained element differs");
    }

    @Test
    void equalsEmptySingletonVsEmptyList() {
        // GIVEN
        List<String> emptyList = Collections.emptyList();
        // WHEN / THEN
        assertTrue(singletonEmpty.equals(emptyList), "An uninitialized SingletonList should be equal to an empty List");
    }

    @Test
    void equalsEmptySingletonVsNonEmptyList() {
        // GIVEN
        List<String> nonEmpty = Collections.singletonList("a");
        // WHEN / THEN
        assertFalse(singletonEmpty.equals(nonEmpty), "An empty SingletonList must not equal a non‑empty List");
    }

    @Test
    void equalsBothContainNullElements() {
        // GIVEN
        List<String> otherNull = Collections.singletonList(null);
        // WHEN / THEN
        // The implementation calls containsAll, which will throw NPE when the
        // internal element is the sentinel UNINITIALIZED. The contract of
        // SingletonList.equals is to propagate that NPE.
        assertThrows(NullPointerException.class, () -> singletonWithNull.equals(otherNull), "Equals should throw NPE when both lists contain a null element");
    }

    @Test
    void equalsNullListAgainstNonNullSingleton() {
        // GIVEN
        List<String> nullList = Collections.singletonList(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> singletonWithValue.equals(nullList), "Equals should throw NPE when the argument list contains null while this list does not");
    }

    @Test
    void hashCodeConsistencyWithEquals() {
        // GIVEN
        List<String> other = Collections.singletonList("x");
        // WHEN
        boolean eq = singletonWithValue.equals(other);
        int hashSingleton = singletonWithValue.hashCode();
        int hashOther = other.hashCode();
        // THEN
        assertTrue(eq, "Lists should be equal");
        assertEquals(hashOther, hashSingleton, "Equal lists must have the same hash code");
    }

    @Test
    void hashCodeEmptySingleton() {
        // WHEN / THEN
        assertEquals(1, singletonEmpty.hashCode(), "Empty SingletonList should have hash code 1 as per implementation");
    }

    @Test
    void hashCodeSingletonWithNull() {
        // WHEN / THEN
        assertEquals(Arrays.hashCode(new Object[] { null }), singletonWithNull.hashCode(), "Hash code for a SingletonList containing null must match Arrays.hashCode");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("branchCoverageCases")
    void equals_branchCoverage(EqualsCase tc) {
        // The target list for all cases is the pre‑configured singletonWithValue
        assertEquals(tc.expected, singletonWithValue.equals(tc.other), "Unexpected result for case: " + tc.description);
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalCases")
//     void equals_additionalCases(EqualsCase tc) {
//         // For the MyValue cases we need a SingletonList that holds a MyValue(10)
//         if (tc.other instanceof List && !((List<?>) tc.other).isEmpty() && ((List<?>) tc.other).get(0) instanceof MyValue) {
//             // Build a SingletonList<Object> containing MyValue(10)
//             SingletonList<Object> listWithMyValue = new SingletonList<>(new MyValue(10));
//             assertEquals(tc.expected, listWithMyValue.equals(tc.other), "Unexpected result for MyValue case: " + tc.description);
//         } else {
//             assertEquals(tc.expected, singletonWithValue.equals(tc.other), "Unexpected result for case: " + tc.description);
//         }
//     }

    @Test
    void equals_propagatesExceptionFromSize() {
        // List whose size() throws RuntimeException
        List<Object> badList = new List<Object>() {

            @Override
            public int size() {
                throw new RuntimeException("size error");
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Iterator<Object> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(Object e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends Object> c) {
                return false;
            }

            @Override
            public boolean addAll(int index, Collection<? extends Object> c) {
                return false;
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }

            @Override
            public Object get(int index) {
                return null;
            }

            @Override
            public Object set(int index, Object element) {
                return null;
            }

            @Override
            public void add(int index, Object element) {
            }

            @Override
            public Object remove(int index) {
                return null;
            }

            @Override
            public int indexOf(Object o) {
                return -1;
            }

            @Override
            public int lastIndexOf(Object o) {
                return -1;
            }

            @Override
            public ListIterator<Object> listIterator() {
                return Collections.emptyListIterator();
            }

            @Override
            public ListIterator<Object> listIterator(int index) {
                return Collections.emptyListIterator();
            }

            @Override
            public List<Object> subList(int fromIndex, int toIndex) {
                return Collections.emptyList();
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> singletonWithValue.equals(badList), "Expected exception from size()");
        assertEquals("size error", ex.getMessage());
    }

    @Test
    void equals_propagatesExceptionFromIterator() {
        // List whose iterator.next() throws RuntimeException
        List<Object> badIterList = new List<Object>() {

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
                return false;
            }

            @Override
            public Iterator<Object> iterator() {
                return new Iterator<Object>() {

                    private boolean first = true;

                    @Override
                    public boolean hasNext() {
                        return first;
                    }

                    @Override
                    public Object next() {
                        first = false;
                        throw new RuntimeException("iterator error");
                    }
                };
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(Object e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends Object> c) {
                return false;
            }

            @Override
            public boolean addAll(int index, Collection<? extends Object> c) {
                return false;
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }

            @Override
            public Object get(int index) {
                return null;
            }

            @Override
            public Object set(int index, Object element) {
                return null;
            }

            @Override
            public void add(int index, Object element) {
            }

            @Override
            public Object remove(int index) {
                return null;
            }

            @Override
            public int indexOf(Object o) {
                return -1;
            }

            @Override
            public int lastIndexOf(Object o) {
                return -1;
            }

            @Override
            public ListIterator<Object> listIterator() {
                return Collections.emptyListIterator();
            }

            @Override
            public ListIterator<Object> listIterator(int index) {
                return Collections.emptyListIterator();
            }

            @Override
            public List<Object> subList(int fromIndex, int toIndex) {
                return Collections.emptyList();
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> singletonWithValue.equals(badIterList), "Expected exception from iterator.next()");
        assertEquals("iterator error", ex.getMessage());
    }
}