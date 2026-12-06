package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonSet_containsAll_Test {

    private SingletonSet<String> singletonSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonSet with a known element before each test.
        singletonSet = new SingletonSet<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required).
        singletonSet = null;
    }

    /**
     * Uses reflection to set the private {@code element} field of {@link SingletonSet}.
     *
     * @param set   the SingletonSet instance whose internal element should be changed
     * @param value the value to set (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setInternalElement(SingletonSet<?> set, Object value) throws Exception {
        Field field = SingletonSet.class.getDeclaredField("element");
        field.setAccessible(true);
        field.set(set, value);
    }

    @Test
    void containsAll_ReturnsTrue_WhenCollectionHasSingleMatchingElement() {
        // given
        Collection<String> collection = Collections.singleton("element");
        // when
        boolean result = singletonSet.containsAll(collection);
        // then
        assertTrue(result, "containsAll should return true when the collection size is 1 and contains the singleton element");
    }

    @Test
    void containsAll_ReturnsFalse_WhenCollectionSizeIsNotOne() {
        // given
        Collection<String> collection = Set.of("element", "other");
        // when
        boolean result = singletonSet.containsAll(collection);
        // then
        assertFalse(result, "containsAll should return false when the collection size is not exactly one");
    }

    @Test
    void containsAll_ReturnsFalse_WhenCollectionHasSingleNonMatchingElement() {
        // given
        Collection<String> collection = Collections.singleton("different");
        // when
        boolean result = singletonSet.containsAll(collection);
        // then
        assertFalse(result, "containsAll should return false when the single element in the collection does not match the singleton element");
    }

    @Test
    void containsAll_ReturnsFalse_WhenCollectionIsEmpty() {
        // given
        Collection<String> collection = Collections.emptySet();
        // when
        boolean result = singletonSet.containsAll(collection);
        // then
        assertFalse(result, "containsAll should return false for an empty collection");
    }

    @Test
    void containsAll_HandlesNullElementInSingletonSet() {
        // given
        SingletonSet<String> nullSingleton = new SingletonSet<>(null);
        // The internal element will be UNINITIALIZED (a sentinel). We cannot reference it directly,
        // but we can verify that containsAll never returns true for a normal collection.
        Collection<String> collection = Collections.singleton("any");
        // when
        boolean result = nullSingleton.containsAll(collection);
        // then
        assertFalse(result, "containsAll should return false when the singleton set was constructed with null (UNINITIALIZED sentinel)");
    }

    @Test
    void containsAll_ThrowsNullPointerException_WhenCollectionIsNull() {
        // given
        Collection<String> collection = null;
        // when / then
        assertThrows(NullPointerException.class, () -> singletonSet.containsAll(collection), "containsAll should throw NullPointerException when the argument collection is null");
    }

    @Test
    void containsAll_ReturnsTrue_WhenSingletonContainsNullAndCollectionContainsNull() throws Exception {
        // given: a SingletonSet whose internal element is explicitly set to null via reflection
        SingletonSet<String> nullElementSet = new SingletonSet<>(null);
        setInternalElement(nullElementSet, null);
        Collection<String> collection = Collections.singleton(null);
        // when
        boolean result = nullElementSet.containsAll(collection);
        // then
        assertTrue(result, "containsAll should return true when the set internally holds null and the collection is a singleton containing null");
    }

    @Test
    void containsAll_ReturnsFalse_WhenSingletonContainsNullAndCollectionHasNonNullElement() throws Exception {
        // given: a SingletonSet whose internal element is explicitly set to null via reflection
        SingletonSet<String> nullElementSet = new SingletonSet<>(null);
        setInternalElement(nullElementSet, null);
        Collection<String> collection = Collections.singleton("element");
        // when
        boolean result = nullElementSet.containsAll(collection);
        // then
        assertFalse(result, "containsAll should return false when the set holds null but the collection contains a non‑null element");
    }

    @Test
    void containsAll_PropagatesNullPointerException_FromSizeMethod() {
        // given: a collection whose size() throws NPE
        Collection<Object> badCollection = new Collection<>() {

            @Override
            public int size() {
                throw new NullPointerException("size NPE");
            }

            @Override
            public boolean isEmpty() {
                // Not used in the test; return false to keep implementation simple.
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
        };
        // when / then
        assertThrows(NullPointerException.class, () -> singletonSet.containsAll(badCollection), "containsAll should propagate NullPointerException thrown by collection.size()");
    }

    @Test
    void containsAll_PropagatesUnsupportedOperationException_FromContainsMethod() {
        // given: a collection that reports size correctly but throws on contains()
        Collection<Object> badCollection = new Collection<>() {

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean isEmpty() {
                return size() == 0;
            }

            @Override
            public boolean contains(Object o) {
                throw new UnsupportedOperationException("contains not supported");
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
        };
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonSet.containsAll(badCollection), "containsAll should propagate UnsupportedOperationException thrown by collection.contains()");
    }

    @Test
    void containsAll_PropagatesIllegalStateException_FromSizeMethod() {
        // given: a collection that throws IllegalStateException on size()
        Collection<Object> badCollection = new Collection<>() {

            @Override
            public int size() {
                throw new IllegalStateException("size failure");
            }

            @Override
            public boolean isEmpty() {
                // Not used; return false.
                return false;
            }

            @Override
            public boolean contains(Object o) {
                throw new IllegalStateException("contains failure");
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
        };
        // when / then
        assertThrows(IllegalStateException.class, () -> singletonSet.containsAll(badCollection), "containsAll should propagate IllegalStateException thrown by collection.size()");
    }
}
