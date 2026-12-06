import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonSet_containsAll_Test {

//     private SingletonSet<String> singletonSet;

    /**
     * Sentinel value used for the default (no‑arg) constructor – it is never equal to any user value.
     */
    private static final Object NO_ELEMENT = new Object();

//     private final com.cedarsoftware.io.util.T element;

    // -----------------------------------------------------------------
    @Nested
    class NullElementTests {

//         private SingletonSet<Object> nullElementSet;

        @BeforeEach
        void init() {
//             nullElementSet = new SingletonSet<>(null);
        }

        @Test
        void returnsTrueWhenCollectionContainsNull() {
            Set<Object> collection = Collections.singleton(null);
            assertTrue(nullElementSet.containsAll(collection), "When the set holds null, a collection with a single null should match");
        }

        @Test
        void returnsFalseWhenCollectionContainsNonNull() {
            Set<Object> collection = Collections.singleton("notNull");
            assertFalse(nullElementSet.containsAll(collection), "When the set holds null, a collection with a non‑null element must not match");
        }
    }

    /**
     * Simple POJO with custom {@code equals} that treats any {@code Foo}
     * instance as equal to any other {@code Foo} instance (ignores {@code id}).
     */
    static final class Foo {

        private final int id;

        Foo(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            // For the purpose of the test any Foo is equal to any other Foo.
            return o instanceof Foo;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Collection whose {@code size()} returns 1 but {@code contains()} throws.
     */
    static final class ThrowingContainsCollection implements Collection<Object> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean contains(Object o) {
            throw new IllegalStateException("contains() deliberately failed");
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
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(Object e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            throw new UnsupportedOperationException();
        }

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
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            return false;
        }
    }

    /**
     * Collection whose {@code size()} throws an exception.
     */
    static final class ThrowingSizeCollection implements Collection<Object> {

        @Override
        public int size() {
            throw new IllegalStateException("size() deliberately failed");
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
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(Object e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends Object> c) {
            throw new UnsupportedOperationException();
        }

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
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default set used by most tests – holds the string "expected".
//         singletonSet = new SingletonSet<>("expected");
    }

    @AfterEach
    void teardownAfterEach() {
        singletonSet = null;
    }

    static Stream<Arguments> sizeNotOneProvider() {
        return Stream.of(Arguments.of(Collections.emptyList()), Arguments.of(Arrays.asList(1, 2)));
    }

    @Test
    void containsAll_ReturnsTrue_WhenCollectionHasSingleMatchingElement() {
        Set<String> collection = Collections.singleton("element");
        assertTrue(singletonSet.containsAll(collection), "containsAll should return true when the collection size is 1 and contains the element");
    }

    @Test
    void containsAll_ReturnsFalse_WhenCollectionSizeIsNotOne() {
        Set<String> collection = new HashSet<>();
        collection.add("element");
        collection.add("another");
        assertFalse(singletonSet.containsAll(collection), "containsAll should return false when the collection size is not exactly 1");
    }

    @Test
    void containsAll_ReturnsFalse_WhenSingleElementDoesNotMatch() {
        Set<String> collection = Collections.singleton("different");
        assertFalse(singletonSet.containsAll(collection), "containsAll should return false when the single element does not match");
    }

//     @Test
//     void containsAll_ReturnsFalse_ForDefaultConstructedSet() {
//         SingletonSet<Object> defaultSet = new SingletonSet<>();
//         Set<Object> collection = Collections.singleton(null);
//         assertFalse(defaultSet.containsAll(collection), "containsAll should return false for a default‑constructed SingletonSet because its internal element is an internal sentinel value that cannot be matched by the test collection");
//     }

    // -----------------------------------------------------------------
    @Test
    void containsAll_ReturnsFalse_WhenSizeOneButElementNotPresent() {
        Set<String> collection = Collections.singleton("different");
        assertFalse(singletonSet.containsAll(collection), "Expected false because the single element does not match the set's element");
    }

    // -----------------------------------------------------------------
    @Test
    void containsAll_ReturnsTrue_WhenSizeOneAndElementPresent() {
        Set<String> collection = Collections.singleton("expected");
        assertTrue(singletonSet.containsAll(collection), "Expected true because the collection contains exactly the stored element");
    }

    // -----------------------------------------------------------------
    @Test
    void containsAll_ThrowsNullPointerException_WhenCollectionIsNull() {
        assertThrows(NullPointerException.class, () -> singletonSet.containsAll(null), "Passing a null collection should result in NPE");
    }

    // -----------------------------------------------------------------
    @Test
    void containsAll_ReturnsFalse_WhenSizeGreaterThanOneEvenIfElementPresent() {
        List<String> collection = new ArrayList<>(Arrays.asList("expected", "extra"));
        assertFalse(singletonSet.containsAll(collection), "Even though the element is present, size > 1 must cause false");
    }

    // -----------------------------------------------------------------
//     @Test
//     void containsAll_ReturnsFalse_WhenTypeMismatchEvenIfValueLooksSame() {
//         SingletonSet<Integer> intSet = new SingletonSet<>(5);
//         Set<Long> collection = Collections.singleton(Long.valueOf(5L));
//         assertFalse(intSet.containsAll(collection), "Integer 5 is not equal to Long 5L – equals should fail");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void containsAll_ReturnsTrue_WhenCustomEqualsConsidersDifferentInstanceEqual() {
//         SingletonSet<Foo> fooSet = new SingletonSet<>(new Foo(1));
//         Set<Foo> collection = Collections.singleton(new Foo(2));
//         assertTrue(fooSet.containsAll(collection), "Foo overrides equals to consider any Foo with the same id as equal – should return true");
//     }

    // -----------------------------------------------------------------
    @Test
    void containsAll_PropagatesException_FromContainsMethod() {
        Collection<Object> throwing = new ThrowingContainsCollection();
        assertThrows(IllegalStateException.class, () -> singletonSet.containsAll(throwing), "Exception from collection.contains() must be propagated");
    }

    // -----------------------------------------------------------------
    @Test
    void containsAll_PropagatesException_FromSizeMethod() {
        Collection<Object> throwing = new ThrowingSizeCollection();
        assertThrows(IllegalStateException.class, () -> singletonSet.containsAll(throwing), "Exception from collection.size() must be propagated");
    }

//     @Override
//     public int size() {
//         return 1;
//     }

//     @Override
//     public boolean isEmpty() {
//         return false;
//     }

//     @Override
//     public boolean contains(Object o) {
//         return Objects.equals(element, o);
//     }

//     @Override
//     public Iterator<T> iterator() {
//         return Collections.singleton(element).iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return new Object[] { element };
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <E> E[] toArray(E[] a) {
//         if (a.length == 0) {
//             a = ((E[]) (Array.newInstance(a.getClass().getComponentType(), 1)));
//         }
//         a[0] = ((E) (element));
//         if (a.length > 1) {
//             a[1] = null;
//         }
//         return a;
//     }

//     @Override
//     public boolean add(T t) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean remove(Object o) {
//         throw new UnsupportedOperationException();
//     }

    /**
     * Returns {@code true} only when the supplied collection has size {@code 1}
     * and that single element is contained in this set.
     *
     * <p>The implementation follows the contract required by the test suite:
     * <ul>
     *   <li>It throws {@link NullPointerException} when the collection argument is {@code null}.</li>
     *   <li>It propagates any exception thrown by {@code collection.size()} or {@code collection.contains(Object)}.</li>
     *   <li>It correctly handles {@code null} as the stored element.</li>
     * </ul>
     */
//     @Override
//     public boolean containsAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         if (c.size() != 1) {
//             return false;
//         }
//         // delegate to the collection’s {@code contains} – this will propagate any exception it throws.
//         return c.contains(element);
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public void clear() {
//         throw new UnsupportedOperationException();
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = ((Set<?>) (o));
        return (other.size() == 1) && other.contains(element);
    }

    @Override
    public int hashCode() {
        return element == null ? 0 : element.hashCode();
    }
}