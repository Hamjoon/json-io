package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_addAll_Test {

    private SingletonList<String> singletonList;

    @Mock
    Collection<String> // Mockito will inject a mock instance
    throwingCollection;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element.
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        singletonList = null;
    }

    private static Stream<Arguments> provideCollectionsForAddAll() {
        return Stream.of(Arguments.of("empty ArrayList", new ArrayList<String>()), Arguments.of("non‑empty ArrayList", Arrays.asList("a", "b", "c")), Arguments.of("collection containing only nulls", Arrays.asList(null, null)), Arguments.of("self‑reference (SingletonList implements Collection)", (Collection<String>) new SingletonList<>("element")), Arguments.of("unmodifiable empty set", Collections.emptySet()));
    }

    @Test
    void addAll_WithNonEmptyCollection_throwsUnsupportedOperationException() {
        // GIVEN
        List<String> numbers = new ArrayList<>();
        numbers.add("1");
        numbers.add("2");
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(numbers), "addAll should throw UnsupportedOperationException for any collection");
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAll_WithEmptyCollection_throwsUnsupportedOperationException() {
        // GIVEN
        List<String> empty = Collections.emptyList();
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(empty));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAll_WithNullCollection_throwsUnsupportedOperationException() {
        // GIVEN
        List<String> nullList = null;
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(nullList));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    /**
     * Parameterised test covering several collection variants that are
     * supplied to {@code addAll}.  The method must always throw the same
     * exception and must not modify the {@link SingletonList}.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideCollectionsForAddAll")
    void addAll_WithVariousCollections_throwsUnsupportedOperationException(String description, Collection<String> collection) {
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(collection), "addAll must reject collection: " + description);
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAll_CollectionThrowsOnIterator_throwsUnsupportedOperationExceptionWithoutInvokingIterator() {
        // GIVEN: configure the mock to throw when iterator() is called
        when(throwingCollection.iterator()).thenThrow(new RuntimeException("Iterator failure"));
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(throwingCollection), "addAll must throw its own UnsupportedOperationException before touching the collection");
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // Verify that iterator() was never called – the method should fail fast.
        verify(throwingCollection, never()).iterator();
    }

    @Test
    void addAll_WhenExceptionThrown_ListRemainsUnchanged() {
        // GIVEN
        List<String> newItems = Collections.singletonList("newItem");
        // WHEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(newItems));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // THEN – the original singleton element is still present
        assertEquals(1, singletonList.size(), "SingletonList size must remain 1 after failed addAll");
        assertEquals("element", singletonList.get(0), "Original element must be unchanged after failed addAll");
    }

    @Test
    void addAll_WithCollectionContainingNulls_throwsUnsupportedOperationException() {
        // GIVEN
        List<String> nullElements = Arrays.asList(null, null);
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(nullElements));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAll_WithSelfReference_throwsUnsupportedOperationException() {
        // GIVEN
        // SingletonList implements Collection
        Collection<String> self = singletonList;
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(self));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAll_WithUnmodifiableEmptySet_throwsUnsupportedOperationException() {
        // GIVEN
        Set<String> emptySet = Collections.emptySet();
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(emptySet));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }
}
