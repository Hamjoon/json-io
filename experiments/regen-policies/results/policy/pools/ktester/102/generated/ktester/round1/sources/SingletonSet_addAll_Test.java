package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonSet_addAll_Test {

    private SingletonSet<String> singletonSet;

    /**
     * A collection whose {@link #iterator()} throws a {@link RuntimeException}
     * when called. Used to verify that {@code addAll} never attempts to iterate
     * over the supplied collection.
     */
    private static class ThrowingIterableCollection<T> extends AbstractCollection<T> {

        @Override
        public Iterator<T> iterator() {
            throw new RuntimeException("iterator() should not be called");
        }

        @Override
        public int size() {
            // size is irrelevant because we expect the method to fail before it is queried.
            return 0;
        }
    }

    /**
     * A collection whose {@link #size()} throws a {@link RuntimeException}
     * when called. Used to verify that {@code addAll} never queries the size
     * of the supplied collection.
     */
    private static class ThrowingSizeCollection<T> extends AbstractCollection<T> {

        @Override
        public Iterator<T> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new RuntimeException("size() should not be called");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonSet with a known element before each test.
        singletonSet = new SingletonSet<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC and avoid accidental reuse.
        singletonSet = null;
    }

    private static Stream<Arguments> provideCollectionsForAddAll() {
        return Stream.of(// null collection
        Arguments.of(null, "null collection"), // empty collection
        Arguments.of(Collections.emptyList(), "empty collection"), // non‑empty collection of valid elements
        Arguments.of(Arrays.asList("new1", "new2"), "non‑empty collection"), // collection that contains a null element
        Arguments.of(Collections.singletonList(null), "collection containing null"));
    }

    @Test
    void addAll_ShouldThrowUnsupportedOperationException_WhenCollectionHasElements() {
        // given
        Collection<String> toAdd = new ArrayList<>();
        toAdd.add("new1");
        toAdd.add("new2");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(toAdd), "addAll should throw UnsupportedOperationException for non‑empty collections");
        assertEquals("Cannot add items to singleton set", ex.getMessage());
    }

    @Test
    void addAll_ShouldThrowUnsupportedOperationException_WhenCollectionIsEmpty() {
        // given
        Collection<String> empty = Collections.emptyList();
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(empty), "addAll should also throw UnsupportedOperationException for empty collections");
        assertEquals("Cannot add items to singleton set", ex.getMessage());
    }

    @Test
    void singletonSet_RemainsUnchangedAfterAddAllAttempt() {
        // given
        int originalSize = singletonSet.size();
        Collection<String> toAdd = new ArrayList<>();
        toAdd.add("another");
        // when
        try {
            singletonSet.addAll(toAdd);
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // then
        assertEquals(originalSize, singletonSet.size(), "Size must remain unchanged after a failed addAll");
        assertTrue(singletonSet.contains("element"), "Original element must still be present after a failed addAll");
    }

    /* --------------------------------------------------------------
     *  Group: addAll throws UnsupportedOperationException
     *  Covers null, empty, non‑empty, and collection containing null.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideCollectionsForAddAll")
    void addAll_ShouldThrowUnsupportedOperationException_ForVariousInputs(Collection<?> collection, String description) {
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll((Collection<String>) collection), "addAll must throw UnsupportedOperationException for: " + description);
        assertEquals("Cannot add items to singleton set", ex.getMessage());
        // The set must stay unchanged after the exception.
        assertEquals(1, singletonSet.size(), "Size must remain 1 after failed addAll for: " + description);
        assertTrue(singletonSet.contains("element"), "Original element must still be present after failed addAll for: " + description);
    }

    /* --------------------------------------------------------------
     *  Group: addAll with self collection
     * -------------------------------------------------------------- */
    @Test
    void addAll_WithSelfCollection_ShouldThrowUnsupportedOperationException() {
        // given: the set itself as the collection argument
        Collection<String> self = singletonSet;
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(self), "addAll must throw UnsupportedOperationException when passed itself");
        assertEquals("Cannot add items to singleton set", ex.getMessage());
        // verify immutability
        assertEquals(1, singletonSet.size());
        assertTrue(singletonSet.contains("element"));
    }

    /* --------------------------------------------------------------
     *  Group: addAll with large collection
     * -------------------------------------------------------------- */
    @Test
    void addAll_WithVeryLargeCollection_ShouldThrowUnsupportedOperationExceptionImmediately() {
        Collection<Integer> large = Collections.nCopies(10_000, 42);
        // Cast to raw type to bypass generic mismatch – the method will throw before any element is inspected.
        @SuppressWarnings("unchecked")
        Collection<String> casted = (Collection<String>) (Collection<?>) large;
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(casted), "addAll must throw UnsupportedOperationException even for a huge collection");
        assertEquals("Cannot add items to singleton set", ex.getMessage());
        // unchanged state
        assertEquals(1, singletonSet.size());
        assertTrue(singletonSet.contains("element"));
    }

    /* --------------------------------------------------------------
     *  Group: addAll with collection that throws on iteration
     * -------------------------------------------------------------- */
    @Test
    void addAll_WithThrowingIterableCollection_ShouldThrowUnsupportedOperationExceptionBeforeIteration() {
        Collection<String> throwing = new ThrowingIterableCollection<>();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(throwing), "addAll must throw UnsupportedOperationException before touching the iterator");
        assertEquals("Cannot add items to singleton set", ex.getMessage());
        // ensure set unchanged
        assertEquals(1, singletonSet.size());
        assertTrue(singletonSet.contains("element"));
    }

    /* --------------------------------------------------------------
     *  Group: addAll with collection of incompatible generic type
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    @Test
    void addAll_WithIncompatibleGenericCollection_ShouldThrowUnsupportedOperationException() {
        // raw list mixing String and Integer; cast to raw Collection to bypass compile‑time checks
        Collection raw = Arrays.asList("string", 123);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(raw), "addAll must throw UnsupportedOperationException even when collection element types differ");
        assertEquals("Cannot add items to singleton set", ex.getMessage());
        // unchanged set
        assertEquals(1, singletonSet.size());
        assertTrue(singletonSet.contains("element"));
    }

    /* --------------------------------------------------------------
     *  Group: addAll ensures set unchanged after exception
     *  (already covered in other tests, but we keep a dedicated one)
     * -------------------------------------------------------------- */
    @Test
    void addAll_ExceptionDoesNotMutateSet() {
        Collection<String> toAdd = Collections.singletonList("newElement");
        int originalSize = singletonSet.size();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(toAdd));
        assertEquals("Cannot add items to singleton set", ex.getMessage());
        // verify immutability
        assertEquals(originalSize, singletonSet.size(), "Size must stay the same after UnsupportedOperationException");
        assertTrue(singletonSet.contains("element"));
    }

    /* --------------------------------------------------------------
     *  Group: addAll with collection that throws on size()
     * -------------------------------------------------------------- */
    @Test
    void addAll_WithThrowingSizeCollection_ShouldThrowUnsupportedOperationExceptionBeforeSizeCheck() {
        Collection<String> throwingSize = new ThrowingSizeCollection<>();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(throwingSize), "addAll must throw UnsupportedOperationException before invoking size() on the collection");
        assertEquals("Cannot add items to singleton set", ex.getMessage());
        // unchanged state
        assertEquals(1, singletonSet.size());
        assertTrue(singletonSet.contains("element"));
    }
}
